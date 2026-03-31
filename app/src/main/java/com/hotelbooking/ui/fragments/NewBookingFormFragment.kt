package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.hotelbooking.R
import com.hotelbooking.databinding.FragmentBookingFormBinding
import com.hotelbooking.ui.viewmodels.NewBookingFormViewModel
import com.hotelbooking.ui.viewmodels.NewBookingFormViewModelFactory
import com.hotelbooking.utils.DateUtils
import com.hotelbooking.utils.NavArgumentKeys
import com.hotelbooking.utils.hotelBookingApp

class NewBookingFormFragment : Fragment() {

    private var _binding: FragmentBookingFormBinding? = null
    private val binding get() = _binding!!

    private val hotelId: String by lazy(LazyThreadSafetyMode.NONE) {
        requireArguments().getString(NavArgumentKeys.HOTEL_ID)
            ?: error("Missing required ${NavArgumentKeys.HOTEL_ID} argument")
    }

    private val hotelName: String by lazy(LazyThreadSafetyMode.NONE) {
        requireArguments().getString(NavArgumentKeys.HOTEL_NAME)
            ?: error("Missing required ${NavArgumentKeys.HOTEL_NAME} argument")
    }

    private val viewModel: NewBookingFormViewModel by viewModels {
        NewBookingFormViewModelFactory(
            hotelBookingApp.bookingRepository,
            hotelId,
            hotelName
        )
    }

    private var checkInMillis: Long? = null
    private var checkOutMillis: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.textHotelTitle.visibility = View.VISIBLE
        binding.textHotelTitle.text = hotelName

        binding.buttonCheckIn.setOnClickListener { showDatePicker(isCheckIn = true) }
        binding.buttonCheckOut.setOnClickListener { showDatePicker(isCheckIn = false) }

        binding.buttonSave.setOnClickListener {
            val name = binding.inputName.text?.toString().orEmpty()
            val inMs = checkInMillis
            val outMs = checkOutMillis
            if (inMs == null || outMs == null) {
                Snackbar.make(binding.root, R.string.select_dates, Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.saveBooking(name, inMs, outMs)
        }

        viewModel.saveComplete.observe(viewLifecycleOwner) { id ->
            if (id != null) {
                viewModel.consumeSaveEvent()
                showBookingDoneDialog()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }

        updateDateLabels()
    }

    private fun showDatePicker(isCheckIn: Boolean) {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(
                if (isCheckIn) getString(R.string.check_in) else getString(R.string.check_out)
            )
            .build()
        picker.show(parentFragmentManager, if (isCheckIn) "check_in" else "check_out")
        picker.addOnPositiveButtonClickListener { selection ->
            val local = DateUtils.fromMaterialPickerUtcMillis(selection)
            if (isCheckIn) checkInMillis = local else checkOutMillis = local
            updateDateLabels()
        }
    }

    private fun updateDateLabels() {
        val inMs = checkInMillis
        val outMs = checkOutMillis
        binding.buttonCheckIn.text = if (inMs != null) {
            getString(R.string.check_in) + ": " + DateUtils.formatDisplay(inMs)
        } else {
            getString(R.string.check_in)
        }
        binding.buttonCheckOut.text = if (outMs != null) {
            getString(R.string.check_out) + ": " + DateUtils.formatDisplay(outMs)
        } else {
            getString(R.string.check_out)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showBookingDoneDialog() {
        if (!isAdded) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.booking_saved)
            .setMessage(R.string.booking_done_message)
            .setCancelable(false)
            .setPositiveButton(R.string.back_to_home) { _, _ ->
                val nav = findNavController()
                nav.popBackStack(R.id.main_nav, false)
                nav.navigate(R.id.home_nav_graph)
            }
            .setNegativeButton(R.string.view_bookings) { _, _ ->
                val nav = findNavController()
                nav.popBackStack(R.id.main_nav, false)
                nav.navigate(R.id.bookings_nav_graph)
            }
            .show()
    }
}
