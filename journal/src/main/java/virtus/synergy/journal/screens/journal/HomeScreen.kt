package virtus.synergy.journal.screens.journal

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import virtus.synergy.design_system.R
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
    Box(
        modifier = modifier
            .requiredWidth(width = 390.dp)
            .requiredHeight(height = 975.dp)
            .background(color = MaterialTheme.colorScheme.surface)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column() {
                            Text(
                                text = "MindTempus",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier
                                    .requiredWidth(width = 126.dp)
                                    .requiredHeight(height = 28.dp)
                                    .wrapContentHeight(align = Alignment.CenterVertically))
                        }
                    },
                    actions = {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .requiredSize(size = 40.dp)
                                .clip(shape = MindTempusCircleShape)
                                .background(color = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_profile_guest),
                                contentDescription = "Container",
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    })
            }
        ) {
                innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            var sliderPosition by remember { mutableStateOf(0f) }
            Slider(
                value = sliderPosition,
                onValueChange = { sliderPosition = it },
                onValueChangeFinished = { },
                modifier = Modifier
                    .padding(start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 120.12000274658203.dp))

        }
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(alignment = Alignment.BottomEnd)
                .offset(x = (-16).dp,
                    y = (-96).dp)
                .requiredSize(size = 56.dp)
                .clip(shape = MindTempusCircleShape)
                .background(color = MaterialTheme.colorScheme.primary)
                .shadow(elevation = 6.dp,
                    shape = MindTempusCircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_profile_guest),
                contentDescription = "Container",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary))
        }
        Column(
            modifier = Modifier
                .align(alignment = Alignment.BottomStart)
                .offset(x = 0.dp,
                    y = 0.dp)
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(start = 8.dp,
                    end = 8.dp,
                    top = 12.dp,
                    bottom = 8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(60.6.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 30.329999923706055.dp,
                        end = 30.360000610351562.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .requiredWidth(width = 64.dp)
                            .requiredHeight(height = 32.dp)
                            .clip(shape = MindTempusCircleShape)
                            .background(color = MaterialTheme.colorScheme.primary)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_profile_guest),
                            contentDescription = "Container",
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary))
                    }
                    Column() {
                        Text(
                            text = "Home",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .requiredWidth(width = 34.dp)
                                .requiredHeight(height = 16.dp)
                                .wrapContentHeight(align = Alignment.CenterVertically))
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .requiredWidth(width = 64.dp)
                            .requiredHeight(height = 32.dp)
                            .clip(shape = MindTempusCircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_profile_guest),
                            contentDescription = "Container",
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.secondary))
                    }
                    Column() {
                        Text(
                            text = "Stats",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .requiredWidth(width = 29.dp)
                                .requiredHeight(height = 16.dp)
                                .wrapContentHeight(align = Alignment.CenterVertically))
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .requiredWidth(width = 64.dp)
                            .requiredHeight(height = 32.dp)
                            .clip(shape = MindTempusCircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_profile_guest),
                            contentDescription = "Container",
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.secondary))
                    }
                    Column() {
                        Text(
                            text = "Settings",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .requiredWidth(width = 47.dp)
                                .requiredHeight(height = 16.dp)
                                .wrapContentHeight(align = Alignment.CenterVertically))
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeTimelineLightModePreview() {
    MindTempusTheme {
        HomeTimelineLightMode(Modifier)
    }
}
