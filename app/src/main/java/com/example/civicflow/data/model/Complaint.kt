package com.example.civicflow.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName


enum class ComplaintPriority(val label: String){ // enum class enum class is used when a variable can have only a fixed set of predefined values.
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    ROUTINE("Routine");
    //ComplaintPriority.MEDIUM.label -> "Medium"

    //companion object is an object that belongs to a class itself rather than to an instance of that class.
    //It is commonly used to store functions and variables that you want to access using the class name, without creating an object.
    companion object {

        //value: String? → Accepts a String that can also be null.
        fun fromString(value: String?): ComplaintPriority {
            // entries -> all enum constants
            // it.name-> constant name -> CRITICAL, it.label -> Critical
            return entries.find{
                it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) } ?:MEDIUM

            }
        //You need fromString() to safely convert priority strings received from Firestore into valid Kotlin enum values.
        }
    }

enum class ComplaintStatus(val label: String) {
    SUBMITTED("Submitted"),
    AI_ANALYZED("AI Analyzed"),
    DEPARTMENT_ASSIGNED("Department Assigned"),
    DISPATCHED("Lineman/Team Dispatched"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    companion object {
        fun fromString(value: String?): ComplaintStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) } ?: SUBMITTED
        }
    }
}

//data class -> a class used to store data
//Kotlin automatically provides functions like toString(), equals(), copy().

data class Complaint(
    //@DocumentId -> tells Firestore to map Firestore document ID to this property
    @DocumentId
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var category: String = "General Grievance",
    var department: String = "Public Works & Citizen Welfare",
    var location: String = "Barabanki, Uttar Pradesh",
    var district: String = "Barabanki",
    var priorityStr: String = ComplaintPriority.MEDIUM.name,
    var statusStr: String = ComplaintStatus.SUBMITTED.name,
    var slaTarget: String = "24-hour target",
    var slaRemaining: String = "23 hrs remaining",
    //Getter (get) → Reads a property's value. Setter (set) → Changes a property's value.
    //@get → Apply the annotation to the getter.@set → Apply the annotation to the setter.

    //PropertyName("isDuplicate") → Tells Firestore to use the field name isDuplicate.
    @get:PropertyName("isDuplicate")
    @set:PropertyName("isDuplicate")
    var isDuplicate: Boolean = false,
    //String → Cannot normally contain null.
    //String? → Can contain a String or null.
    var masterIncidentId: String? = null,
    var aiConfidence: Int = 92,
    var detectedLanguage: String = "Hindi",
    var createdAt: Long = System.currentTimeMillis(),
    var createdAtFormatted: String = "Just now",
    var assignedOfficer: String? = "Pending Assignment",
    var substation: String? = "Barabanki Central Division",
    var userId: String = "" // Tied to Firebase Auth UID
)
{
    // Type-safe enum getters & setters for UI layer
    //@get:Exclude tells Firestore not to save this calculated priority property as a separate field.
    @get:Exclude
    //it is calculated enum , so we dont need to store this
    val priority: ComplaintPriority
        get() = ComplaintPriority.fromString(priorityStr)

    @get:Exclude
    val status: ComplaintStatus
        get() = ComplaintStatus.fromString(statusStr)

    //This function converts your Kotlin Complaint object into a Map (key-value pairs) so we can store it in firestore

    fun toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "title" to title,
            "description" to description,
            "category" to category,
            "department" to department,
            "location" to location,
            "district" to district,
            "priorityStr" to priorityStr,
            "statusStr" to statusStr,
            "slaTarget" to slaTarget,
            "slaRemaining" to slaRemaining,
            "isDuplicate" to isDuplicate,
            "masterIncidentId" to masterIncidentId,
            "aiConfidence" to aiConfidence,
            "detectedLanguage" to detectedLanguage,
            "createdAt" to createdAt,
            "createdAtFormatted" to createdAtFormatted,
            "assignedOfficer" to assignedOfficer,
            "substation" to substation,
            "userId" to userId
        )
        //
    }
}


//It stores the information entered by the citizen when submitting a complaint.
//The repository/backend can use this information to process the complaint and create a complete Complaint object.
data class ComplaintSubmissionRequest(
    val text: String = "",
    val language: String = "Hindi",
    val district: String = "Barabanki",
    val locality: String = "",
    val landmark: String? = null
)

//ComplaintSubmissionRequest → Information provided by the citizen.
//Complaint → Complete complaint record stored in the database.