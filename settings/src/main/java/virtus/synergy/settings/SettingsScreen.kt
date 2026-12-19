package virtus.synergy.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import org.koin.androidx.compose.koinViewModel
import virtus.synergy.analytics.ElementType
import virtus.synergy.analytics.ui.elementTag
import virtus.synergy.analytics.ui.flowTag
import virtus.synergy.analytics.ui.screenTag
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.NavigationTopAppBar
import virtus.synergy.design_system.components.alertDatePicker
import virtus.synergy.design_system.components.atoms.MTAssistChip
import virtus.synergy.design_system.components.atoms.MTCard
import virtus.synergy.design_system.components.atoms.MTCardStyle
import virtus.synergy.design_system.components.atoms.MTDivider
import virtus.synergy.design_system.components.atoms.MTSwitch
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusTheme

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    onBackAction: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
    onOpenExternalActivity: (Intent) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(permission = Manifest.permission.POST_NOTIFICATIONS)
    } else {
        null
    }
    val isPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissionState?.status?.isGranted == true
    } else {
        true
    }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.onIntent(SettingsIntent.LoadSettings)
    }

    LaunchedEffect(isPermissionGranted) {
        viewModel.onIntent(SettingsIntent.NotificationPermissionUpdated(isPermissionGranted))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.NavigateBack -> onBackAction()
                SettingsEffect.RequestNotificationPermission -> permissionState?.launchPermissionRequest()
                SettingsEffect.OpenAppNotificationSettings -> {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    onOpenExternalActivity(intent)
                }
            }
        }
    }

    SettingsContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
) {
    val spacing = MindTempusTheme.spacing

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .flowTag("settings")
            .screenTag("mainSettings"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NavigationTopAppBar(
                title = stringResource(R.string.mind_tempus_settings),
                onBackAction = { onIntent(SettingsIntent.BackClicked) },
            )
        },
        content = { contentPadding ->
            Column(
                modifier = Modifier
                    .padding(contentPadding)
                    .padding(spacing.md)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                MTCard(
                    modifier = Modifier.fillMaxWidth(),
                    style = MTCardStyle.Tonal,
                ) {
                    SwitchComponent(
                        isPermissionGranted = state.isNotificationPermissionGranted,
                        onSwitchChange = { isChecked ->
                            onIntent(SettingsIntent.NotificationSwitchToggled(isChecked))
                        },
                    )
                    if (state.isNotificationPermissionGranted) {
                        MTDivider(modifier = Modifier.padding(vertical = spacing.xs))
                        val datePicker = alertDatePicker(
                            currentZonedDateTime = state.notificationTime,
                            onTimeSelected = { selectedTime ->
                                onIntent(SettingsIntent.NotificationTimeSelected(selectedTime))
                            },
                        )
                        ButtonItemComponent(
                            modifier = Modifier.elementTag("notificationTime"),
                            onClick = { datePicker.show() },
                            time = state.notificationDisplayTime,
                            itemName = stringResource(R.string.settings_screen_button_notification_time),
                        )
                    }
                    MTDivider(modifier = Modifier.padding(vertical = spacing.xs))
                    val emojiDatePicker = alertDatePicker(
                        currentZonedDateTime = state.emojiTime,
                        onTimeSelected = { selectedTime ->
                            onIntent(SettingsIntent.EmojiTimeSelected(selectedTime))
                        },
                    )
                    ButtonItemComponent(
                        modifier = Modifier.elementTag("emojiExpTime"),
                        onClick = { emojiDatePicker.show() },
                        time = state.emojiDisplayTime,
                        itemName = stringResource(R.string.settings_screen_button_emoji_time),
                    )
                }
            }
        },
    )
}

@Composable
private fun ButtonItemComponent(
    modifier: Modifier,
    itemName: String,
    onClick: () -> Unit,
    time: String,
) {
    val spacing = MindTempusTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_time_stopwatch),
            contentDescription = null,
            modifier = Modifier.requiredSize(24.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        )
        Spacer(modifier = Modifier.width(spacing.sm))
        Text(
            modifier = Modifier.weight(1f),
            text = itemName,
            style = MaterialTheme.typography.bodyLarge,
        )
        MTAssistChip(
            label = time,
            onClick = onClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun SwitchComponent(
    isPermissionGranted: Boolean,
    onSwitchChange: (Boolean) -> Unit,
) {
    val spacing = MindTempusTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_notification_alarm_bell),
            contentDescription = null,
            modifier = Modifier.requiredSize(24.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        )
        Spacer(modifier = Modifier.width(spacing.sm))
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(R.string.settings_screen_switch_push_notifications),
            style = MaterialTheme.typography.bodyLarge,
        )
        MTSwitch(
            checked = isPermissionGranted,
            onCheckedChange = onSwitchChange,
            modifier = Modifier.elementTag("permissions", ElementType.SWITCH),
        )
    }
}

@MTComponentPreview
@Composable
private fun SettingsContentPreview() {
    MindTempusTheme {
        SettingsContent(
            state = SettingsState(
                isLoading = false,
                isNotificationPermissionGranted = true,
                notificationDisplayTime = "09:00",
                emojiDisplayTime = "08:00",
            ),
            onIntent = {},
        )
    }
}
