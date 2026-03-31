package com.hotelbooking.repository

import android.content.Context
import android.content.res.AssetManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.hotelbooking.data.HotelDisplay
import com.hotelbooking.data.HotelJson
import com.hotelbooking.data.HotelsRoot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class HotelRepository(
    private val assetManager: AssetManager,
    @Suppress("unused") private val appContext: Context
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var availabilityJob: Job? = null

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val _allHotels = MutableLiveData<List<HotelDisplay>>(emptyList())
    val allHotels: LiveData<List<HotelDisplay>> = _allHotels

    private val _selectedCity = MutableLiveData<String?>(null)
    val selectedCity: MutableLiveData<String?> = _selectedCity

    val filteredHotels: LiveData<List<HotelDisplay>> =
        MediatorLiveData<List<HotelDisplay>>().apply {
            fun recompute() {
                val list = _allHotels.value.orEmpty()
                val city = _selectedCity.value
                value = if (city.isNullOrBlank()) list else list.filter { it.city == city }
            }
            addSource(_allHotels) { recompute() }
            addSource(_selectedCity) { recompute() }
        }

    private val _availability = MutableLiveData<Map<String, Int>>(emptyMap())
    val availability: LiveData<Map<String, Int>> = _availability

    init {
        scope.launch {
            loadHotelsFromAssets()
        }
        startAvailabilitySimulation()
    }

    private suspend fun loadHotelsFromAssets() = withContext(Dispatchers.IO) {
        val json = assetManager.open(HOTELS_ASSET).bufferedReader().use { it.readText() }
        val adapter = moshi.adapter(HotelsRoot::class.java)
        val root = adapter.fromJson(json) ?: return@withContext
        val mapped = root.hotels.map { it.toDisplay() }
        _allHotels.postValue(mapped)
        _availability.postValue(
            root.hotels.associate { it.id to clampAvailability(it.availabilitySeed) }
        )
    }

    private fun HotelJson.toDisplay(): HotelDisplay = HotelDisplay(
        id = id,
        name = name,
        city = city,
        location = location,
        pricePerNight = pricePerNight,
        rating = rating,
        thumbnailDrawable = thumbnailDrawable,
        description = description,
        galleryDrawables = galleryDrawables,
        amenities = amenities,
        availabilityRooms = clampAvailability(availabilitySeed)
    )

    private fun startAvailabilitySimulation() {
        availabilityJob?.cancel()
        availabilityJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(AVAILABILITY_TICK_MS)
                val hotels = _allHotels.value.orEmpty()
                if (hotels.isEmpty()) continue
                val current = _availability.value.orEmpty().toMutableMap()
                for (h in hotels) {
                    val base = current[h.id] ?: h.availabilityRooms
                    val delta = Random.nextInt(-2, 3)
                    current[h.id] = clampAvailability(base + delta)
                }
                _availability.postValue(current)
            }
        }
    }

    fun getHotelById(id: String): HotelDisplay? =
        _allHotels.value?.firstOrNull { it.id == id }

    fun setSelectedCity(city: String?) {
        _selectedCity.value = city
    }

    companion object {
        private const val HOTELS_ASSET = "hotels.json"
        private const val AVAILABILITY_TICK_MS = 4_000L
        private const val MIN_ROOMS = 1
        private const val MAX_ROOMS = 40

        private fun clampAvailability(value: Int): Int =
            value.coerceIn(MIN_ROOMS, MAX_ROOMS)
    }
}
