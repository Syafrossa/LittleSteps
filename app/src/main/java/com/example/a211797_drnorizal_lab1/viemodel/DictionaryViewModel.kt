package com.example.a211797_drnorizal_lab1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a211797_drnorizal_lab1.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val word: String = "",
    val definition: String = "",
    val partOfSpeech: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class DictionaryViewModel : ViewModel() {

    var uiState by mutableStateOf(DictionaryUiState())
        private set

    fun searchWord(word: String) {

        if (uiState.isLoading) return

        uiState = DictionaryUiState(
            word = word,
            isLoading = true
        )

        viewModelScope.launch {

            try {
                val response =
                    RetrofitInstance.api.getWord(word)

                val meanings = response.flatMap {
                    it.meanings
                }

                val meaning =
                    meanings.firstOrNull {
                        it.partOfSpeech == "noun"
                    } ?: meanings.firstOrNull()

                val definition = meaning
                    ?.definitions
                    ?.firstOrNull()
                    ?.definition

                uiState = DictionaryUiState(
                    word = word,
                    definition = definition
                        ?: "No definition available.",
                    partOfSpeech =
                        meaning?.partOfSpeech ?: ""
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = DictionaryUiState(
                    word = word,
                    error = "Unable to load the word. " +
                            "Please try again."
                )
            }
        }
    }
}