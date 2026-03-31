package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotelbooking.repository.BookingRepository
import com.hotelbooking.utils.DateUtils
import kotlinx.coroutines.launch

class NewBookingFormViewModel(
    private val bookingRepository: BookingRepository,
    private val hotelId: String,
    private val hotelName: String
) : ViewModel() {

    private val _saveComplete = MutableLiveData<String?>()
    val saveComplete: LiveData<String?> = _saveComplete

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun saveBooking(userName: String, checkIn: Long, checkOut: Long) {
        if (userName.isBlank()) {
            _error.value = "Name is required"
            return
        }
        if (checkOut <= checkIn) {
            _error.value = "Check-out must be after check-in"
            return
        }
        viewModelScope.launch {
            try {
                val id = bookingRepository.createBooking(
                    hotelId = hotelId,
                    hotelName = hotelName,
                    userName = userName.trim(),
                    checkIn = DateUtils.startOfDay(checkIn),
                    checkOut = DateUtils.startOfDay(checkOut)
                )
                _saveComplete.value = id
            } catch (e: Exception) {
                _error.value = e.message ?: "Could not save"
            }
        }
    }

    fun consumeSaveEvent() {
        _saveComplete.value = null
    }

    fun consumeError() {
        _error.value = null
    }
}
