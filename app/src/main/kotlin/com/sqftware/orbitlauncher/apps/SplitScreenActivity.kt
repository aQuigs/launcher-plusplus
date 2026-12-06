package com.sqftware.orbitlauncher.apps

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.IntentCompat

private const val TAG = "SplitScreenActivity"
private const val FIRST = "first"
private const val SECOND = "second"

// When to go on without word that a step is done, which never comes if the first app is see-through. Longer than an app
// takes to open: cut short, the second app would land in the last pair's split.
private const val STEP_DEADLINE_MILLIS = 2_000L

/**
 * Opens a pair of apps in split screen, the first on top, each at its start screen or straight to an intent. The system
 * has no call for a launcher to do that, but what an activity starts with [Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT] enters
 * split screen beside the app in front; from a service or the application context the flag is ignored.
 *
 * Each step waits for the one before to be done, as the system still counts the last pair as on screen for a while after
 * a swipe home, and would put these apps into its split: this shows, the first app covers it, then a [SecondPaneActivity]
 * opens beside that. It draws nothing, but cannot have no display at all, as that must finish before it resumes.
 */
class SplitScreenActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var firstOpened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handler.postDelayed(::openFirst, STEP_DEADLINE_MILLIS)
    }

    override fun onEnterAnimationComplete() {
        super.onEnterAnimationComplete()
        openFirst()
    }

    override fun onStop() {
        super.onStop()
        if (firstOpened) openSecond() else finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun openFirst() {
        if (firstOpened || isFinishing) return
        firstOpened = true
        handler.removeCallbacksAndMessages(null)

        // Alone, the second app would open full screen: nothing to split with.
        if (startInOwnTask(FIRST)) handler.postDelayed(::openSecond, STEP_DEADLINE_MILLIS) else finish()
    }

    private fun openSecond() {
        if (isFinishing) return
        startActivity(
            Intent(this, SecondPaneActivity::class.java)
                .putExtras(intent)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT),
        )
        finish()
    }

    companion object {
        /**
         * What opens [first] and [second], each an app's start screen or an intent of its, in split screen, started from
         * [context]. Each start gets a task of its own, so a second pair tapped while the first one's is still waiting is
         * not handed to that one and lost.
         */
        fun intent(context: Context, first: Intent, second: Intent): Intent =
            Intent(context, SplitScreenActivity::class.java)
                .putExtra(FIRST, first)
                .putExtra(SECOND, second)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
    }
}

/**
 * The second app's half of the split [SplitScreenActivity] opens, which the app then opens into. Started beside the first
 * itself, an app that was on top in the last pair would be sent away with that pair.
 */
class SecondPaneActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startInOwnTask(SECOND)
        finish()
    }
}

// Whether the app that the activity was given as [extra] started.
private fun Activity.startInOwnTask(extra: String): Boolean {
    val app = IntentCompat.getParcelableExtra(intent, extra, Intent::class.java) ?: return false
    val name = app.component?.flattenToShortString() ?: app.`package`.orEmpty()
    return started(TAG, name) { startActivity(app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
