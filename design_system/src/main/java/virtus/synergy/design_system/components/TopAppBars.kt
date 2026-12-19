package virtus.synergy.design_system.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import virtus.synergy.design_system.R
import virtus.synergy.design_system.components.atoms.MTIconButton

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NavigationTopAppBar(
    modifier: Modifier = Modifier,
    title: String,
    onBackAction: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.largeTopAppBarColors(),
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        navigationIcon = {
            MTIconButton(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back_button),
                onClick = onBackAction,
            )
        },
        actions = actions,
        colors = colors,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HeaderTopAppBar(
    title: String,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.largeTopAppBarColors(),
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        navigationIcon = navigationIcon,
        actions = actions,
        colors = colors,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CloseTopAppBar(
    title: String,
    navigationIcon: @Composable () -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.largeTopAppBarColors(),
    onCloseAction: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        },
        navigationIcon = navigationIcon,
        actions = {
            MTIconButton(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.close_screen),
                onClick = onCloseAction,
            )
        },
        colors = colors,
    )
}
