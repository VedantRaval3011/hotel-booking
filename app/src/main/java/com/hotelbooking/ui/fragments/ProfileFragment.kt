package com.hotelbooking.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.hotelbooking.databinding.FragmentProfileBinding
import com.hotelbooking.ui.adapters.ProfileGalleryAdapter
import com.hotelbooking.ui.viewmodels.AppViewModelFactory
import com.hotelbooking.ui.viewmodels.ProfileViewModel
import com.hotelbooking.utils.DrawableLoader
import com.hotelbooking.utils.hotelBookingApp

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        AppViewModelFactory(hotelBookingApp)
    }

    private val pickProfileImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.saveProfileImage(it) }
    }

    private val pickGalleryImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addGalleryImage(it) }
    }

    private lateinit var galleryAdapter: ProfileGalleryAdapter

    private var profileFieldsSeeded = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        galleryAdapter = ProfileGalleryAdapter { entity ->
            viewModel.removeGalleryItem(entity.id)
        }
        binding.recyclerGallery.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerGallery.setHasFixedSize(false)
        binding.recyclerGallery.isNestedScrollingEnabled = false
        binding.recyclerGallery.adapter = galleryAdapter

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile == null) return@observe
            DrawableLoader.loadPathOrPlaceholder(
                requireContext(),
                profile.profileImagePath,
                binding.imageProfile
            )
            if (!profileFieldsSeeded) {
                binding.inputName.setText(profile.name)
                binding.inputEmail.setText(profile.email)
                binding.inputPhone.setText(profile.phone)
                profileFieldsSeeded = true
            }
        }

        viewModel.gallery.observe(viewLifecycleOwner) { list ->
            galleryAdapter.submit(list)
        }

        binding.buttonPickProfile.setOnClickListener {
            pickProfileImage.launch("image/*")
        }

        binding.buttonAddGallery.setOnClickListener {
            pickGalleryImage.launch("image/*")
        }

        binding.buttonSaveProfile.setOnClickListener {
            viewModel.saveProfile(
                binding.inputName.text?.toString().orEmpty(),
                binding.inputEmail.text?.toString().orEmpty(),
                binding.inputPhone.text?.toString().orEmpty()
            )
        }

        viewModel.saveMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                viewModel.consumeMessage()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
