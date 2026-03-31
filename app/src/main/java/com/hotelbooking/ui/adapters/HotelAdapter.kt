package com.hotelbooking.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotelbooking.data.HotelDisplay
import com.hotelbooking.databinding.ItemHotelBinding
import com.hotelbooking.utils.DrawableLoader

class HotelAdapter(
    private val onClick: (HotelDisplay) -> Unit
) : RecyclerView.Adapter<HotelAdapter.HotelViewHolder>() {

    private var hotels: List<HotelDisplay> = emptyList()
    private var availability: Map<String, Int> = emptyMap()

    fun setData(hotels: List<HotelDisplay>, availability: Map<String, Int>) {
        this.hotels = hotels
        this.availability = availability
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = hotels.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HotelViewHolder {
        val binding = ItemHotelBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HotelViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HotelViewHolder, position: Int) {
        holder.bind(hotels[position], availability[hotels[position].id])
    }

    inner class HotelViewHolder(
        private val binding: ItemHotelBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(hotel: HotelDisplay, rooms: Int?) {
            binding.textName.text = hotel.name
            binding.textLocation.text = hotel.location
            binding.textCity.text = hotel.city
            binding.textPrice.text = binding.root.context.getString(
                com.hotelbooking.R.string.price_per_night,
                hotel.pricePerNight
            )
            binding.textRating.text = binding.root.context.getString(
                com.hotelbooking.R.string.rating_format,
                hotel.rating
            )
            val avail = rooms ?: hotel.availabilityRooms
            binding.textAvailability.text = binding.root.context.getString(
                com.hotelbooking.R.string.availability_format,
                avail
            )
            DrawableLoader.loadThumbnail(binding.root.context, hotel.thumbnailDrawable, binding.imageThumb)
            binding.root.setOnClickListener { onClick(hotel) }
        }
    }
}
