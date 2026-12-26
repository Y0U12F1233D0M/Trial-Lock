package id.triallock.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Local trial runtime. The patch layer will inject checkTrial() into a supported
 * application lifecycle entry point.
 *
 * State is intentionally stored in app-private preferences: clearing app data
 * resets the first-launch timestamp, matching the agreed project behavior.
 */
public final class TrialLockRuntime {
    private static final String PREFS_NAME = "trial_lock_local_state";
    private static final String KEY_FIRST_LAUNCH = "first_launch_at";
    private static final String KEY_LAST_SEEN = "last_seen_at";

    private static final Set<Activity> DIALOG_SHOWN =
            Collections.newSetFromMap(new WeakHashMap<Activity, Boolean>());

    private TrialLockRuntime() {
    }

    /**
     * Starts the trial on first invocation and shows the expiry dialog once
     * per Activity instance after the configured number of days has elapsed.
     *
     * @param activity current foreground Activity
     * @param durationDays configured trial duration (1..90)
     */
    public static void checkTrial(final Activity activity, long durationDays) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) {
            return;
        }

        final long safeDays = Math.max(1L, Math.min(90L, durationDays));
        final long durationMillis = safeDays * 24L * 60L * 60L * 1000L;
        final SharedPreferences prefs =
                activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        final long wallClockNow = System.currentTimeMillis();
        long firstLaunch = prefs.getLong(KEY_FIRST_LAUNCH, 0L);
        long lastSeen = prefs.getLong(KEY_LAST_SEEN, 0L);

        if (firstLaunch <= 0L) {
            firstLaunch = wallClockNow;
            lastSeen = wallClockNow;
            prefs.edit()
                    .putLong(KEY_FIRST_LAUNCH, firstLaunch)
                    .putLong(KEY_LAST_SEEN, lastSeen)
                    .apply();
        } else {
            // A local-only timer cannot obtain trusted time. Clamping backwards
            // clock changes prevents extending the trial by moving the clock back.
            final long effectiveNow = Math.max(wallClockNow, lastSeen);
            lastSeen = effectiveNow;
            prefs.edit().putLong(KEY_LAST_SEEN, lastSeen).apply();
        }

        final long effectiveNow = Math.max(wallClockNow, lastSeen);
        if (effectiveNow - firstLaunch < durationMillis) {
            return;
        }

        synchronized (DIALOG_SHOWN) {
            if (DIALOG_SHOWN.contains(activity)) {
                return;
            }
            DIALOG_SHOWN.add(activity);
        }

        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing()) {
                    return;
                }
                if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) {
                    return;
                }

                new AlertDialog.Builder(activity)
                        .setTitle("Application Error")
                        .setMessage("An unexpected problem occurred. Please close this application.")
                        .setCancelable(false)
                        .setPositiveButton("EXIT", (dialog, which) -> {
                            activity.finishAffinity();
                            activity.finish();
                        })
                        .show();
            }
        });
    }
}
