package com.sunshine.freeform.ui.main

import android.content.Context
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import com.sunshine.freeform.R
import com.sunshine.freeform.app.MiFreeform
import com.sunshine.freeform.utils.PreferenceHelper

class SettingFragment : PreferenceFragmentCompat(), Preference.OnPreferenceClickListener,
    Preference.OnPreferenceChangeListener {

    private var smartSidebarSwitch: SwitchPreference? = null

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        preferenceManager.sharedPreferencesName = MiFreeform.APP_SETTINGS_NAME
        preferenceManager.sharedPreferencesMode = Context.MODE_PRIVATE
        setPreferencesFromResource(R.xml.settings, null)

        smartSidebarSwitch = findPreference<SwitchPreference>(KEY_SMART_SIDEBAR)?.apply {
            isChecked = PreferenceHelper.isSmartSidebarEnabled(requireContext(), false)
            onPreferenceChangeListener = this@SettingFragment
        }
    }

    override fun onPreferenceClick(preference: Preference): Boolean {
        return true
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any): Boolean {
        when (preference.key) {
            KEY_SMART_SIDEBAR -> {
                val enabled = newValue as Boolean
                PreferenceHelper.setSmartSidebarEnabled(requireContext(), enabled)
            }
        }
        return true
    }

    override fun onResume() {
        super.onResume()
        smartSidebarSwitch?.isChecked =
            PreferenceHelper.isSmartSidebarEnabled(requireContext(), false)
    }

    companion object {
        private const val KEY_SMART_SIDEBAR = "smart_sidebar"
    }
}
