package com.example.yod_bet_finalpoject.models

data class Table(
    val id: Int,
    val tableNumber: Int,
    val capacity: Int,
    var status: String, // "Available", "Occupied", "Reserved", "NeedsCleaning"
    val positionX: Int,
    val positionY: Int,
    val section: String,
    val activeOrderId: Int? = null,
    val currentTotal: Double? = null,
    val numberOfGuests: Int? = null
)

enum class TableStatus(val value: String) {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    RESERVED("Reserved"),
    NEEDS_CLEANING("NeedsCleaning")
}
