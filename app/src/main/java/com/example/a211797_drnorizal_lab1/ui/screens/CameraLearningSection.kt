package com.example.a211797_drnorizal_lab1.ui.screens

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211797_drnorizal_lab1.viewmodel.LearningActivityViewModel

@Composable
fun CameraLearningSection(
    word: String,
    definition: String,
    activityViewModel: LearningActivityViewModel = viewModel()
) {

    val blue = Color(0xFF304D91)
    val purple = Color(0xFF6746B3)

    // STORE CAPTURED IMAGE
    var capturedImage by remember(word) {
        mutableStateOf<Bitmap?>(null)
    }

    var cameraMessage by remember(word) {
        mutableStateOf("")
    }
    var isSaving by remember(word) {
        mutableStateOf(false)
    }

    var isSaved by remember(word) {
        mutableStateOf(false)
    }

    // CAMERA LAUNCHER
    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            if (bitmap != null) {

                capturedImage = bitmap
                isSaved = false

                cameraMessage =
                    "Photo captured successfully!"

            } else {

                cameraMessage =
                    "No photo was captured."
            }
        }

    HorizontalDivider()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = "Real-World Learning",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = blue
        )

        Text(
            text = "Find an object related to $word!",
            fontSize = 13.sp,
            color = blue
        )

        // DISPLAY CAPTURED PHOTO
        capturedImage?.let { bitmap ->

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Captured learning object",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
        }

        // CAMERA BUTTON
        Button(
            onClick = {

                cameraMessage = ""

                try {

                    cameraLauncher.launch(null)

                } catch (e: ActivityNotFoundException) {

                    cameraMessage =
                        "Camera is not available."

                } catch (e: SecurityException) {

                    cameraMessage =
                        "Camera access is unavailable."
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {

            Text(
                text = if (capturedImage == null) {
                    "📷 Take a Photo"
                } else {
                    "📷 Retake Photo"
                }
            )
        }
        // PROJECT 2 - SAVE LEARNING ACTIVITY
        capturedImage?.let { bitmap ->

            Button(
                onClick = {

                    isSaving = true

                    activityViewModel.saveVocabularyActivity(
                        word = word,
                        definition = definition,
                        bitmap = bitmap,

                        onResult = { success ->

                            isSaving = false

                            isSaved = success

                            cameraMessage = if (success) {

                                "Learning activity saved successfully!"

                            } else {

                                "Unable to save activity. Please try again."
                            }
                        }
                    )
                },

                enabled = !isSaving && !isSaved,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF2C04A),
                    contentColor = blue
                )
            ) {

                Text(
                    text = when {

                        isSaving -> "Saving..."

                        isSaved -> "✓ Activity Saved"

                        else -> "💾 Save Learning Activity"
                    },

                    fontWeight = FontWeight.Bold
                )
            }
        }

        // CAMERA STATUS MESSAGE
        if (cameraMessage.isNotEmpty()) {

            Text(
                text = cameraMessage,
                fontSize = 12.sp,
                color = blue
            )
        }
    }
}