package com.pinder.app.notifications

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.pinder.app.R
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.LookPanel

// Manifest.permission.POST_NOTIFICATIONS, which older phones do not know
private const val PERMISSION = "android.permission.POST_NOTIFICATIONS"

/**
 * @param areOn whether Android shows notifications of the app
 * @param wasAsked whether the question in the app was answered
 */
class NotificationsState(val areOn: Boolean, val wasAsked: Boolean, val turnOn: () -> Unit, val skip: () -> Unit, val openSettings: () -> Unit)

@Composable
fun rememberNotificationsState(): NotificationsState {
    val activity = checkNotNull(LocalActivity.current)
    var areOn by remember { mutableStateOf(areNotificationsOn(activity)) }
    var wasAsked by remember { mutableStateOf(SharedPreferencesHelper.wasAskedAboutNotifications(activity)) }
    var couldExplain by remember { mutableStateOf(false) }

    fun canExplain() = ActivityCompat.shouldShowRequestPermissionRationale(activity, PERMISSION)
    fun answered() {
        SharedPreferencesHelper.setAskedAboutNotifications(activity)
        wasAsked = true
    }
    val permission = rememberLauncherForActivityResult(RequestPermission()) {
        areOn = areNotificationsOn(activity)
        // After two refusals Android does not ask any more, and older phones never do. Only the settings are left
        if (!areOn && !couldExplain && !canExplain()) activity.openNotificationSettings()
    }
    // After coming back from the settings
    LifecycleResumeEffect(Unit) {
        areOn = areNotificationsOn(activity)
        onPauseOrDispose {}
    }
    return NotificationsState(areOn, wasAsked,
            turnOn = {
                answered()
                couldExplain = canExplain()
                permission.launch(PERMISSION)
            },
            skip = ::answered,
            openSettings = activity::openNotificationSettings)
}

private fun areNotificationsOn(context: Context) = NotificationManagerCompat.from(context).areNotificationsEnabled()

private fun Context.openNotificationSettings() = startActivity(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

/** Asked when there is already somebody who can write, and not at the first start. */
@Composable
fun NotificationsQuestion(onTurnOn: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) =
        LookPanel(modifier.fillMaxWidth()) {
            Column(Modifier.padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 4.dp)) {
                Text(stringResource(R.string.notifications_question), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.notifications_reason), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onSkip) { Text(stringResource(R.string.notifications_skip)) }
                    TextButton(onClick = onTurnOn) { Text(stringResource(R.string.notifications_turn_on)) }
                }
            }
        }

@Preview
@Composable
private fun NotificationsQuestionPreview() = PinderTheme { NotificationsQuestion({}, {}) }
