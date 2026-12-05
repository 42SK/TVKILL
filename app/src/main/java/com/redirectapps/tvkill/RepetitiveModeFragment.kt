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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import java.util.ArrayList

class RepetitiveModeFragment : Fragment(), AdapterView.OnItemSelectedListener {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.repetitive_mode, container, false)
        val spinner = view.findViewById(R.id.repetitiveBrandChooser) as Spinner

        //Create an ArrayList that contains all the spinner's possible choices
        val optionList = ArrayList<String>()
        //The first option is to transmit patterns for all brands
        optionList.add(getString(R.string.allBrands))
        //One can also choose to transmit patterns for one brand only.
        val allBrands = BrandContainer.allBrands
        for (brand in allBrands) {
            //Add the brand's name to the ArrayList
            optionList.add(brand.designation.toUpperCase())
        }

        //Create an ArrayAdapter using the optionList and the default layout
        val arrayAdapter = ArrayAdapter<String>(
            activity,
            android.R.layout.simple_spinner_item,
            optionList
        )
        //Use the default layout for the spinner's menu
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        //Attach the Adapter to the spinner
        spinner.adapter = arrayAdapter
        //Attach the onItemSelectedListener
        spinner.onItemSelectedListener = this

        return view
    }

    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        //Update the repetitiveModeBrand in MainActivity when the user selects an option
        MainActivity.repetitiveModeBrand = position
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
    }

    override fun onResume() {
        super.onResume()

        //Set the design of the repetitive-button
        (activity as MainActivity).updateRepetitiveButton()
    }
}
