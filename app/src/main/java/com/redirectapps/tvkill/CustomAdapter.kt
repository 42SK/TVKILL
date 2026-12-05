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

import android.app.ProgressDialog
import android.content.Context
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class CustomAdapter(context: Context, brand: Array<Brand>) :
    ArrayAdapter<Brand>(context, R.layout.list_item, brand) {

    //Check if the mute-option is enabled
    private val muteEnabled = PreferenceManager.getDefaultSharedPreferences(context)
        .getBoolean("show_mute", false)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        //Inflate the view
        val inflater = LayoutInflater.from(context)
        val listItem = inflater.inflate(R.layout.list_item, parent, false)

        //Get the Brand for this position
        val brandItem = getItem(position)!!

        //Find the views
        val brandName = listItem.findViewById(R.id.designation) as TextView
        val individualOff = listItem.findViewById(R.id.individualOff) as Button
        val individualMute = listItem.findViewById(R.id.individualMute) as Button

        //Set the brand's name
        brandName.text = brandItem.designation

        //Set the action of the off-button
        individualOff.setOnClickListener {
            if (MainActivity.isRepetitiveModeRunning()) {
                //Show the repetitiveModeActiveDialog
                MainActivity.repetitiveModeActiveDialog(context)
            } else {
                //Show a progress dialog and transmit the brands patterns
                val c = context
                val transmittingInfo = MainActivity.getProgressDialog(c, true)
                val transmit = Thread {
                    brandItem.kill(c)
                    transmittingInfo.dismiss()
                }
                transmit.start()
            }
        }

        //Set the action of the off-button and adjust the layout if the mute-option is enabled and available
        if (muteEnabled) {
            //Change the visibility
            individualMute.visibility = View.VISIBLE

            //Adjust the layout
            val newButtonParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.FILL_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.5f
            )
            individualMute.layoutParams = newButtonParams
            individualOff.layoutParams = newButtonParams

            //Set the button-text
            individualMute.setText(R.string.mute)

            //Set the action
            individualMute.setOnClickListener {
                if (MainActivity.isRepetitiveModeRunning()) {
                    //Show the repetitiveModeActiveDialog
                    MainActivity.repetitiveModeActiveDialog(context)
                } else {
                    //Show a progress dialog and transmit the brands mute-pattern
                    val c = context
                    val transmittingInfo = MainActivity.getProgressDialog(c, true)
                    val transmit = Thread {
                        brandItem.mute(c)
                        transmittingInfo.dismiss()
                    }
                    transmit.start()
                }
            }
        }

        return listItem
    }
}
