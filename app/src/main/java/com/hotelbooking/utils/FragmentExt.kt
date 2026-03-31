package com.hotelbooking.utils

import androidx.fragment.app.Fragment
import com.hotelbooking.HotelBookingApplication

val Fragment.hotelBookingApp: HotelBookingApplication
    get() = requireContext().applicationContext as HotelBookingApplication
