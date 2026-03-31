package com.hotelbooking.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotelbooking.database.GalleryImageEntity
import com.hotelbooking.databinding.ItemProfileGalleryBinding
import com.hotelbooking.utils.DrawableLoader

class ProfileGalleryAdapter(
    private val onRemove: (GalleryImageEntity) -> Unit
) : RecyclerView.Adapter<ProfileGalleryAdapter.VH>() {

    private var items: List<GalleryImageEntity> = emptyList()

    fun submit(list: List<GalleryImageEntity>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProfileGalleryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding, onRemove)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    class VH(
        private val binding: ItemProfileGalleryBinding,
        private val onRemove: (GalleryImageEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entity: GalleryImageEntity) {
            DrawableLoader.loadPathOrPlaceholder(binding.root.context, entity.localPath, binding.image)
            binding.buttonRemove.setOnClickListener { onRemove(entity) }
        }
    }
}
