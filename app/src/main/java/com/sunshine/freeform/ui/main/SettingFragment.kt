package com.sunshine.freeform.ui.main

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.RippleDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroupAdapter
import androidx.preference.PreferenceScreen
import androidx.preference.PreferenceViewHolder
import androidx.preference.SwitchPreference
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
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
        findPreference<Preference>(KEY_SMART_SIDEBAR_SETTINGS)?.onPreferenceClickListener = this
        findPreference<Preference>(KEY_SMART_SIDEBAR_APPS)?.onPreferenceClickListener = this
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setDivider(null)
        setDividerHeight(0)
        listView.apply {
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_ALWAYS
            val baseBottom = dp(24)
            ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
                val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                v.setPadding(0, dp(4), 0, baseBottom + navBars.bottom)
                insets
            }
            ViewCompat.requestApplyInsets(this)
        }
    }

    @SuppressLint("RestrictedApi")
    override fun onCreateAdapter(preferenceScreen: PreferenceScreen): RecyclerView.Adapter<*> {
        return ExpressivePreferenceAdapter(preferenceScreen)
    }

    override fun onPreferenceClick(preference: Preference): Boolean {
        val intent = when (preference.key) {
            KEY_SMART_SIDEBAR_SETTINGS -> PreferenceHelper.createSmartSidebarSettingsIntent()
            KEY_SMART_SIDEBAR_APPS -> PreferenceHelper.createSmartSidebarAppPickerIntent(false)
            else -> return false
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                R.string.smart_sidebar_not_installed,
                Toast.LENGTH_SHORT
            ).show()
        }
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

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    /**
     * Styles PreferenceScreen items into Android 16 Material 3 Expressive grouped rounded cards
     * (24dp outer corners, 4dp inner corners, 2dp gap, surfaceContainerLowest fill) so this screen
     * matches AviumUI System Settings and FeatureSettings.
     */
    @SuppressLint("RestrictedApi")
    private class ExpressivePreferenceAdapter(
        preferenceScreen: PreferenceScreen
    ) : PreferenceGroupAdapter(preferenceScreen) {

        override fun onBindViewHolder(holder: PreferenceViewHolder, position: Int) {
            super.onBindViewHolder(holder, position)
            val item = getItem(position) ?: return
            val view = holder.itemView
            val density = view.resources.displayMetrics.density
            fun dpF(v: Float) = v * density
            fun dpI(v: Int) = (v * density).toInt()

            val lp = (view.layoutParams as? ViewGroup.MarginLayoutParams)
                ?: RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

            if (item is PreferenceCategory) {
                view.background = null
                lp.setMargins(dpI(12), dpI(12), dpI(12), dpI(4))
                view.layoutParams = lp
                return
            }

            val prev = if (position > 0) getItem(position - 1) else null
            val next = if (position + 1 < itemCount) getItem(position + 1) else null
            val isFirst = prev == null || prev is PreferenceCategory
            val isLast = next == null || next is PreferenceCategory

            val outerRadius = dpF(24f)
            val innerRadius = dpF(4f)
            val topRadius = if (isFirst) outerRadius else innerRadius
            val bottomRadius = if (isLast) outerRadius else innerRadius

            val shapeModel = ShapeAppearanceModel.Builder()
                .setTopLeftCorner(CornerFamily.ROUNDED, topRadius)
                .setTopRightCorner(CornerFamily.ROUNDED, topRadius)
                .setBottomLeftCorner(CornerFamily.ROUNDED, bottomRadius)
                .setBottomRightCorner(CornerFamily.ROUNDED, bottomRadius)
                .build()

            val cardColor = MaterialColors.getColor(
                view,
                MaterialR.attr.colorSurfaceContainerLowest,
                MaterialColors.getColor(view, MaterialR.attr.colorSurface, 0)
            )
            val rippleColor = MaterialColors.getColor(
                view,
                android.R.attr.colorControlHighlight,
                0x1F000000
            )
            val contentDrawable = MaterialShapeDrawable(shapeModel).apply {
                fillColor = ColorStateList.valueOf(cardColor)
            }
            val maskDrawable = MaterialShapeDrawable(shapeModel).apply {
                fillColor = ColorStateList.valueOf(0xFFFFFFFF.toInt())
            }
            view.background = RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                contentDrawable,
                maskDrawable
            )

            lp.setMargins(
                dpI(16),
                if (isFirst) 0 else dpI(2),
                dpI(16),
                if (isLast) dpI(8) else 0
            )
            view.layoutParams = lp
            view.setPaddingRelative(dpI(20), dpI(14), dpI(20), dpI(14))
        }
    }

    companion object {
        private const val KEY_SMART_SIDEBAR = "smart_sidebar"
        private const val KEY_SMART_SIDEBAR_SETTINGS = "smart_sidebar_settings"
        private const val KEY_SMART_SIDEBAR_APPS = "smart_sidebar_apps"
    }
}
