package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.hotelbooking.data.HotelDisplay
import com.hotelbooking.repository.HotelRepository

class HotelDetailViewModel(
    hotelRepository: HotelRepository,
    hotelId: String
) : ViewModel() {

    val hotel: LiveData<HotelDisplay?> = hotelRepository.allHotels.map { list ->
        list.firstOrNull { it.id == hotelId }
    }

    val availabilityRooms: LiveData<Int?> = hotelRepository.availability.map { map ->
        map[hotelId]
    }
}
