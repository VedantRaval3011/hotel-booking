package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class EditBookingFormFragmentArgs(
  public val bookingId: String,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("bookingId", this.bookingId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("bookingId", this.bookingId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): EditBookingFormFragmentArgs {
      bundle.setClassLoader(EditBookingFormFragmentArgs::class.java.classLoader)
      val __bookingId : String?
      if (bundle.containsKey("bookingId")) {
        __bookingId = bundle.getString("bookingId")
        if (__bookingId == null) {
          throw IllegalArgumentException("Argument \"bookingId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"bookingId\" is missing and does not have an android:defaultValue")
      }
      return EditBookingFormFragmentArgs(__bookingId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle):
        EditBookingFormFragmentArgs {
      val __bookingId : String?
      if (savedStateHandle.contains("bookingId")) {
        __bookingId = savedStateHandle["bookingId"]
        if (__bookingId == null) {
          throw IllegalArgumentException("Argument \"bookingId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"bookingId\" is missing and does not have an android:defaultValue")
      }
      return EditBookingFormFragmentArgs(__bookingId)
    }
  }
}
