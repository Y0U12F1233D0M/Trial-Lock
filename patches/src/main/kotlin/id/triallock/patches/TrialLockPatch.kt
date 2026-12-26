package id.triallock.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val RUNTIME_CLASS = "Lid/triallock/extension/TrialLockRuntime;"

/**
 * Finds the activity declared as the app's MAIN/LAUNCHER entry point.
 *
 * Activity aliases are resolved to their targetActivity because the target
 * class contains the lifecycle method that must be instrumented.
 */
private fun findLauncherActivityDescriptor(): String {
    document("AndroidManifest.xml").use { manifest ->
        val root = manifest.documentElement
        val packageName = root.getAttribute("package")
        if (packageName.isBlank()) {
            throw PatchException("AndroidManifest.xml does not declare an application package.")
        }

        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("AndroidManifest.xml has no application element.")

        val candidates = listOf("activity", "activity-alias")
        for (tag in candidates) {
            val nodes = application.getElementsByTagName(tag)
            for (index in 0 until nodes.length) {
                val activity = nodes.item(index) as? Element ?: continue
                val filters = activity.getElementsByTagName("intent-filter")
                var isLauncher = false

                for (filterIndex in 0 until filters.length) {
                    val filter = filters.item(filterIndex) as? Element ?: continue
                    val actions = filter.getElementsByTagName("action")
                    val categories = filter.getElementsByTagName("category")

                    val hasMainAction = (0 until actions.length).any { actionIndex ->
                        val action = actions.item(actionIndex) as? Element
                        action?.getAttributeNS(ANDROID_NAMESPACE, "name") ==
                            "android.intent.action.MAIN"
                    }
                    val hasLauncherCategory = (0 until categories.length).any { categoryIndex ->
                        val category = categories.item(categoryIndex) as? Element
                        category?.getAttributeNS(ANDROID_NAMESPACE, "name") ==
                            "android.intent.category.LAUNCHER"
                    }

                    if (hasMainAction && hasLauncherCategory) {
                        isLauncher = true
                        break
                    }
                }

                if (!isLauncher) continue

                val className = if (tag == "activity-alias") {
                    activity.getAttributeNS(ANDROID_NAMESPACE, "targetActivity")
                } else {
                    activity.getAttributeNS(ANDROID_NAMESPACE, "name")
                }

                if (className.isBlank()) {
                    throw PatchException("The launcher activity has no resolvable class name.")
                }

                val qualifiedName = when {
                    className.startsWith(".") -> packageName + className
                    !className.contains(".") -> "$packageName.$className"
                    else -> className
                }

                return "L${qualifiedName.replace('.', '/')};"
            }
        }
    }

    throw PatchException("No MAIN/LAUNCHER activity was found in AndroidManifest.xml.")
}

@Suppress("unused")
val trialLockPatch = patch(
    name = "Trial Lock",
    description = "Starts a local trial on first launch and displays the configured expiry dialog."
) {
    val trialDurationDays by intOption(
        key = "trialDurationDays",
        title = "Trial duration (days)",
        default = 7,
        description = "Number of days from the first launch (1–90)."
    )

    extendWith("extensions/extension.mpe")

    execute {
        if (trialDurationDays !in 1..90) {
            throw PatchException("Trial duration must be between 1 and 90 days.")
        }

        val launcherDescriptor = findLauncherActivityDescriptor()
        val launcherClass = classDefByOrNull(launcherDescriptor)
            ?: throw PatchException("Launcher activity class $launcherDescriptor was not found in DEX.")

        val onCreate = launcherClass.methods.firstOrNull { method ->
            method.name == "onCreate" &&
                method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
                method.implementation != null
        } ?: throw PatchException(
            "Launcher activity $launcherDescriptor does not implement onCreate(Bundle). " +
                "This APK needs a dedicated compatibility integration."
        )

        val mutableClass = mutableClassDefBy(launcherClass)
        val mutableOnCreate = mutableClass.methods.first { method ->
            method.name == onCreate.name &&
                method.returnType == onCreate.returnType &&
                method.parameterTypes.map { it.toString() } ==
                    onCreate.parameterTypes.map { parameter -> parameter.toString() }
        }

        val returnIndices = mutableOnCreate.implementation!!.instructions
            .mapIndexedNotNull { index, instruction ->
                if (instruction.opcode.name == "RETURN_VOID") index else null
            }
            .asReversed()

        if (returnIndices.isEmpty()) {
            throw PatchException("Could not locate a return-void instruction in launcher onCreate().")
        }

        // Inject before every normal return path so the runtime check executes
        // after the app's own onCreate body and after super.onCreate().
        returnIndices.forEach { index ->
            mutableOnCreate.addInstructions(
                index,
                """
                    const/16 t0, $trialDurationDays
                    invoke-static { p0, t0 }, $RUNTIME_CLASS->checkTrial(Landroid/app/Activity;I)V
                """
            )
        }
    }
}
