package com.example.a211797_drnorizal_lab1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query

// FIRESTORE DATA MODEL
data class CommunityActivity(
    val id: String,
    val word: String,
    val category: String
)

class CommunityViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val database =
        FirebaseFirestore.getInstance()

    private val collection =
        database.collection("community_activities")

    private var listener: ListenerRegistration? = null

    private var closed = false

    val allowedWords = listOf(
        "apple",
        "cat",
        "sun",
        "ball",
        "book"
    )

    // COMMUNITY DATA
    var activities by mutableStateOf(
        emptyList<CommunityActivity>()
    )
        private set

    var isReady by mutableStateOf(false)
        private set

    var isConnecting by mutableStateOf(false)
        private set

    var isSharing by mutableStateOf(false)
        private set

    var status by mutableStateOf("Connecting...")
        private set

    var message by mutableStateOf("")
        private set

    init {
        connect()
    }

    // ANONYMOUS AUTHENTICATION
    fun connect() {

        if (isConnecting || closed) return

        isConnecting = true

        status = "Connecting to Firebase..."

        if (auth.currentUser != null) {

            loadActivities()

        } else {

            auth.signInAnonymously()

                .addOnSuccessListener {

                    if (!closed) {
                        loadActivities()
                    }
                }

                .addOnFailureListener {

                    if (!closed) {

                        isConnecting = false

                        isReady = false

                        status = "Connection failed. Try again."
                    }
                }
        }
    }

    // RETRIEVE CLOUD ACTIVITIES
    private fun loadActivities() {

        listener?.remove()

        listener = collection
            .orderBy(
                "createdAt",
                Query.Direction.DESCENDING
            )
            .limit(50)
            .addSnapshotListener(
                MetadataChanges.INCLUDE
            ) { snapshot, error ->

                if (!closed) {

                    isConnecting = false

                    if (error != null || snapshot == null) {

                        isReady = false

                        status = "Unable to load community."

                    } else {

                        activities =
                            snapshot.documents.mapNotNull { doc ->

                                val word =
                                    doc.getString("word")

                                if (word != null &&
                                    word in allowedWords
                                ) {

                                    CommunityActivity(
                                        id = doc.id,
                                        word = word,
                                        category =
                                            doc.getString("category")
                                                ?: "Word Builder"
                                    )

                                } else {

                                    null
                                }
                            }

                        isReady = true

                        status = when {

                            snapshot.metadata.hasPendingWrites() ->
                                "Synchronizing with cloud..."

                            snapshot.metadata.isFromCache ->
                                "Showing cached activities"

                            else ->
                                "Connected to Firestore"
                        }
                    }
                }
            }
    }

    // SHARE ACTIVITY TO FIRESTORE
    fun shareWord(word: String) {

        val uid = auth.currentUser?.uid

        if (isSharing ||
            !isReady ||
            uid == null ||
            word !in allowedWords
        ) return

        isSharing = true

        message = "Waiting for cloud synchronization..."

        val activity = hashMapOf(

            "word" to word,

            "category" to "Word Builder",

            "ownerId" to uid,

            "createdAt" to FieldValue.serverTimestamp()
        )

        collection
            .document("${uid}_$word")
            .set(activity)

            .addOnSuccessListener {

                if (!closed) {

                    isSharing = false

                    message = "Activity shared successfully!"
                }
            }

            .addOnFailureListener {

                if (!closed) {

                    isSharing = false

                    message = "Unable to share. Please try again."
                }
            }
    }

    // REMOVE FIRESTORE LISTENER
    override fun onCleared() {

        closed = true

        listener?.remove()

        super.onCleared()
    }
}