package com.example.a211797_drnorizal_lab1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.a211797_drnorizal_lab1.viewmodel.CommunityViewModel
import com.example.a211797_drnorizal_lab1.viewmodel.LearningActivityViewModel

@Composable
fun CommunityContent(

    communityViewModel: CommunityViewModel = viewModel(),

    activityViewModel: LearningActivityViewModel = viewModel()

) {

    val blue = Color(0xFF304D91)
    val purple = Color(0xFF6746B3)

    // GET ACTIVITIES FROM LOCAL ROOM DATABASE
    val localActivities by activityViewModel
        .allActivities.collectAsStateWithLifecycle()

    // SELECT SHAREABLE VOCABULARY ACTIVITIES
    val shareableWords = localActivities

        .filter {
            it.category == "Word Builder" &&
                    it.photo != null
        }

        .map {
            it.title.lowercase()
        }

        .filter {
            it in communityViewModel.allowedWords
        }

        .distinct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),

        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = "👥 Learning Community",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Text(
            text = communityViewModel.status,
            fontSize = 12.sp,
            color = Color.White
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            // LEFT PANEL - SHARE ACTIVITY
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    item {

                        Text(
                            text = "Share Learning Activities",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = blue
                        )

                        Text(
                            text = "Share a saved word with a parent or teacher.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    if (shareableWords.isEmpty()) {

                        item {

                            Text(
                                text = "Save a vocabulary activity in Word Explorer first.",
                                color = blue
                            )
                        }
                    }

                    items(shareableWords) { word ->

                        Button(
                            onClick = {

                                communityViewModel
                                    .shareWord(word)
                            },

                            enabled =
                                communityViewModel.isReady &&
                                        !communityViewModel.isSharing,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = purple
                                )
                        ) {

                            Text(
                                text = "Share " +
                                        word.replaceFirstChar {
                                            it.uppercase()
                                        }
                            )
                        }
                    }

                    item {

                        if (communityViewModel
                                .message.isNotEmpty()
                        ) {

                            Text(
                                text =
                                    communityViewModel.message,
                                color = blue,
                                fontSize = 12.sp
                            )
                        }

                        if (!communityViewModel.isReady) {

                            Button(
                                onClick = {

                                    communityViewModel.connect()
                                },

                                enabled =
                                    !communityViewModel.isConnecting
                            ) {

                                Text("Retry Connection")
                            }
                        }
                    }
                }
            }

            // RIGHT PANEL - CLOUD COMMUNITY FEED
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    item {

                        Text(
                            text = "Community Activities",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = blue
                        )
                    }

                    if (communityViewModel
                            .activities.isEmpty()
                    ) {

                        item {

                            Text(
                                text = if (
                                    communityViewModel.isReady
                                ) {
                                    "No shared activities yet."
                                } else {
                                    "Waiting for community data..."
                                },

                                color = Color.Gray
                            )
                        }
                    }

                    items(
                        items =
                            communityViewModel.activities,

                        key = { it.id }
                    ) { activity ->

                        val word =
                            activity.word.replaceFirstChar {
                                it.uppercase()
                            }

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        Color(0xFFE0D0FF)
                                )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(10.dp)
                            ) {

                                Text(
                                    text = "⭐ Find: $word",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = blue
                                )

                                Text(
                                    text = activity.category,
                                    fontSize = 12.sp,
                                    color = purple
                                )

                                Text(
                                    text = "Find an object related to $word and practise the word.",
                                    fontSize = 12.sp,
                                    color = blue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}