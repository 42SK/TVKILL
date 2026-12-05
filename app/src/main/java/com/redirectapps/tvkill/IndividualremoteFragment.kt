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

import android.app.ListFragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter

class IndividualremoteFragment : ListFragment() {

    private var stopped = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        stopped = false
        val view = inflater.inflate(R.layout.individualremote, container, false)
        val adapter: ArrayAdapter<Brand> = CustomAdapter(activity, BrandContainer.allBrands)
        listAdapter = adapter
        return view
    }

    override fun onResume() {
        super.onResume()
        //Make sure that the list style updates after changing the settings
        if (stopped) {
            fragmentManager.beginTransaction().detach(this).attach(this).commit()
        }
    }

    override fun onStop() {
        super.onStop()
        stopped = true
    }
}
