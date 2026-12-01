package com.sunshine.freeform.ui.main

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.sunshine.freeform.R
import com.sunshine.freeform.databinding.ActivityMainBinding
import com.sunshine.freeform.utils.PreferenceHelper

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        binding.viewPager.apply {
            adapter = object : FragmentStateAdapter(this@MainActivity) {
                override fun getItemCount(): Int {
                    return 1
                }

                override fun createFragment(position: Int): Fragment {
                    return SettingFragment()
                }
            }
            isUserInputEnabled = false
            offscreenPageLimit = 1
        }
        binding.navView.apply {
            selectedItemId = R.id.navigation_settings
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.navigation_apps -> {
                        launchSmartSidebarAppPicker()
                        false
                    }

                    else -> {
                        binding.viewPager.currentItem = 0
                        true
                    }
                }
            }
        }

        handleIntent(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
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
        binding.viewPager.currentItem = 0
        binding.navView.selectedItemId = R.id.navigation_settings
    }
}