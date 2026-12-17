package org3.sport.timemarker.v1.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org3.sport.timemarker.v1.BuildConfig
import org3.sport.timemarker.v1.R

const val SUPPORT_EMAIL = "time.marker@results.zone"
const val SOURCE_URL = "https://github.com/ivan-khvostishkov/results-zone-time-marker"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            AppLogo(Modifier.size(112.dp))
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.app_full_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(24.dp))

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    InfoRow(
                        Icons.Outlined.Verified, stringResource(R.string.about_version),
                        BuildConfig.VERSION_NAME + if (BuildConfig.DEBUG) "-debug" else "",
                    )
                    InfoRow(Icons.Outlined.Numbers, stringResource(R.string.about_build), BuildConfig.VERSION_CODE.toString())
                    InfoRow(Icons.Outlined.CalendarToday, stringResource(R.string.about_release_date), BuildConfig.BUILD_DATE_UTC)
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    InfoRow(Icons.Outlined.Email, stringResource(R.string.about_support), SUPPORT_EMAIL) {
                        val intent = Intent(Intent.ACTION_SENDTO, "mailto:$SUPPORT_EMAIL".toUri())
                        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
                    }
                    InfoRow(Icons.Outlined.Code, stringResource(R.string.about_source), "github.com/ivan-khvostishkov") {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, SOURCE_URL.toUri())) } catch (_: ActivityNotFoundException) { }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, title: String, value: String, onClick: (() -> Unit)? = null) {
    val colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    if (onClick != null) {
        ListItem(
            onClick = onClick,
            supportingContent = { Text(value) },
            leadingContent = { Icon(icon, null) },
            colors = colors,
        ) { Text(title) }
    } else {
        ListItem(
            supportingContent = { Text(value) },
            leadingContent = { Icon(icon, null) },
            colors = colors,
        ) { Text(title) }
    }
}

/** The app icon drawn in Compose: a glowing dot inside a ring on the brand gradient. */
@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(32))
            .background(Brand.heroGradient)
            .drawBehind {
                val c = Offset(size.width / 2, size.height / 2)
                drawCircle(Color(0xB3C6DBFA), radius = size.minDimension * 0.28f, center = c, style = Stroke(size.minDimension * 0.045f))
                drawCircle(
                    Brush.linearGradient(
                        listOf(Color(0xFF5A9BFF), Color(0xFFE3EEFF)),
                        start = Offset(c.x - 20f, c.y + 30f),
                        end = Offset(c.x + 20f, c.y - 30f),
                    ),
                    radius = size.minDimension * 0.17f,
                    center = c,
                )
            }
    )
}
