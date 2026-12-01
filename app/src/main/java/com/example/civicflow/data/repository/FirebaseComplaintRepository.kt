
package com.example.civicflow.data.repository

import com.example.civicflow.data.model.Complaint
import com.example.civicflow.data.model.ComplaintPriority
import com.example.civicflow.data.model.ComplaintStatus
import com.example.civicflow.data.model.SampleComplaints
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirebaseComplaintRepository {

    // Gets the Firebase Firestore database instance.
    private val db = FirebaseFirestore.getInstance()

    // Refers to the "complaints" collection in Firestore.
    private val complaintsCollection = db.collection("complaints")


    // Fetches all complaints and keeps listening for new changes.
    // Flow sends an updated complaint list whenever Firestore data changes.
    fun getComplaintsRealtime(): Flow<List<Complaint>> = callbackFlow {

        // Listens for changes in the complaints collection.
        // Newer complaints are shown first based on creation time.
        val registration = complaintsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                // If Firestore returns an error, close the Flow.
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {

                    // Converts Firestore documents into Complaint objects.
                    val complaints = snapshot.documents.mapNotNull { doc ->

                        // Converts each document into a Complaint object.
                        // Also copies the Firestore document ID into the object.
                        doc.toObject(Complaint::class.java)?.apply {
                            id = doc.id
                        }
                    }

                    // Sends the latest complaint list to whoever is observing the Flow.
                    trySend(complaints)
                }
            }

        // Removes the listener when the Flow is no longer being used.
        awaitClose {
            registration.remove()
        }
    }


    // Creates and submits a new complaint to Firestore.
    suspend fun submitComplaint(
        text: String,
        district: String,
        locality: String,
        language: String,
        userId: String
    ): Result<Complaint> {

        return try {

            // Generates a random complaint tracking ID.
            val generatedId = "UTR-${(8500..8999).random()}"

            // Converts complaint text to lowercase for easier keyword matching.
            val lowerText = text.lowercase()


            // AI Triage Rules:
            // Identifies the complaint category using keywords in the text.
            val category = when {
                lowerText.contains("तार") || lowerText.contains("बिजली") ||
                        lowerText.contains("wire") || lowerText.contains("करंट") ->
                    "Electrical Hazard"

                lowerText.contains("पानी") || lowerText.contains("water") ||
                        lowerText.contains("नल") || lowerText.contains("पाइप") ->
                    "Water Supply & Sanitation"

                lowerText.contains("सड़क") || lowerText.contains("road") ||
                        lowerText.contains("गड्ढा") ->
                    "Roads & Highways (PWD)"

                else -> "Public Works & Citizen Welfare"
            }


            // Assigns the responsible department based on the complaint category.
            val department = when (category) {
                "Electrical Hazard" ->
                    "Madhyanchal Vidyut Vitaran Nigam (MVVNL)"

                "Water Supply & Sanitation" ->
                    "UP Jal Nigam (Rural)"

                "Roads & Highways (PWD)" ->
                    "Public Works Department (PWD)"

                else ->
                    "Department of Public Grievances (UP CM Helpline)"
            }


            // Assigns priority based on keywords found in the complaint.
            // Dangerous electrical issues get critical priority.
            val priority = when {
                lowerText.contains("करंट") ||
                        lowerText.contains("danger") ||
                        lowerText.contains("स्पार्किंग") ->
                    ComplaintPriority.CRITICAL

                lowerText.contains("पानी") ||
                        lowerText.contains("hospital") ->
                    ComplaintPriority.HIGH

                else ->
                    ComplaintPriority.MEDIUM
            }


            // Sets an estimated confidence score for the category.
            val confidence = if (category == "Electrical Hazard") 96 else 91

            // Checks for possible duplicate complaints using simple keywords.
            val isDuplicate = lowerText.contains("तार") ||
                    lowerText.contains("school")

            // Converts the current date and time into a readable format.
            val formattedTime = SimpleDateFormat(
                "dd MMM, hh:mm a",
                Locale.getDefault()
            ).format(Date())


            // Creates a Complaint object containing all complaint details.
            val complaint = Complaint(

                id = generatedId,

                // Uses the first 45 characters as the complaint title.
                title = text.take(45) + if (text.length > 45) "..." else "",

                description = text,
                category = category,
                department = department,

                // Combines locality and district to create the full location.
                location = "$locality, $district",

                district = district,

                // Stores priority and status as strings.
                priorityStr = priority.name,
                statusStr = ComplaintStatus.SUBMITTED.name,

                // Sets the expected resolution time based on priority.
                slaTarget = if (priority == ComplaintPriority.CRITICAL)
                    "4-hour target (Emergency)" else "24-hour target",

                // Sets the initial estimated remaining time.
                slaRemaining = if (priority == ComplaintPriority.CRITICAL)
                    "3 hrs 55 min" else "23 hrs 40 min",

                isDuplicate = isDuplicate,

                // Links the complaint to an existing incident if marked duplicate.
                masterIncidentId = if (isDuplicate) "UTR-8492" else null,

                aiConfidence = confidence,
                detectedLanguage = language,

                // Stores the submission time as a timestamp.
                createdAt = System.currentTimeMillis(),

                createdAtFormatted = formattedTime,

                // Officer is assigned later.
                assignedOfficer = "Pending Field Officer Assignment",

                // Stores the department's divisional office.
                substation = "$department Divisional Office",

                // Links the complaint to the citizen who submitted it.
                userId = userId
            )


            // Converts the Complaint object into a Firestore-compatible Map.
            // Saves it in the complaints collection using the generated ID.
            // await() waits until Firestore finishes saving the document.
            complaintsCollection
                .document(generatedId)
                .set(complaint.toFirestoreMap())
                .await()

            // Returns the successfully created complaint.
            Result.success(complaint)

        } catch (e: Exception) {

            // If something goes wrong, returns the error instead of crashing.
            Result.failure(e)
        }
    }


    // Adds sample complaints to Firestore for demo purposes.
    // Runs only when the complaints collection is empty.
    suspend fun seedInitialDataIfEmpty() {

        try {

            // Checks whether at least one complaint already exists.
            val snapshot = complaintsCollection.limit(1).get().await()

            if (snapshot.isEmpty) {

                // If the collection is empty, saves all sample complaints.
                for (sample in SampleComplaints.list) {

                    complaintsCollection
                        .document(sample.id)
                        .set(sample.toFirestoreMap())
                        .await()
                }
            }

        } catch (e: Exception) {

            // Ignores errors such as internet issues or permission denial.
        }
    }


    // Updates the status of an existing complaint.
    suspend fun updateStatus(
        complaintId: String,
        newStatus: ComplaintStatus
    ): Result<Unit> {

        return try {

            // Finds the complaint using its document ID.
            // Updates only the statusStr field without changing other fields.
            complaintsCollection
                .document(complaintId)
                .update("statusStr", newStatus.name)
                .await()

            // Returns success after Firestore completes the update.
            Result.success(Unit)

        } catch (e: Exception) {

            // Returns the error if the update fails.
            Result.failure(e)
        }
    }
}
