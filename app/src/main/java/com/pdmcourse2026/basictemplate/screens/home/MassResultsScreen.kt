package com.pdmcourse2026.basictemplate.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdmcourse2026.basictemplate.ui.viewmodel.MassVoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MassResultsScreen(
    viewModel: MassVoteViewModel = viewModel(factory = MassVoteViewModel.Factory),
    onNavigateToVote: () -> Unit
) {
    val cuestionario by viewModel.cuestionario.collectAsStateWithLifecycle()
    val selections by viewModel.selections.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Resultados Masivos") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Button(
                onClick = { viewModel.sync() },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Actualizar Resultados")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(cuestionario) { question ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = question.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val maxVotes = question.options.maxOfOrNull { it.votes } ?: 1
                            val sortedOptions = question.options.sortedByDescending { it.votes }

                            sortedOptions.forEach { option ->
                                val isMyVote = selections[question.id] == option.id
                                val fraction = option.votes.toFloat() / maxVotes.toFloat()

                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isMyVote) "✓ ${option.name}" else option.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isMyVote) MaterialTheme.colorScheme.primary else Color.Unspecified
                                        )
                                        Text(text = "${option.votes} votos", style = MaterialTheme.typography.bodySmall)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .fillMaxHeight()
                                                .background(if (isMyVote) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Button(
                onClick = onNavigateToVote,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Nuevo Voto")
            }
        }
    }
}
