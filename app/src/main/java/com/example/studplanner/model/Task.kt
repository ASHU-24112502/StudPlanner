package com.example.studplanner.model

data class Task(
    var id: String? = null,
    var userId: String = "",
    var title: String = "",
    var description: String = "",
    var deadline: String = "",          // <-- REQUIRED BY ALL YOUR SCREENS + VIEWMODEL
    var completed: Boolean = false,
    var createdAt: Long = System.currentTimeMillis()
) {
    fun toHashMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "title" to title,
            "description" to description,
            "deadline" to deadline,
            "completed" to completed,
            "createdAt" to createdAt
        )
    }
}
