package com.sunshine.freeform.ui.main

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.sunshine.freeform.R
import com.sunshine.freeform.databinding.ActivityMainBinding
import com.sunshine.freeform.utils.PreferenceHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.collapsingToolbar.title = getString(R.string.smart_sidebar_title)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings_container, SettingFragment())
                .commit()
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == "NAVIGATE_TO_CHOOSE_APPS") {
            launchSmartSidebarAppPicker()
        }
    }

    private fun launchSmartSidebarAppPicker() {
        try {
            startActivity(PreferenceHelper.createSmartSidebarAppPickerIntent(false))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.smart_sidebar_not_installed, Toast.LENGTH_SHORT).show()
        }
    }

    fun changeToSetting() {
        // Settings are already displayed directly in the main container.
    }
}
