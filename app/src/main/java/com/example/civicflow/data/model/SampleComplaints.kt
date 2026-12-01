package com.example.civicflow.data.model

object SampleComplaints {
    val list = listOf(
        Complaint(
            id = "UTR-8492",
            title = "11kV Live Wire Near Rampur School",
            description = "स्कूल के पास 11kV बिजली का तार टूटकर सड़क पर गिरा हुआ है और उसमें स्पार्किंग हो रही है। बच्चों के लिए गंभीर खतरा है।",
            category = "Electrical Hazard",
            department = "Madhyanchal Vidyut Vitaran Nigam (MVVNL)",
            location = "Rampur Primary School, Nindaura Block",
            district = "Barabanki",
            priorityStr = ComplaintPriority.CRITICAL.name,
            statusStr = ComplaintStatus.DISPATCHED.name,
            slaTarget = "4-hour target (Emergency)",
            slaRemaining = "1 hr 45 min",
            isDuplicate = false,
            masterIncidentId = null,
            aiConfidence = 96,
            detectedLanguage = "Hindi (Awadhi dialect)",
            createdAt = System.currentTimeMillis() - 7200000, // 2 hours ago
            createdAtFormatted = "Today, 10:30 AM",
            assignedOfficer = "Rajesh Sharma (Lineman In-charge)",
            substation = "Nindaura Sub-Station 33/11kV",
            userId = "seed_system_user"
        ),
        Complaint(
            id = "UTR-8495",
            title = "Broken Jal Sansthan Pipeline at Kursi Road",
            description = "मुख्य सड़क पर पाइपलाइन फटने से पिछले 2 दिनों से पीने का पानी बह रहा है और सड़क पर जलभराव हो गया है।",
            category = "Water Supply & Sanitation",
            department = "UP Jal Nigam (Rural)",
            location = "Kursi Road, Near Community Health Center",
            district = "Barabanki",
            priorityStr = ComplaintPriority.HIGH.name,
            statusStr = ComplaintStatus.IN_PROGRESS.name,
            slaTarget = "24-hour target",
            slaRemaining = "14 hrs remaining",
            isDuplicate = false,
            masterIncidentId = null,
            aiConfidence = 92,
            detectedLanguage = "Hindi",
            createdAt = System.currentTimeMillis() - 36000000,
            createdAtFormatted = "Yesterday, 04:15 PM",
            assignedOfficer = "Vikram Singh (Junior Engineer)",
            substation = "Kursi Division Office",
            userId = "seed_system_user"
        ),
        Complaint(
            id = "UTR-8501",
            title = "Deep Potholes on Haidergarh Highway",
            description = "हैदरगढ़ मार्ग पर 2 फीट गहरे गड्ढे हो गए हैं जिससे रात में दुर्घटनाएं हो रही हैं।",
            category = "Roads & Highways (PWD)",
            department = "Public Works Department (PWD)",
            location = "Haidergarh-Barabanki State Highway Km 14",
            district = "Barabanki",
            priorityStr = ComplaintPriority.MEDIUM.name,
            statusStr = ComplaintStatus.SUBMITTED.name,
            slaTarget = "48-hour target",
            slaRemaining = "44 hrs remaining",
            isDuplicate = false,
            masterIncidentId = null,
            aiConfidence = 89,
            detectedLanguage = "Hindi",
            createdAt = System.currentTimeMillis() - 14400000,
            createdAtFormatted = "Today, 08:00 AM",
            assignedOfficer = "Pending Assignment",
            substation = "PWD Provincial Division",
            userId = "seed_system_user"
        )
    )
}