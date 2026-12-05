/**
 * Copyright (C) 2015-2018 Sebastian Kappes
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

import android.app.Activity
import android.app.AlertDialog
import android.app.Fragment
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.hardware.ConsumerIrManager
import android.net.Uri
import android.os.Bundle
import android.preference.PreferenceManager
import android.support.design.widget.FloatingActionButton
import android.support.design.widget.TabLayout
import android.view.View
import android.view.WindowManager
import android.widget.Spinner
import android.widget.Toast

class MainActivity : Activity() {

    companion object {
        @JvmField
        var repetitiveModeBrand: Int = 0

        @JvmField
        var progressDialog: ProgressDialog? = null

        //This method initiates the transmission and displays a progress Dialog
        @JvmStatic
        fun kill(c: Context, button: Char) {
            if (isRepetitiveModeRunning()) {
                //Show the repetitiveModeActiveDialog
                repetitiveModeActiveDialog(c)
            } else {
                try {
                    //Show a progress dialog and transmit all patterns
                    progressDialog = getProgressDialog(c, false)
                    progressDialog!!.show()
                    Thread {
                        when (button) {
                            'o' -> TransmitService.executeRequest(
                                TransmitServiceSendRequest(
                                    TransmitServiceAction.Off,
                                    false,
                                    null
                                ), c
                            )
                            'm' -> TransmitService.executeRequest(
                                TransmitServiceSendRequest(
                                    TransmitServiceAction.Mute,
                                    false,
                                    null
                                ), c
                            )
                        }
                    }.start()
                } catch (e: WindowManager.BadTokenException) {
                    //Show a toast instead of a progress dialog and transmit all patterns
                    val start = Toast.makeText(c, R.string.toast_transmission_initiated, Toast.LENGTH_LONG)
                    val complete = Toast.makeText(c, R.string.toast_transmission_completed, Toast.LENGTH_SHORT)
                    start.show()
                    Thread {
                        when (button) {
                            'o' -> TransmitService.executeRequest(
                                TransmitServiceSendRequest(
                                    TransmitServiceAction.Off,
                                    false,
                                    null
                                ), c
                            )
                            'm' -> TransmitService.executeRequest(
                                TransmitServiceSendRequest(
                                    TransmitServiceAction.Mute,
                                    false,
                                    null
                                ), c
                            )
                        }
                        start.cancel()
                        complete.show()
                    }.start()
                }
            }
        }

        //This method returns a ProgressDialog
        @JvmStatic
        fun getProgressDialog(c: Context, singlePattern: Boolean): ProgressDialog {
            if (singlePattern) {
                return ProgressDialog.show(
                    c,
                    c.getString(R.string.pd_transmission_in_progress),
                    c.getString(R.string.pd_please_wait),
                    true,
                    false
                )
            }

            val pd = ProgressDialog(c)
            pd.setProgressStyle(
                if (PreferenceManager.getDefaultSharedPreferences(c).getBoolean("old_dialog", false)) {
                    ProgressDialog.STYLE_SPINNER
                } else {
                    ProgressDialog.STYLE_HORIZONTAL
                }
            )
            pd.max = BrandContainer.allBrands.size
            pd.setTitle(c.getString(R.string.pd_transmission_in_progress))
            pd.setMessage(c.getString(R.string.pd_please_wait))
            pd.setCancelable(true)
            pd.setOnCancelListener {
                TransmitService.executeRequest(TransmitServiceCancelRequest, c)
            }
            return pd
        }

        @JvmStatic
        fun isRepetitiveModeRunning(): Boolean {
            val status = TransmitService.status.value
            return status != null && status.request.forever
        }

        //This Method stops the repetitive-mode
        private fun stopRepetitiveMode(c: Context) {
            TransmitService.executeRequest(TransmitServiceCancelRequest, c)
        }

        //This Method displays a dialog that warns the user about the running repetitive-mode
        @JvmStatic
        fun repetitiveModeActiveDialog(c: Context) {
            val builder = AlertDialog.Builder(c)
            builder.setCancelable(true)
            builder.setTitle(R.string.mode_running)
            builder.setMessage(R.string.dialog_running_body)
            builder.setPositiveButton(R.string.dialog_running_stop_mode) { _, _ ->
                stopRepetitiveMode(c)
            }
            builder.setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            builder.create().show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //Initialize the TabLayout
        val tabLayout = findViewById(R.id.tab_layout) as TabLayout
        val individualMode = tabLayout.newTab()
            .setText(R.string.menu_specific_devices)
            .setTag(IndividualremoteFragment())
        val universalRemote = tabLayout.newTab()
            .setText(R.string.menu_universal_mode)
            .setTag(UniversalmodeFragment())
        val repetitiveMode = tabLayout.newTab()
            .setText(R.string.menu_repetitive_mode)
            .setTag(RepetitiveModeFragment())
        tabLayout.addTab(individualMode)
        tabLayout.addTab(universalRemote, true)
        tabLayout.addTab(repetitiveMode)
        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL)
        tabLayout.setTabMode(TabLayout.MODE_FIXED)
        tabLayout.setOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                displayFragment(tab.tag as Fragment, Integer.toString(tab.position))
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
            }
        })

        //Avoid screen rotation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED

        //Display the Startup-Fragment
        displayFragment(UniversalmodeFragment(), "1")

        //Check for the IR-emitter
        val ir = getSystemService(CONSUMER_IR_SERVICE) as ConsumerIrManager
        if (ir.hasIrEmitter()) {
            //Inform the user about the presence of his IR-emitter
            Toast.makeText(applicationContext, R.string.toast_found, Toast.LENGTH_SHORT).show()
        } else {
            //Display a Dialog that tells the user to buy a different phone
            val builder = AlertDialog.Builder(this)
            builder.setCancelable(false)
            builder.setTitle(R.string.blaster_dialog_title)
            builder.setMessage(R.string.blaster_dialog_body)
            builder.setPositiveButton(R.string.ok) { _, _ -> finish() }
            builder.setNeutralButton(R.string.learn_more) { _, _ ->
                val browserIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(getString(R.string.blaster_dialog_more_blaster_url))
                )
                startActivity(browserIntent)
                finish()
            }
            builder.create().show()
        }
    }

    //This method is called when the OFF-button is clicked. It simply calls the kill-method.
    fun off(v: View) {
        kill(this, 'o')
    }

    //This method is called when the MUTE-button is clicked. It simply calls the kill-method.
    fun mute(v: View) {
        kill(this, 'm')
    }

    //This method is called when the repetitive-button is clicked.
    // It either starts or stops the RepetitiveModeService depending on if it is running or not.
    fun repetitiveMode(v: View) {
        if (isRepetitiveModeRunning()) {
            TransmitService.executeRequest(TransmitServiceCancelRequest, this)
            setRepetitiveButton(false)
        } else {
            TransmitService.executeRequest(
                TransmitServiceSendRequest(
                    TransmitServiceAction.Off,
                    true,
                    if (repetitiveModeBrand == 0) null
                    else BrandContainer.allBrands[repetitiveModeBrand - 1].designation
                ),
                this
            )
            setRepetitiveButton(true)
        }
    }

    //This method switches the design of the repetitive-mode-button
    fun setRepetitiveButton(running: Boolean) {
        val button = findViewById(R.id.repetitive_mode_button) as FloatingActionButton
        val spinner = findViewById(R.id.repetitiveBrandChooser) as Spinner
        if (running) {
            button.setImageDrawable(
                BitmapDrawable(resources, BitmapFactory.decodeResource(resources, R.drawable.ic_stop_black_48dp))
            )
            button.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.stopred))
            spinner.isEnabled = false
        } else {
            button.setImageDrawable(
                BitmapDrawable(resources, BitmapFactory.decodeResource(resources, R.drawable.ic_play_arrow_black_48dp))
            )
            button.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.startgreen))
            spinner.isEnabled = true
        }
    }

    //This method updates the design of the repetitive-mode-button
    fun updateRepetitiveButton() {
        setRepetitiveButton(isRepetitiveModeRunning())
    }

    //This method displays a specific help-dialog for the fragment that is currently displayed
    fun showHelp(v: View) {
        val builder = AlertDialog.Builder(this)
        builder.setCancelable(true)
        when (fragmentManager.findFragmentById(R.id.fragment_container)!!.tag) {
            "0" -> {
                builder.setTitle(R.string.menu_specific_devices)
                builder.setMessage(R.string.help_individual_mode)
            }
            "1" -> {
                builder.setTitle(R.string.menu_universal_mode)
                builder.setMessage(R.string.help_universal_mode)
            }
            "2" -> {
                builder.setTitle(R.string.menu_repetitive_mode)
                builder.setMessage(R.string.help_repetitive_mode)
            }
        }
        builder.setPositiveButton(R.string.got_it) { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }

    //This method is called, when the settings button is clicked. It starts the preferences-activity
    fun openSettings(v: View) {
        val intent = Intent(this, Preferences::class.java)
        startActivity(intent)
    }

    //This method displays a fragment
    fun displayFragment(fragment: Fragment, tag: String) {
        val fragmentManager = fragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag)
        fragmentTransaction.commit()
    }

    override fun onDestroy() {
        //Stop the service
        stopRepetitiveMode(this)
        super.onDestroy()
    }
}
