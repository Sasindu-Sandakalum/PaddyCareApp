package com.example.paddycareapp

data class Machine(
    val id: String? = null,
    val brand: String? = null,
    val type: String? = null,
    val location: String? = null,
    val workingHours: String? = null,
    val fuelType: String? = null,
    val year: String? = null,
    val condition: String? = null,
    val hourlyRate: String? = null,
    val description: String? = null,
    val favorite: Boolean = false,
    val images: List<String>? = null
)
