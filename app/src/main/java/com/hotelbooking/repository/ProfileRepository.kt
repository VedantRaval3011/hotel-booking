package com.hotelbooking.repository

import android.net.Uri
import androidx.lifecycle.LiveData
import com.hotelbooking.database.GalleryDao
import com.hotelbooking.database.GalleryImageEntity
import com.hotelbooking.database.ProfileDao
import com.hotelbooking.database.ProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.UUID

class ProfileRepository(
    private val profileDao: ProfileDao,
    private val galleryDao: GalleryDao,
    private val filesDir: File
) {

    fun observeProfile(): LiveData<ProfileEntity?> =
        profileDao.observeProfile(ProfileEntity.SINGLETON_ID)

    fun observeGallery(): LiveData<List<GalleryImageEntity>> =
        galleryDao.observeAll()

    suspend fun ensureDefaultProfile() = withContext(Dispatchers.IO) {
        if (profileDao.getProfile(ProfileEntity.SINGLETON_ID) == null) {
            profileDao.insert(
                ProfileEntity(
                    name = "",
                    email = "",
                    phone = "",
                    profileImagePath = null
                )
            )
        }
    }

    suspend fun saveProfile(name: String, email: String, phone: String) =
        withContext(Dispatchers.IO) {
            val existing = profileDao.getProfile(ProfileEntity.SINGLETON_ID)
            val entity = ProfileEntity(
                id = ProfileEntity.SINGLETON_ID,
                name = name,
                email = email,
                phone = phone,
                profileImagePath = existing?.profileImagePath
            )
            profileDao.insert(entity)
        }

    suspend fun saveProfileImageFromStream(input: InputStream, extension: String): String =
        withContext(Dispatchers.IO) {
            val imagesDir = File(filesDir, "profile_images").apply { mkdirs() }
            val file = File(imagesDir, "profile_${UUID.randomUUID()}.$extension")
            file.outputStream().use { out -> input.copyTo(out) }
            val path = file.absolutePath
            val existing = profileDao.getProfile(ProfileEntity.SINGLETON_ID)
            val entity = ProfileEntity(
                id = ProfileEntity.SINGLETON_ID,
                name = existing?.name.orEmpty(),
                email = existing?.email.orEmpty(),
                phone = existing?.phone.orEmpty(),
                profileImagePath = path
            )
            profileDao.insert(entity)
            path
        }

    suspend fun addGalleryImageFromStream(input: InputStream, extension: String) =
        withContext(Dispatchers.IO) {
            val galleryDir = File(filesDir, "gallery").apply { mkdirs() }
            val file = File(galleryDir, "img_${UUID.randomUUID()}.$extension")
            file.outputStream().use { out -> input.copyTo(out) }
            val count = galleryDao.count()
            galleryDao.insert(
                GalleryImageEntity(
                    localPath = file.absolutePath,
                    sortOrder = count,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun removeGalleryImage(id: Long) = withContext(Dispatchers.IO) {
        galleryDao.deleteById(id)
    }

    fun extensionFromUri(uri: Uri, defaultExt: String): String {
        val last = uri.lastPathSegment ?: return defaultExt
        val dot = last.lastIndexOf('.')
        return if (dot >= 0) last.substring(dot + 1).lowercase() else defaultExt
    }
}
