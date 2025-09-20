package com.pouchpal.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "PouchPal") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { padding ->
        HomeContent(
            uiState = uiState,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            contentPadding = padding,
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    contentPadding: PaddingValues,
) {
    val limit = uiState.limit
    val safeLimit = max(limit, 1)
    val progress = (uiState.todayCount.toFloat() / safeLimit).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Today, ${uiState.dateString}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Used: ${uiState.todayCount} / ${if (limit > 0) limit else 0}",
            style = MaterialTheme.typography.titleMedium
        )
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onIncrement,
                modifier = Modifier
                    .weight(2f)
                    .height(64.dp)
            ) {
                Text(text = "+", style = MaterialTheme.typography.headlineSmall)
            }
            OutlinedButton(
                onClick = onDecrement,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                enabled = uiState.todayCount > 0
            ) {
                Text(text = "−", style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = uiState.statusMessage,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
