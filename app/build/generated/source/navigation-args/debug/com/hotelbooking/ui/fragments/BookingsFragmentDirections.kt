package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.navigation.NavDirections
import com.hotelbooking.R
import kotlin.Int
import kotlin.String

public class BookingsFragmentDirections private constructor() {
  private data class ActionBookingsFragmentToEditBookingFormFragment(
    public val bookingId: String,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_bookingsFragment_to_editBookingFormFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("bookingId", this.bookingId)
        return result
      }
  }

  public companion object {
    public fun actionBookingsFragmentToEditBookingFormFragment(bookingId: String): NavDirections =
        ActionBookingsFragmentToEditBookingFormFragment(bookingId)
  }
}
