package io.github.brianknauss.gbx100tides.ui.diagnostics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.brianknauss.gbx100tides.ui.theme.Gbx100Theme

/**
 * FR-7 verification mode. Empty for M0: the payload hex dump, decoded fields
 * and export will arrive with the ble module (M1).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Diagnostics") }) },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("No BLE writes yet", style = MaterialTheme.typography.bodyLarge)
                Button(onClick = {}, enabled = false) { Text("Export log") }
            }
        }
    }
}

@Preview
@Composable
private fun DiagnosticsScreenPreview() {
    Gbx100Theme(dynamicColor = false) { DiagnosticsScreen() }
}
