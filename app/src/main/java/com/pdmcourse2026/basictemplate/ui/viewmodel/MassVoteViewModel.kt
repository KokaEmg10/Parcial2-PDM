package com.pdmcourse2026.basictemplate.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.pdmcourse2026.basictemplate.RankeUcaApplication
import com.pdmcourse2026.basictemplate.data.model.Question
import com.pdmcourse2026.basictemplate.data.model.VoteItem
import com.pdmcourse2026.basictemplate.data.repository.MassVoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MassVoteViewModel(
    private val massVoteRepository: MassVoteRepository
) : ViewModel() {

    val cuestionario: StateFlow<List<Question>> =
        massVoteRepository.getCuestionario()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _selections = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val selections: StateFlow<Map<Int, Int>> = _selections

    private val _voteResult = MutableStateFlow<Result<Unit>?>(null)
    val voteResult: StateFlow<Result<Unit>?> = _voteResult

    fun onOptionSelected(questionId: Int, optionId: Int) {
        _selections.value = _selections.value.toMutableMap().apply {
            put(questionId, optionId)
        }
    }

    fun sync() {
        viewModelScope.launch {
            massVoteRepository.syncCuestionario()
        }
    }

    fun submitVotes() {
        viewModelScope.launch {
            val votes = _selections.value.map { VoteItem(it.key, it.value) }
            _voteResult.value = massVoteRepository.sendVotes(votes)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as RankeUcaApplication
                MassVoteViewModel(app.appProvider.provideMassVoteRepository())
            }
        }
    }
}
