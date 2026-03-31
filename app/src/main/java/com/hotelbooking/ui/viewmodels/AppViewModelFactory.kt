package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.hotelbooking.HotelBookingApplication

class AppViewModelFactory(
    private val app: HotelBookingApplication
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(app.hotelRepository) as T
            modelClass.isAssignableFrom(BookingsViewModel::class.java) ->
                BookingsViewModel(app.bookingRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(app, app.profileRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}

class HotelDetailViewModelFactory(
    private val hotelRepository: com.hotelbooking.repository.HotelRepository,
    private val hotelId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HotelDetailViewModel::class.java)) {
            return HotelDetailViewModel(hotelRepository, hotelId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

class NewBookingFormViewModelFactory(
    private val bookingRepository: com.hotelbooking.repository.BookingRepository,
    private val hotelId: String,
    private val hotelName: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NewBookingFormViewModel::class.java)) {
            return NewBookingFormViewModel(bookingRepository, hotelId, hotelName) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}

class EditBookingFormViewModelFactory(
    private val bookingRepository: com.hotelbooking.repository.BookingRepository,
    private val bookingId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditBookingFormViewModel::class.java)) {
            return EditBookingFormViewModel(bookingRepository, bookingId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
