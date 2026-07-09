package com.pdmcourse2026.basictemplate.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.pdmcourse2026.basictemplate.ui.viewmodel.RankViewModel

@Composable
fun ResultsScreen(
    viewModel: RankViewModel,
    onNavigateToVote: () -> Unit
) {
    Column {
        Text("Results Screen")
        Button(onClick = onNavigateToVote) {
            Text("Go to Vote")
        }
    }
}
