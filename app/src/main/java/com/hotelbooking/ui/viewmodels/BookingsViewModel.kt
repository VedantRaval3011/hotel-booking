package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.hotelbooking.R
import com.hotelbooking.database.BookingEntity
import com.hotelbooking.repository.BookingRepository
import com.hotelbooking.ui.adapters.BookingsListItem

class BookingsViewModel(
    bookingRepository: BookingRepository
) : ViewModel() {

    private val upcoming: LiveData<List<BookingEntity>> = bookingRepository.upcomingBookings
    private val past: LiveData<List<BookingEntity>> = bookingRepository.pastBookings

    val displayItems: LiveData<List<BookingsListItem>> =
        MediatorLiveData<List<BookingsListItem>>().apply {
            fun rebuild() {
                val u = upcoming.value.orEmpty()
                val p = past.value.orEmpty()
                value = buildList {
                    add(BookingsListItem.Header(R.string.upcoming_bookings))
                    if (u.isEmpty()) {
                        add(BookingsListItem.Empty(R.string.empty_bookings))
                    } else {
                        u.forEach { add(BookingsListItem.Booking(it)) }
                    }
                    add(BookingsListItem.Header(R.string.past_bookings))
                    if (p.isEmpty()) {
                        add(BookingsListItem.Empty(R.string.empty_bookings))
                    } else {
                        p.forEach { add(BookingsListItem.Booking(it)) }
                    }
                }
            }
            addSource(upcoming) { rebuild() }
            addSource(past) { rebuild() }
        }
}
