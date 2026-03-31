package com.hotelbooking.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GalleryDao {

    @Insert
    suspend fun insert(image: GalleryImageEntity): Long

    @Query("DELETE FROM gallery_images WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM gallery_images ORDER BY sortOrder ASC, createdAt DESC")
    fun observeAll(): LiveData<List<GalleryImageEntity>>

    @Query("SELECT COUNT(*) FROM gallery_images")
    suspend fun count(): Int
}
