package com.hotelbooking.data

data class HotelsRoot(
    val hotels: List<HotelJson>
)

data class HotelJson(
    val id: String,
    val name: String,
    val city: String,
    val location: String,
    val pricePerNight: Double,
    val rating: Double,
    val thumbnailDrawable: String,
    val description: String,
    val galleryDrawables: List<String>,
    val amenities: List<String>,
    val availabilitySeed: Int
)
