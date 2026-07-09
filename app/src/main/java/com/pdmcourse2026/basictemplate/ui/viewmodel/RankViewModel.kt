package com.pdmcourse2026.basictemplate.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import com.pdmcourse2026.basictemplate.RankeUcaApplication
import com.pdmcourse2026.basictemplate.data.model.Option
import com.pdmcourse2026.basictemplate.data.repository.OptionRepository
import com.pdmcourse2026.basictemplate.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RankViewModel(
    private val optionRepository: OptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Option>>>(UiState.Idle)
    val uiState: StateFlow<UiState<List<Option>>> = _uiState

    fun loadOptions(questionId: Int) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                optionRepository.getOptions(questionId).collect {
                    _uiState.value = UiState.Success(it)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as RankeUcaApplication
                RankViewModel(app.appProvider.provideOptionRepository())
            }
        }
    }
}
