package com.example.civicflow.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicflow.data.model.Complaint
import com.example.civicflow.data.model.ComplaintStatus
import com.example.civicflow.data.model.SampleComplaints
import com.example.civicflow.data.remote.FirebaseAuthManager
import com.example.civicflow.data.repository.FirebaseComplaintRepository
import com.example.civicflow.util.PiiMasker
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Stores the current state of voice recording.
data class VoiceRecordingState(
    val isRecording: Boolean = false,
    val spokenText: String = "",
    val detectedLanguage: String = "Hindi",
    val errorMessage: String? = null
)

// Stores the current state of complaint submission.
data class SubmissionState(
    val isSubmitting: Boolean = false,
    val lastSubmittedComplaint: Complaint? = null,
    val errorMessage: String? = null
)

class ComplaintViewModel(application: Application) : AndroidViewModel(application) {

    // Objects responsible for Firebase authentication and complaint operations.
    private val authManager = FirebaseAuthManager()
    private val repository = FirebaseComplaintRepository()

    // Holds the list of complaints received from Firestore.
    private val _complaints =
        MutableStateFlow<List<Complaint>>(SampleComplaints.list)

    // Public read-only version of the complaints list for the UI.
    val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    // Observes the current Firebase user's login state.
    val currentUser: StateFlow<FirebaseUser?> = authManager.authStateFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            authManager.currentUser
        )

    // Holds the current voice recording information.
    private val _voiceState = MutableStateFlow(VoiceRecordingState())
    val voiceState: StateFlow<VoiceRecordingState> = _voiceState.asStateFlow()

    // Holds the current complaint submission information.
    private val _submissionState = MutableStateFlow(SubmissionState())
    val submissionState: StateFlow<SubmissionState> = _submissionState.asStateFlow()

    // Android speech recognition object.
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        // Run initial setup when the ViewModel is created.
        viewModelScope.launch {
            try {
                // Sign in anonymously if the user is not already authenticated.
                authManager.ensureAuthenticated()

                // Add sample complaints to Firestore if the collection is empty.
                repository.seedInitialDataIfEmpty()
            } catch (e: Exception) {
                // Ignore setup errors here so the app can continue running.
            }
        }

        // Listen for live changes in the Firestore complaints collection.
        viewModelScope.launch {
            repository.getComplaintsRealtime()
                .catch { e ->
                    // If Firestore fails, keep the existing complaints list.
                }
                .collect { list ->
                    // Update the UI only when the received list is not empty.
                    if (list.isNotEmpty()) {
                        _complaints.value = list
                    }
                }
        }
    }

    // Starts listening to the citizen's voice.
    fun startListening() {
        val context = getApplication<Application>().applicationContext

        // Check whether this device supports speech recognition.
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _voiceState.update {
                it.copy(errorMessage = "Speech recognition unavailable on this device")
            }
            return
        }

        // Remove any previously created speech recognizer.
        speechRecognizer?.destroy()

        // Create a new speech recognizer and attach its callbacks.
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {

                // Called when the recognizer is ready to receive speech.
                override fun onReadyForSpeech(params: Bundle?) {
                    _voiceState.update {
                        it.copy(isRecording = true, errorMessage = null)
                    }
                }

                // Called when the user starts speaking.
                override fun onBeginningOfSpeech() {}

                // Called when the detected sound level changes.
                override fun onRmsChanged(rmsdB: Float) {}

                // Called when audio data is received.
                override fun onBufferReceived(buffer: ByteArray?) {}

                // Called when the user stops speaking.
                override fun onEndOfSpeech() {
                    _voiceState.update {
                        it.copy(isRecording = false)
                    }
                }

                // Called when speech recognition encounters an error.
                override fun onError(error: Int) {
                    _voiceState.update {
                        it.copy(
                            isRecording = false,
                            errorMessage = "Audio error code: $error"
                        )
                    }
                }

                // Called when the final speech-to-text result is available.
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    // Take the best matching transcript.
                    val rawTranscript = matches?.firstOrNull() ?: ""

                    // Hide personal information before displaying or storing the text.
                    val sanitizedTranscript = PiiMasker.mask(rawTranscript)

                    _voiceState.update {
                        it.copy(
                            isRecording = false,
                            spokenText = sanitizedTranscript
                        )
                    }
                }

                // Called when an incomplete transcript is available.
                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    // Display the partial transcript while the user is speaking.
                    matches?.firstOrNull()?.let { partial ->
                        _voiceState.update {
                            it.copy(spokenText = PiiMasker.mask(partial))
                        }
                    }
                }

                // Called for other speech recognition events.
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        // Configure the speech recognition request.
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            // Use free-form speech instead of fixed commands.
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            // Set Hindi as the preferred recognition language.
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")

            // Allow the recognizer to send incomplete results.
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        // Start listening to the microphone.
        speechRecognizer?.startListening(intent)
    }

    // Stops the current voice recording.
    fun stopListening() {
        speechRecognizer?.stopListening()

        _voiceState.update {
            it.copy(isRecording = false)
        }
    }

    // Sends a complaint to the repository for saving in Firestore.
    fun submitComplaint(
        text: String,
        district: String = "Barabanki",
        locality: String = "Main Market",
        language: String = "Hindi",
        onSuccess: (Complaint) -> Unit = {}
    ) {
        // Perform the database operation in a coroutine.
        viewModelScope.launch {

            // Tell the UI that submission has started.
            _submissionState.value = SubmissionState(isSubmitting = true)

            // Mask personal information before sending the complaint.
            val maskedText = PiiMasker.mask(text)

            // Get the currently authenticated Firebase user ID.
            val uid = authManager.getUserId()

            // Ask the repository to classify and save the complaint.
            val result = repository.submitComplaint(
                text = maskedText,
                district = district,
                locality = locality,
                language = language,
                userId = uid
            )

            // Handle successful submission.
            result.onSuccess { complaint ->
                _submissionState.value = SubmissionState(
                    isSubmitting = false,
                    lastSubmittedComplaint = complaint
                )

                // Notify the UI that submission was successful.
                onSuccess(complaint)
            }

                // Handle submission failure.
                .onFailure { error ->
                    _submissionState.value = SubmissionState(
                        isSubmitting = false,
                        errorMessage = error.localizedMessage
                    )
                }
        }
    }

    // Updates the status of an existing complaint.
    fun updateComplaintStatus(
        complaintId: String,
        newStatus: ComplaintStatus
    ) {
        viewModelScope.launch {
            repository.updateStatus(complaintId, newStatus)
        }
    }

    // Clean up speech recognition when the ViewModel is destroyed.
    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
    }
}
