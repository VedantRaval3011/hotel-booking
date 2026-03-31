package com.hotelbooking

import android.app.Application
import com.hotelbooking.database.AppDatabase
import com.hotelbooking.repository.BookingRepository
import com.hotelbooking.repository.HotelRepository
import com.hotelbooking.repository.ProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HotelBookingApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val hotelRepository: HotelRepository by lazy {
        HotelRepository(assets, applicationContext)
    }

    val bookingRepository: BookingRepository by lazy {
        BookingRepository(database.bookingDao())
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepository(
            database.profileDao(),
            database.galleryDao(),
            applicationContext.filesDir
        )
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            profileRepository.ensureDefaultProfile()
        }
    }
}
