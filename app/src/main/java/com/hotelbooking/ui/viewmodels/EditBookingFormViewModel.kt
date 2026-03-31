package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hotelbooking.database.BookingEntity
import com.hotelbooking.repository.BookingRepository
import com.hotelbooking.utils.DateUtils
import kotlinx.coroutines.launch

class EditBookingFormViewModel(
    private val bookingRepository: BookingRepository,
    private val bookingId: String
) : ViewModel() {

    private val _booking = MutableLiveData<BookingEntity?>()
    val booking: LiveData<BookingEntity?> = _booking

    private val _saveComplete = MutableLiveData(false)
    val saveComplete: LiveData<Boolean> = _saveComplete

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        viewModelScope.launch {
            _booking.value = bookingRepository.getBooking(bookingId)
        }
    }

    fun saveBooking(userName: String, checkIn: Long, checkOut: Long) {
        val existing = _booking.value ?: return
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
                val updated = existing.copy(
                    userName = userName.trim(),
                    checkIn = DateUtils.startOfDay(checkIn),
                    checkOut = DateUtils.startOfDay(checkOut)
                )
                bookingRepository.updateBooking(updated)
                _saveComplete.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Could not save"
            }
        }
    }

    fun cancelBooking() {
        viewModelScope.launch {
            try {
                bookingRepository.cancelBooking(bookingId)
                _saveComplete.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Could not cancel"
            }
        }
    }

    fun consumeSaveEvent() {
        _saveComplete.value = false
    }

    fun consumeError() {
        _error.value = null
    }
}
