package com.hotelbooking.ui.fragments

import android.os.Bundle
import androidx.navigation.NavDirections
import com.hotelbooking.R
import kotlin.Int
import kotlin.String

public class HomeFragmentDirections private constructor() {
  private data class ActionHomeFragmentToHotelDetailFragment(
    public val hotelId: String,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_homeFragment_to_hotelDetailFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("hotelId", this.hotelId)
        return result
      }
  }

  public companion object {
    public fun actionHomeFragmentToHotelDetailFragment(hotelId: String): NavDirections =
        ActionHomeFragmentToHotelDetailFragment(hotelId)
  }
}
