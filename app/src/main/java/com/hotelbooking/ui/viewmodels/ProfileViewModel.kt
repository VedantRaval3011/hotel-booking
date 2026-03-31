package com.hotelbooking.ui.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hotelbooking.database.GalleryImageEntity
import com.hotelbooking.database.ProfileEntity
import com.hotelbooking.repository.ProfileRepository
import kotlinx.coroutines.launch

class ProfileViewModel(
    application: Application,
    private val profileRepository: ProfileRepository
) : AndroidViewModel(application) {

    val profile: LiveData<ProfileEntity?> = profileRepository.observeProfile()
    val gallery: LiveData<List<GalleryImageEntity>> = profileRepository.observeGallery()

    private val _saveMessage = MutableLiveData<String?>()
    val saveMessage: LiveData<String?> = _saveMessage

    fun saveProfile(name: String, email: String, phone: String) {
        viewModelScope.launch {
            try {
                profileRepository.saveProfile(name.trim(), email.trim(), phone.trim())
                _saveMessage.value = "Saved"
            } catch (e: Exception) {
                _saveMessage.value = e.message ?: "Error"
            }
        }
    }

    fun saveProfileImage(uri: Uri) {
        viewModelScope.launch {
            try {
                val ext = profileRepository.extensionFromUri(uri, "jpg")
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                    profileRepository.saveProfileImageFromStream(input, ext)
                }
                _saveMessage.value = "Photo updated"
            } catch (e: Exception) {
                _saveMessage.value = e.message ?: "Could not save photo"
            }
        }
    }

    fun addGalleryImage(uri: Uri) {
        viewModelScope.launch {
            try {
                val ext = profileRepository.extensionFromUri(uri, "jpg")
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                    profileRepository.addGalleryImageFromStream(input, ext)
                }
            } catch (e: Exception) {
                _saveMessage.value = e.message ?: "Could not add image"
            }
        }
    }

    fun consumeMessage() {
        _saveMessage.value = null
    }

    fun removeGalleryItem(id: Long) {
        viewModelScope.launch {
            profileRepository.removeGalleryImage(id)
        }
    }
}
