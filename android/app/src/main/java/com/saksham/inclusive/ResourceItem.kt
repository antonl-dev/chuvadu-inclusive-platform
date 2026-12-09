package com.saksham.inclusive

enum class Category {
    ALL,
    EMPLOYMENT,
    EDUCATION,
    SKILLS,
    SCHEMES,
    SUPPORT,
    SAVED
}

enum class SupportNeed {
    ALL,
    VISUAL,
    HEARING,
    MOBILITY,
    COGNITIVE
}

data class ResourceItem(
    val id: String,
    val category: Category,
    val title: String,
    val organisation: String,
    val summary: String,
    val eligibility: String,
    val location: String,
    val needs: Set<SupportNeed>,
    val url: String = "",
    val phone: String = ""
)
