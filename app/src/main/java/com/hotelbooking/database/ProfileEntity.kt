package com.hotelbooking.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val name: String,
    val email: String,
    val phone: String,
    val profileImagePath: String?
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
