package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.hotelbooking.R
import com.hotelbooking.databinding.FragmentHotelDetailBinding
import com.hotelbooking.ui.adapters.GalleryStripAdapter
import com.hotelbooking.ui.viewmodels.HotelDetailViewModel
import com.hotelbooking.ui.viewmodels.HotelDetailViewModelFactory
import com.hotelbooking.utils.DrawableLoader
import com.hotelbooking.utils.NavArgumentKeys
import com.hotelbooking.utils.hotelBookingApp

class HotelDetailFragment : Fragment() {

    private var _binding: FragmentHotelDetailBinding? = null
    private val binding get() = _binding!!

    private val hotelId: String by lazy(LazyThreadSafetyMode.NONE) {
        requireArguments().getString(NavArgumentKeys.HOTEL_ID)
            ?: error("Missing required ${NavArgumentKeys.HOTEL_ID} argument")
    }

    private val viewModel: HotelDetailViewModel by viewModels {
        HotelDetailViewModelFactory(hotelBookingApp.hotelRepository, hotelId)
    }

    private val galleryAdapter = GalleryStripAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHotelDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerGallery.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerGallery.adapter = galleryAdapter

        viewModel.hotel.observe(viewLifecycleOwner) { hotel ->
            if (hotel == null) return@observe
            binding.textName.text = hotel.name
            binding.textLocation.text = hotel.location
            binding.textPriceRating.text = getString(
                R.string.price_per_night,
                hotel.pricePerNight
            ) + " · " + getString(R.string.rating_format, hotel.rating)
            binding.textDescription.text = hotel.description
            DrawableLoader.loadThumbnail(requireContext(), hotel.thumbnailDrawable, binding.imageHero)
            galleryAdapter.submit(hotel.galleryDrawables)

            binding.chipGroupAmenities.removeAllViews()
            hotel.amenities.forEach { a ->
                val chip = Chip(requireContext()).apply { text = a }
                binding.chipGroupAmenities.addView(chip)
            }

            binding.buttonBook.setOnClickListener {
                findNavController().navigate(
                    R.id.action_hotelDetailFragment_to_newBookingFormFragment,
                    bundleOf(
                        NavArgumentKeys.HOTEL_ID to hotel.id,
                        NavArgumentKeys.HOTEL_NAME to hotel.name
                    )
                )
            }
        }

        viewModel.availabilityRooms.observe(viewLifecycleOwner) { rooms ->
            val hotel = viewModel.hotel.value
            val value = rooms ?: hotel?.availabilityRooms ?: 0
            binding.textAvailability.text = getString(R.string.availability_format, value)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
