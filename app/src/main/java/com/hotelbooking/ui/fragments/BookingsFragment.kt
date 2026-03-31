package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotelbooking.R
import com.hotelbooking.databinding.FragmentBookingsBinding
import com.hotelbooking.ui.adapters.BookingsAdapter
import com.hotelbooking.ui.viewmodels.AppViewModelFactory
import com.hotelbooking.ui.viewmodels.BookingsViewModel
import com.hotelbooking.utils.NavArgumentKeys
import com.hotelbooking.utils.hotelBookingApp

class BookingsFragment : Fragment() {

    private var _binding: FragmentBookingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookingsViewModel by viewModels {
        AppViewModelFactory(hotelBookingApp)
    }

    private lateinit var adapter: BookingsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BookingsAdapter { entity ->
            findNavController().navigate(
                R.id.action_bookingsFragment_to_editBookingFormFragment,
                bundleOf(NavArgumentKeys.BOOKING_ID to entity.bookingId)
            )
        }
        binding.recyclerBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerBookings.adapter = adapter

        viewModel.displayItems.observe(viewLifecycleOwner) { items ->
            adapter.submit(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
