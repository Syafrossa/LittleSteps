package com.example.a211797_drnorizal_lab1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.a211797_drnorizal_lab1.viewmodel.DictionaryViewModel

// WORD EXPLORER SCREEN
@Composable
fun WordExplorerScreen(
    dictionaryViewModel: DictionaryViewModel = viewModel()
) {
    val state = dictionaryViewModel.uiState

    val blue = Color(0xFF304D91)
    val purple = Color(0xFF6746B3)

    val words = listOf(
        "apple" to "🍎",
        "cat" to "🐱",
        "sun" to "☀️",
        "ball" to "⚽",
        "book" to "📚"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        Text(
            text = "🔍 Word Explorer",
            fontSize = 20.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // LEFT PANEL - WORD SELECTION
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Choose a Word",
                        fontSize = 18.sp,
                        color = blue,
                        fontWeight = FontWeight.Bold
                    )

                    words.forEach { (word, emoji) ->

                        Button(
                            onClick = {
                                dictionaryViewModel
                                    .searchWord(word)
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = purple
                            )
                        ) {
                            Text(
                                text = "$emoji " +
                                        word.replaceFirstChar {
                                            it.uppercase()
                                        }
                            )
                        }
                    }
                }
            }

            // RIGHT PANEL - API RESULT
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(16.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    when {

                        state.isLoading -> {
                            CircularProgressIndicator()

                            Text("Finding your word...")
                        }

                        state.error != null -> {
                            Text(
                                text = state.error,
                                color = Color.Red
                            )

                            Button(
                                onClick = {
                                    dictionaryViewModel
                                        .searchWord(state.word)
                                }
                            ) {
                                Text("Try Again")
                            }
                        }

                        state.word.isNotEmpty() -> {

                            val emoji = words
                                .firstOrNull {
                                    it.first == state.word
                                }
                                ?.second ?: "⭐"

                            Text(
                                text = emoji,
                                fontSize = 48.sp
                            )

                            Text(
                                text =
                                    state.word.replaceFirstChar {
                                        it.uppercase()
                                    },
                                fontSize = 26.sp,
                                color = blue,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = state.partOfSpeech,
                                color = purple
                            )

                            Text(
                                text = state.definition,
                                fontSize = 16.sp,
                                color = blue
                            )

                            Text(
                                text = "Source: Free Dictionary API",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            // PROJECT 2 - CAMERA SENSOR
                            CameraLearningSection(
                                word = state.word,
                                definition = state.definition
                            )
                        }

                        else -> {

                            Text(
                                text = "📖",
                                fontSize = 48.sp
                            )

                            Text(
                                text = "Select a word to discover its meaning!",
                                color = blue
                            )
                        }
                    }
                }
            }
        }
    }
}

// LEARNING COMMUNITY SCREEN
@Composable
fun LearningCommunityScreen() {

        CommunityContent()


}