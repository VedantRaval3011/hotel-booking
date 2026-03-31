package com.hotelbooking.ui.adapters

import com.hotelbooking.database.BookingEntity

sealed class BookingsListItem {
    data class Header(val titleRes: Int) : BookingsListItem()
    data class Booking(val entity: BookingEntity) : BookingsListItem()
    data class Empty(val messageRes: Int) : BookingsListItem()
}
