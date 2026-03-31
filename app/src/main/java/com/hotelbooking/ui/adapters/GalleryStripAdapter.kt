package com.hotelbooking.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hotelbooking.databinding.ItemGalleryImageBinding
import com.hotelbooking.utils.DrawableLoader

class GalleryStripAdapter : RecyclerView.Adapter<GalleryStripAdapter.VH>() {

    private var drawableNames: List<String> = emptyList()

    fun submit(drawableNames: List<String>) {
        this.drawableNames = drawableNames
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = drawableNames.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGalleryImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(drawableNames[position])
    }

    class VH(private val binding: ItemGalleryImageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(name: String) {
            DrawableLoader.loadThumbnail(binding.root.context, name, binding.image)
        }
    }
}
