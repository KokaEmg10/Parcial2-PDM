package com.pdmcourse2026.basictemplate.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdmcourse2026.basictemplate.ui.viewmodel.MassVoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MassVoteScreen(
    viewModel: MassVoteViewModel = viewModel(factory = MassVoteViewModel.Factory),
    onNavigateToResults: () -> Unit
) {
    val cuestionario by viewModel.cuestionario.collectAsStateWithLifecycle()
    val selections by viewModel.selections.collectAsStateWithLifecycle()
    val voteResult by viewModel.voteResult.collectAsStateWithLifecycle()

    LaunchedEffect(voteResult) {
        if (voteResult?.isSuccess == true) {
            onNavigateToResults()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Voto Masivo") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Button(
                onClick = { viewModel.sync() },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Sincronizar Cuestionario")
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
                            
                            question.options.forEach { option ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = selections[question.id] == option.id,
                                        onClick = { viewModel.onOptionSelected(question.id, option.id) }
                                    )
                                    Text(text = option.name)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.submitVotes() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = selections.size == cuestionario.size && cuestionario.isNotEmpty()
            ) {
                Text("Votar")
            }
        }
    }
}
