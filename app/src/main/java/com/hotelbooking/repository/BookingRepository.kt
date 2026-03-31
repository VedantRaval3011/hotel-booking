package com.hotelbooking.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.hotelbooking.database.BookingDao
import com.hotelbooking.database.BookingEntity
import com.hotelbooking.database.BookingStatus
import com.hotelbooking.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class BookingRepository(
    private val bookingDao: BookingDao
) {

    private val allBookings: LiveData<List<BookingEntity>> = bookingDao.observeAll()

    val upcomingBookings: LiveData<List<BookingEntity>> = allBookings.map { list ->
        val today = DateUtils.todayStart()
        list
            .filter { booking ->
                when (booking.status) {
                    BookingStatus.CANCELLED, BookingStatus.COMPLETED -> false
                    BookingStatus.UPCOMING -> booking.checkOut >= today
                }
            }
            .sortedBy { it.checkIn }
    }

    val pastBookings: LiveData<List<BookingEntity>> = allBookings.map { list ->
        val today = DateUtils.todayStart()
        list
            .filter { booking ->
                when (booking.status) {
                    BookingStatus.CANCELLED, BookingStatus.COMPLETED -> true
                    BookingStatus.UPCOMING -> booking.checkOut < today
                }
            }
            .sortedByDescending { it.checkOut }
    }

    fun observeAll(): LiveData<List<BookingEntity>> = allBookings

    suspend fun createBooking(
        hotelId: String,
        hotelName: String,
        userName: String,
        checkIn: Long,
        checkOut: Long
    ): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val status = deriveStatus(checkIn, checkOut)
        val entity = BookingEntity(
            bookingId = id,
            hotelId = hotelId,
            hotelName = hotelName,
            userName = userName,
            checkIn = checkIn,
            checkOut = checkOut,
            status = status
        )
        bookingDao.insert(entity)
        id
    }

    suspend fun updateBooking(entity: BookingEntity) = withContext(Dispatchers.IO) {
        val updated = entity.copy(status = deriveStatus(entity.checkIn, entity.checkOut))
        bookingDao.update(updated)
    }

    suspend fun cancelBooking(bookingId: String) = withContext(Dispatchers.IO) {
        val existing = bookingDao.getById(bookingId) ?: return@withContext
        bookingDao.update(existing.copy(status = BookingStatus.CANCELLED))
    }

    suspend fun getBooking(bookingId: String): BookingEntity? =
        withContext(Dispatchers.IO) { bookingDao.getById(bookingId) }

    private fun deriveStatus(checkIn: Long, checkOut: Long): BookingStatus {
        val today = DateUtils.todayStart()
        return when {
            checkOut < today -> BookingStatus.COMPLETED
            else -> BookingStatus.UPCOMING
        }
    }
}
