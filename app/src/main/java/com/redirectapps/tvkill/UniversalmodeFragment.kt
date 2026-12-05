/**
 * Copyright (C) 2015 Sebastian Kappes
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.redirectapps.tvkill

import android.app.Fragment
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class UniversalmodeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.universal, container, false)

        //Set the visibility of the mute-button
        updateMuteButton(view)

        return view
    }

    //This method updates the visibility of the mute-button
    private fun updateMuteButton(v: View) {
        //Check whether the mute-button shall be displayed
        if (PreferenceManager.getDefaultSharedPreferences(activity)
                .getBoolean("show_mute", false)) {
            v.findViewById<View>(R.id.mute).visibility = View.VISIBLE
        } else {
            v.findViewById<View>(R.id.mute).visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()

        //Set the visibility of the mute-button
        updateMuteButton(view!!)
    }
}
