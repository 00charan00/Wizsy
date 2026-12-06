package com.charan.officetracker

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import com.charan.officetracker.security.AppLock
import com.charan.officetracker.ui.AppRoot
import com.charan.officetracker.ui.theme.OfficeTrackerTheme
import java.time.LocalDate

// FragmentActivity is required by BiometricPrompt.
class MainActivity : FragmentActivity() {
    private var unlocked by mutableStateOf(false)
    private var stoppedAt = 0L
    /** Day to open for marking (from a reminder's "Leave…" action). */
    private var pendingMarkDate by mutableStateOf<LocalDate?>(null)
    /** Friend's share file opened with this app. */
    private var pendingImport by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        unlocked = savedInstanceState?.getBoolean(KEY_UNLOCKED) ?: false
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            OfficeTrackerTheme {
                AppRoot(
                    locked = !unlocked,
                    onUnlockRequest = { AppLock.authenticate(this, "Unlock Office Day Tracker", onSuccess = { unlocked = true }) },
                    onAuthenticated = { unlocked = true },
                    pendingMarkDate = pendingMarkDate,
                    onMarkDateConsumed = { pendingMarkDate = null },
                    pendingImport = pendingImport,
                    onImportConsumed = { pendingImport = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        intent.getStringExtra(EXTRA_MARK_DATE)?.let { pendingMarkDate = runCatching { LocalDate.parse(it) }.getOrNull() }
        val uri: Uri? = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
            else -> null
        }
        if (uri != null) pendingImport = uri
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_UNLOCKED, unlocked)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        // Re-lock after a while in the background (short trips to the file picker or share sheet don't count).
        if (stoppedAt != 0L && SystemClock.elapsedRealtime() - stoppedAt > LOCK_AFTER_MS) unlocked = false
        stoppedAt = 0L
    }

    companion object {
        const val EXTRA_MARK_DATE = "mark_date"
        private const val KEY_UNLOCKED = "unlocked"
        private const val LOCK_AFTER_MS = 60_000L
    }
}
