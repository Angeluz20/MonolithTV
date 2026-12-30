package com.monolith.tv.ui.screen

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.monolith.tv.R
import com.monolith.tv.data.ThemePreset
import com.monolith.tv.ui.theme.MonolithTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private const val MINUTE_MS = 60_000L

@Composable
fun TopBar(
    settingsFocus: FocusRequester,
    below: () -> FocusRequester,
    enabled: Boolean,
    onInputs: () -> Unit,
    onSettings: () -> Unit,
    onSettingsFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Light,
            modifier = Modifier.weight(1f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Clock()
            NetworkIcon()
            FocusableBox(
                shape = CircleShape,
                onClick = onInputs,
                onFocused = onSettingsFocused,
                modifier = Modifier
                    .size(44.dp)
                    .focusProperties {
                        canFocus = enabled
                        down = below()
                    },
            ) {
                Icon(
                    painterResource(R.drawable.ic_input),
                    stringResource(R.string.inputs),
                    modifier = Modifier.size(22.dp),
                )
            }
            FocusableBox(
                shape = CircleShape,
                onClick = onSettings,
                onFocused = onSettingsFocused,
                modifier = Modifier
                    .size(44.dp)
                    .focusRequester(settingsFocus)
                    .focusProperties {
                        canFocus = enabled
                        down = below()
                    },
            ) {
                Icon(
                    painterResource(R.drawable.ic_settings),
                    stringResource(R.string.settings),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun Clock(modifier: Modifier = Modifier) {
    val now by produceState(Date()) {
        while (true) {
            delay(MINUTE_MS - System.currentTimeMillis() % MINUTE_MS)
            value = Date()
        }
    }
    val time = remember { SimpleDateFormat("HH:mm", Locale("pt", "BR")) }
    val date = remember { SimpleDateFormat("EEE, d MMM", Locale("pt", "BR")) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(date.format(now), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(time.format(now), style = MaterialTheme.typography.titleLarge)
    }
}

private enum class Connection { WIFI, WIRED, NONE }

@Composable
private fun NetworkIcon(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var connection by remember { mutableStateOf(Connection.NONE) }

    DisposableEffect(context) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                connection = when {
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> Connection.WIFI
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> Connection.WIRED
                    else -> Connection.NONE
                }
            }

            override fun onLost(network: Network) {
                connection = Connection.NONE
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }

    val (icon, description) = when (connection) {
        Connection.WIFI -> R.drawable.ic_wifi to R.string.network_wifi
        Connection.WIRED -> R.drawable.ic_wired to R.string.network_wired
        Connection.NONE -> R.drawable.ic_offline to R.string.network_off
    }
    Icon(painterResource(icon), stringResource(description), modifier = modifier.padding(2.dp).size(20.dp))
}

@Preview
@Composable
private fun TopBarPreview() {
    MonolithTheme(ThemePreset.OLED_BLACK) {
        TopBar(remember { FocusRequester() }, { FocusRequester.Default }, true, {}, {}, {})
    }
}
