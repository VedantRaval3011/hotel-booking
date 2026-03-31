package com.hotelbooking.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val bookingId: String,
    val hotelId: String,
    val hotelName: String,
    val userName: String,
    val checkIn: Long,
    val checkOut: Long,
    val status: BookingStatus
)
