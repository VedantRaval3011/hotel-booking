package com.hotelbooking.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.hotelbooking.data.HotelDisplay
import com.hotelbooking.repository.HotelRepository

class HomeViewModel(
    private val hotelRepository: HotelRepository
) : ViewModel() {

    val hotels: LiveData<List<HotelDisplay>> = hotelRepository.filteredHotels
    val availability: LiveData<Map<String, Int>> = hotelRepository.availability

    fun setCityFilter(city: String?) {
        hotelRepository.setSelectedCity(city)
    }
}
