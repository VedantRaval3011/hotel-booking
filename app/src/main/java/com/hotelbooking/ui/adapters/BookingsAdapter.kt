package com.hotelbooking.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotelbooking.R
import com.hotelbooking.database.BookingEntity
import com.hotelbooking.database.BookingStatus
import com.hotelbooking.databinding.ItemBookingEmptyBinding
import com.hotelbooking.databinding.ItemBookingHeaderBinding
import com.hotelbooking.databinding.ItemBookingRowBinding
import com.hotelbooking.utils.DateUtils

class BookingsAdapter(
    private val onBookingClick: (BookingEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<BookingsListItem> = emptyList()

    fun submit(list: List<BookingsListItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is BookingsListItem.Header -> TYPE_HEADER
        is BookingsListItem.Booking -> TYPE_BOOKING
        is BookingsListItem.Empty -> TYPE_EMPTY
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(
                ItemBookingHeaderBinding.inflate(inflater, parent, false)
            )
            TYPE_BOOKING -> BookingVH(
                ItemBookingRowBinding.inflate(inflater, parent, false),
                onBookingClick
            )
            TYPE_EMPTY -> EmptyVH(
                ItemBookingEmptyBinding.inflate(inflater, parent, false)
            )
            else -> error("Unknown type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is BookingsListItem.Header -> (holder as HeaderVH).bind(item.titleRes)
            is BookingsListItem.Booking -> (holder as BookingVH).bind(item.entity)
            is BookingsListItem.Empty -> (holder as EmptyVH).bind(item.messageRes)
        }
    }

    class HeaderVH(private val binding: ItemBookingHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(titleRes: Int) {
            binding.textTitle.setText(titleRes)
        }
    }

    class BookingVH(
        private val binding: ItemBookingRowBinding,
        private val onBookingClick: (BookingEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entity: BookingEntity) {
            binding.textHotel.text = entity.hotelName
            binding.textGuest.text = entity.userName
            binding.textDates.text = binding.root.context.getString(
                R.string.booking_dates_line,
                DateUtils.formatDisplay(entity.checkIn),
                DateUtils.formatDisplay(entity.checkOut)
            )
            binding.textStatus.text = binding.root.context.getString(
                R.string.status_label,
                formatStatus(entity.status)
            )
            binding.root.setOnClickListener { onBookingClick(entity) }
        }

        private fun formatStatus(status: BookingStatus): String = when (status) {
            BookingStatus.UPCOMING -> "Upcoming"
            BookingStatus.COMPLETED -> "Completed"
            BookingStatus.CANCELLED -> "Cancelled"
        }
    }

    class EmptyVH(private val binding: ItemBookingEmptyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(messageRes: Int) {
            binding.textMessage.setText(messageRes)
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_BOOKING = 1
        private const val TYPE_EMPTY = 2
    }
}
