package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class HotelDetailFragmentArgs(
  public val hotelId: String,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("hotelId", this.hotelId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("hotelId", this.hotelId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): HotelDetailFragmentArgs {
      bundle.setClassLoader(HotelDetailFragmentArgs::class.java.classLoader)
      val __hotelId : String?
      if (bundle.containsKey("hotelId")) {
        __hotelId = bundle.getString("hotelId")
        if (__hotelId == null) {
          throw IllegalArgumentException("Argument \"hotelId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelId\" is missing and does not have an android:defaultValue")
      }
      return HotelDetailFragmentArgs(__hotelId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): HotelDetailFragmentArgs {
      val __hotelId : String?
      if (savedStateHandle.contains("hotelId")) {
        __hotelId = savedStateHandle["hotelId"]
        if (__hotelId == null) {
          throw IllegalArgumentException("Argument \"hotelId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelId\" is missing and does not have an android:defaultValue")
      }
      return HotelDetailFragmentArgs(__hotelId)
    }
  }
}
