
package com.example.a211797_drnorizal_lab1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211797_drnorizal_lab1.data.LearningActivityEntity
import com.example.a211797_drnorizal_lab1.viewmodel.LearningActivityViewModel
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

@Composable
fun LearningActivitiesScreen(
    activityViewModel: LearningActivityViewModel = viewModel()
) {

    val activities by activityViewModel
        .allActivities.collectAsStateWithLifecycle()

    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Alphabet") }
    var description by rememberSaveable { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }

    var activityToDelete by remember {
        mutableStateOf<LearningActivityEntity?>(null)
    }

    val categories = listOf(
        "Alphabet",
        "Numbers",
        "Word Builder",
        "Shapes & Colors"
    )

    val blue = Color(0xFF304D91)
    val yellow = Color(0xFFF2C04A)
    val white = Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = "My Learning Activities",
            color = white,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // =================================
            // LEFT SIDE - ADD ACTIVITY
            // =================================

            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = white
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Add New Activity",
                        color = blue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Activity Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Category",
                        color = blue,
                        fontWeight = FontWeight.Medium
                    )

                    Box {

                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "$category  ▼",
                                color = blue
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            categories.forEach { item ->

                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        category = item
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                        },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 1,
                        maxLines = 3
                    )

                    Button(
                        onClick = {

                            activityViewModel.addActivity(
                                title = title,
                                category = category,
                                description = description
                            )

                            title = ""
                            description = ""
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = yellow,
                            contentColor = blue
                        )
                    ) {
                        Text(
                            text = "+ Save Activity",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // =================================
            // RIGHT SIDE - SAVED ACTIVITIES
            // =================================

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Saved Activities",
                        color = white,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${activities.size} saved",
                        color = yellow,
                        fontSize = 13.sp
                    )
                }

                if (activities.isEmpty()) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = white.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp)
                        ) {

                            Text(
                                text = "📚",
                                fontSize = 36.sp
                            )

                            Text(
                                text = "No activities yet!",
                                color = white,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Add your first learning activity.",
                                color = white,
                                fontSize = 12.sp
                            )
                        }
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        items(
                            items = activities,
                            key = { it.id }
                        ) { activity ->

                            SavedActivityCard(
                                activity = activity,
                                onDelete = {
                                    activityToDelete = activity
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // =================================
    // DELETE CONFIRMATION
    // =================================

    activityToDelete?.let { activity ->

        AlertDialog(
            onDismissRequest = {
                activityToDelete = null
            },
            title = {
                Text("Delete Activity?")
            },
            text = {
                Text(
                    "Are you sure you want to delete " +
                            "\"${activity.title}\"?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        activityViewModel.deleteActivity(activity)
                        activityToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        activityToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// =====================================
// INDIVIDUAL ACTIVITY CARD
// =====================================

@Composable
private fun SavedActivityCard(
    activity: LearningActivityEntity,
    onDelete: () -> Unit
) {

    val cardColor = when (activity.category) {
        "Alphabet" -> Color(0xFFBDEAFF)
        "Numbers" -> Color(0xFFFFE2A0)
        "Word Builder" -> Color(0xFFE0D0FF)
        "Shapes & Colors" -> Color(0xFFFFC8C8)
        else -> Color.White
    }

    val emoji = when (activity.category) {
        "Alphabet" -> "🔤"
        "Numbers" -> "🔢"
        "Word Builder" -> "📝"
        "Shapes & Colors" -> "🎨"
        else -> "📚"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = emoji,
                fontSize = 28.sp
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = activity.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF263B70)
                )

                Text(
                    text = activity.category,
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                if (activity.description.isNotBlank()) {

                    Text(
                        text = activity.description,
                        color = Color.DarkGray,
                        fontSize = 12.sp
                    )
                }
                // PROJECT 2 - DISPLAY SAVED PHOTO
                activity.photo?.let { bytes ->

                    val photoBitmap = remember(bytes) {

                        BitmapFactory.decodeByteArray(
                            bytes,
                            0,
                            bytes.size
                        )
                    }

                    photoBitmap?.let { bitmap ->

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Saved learning photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            TextButton(onClick = onDelete) {

                Text(
                    text = "Delete",
                    color = Color(0xFFB71C1C),
                    fontSize = 12.sp
                )
            }
        }
    }
}
