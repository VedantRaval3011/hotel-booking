package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.hotelbooking.R
import com.hotelbooking.databinding.FragmentHomeBinding
import com.hotelbooking.ui.adapters.HotelAdapter
import com.hotelbooking.ui.viewmodels.AppViewModelFactory
import com.hotelbooking.ui.viewmodels.HomeViewModel
import com.hotelbooking.utils.Cities
import com.hotelbooking.utils.NavArgumentKeys
import com.hotelbooking.utils.hotelBookingApp

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        AppViewModelFactory(hotelBookingApp)
    }

    private lateinit var hotelAdapter: HotelAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cities = mutableListOf(getString(R.string.all_cities)).apply { addAll(Cities.ALL) }
        val dropdownAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, cities)
        binding.inputCity.setAdapter(dropdownAdapter)
        binding.inputCity.setText(getString(R.string.all_cities), false)
        viewModel.setCityFilter(null)

        binding.inputCity.setOnItemClickListener { _, _, position, _ ->
            val city = if (position == 0) null else cities[position]
            viewModel.setCityFilter(city)
        }

        hotelAdapter = HotelAdapter { hotel ->
            findNavController().navigate(
                R.id.action_homeFragment_to_hotelDetailFragment,
                bundleOf(NavArgumentKeys.HOTEL_ID to hotel.id)
            )
        }
        binding.recyclerHotels.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHotels.adapter = hotelAdapter

        viewModel.hotels.observe(viewLifecycleOwner) { list ->
            val empty = list.isEmpty()
            binding.textEmpty.visibility = if (empty) View.VISIBLE else View.GONE
            binding.recyclerHotels.visibility = if (empty) View.GONE else View.VISIBLE
            hotelAdapter.setData(list, viewModel.availability.value.orEmpty())
        }
        viewModel.availability.observe(viewLifecycleOwner) { map ->
            hotelAdapter.setData(viewModel.hotels.value.orEmpty(), map)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
