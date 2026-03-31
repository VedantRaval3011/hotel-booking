package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.hotelbooking.R
import com.hotelbooking.databinding.FragmentBookingFormBinding
import com.hotelbooking.ui.viewmodels.EditBookingFormViewModel
import com.hotelbooking.ui.viewmodels.EditBookingFormViewModelFactory
import com.hotelbooking.utils.DateUtils
import com.hotelbooking.utils.NavArgumentKeys
import com.hotelbooking.utils.hotelBookingApp

class EditBookingFormFragment : Fragment() {

    private var _binding: FragmentBookingFormBinding? = null
    private val binding get() = _binding!!

    private val bookingId: String by lazy(LazyThreadSafetyMode.NONE) {
        requireArguments().getString(NavArgumentKeys.BOOKING_ID)
            ?: error("Missing required ${NavArgumentKeys.BOOKING_ID} argument")
    }

    private val viewModel: EditBookingFormViewModel by viewModels {
        EditBookingFormViewModelFactory(hotelBookingApp.bookingRepository, bookingId)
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

        binding.buttonCancelBooking.visibility = View.VISIBLE

        viewModel.booking.observe(viewLifecycleOwner) { booking ->
            if (booking == null) return@observe
            binding.textHotelTitle.visibility = View.VISIBLE
            binding.textHotelTitle.text = booking.hotelName
            binding.inputName.setText(booking.userName)
            checkInMillis = booking.checkIn
            checkOutMillis = booking.checkOut
            updateDateLabels()
        }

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

        binding.buttonCancelBooking.setOnClickListener {
            viewModel.cancelBooking()
        }

        viewModel.saveComplete.observe(viewLifecycleOwner) { done ->
            if (done) {
                viewModel.consumeSaveEvent()
                findNavController().navigateUp()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                viewModel.consumeError()
            }
        }
    }

    private fun showDatePicker(isCheckIn: Boolean) {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(
                if (isCheckIn) getString(R.string.check_in) else getString(R.string.check_out)
            )
            .build()
        picker.show(parentFragmentManager, if (isCheckIn) "check_in_edit" else "check_out_edit")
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
}
