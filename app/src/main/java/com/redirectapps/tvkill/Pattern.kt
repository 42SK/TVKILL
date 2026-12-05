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

import android.content.Context
import android.os.Build
import java.util.Arrays

open class Pattern internal constructor(
    private var frequency: Int,
    private var pattern: IntArray
) {
    private var converted = false

    //This method converts the remotes pattern, if this has not been done yet, and passes the converted pattern to the initiate-method.
    fun send(c: Context) {
        if (!converted) {
            pattern = convert(pattern, frequency)
            converted = true
        }
        initiate(c)
    }

    //This method initiates the remote's transmission.
    private fun initiate(c: Context) {
        val remote = Transmitter(frequency, pattern)
        remote.transmit(c)
    }

    internal constructor(ircode: IntArray) : this(
        ircode[0],
        Arrays.copyOfRange(ircode, 1, ircode.size)
    )

    /*
     * The following method preforms calculations on the IR-codes in order to make them work on certain devices.
     *
     * Patterns have to be converted on devices running on Android Lollipop or newer and HTC devices.
     * Certain Samsung devices also require a converted Pattern, depending on their Android version.
     * Older devices including Samsung devices running on an android version older than 4.4.3 can use the unconverted patterns, in that case, this method simply returns the input data.
     *
     */
    companion object {
        private fun convert(irData: IntArray, frequency: Int): IntArray {

            // 1. Determine which conversion-algorithm shall be used (see the comment above this method for more details)
            var convert: Byte = 0
            //Devices running on Android Lollipop (Android 5.0.1 (API 21)) and beyond, HTC devices
            if (Build.VERSION.SDK_INT >= 21 || Build.MANUFACTURER.equals("HTC", ignoreCase = true)) {
                convert = 1
            } else {
                //Samsung devices running on anything lower than Android 5
                if (Build.MANUFACTURER.equals("SAMSUNG", ignoreCase = true)) {
                    val lastIdx = Build.VERSION.RELEASE.lastIndexOf(".")
                    val versionMr = Integer.valueOf(Build.VERSION.RELEASE.substring(lastIdx + 1))
                    if (versionMr < 3) {
                        // Samsung devices with Android-version before Android 4.4.2
                        //-> no calculations required
                        convert = 0
                    } else {
                        // Later version of Android 4.4.3
                        //-> use the special Samsung-formula
                        convert = 2
                    }
                }
            }

            // 2. Convert the patterns
            if (convert.toInt() != 0) {
                for (i in irData.indices) {
                    when (convert.toInt()) {
                        1 -> irData[i] = irData[i] * (1000000 / frequency)
                        2 -> {
                            irData[i] = Math.ceil(irData[i] * 26.27272727272727).toInt()
                            //converted as suggested by Samsung: http://developer.samsung.com/android/technical-docs/Workaround-to-solve-issues-with-the-ConsumerIrManager-in-Android-version-lower-than-4-4-3-KitKat
                        }
                    }
                }
            }
            return irData
        }
    }
}
