package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.navigation.NavDirections
import com.hotelbooking.R
import kotlin.Int
import kotlin.String

public class HotelDetailFragmentDirections private constructor() {
  private data class ActionHotelDetailFragmentToNewBookingFormFragment(
    public val hotelId: String,
    public val hotelName: String,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_hotelDetailFragment_to_newBookingFormFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("hotelId", this.hotelId)
        result.putString("hotelName", this.hotelName)
        return result
      }
  }

  public companion object {
    public fun actionHotelDetailFragmentToNewBookingFormFragment(hotelId: String,
        hotelName: String): NavDirections =
        ActionHotelDetailFragmentToNewBookingFormFragment(hotelId, hotelName)
  }
}
