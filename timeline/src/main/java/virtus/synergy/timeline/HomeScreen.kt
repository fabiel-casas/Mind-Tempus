package virtus.synergy.timeline

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.HeaderTopAppBar
import virtus.synergy.design_system.components.atoms.MTFloatingActionButton
import virtus.synergy.design_system.components.atoms.MTIconButton
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.preview.MTComponentPreview
import virtus.synergy.design_system.theme.MindTempusCircleShape
import virtus.synergy.design_system.theme.MindTempusTheme

/**
 * MindTempus
 * Created on 10/03/2026.
 * Author: johan
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTimelineLightMode(modifier: Modifier = Modifier) {
    val spacing = MindTempusTheme.spacing

    MTSurface(
        modifier = modifier.fillMaxSize(),
        tone = MTSurfaceTone.Canvas,
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HeaderTopAppBar(
                    title = "MindTempus",
                    actions = {
                        MTIconButton(onClick = {}) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_profile_guest),
                                contentDescription = stringResource(id = R.string.mind_tempus_settings),
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                            )
                        }
                    },
                )
            },
            floatingActionButton = {
                MTFloatingActionButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(id = R.string.mind_tempus_add_new),
                    )
                }
            },
            bottomBar = {
                MTSurface(tone = MTSurfaceTone.Low) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md, vertical = spacing.sm),
                    ) {
                        HomeNavTab(label = "Home", selected = true)
                        HomeNavTab(label = "Stats", selected = false)
                        HomeNavTab(
                            label = stringResource(id = R.string.mind_tempus_settings),
                            selected = false,
                        )
                    }
                }
            },
        ) { innerPadding ->
            var sliderPosition by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(spacing.md),
            ) {
                Slider(
                    value = sliderPosition,
                    onValueChange = { sliderPosition = it },
                )
            }
        }
    }
}

@Composable
private fun HomeNavTab(
    label: String,
    selected: Boolean,
) {
    val spacing = MindTempusTheme.spacing
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .requiredWidth(width = 64.dp)
                .requiredHeight(height = 32.dp)
                .clip(shape = MindTempusCircleShape)
                .background(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                    },
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_profile_guest),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                ),
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@MTComponentPreview
@Composable
private fun HomeTimelineLightModePreview() {
    MindTempusTheme {
        HomeTimelineLightMode(Modifier)
    }
}
