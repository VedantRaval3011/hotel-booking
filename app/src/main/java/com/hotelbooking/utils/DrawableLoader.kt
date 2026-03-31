package com.hotelbooking.utils

import android.content.Context
import android.widget.ImageView
import androidx.core.content.ContextCompat
import coil.load

object DrawableLoader {

    fun loadThumbnail(context: Context, drawableName: String, imageView: ImageView) {
        val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
        if (resId != 0) {
            imageView.load(resId)
        } else {
            imageView.setImageDrawable(
                ContextCompat.getDrawable(context, android.R.drawable.ic_menu_gallery)
            )
        }
    }

    fun loadPathOrPlaceholder(context: Context, path: String?, imageView: ImageView) {
        if (path.isNullOrBlank()) {
            imageView.setImageDrawable(
                ContextCompat.getDrawable(context, android.R.drawable.ic_menu_gallery)
            )
        } else {
            imageView.load(path)
        }
    }
}
