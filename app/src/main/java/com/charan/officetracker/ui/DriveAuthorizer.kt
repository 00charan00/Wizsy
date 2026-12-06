package com.charan.officetracker.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.charan.officetracker.data.DriveSync
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes

/** Runs an action with a Google Drive access token, showing Google's account/consent screen when needed. */
class DriveAuthorizer internal constructor(private val start: ((String) -> Unit) -> Unit) {
    fun withToken(onToken: (String) -> Unit) = start(onToken)
}

@Composable
fun rememberDriveAuthorizer(onError: (String) -> Unit): DriveAuthorizer {
    val context = LocalContext.current
    val currentOnError by rememberUpdatedState(onError)
    val pending = remember { mutableStateOf<((String) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val action = pending.value
        pending.value = null
        if (result.resultCode != Activity.RESULT_OK || action == null) {
            currentOnError("Google Drive access wasn't granted.")
            return@rememberLauncherForActivityResult
        }
        runCatching { Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data).accessToken }
            .onSuccess { token -> if (token != null) action(token) else currentOnError("Google didn't return Drive access.") }
            .onFailure { currentOnError("Google sign-in failed: ${it.message}") }
    }
    return remember(context, launcher) {
        DriveAuthorizer { onToken ->
            Identity.getAuthorizationClient(context).authorize(DriveSync.authorizationRequest())
                .addOnSuccessListener { result ->
                    val intent = result.pendingIntent
                    when {
                        result.hasResolution() && intent != null -> {
                            pending.value = onToken
                            launcher.launch(IntentSenderRequest.Builder(intent.intentSender).build())
                        }
                        result.accessToken != null -> onToken(result.accessToken!!)
                        else -> currentOnError("Google didn't return Drive access.")
                    }
                }
                .addOnFailureListener { e ->
                    val developerError = (e as? ApiException)?.statusCode == CommonStatusCodes.DEVELOPER_ERROR
                    currentOnError(
                        if (developerError) "Google sign-in isn't set up for this app yet (check the OAuth client's package name and SHA-1 in Google Cloud)."
                        else "Couldn't connect to Google: ${e.message}"
                    )
                }
        }
    }
}
