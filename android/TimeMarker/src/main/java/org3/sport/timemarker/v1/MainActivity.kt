package org3.sport.timemarker.v1

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org3.sport.timemarker.v1.ui.AboutScreen
import org3.sport.timemarker.v1.ui.MainScreen
import org3.sport.timemarker.v1.ui.SettingsScreen
import org3.sport.timemarker.v1.ui.TimeMarkerTheme

private enum class Screen { MAIN, SETTINGS, ABOUT }

class MainActivity : ComponentActivity() {

    private val viewModel: TimeMarkerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            TimeMarkerTheme {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val markers by viewModel.markers.collectAsStateWithLifecycle()
                var screen by rememberSaveable { mutableStateOf(Screen.MAIN) }
                var showGpsDisabled by remember { mutableStateOf(false) }

                val locationPermission = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { result ->
                    val granted = result.values.any { it }
                    if (!granted) {
                        Toast.makeText(this, R.string.gps_permission_denied, Toast.LENGTH_LONG).show()
                    }
                    applyClockSync()
                    if (granted && !viewModel.engine.isGpsProviderEnabled()) showGpsDisabled = true
                }

                fun selectClockSync(option: ClockSync) {
                    viewModel.updateSettings { it.copy(clockSync = option) }
                    if (option.usesGps) {
                        if (hasLocationPermission()) {
                            if (!viewModel.engine.isGpsProviderEnabled()) showGpsDisabled = true
                        } else {
                            locationPermission.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                )
                            )
                        }
                    }
                    applyClockSync()
                }

                // Light status bar icons over the navy clock header, theme-based elsewhere.
                val darkTheme = isSystemInDarkTheme()
                val view = LocalView.current
                SideEffect {
                    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                        screen != Screen.MAIN && !darkTheme
                }

                BackHandler(enabled = screen != Screen.MAIN) {
                    screen = if (screen == Screen.ABOUT) Screen.SETTINGS else Screen.MAIN
                }

                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        (slideInHorizontally { w -> if (forward) w / 4 else -w / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { w -> if (forward) -w / 4 else w / 4 } + fadeOut())
                    },
                    label = "screen",
                ) { target ->
                    when (target) {
                        Screen.MAIN -> MainScreen(
                            engine = viewModel.engine,
                            settings = settings,
                            markers = markers,
                            onMark = viewModel::mark,
                            onSecond = viewModel::onSecondChanged,
                            onShareAll = { shareAll(markers) },
                            onShareOne = ::shareOne,
                            onFlag = viewModel::setFlag,
                            onDelete = viewModel::delete,
                            onOpenSettings = { screen = Screen.SETTINGS },
                        )
                        Screen.SETTINGS -> SettingsScreen(
                            settings = settings,
                            hasMarkers = markers.isNotEmpty(),
                            onChange = viewModel::updateSettings,
                            onClockSync = ::selectClockSync,
                            onClearAll = viewModel::clearAll,
                            onAbout = { screen = Screen.ABOUT },
                            onBack = { screen = Screen.MAIN },
                        )
                        Screen.ABOUT -> AboutScreen(onBack = { screen = Screen.SETTINGS })
                    }
                }

                if (showGpsDisabled) {
                    AlertDialog(
                        onDismissRequest = { showGpsDisabled = false },
                        title = { Text(stringResource(R.string.gps_disabled_title)) },
                        text = { Text(stringResource(R.string.gps_disabled_body)) },
                        confirmButton = {
                            TextButton(onClick = {
                                showGpsDisabled = false
                                try { startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) } catch (_: android.content.ActivityNotFoundException) { }
                            }) { Text(stringResource(R.string.open_settings)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showGpsDisabled = false }) {
                                Text(stringResource(R.string.cancel))
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.engine.start()
        applyClockSync()
    }

    override fun onStop() {
        viewModel.engine.stop()
        super.onStop()
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun applyClockSync() {
        viewModel.engine.apply(viewModel.settings.value.clockSync, hasLocationPermission())
    }

    private fun isVolumeKey(keyCode: Int) =
        keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isVolumeKey(keyCode) && viewModel.settings.value.volumeMark) {
            if (event.repeatCount == 0) viewModel.mark()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (isVolumeKey(keyCode) && viewModel.settings.value.volumeMark) return true
        return super.onKeyUp(keyCode, event)
    }

    private fun shareAll(markers: List<Marker>) {
        share(
            subject = getString(R.string.share_all_subject),
            text = viewModel.shareText(markers),
            title = getString(R.string.share_all_title, markers.size),
        )
    }

    private fun shareOne(marker: Marker) {
        share(
            subject = getString(R.string.share_one_subject),
            text = marker.formatForSharing(),
            title = getString(R.string.share_one_title),
        )
    }

    private fun share(subject: String, text: String, title: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            startActivity(Intent.createChooser(send, title))
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_share_app, Toast.LENGTH_SHORT).show()
        }
    }
}
