package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class NewBookingFormFragmentArgs(
  public val hotelId: String,
  public val hotelName: String,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("hotelId", this.hotelId)
    result.putString("hotelName", this.hotelName)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("hotelId", this.hotelId)
    result.set("hotelName", this.hotelName)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): NewBookingFormFragmentArgs {
      bundle.setClassLoader(NewBookingFormFragmentArgs::class.java.classLoader)
      val __hotelId : String?
      if (bundle.containsKey("hotelId")) {
        __hotelId = bundle.getString("hotelId")
        if (__hotelId == null) {
          throw IllegalArgumentException("Argument \"hotelId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelId\" is missing and does not have an android:defaultValue")
      }
      val __hotelName : String?
      if (bundle.containsKey("hotelName")) {
        __hotelName = bundle.getString("hotelName")
        if (__hotelName == null) {
          throw IllegalArgumentException("Argument \"hotelName\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelName\" is missing and does not have an android:defaultValue")
      }
      return NewBookingFormFragmentArgs(__hotelId, __hotelName)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle):
        NewBookingFormFragmentArgs {
      val __hotelId : String?
      if (savedStateHandle.contains("hotelId")) {
        __hotelId = savedStateHandle["hotelId"]
        if (__hotelId == null) {
          throw IllegalArgumentException("Argument \"hotelId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelId\" is missing and does not have an android:defaultValue")
      }
      val __hotelName : String?
      if (savedStateHandle.contains("hotelName")) {
        __hotelName = savedStateHandle["hotelName"]
        if (__hotelName == null) {
          throw IllegalArgumentException("Argument \"hotelName\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"hotelName\" is missing and does not have an android:defaultValue")
      }
      return NewBookingFormFragmentArgs(__hotelId, __hotelName)
    }
  }
}
