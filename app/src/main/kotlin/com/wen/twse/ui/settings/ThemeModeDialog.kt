package com.wen.twse.ui.settings

import android.app.Dialog
import android.os.Bundle
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wen.twse.R
import com.wen.twse.data.preferences.ThemeMode

class ThemeModeDialog : DialogFragment() {

    private val viewModel: ThemeViewModel by activityViewModels()

    private var selected = ThemeMode.DEFAULT

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        selected = savedInstanceState?.getString(KEY_SELECTED)?.let(ThemeMode::fromName) ?: currentThemeMode()
        val labels = ThemeMode.entries.map { getString(it.label) }.toTypedArray()

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.theme_title)
            .setSingleChoiceItems(labels, selected.ordinal) { _, which -> selected = ThemeMode.entries[which] }
            .setNegativeButton(R.string.dialog_cancel, null)
            .setPositiveButton(R.string.dialog_confirm) { _, _ -> viewModel.onThemeModeSelect(selected) }
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED, selected.name)
    }

    private fun currentThemeMode(): ThemeMode =
        ThemeMode.entries.firstOrNull { it.nightMode == AppCompatDelegate.getDefaultNightMode() } ?: ThemeMode.DEFAULT

    @get:StringRes
    private val ThemeMode.label: Int
        get() = when (this) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
        }

    companion object {
        const val TAG = "ThemeModeDialog"
        private const val KEY_SELECTED = "selected"
    }
}