package com.sendbird.sdk.aiagent.sample.views

import android.view.View
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.databinding.SampleViewSettingsPanelHeaderBinding
import com.sendbird.sdk.aiagent.sample.databinding.SampleViewSettingsSwitchRowBinding

internal class SettingsPanel(
    private val header: SampleViewSettingsPanelHeaderBinding,
    private val body: View,
    @StringRes title: Int,
    isExpanded: Boolean,
) {
    init {
        header.tvPanelTitle.setText(title)
        header.root.setOnClickListener { setExpanded(!body.isVisible) }
        setExpanded(isExpanded)
    }

    fun update(summary: CharSequence, changedCount: Int) {
        header.tvPanelSummary.text = summary
        with(header.tvPanelChangedCount) {
            isVisible = changedCount > 0
            text = changedCount.toString()
        }
    }

    private fun setExpanded(isExpanded: Boolean) {
        body.isVisible = isExpanded
        header.tvPanelSummary.isVisible = !isExpanded
        header.ivPanelChevron.rotation = if (isExpanded) 180f else 0f
    }
}

internal class SettingSwitch(
    private val row: SampleViewSettingsSwitchRowBinding,
    @StringRes val title: Int,
    @StringRes property: Int,
    private val sdkDefault: Boolean,
    onChanged: () -> Unit,
) {
    var isChecked: Boolean
        get() = row.swSettingValue.isChecked
        set(value) {
            row.swSettingValue.isChecked = value
            // The checked listener does not fire when the value is unchanged, which skips the marker.
            refreshChangedMarker()
        }

    val isChanged: Boolean
        get() = isChecked != sdkDefault

    init {
        row.tvSettingTitle.setText(title)
        row.tvSettingProperty.setText(property)
        row.root.setOnClickListener { row.swSettingValue.toggle() }
        row.swSettingValue.setOnCheckedChangeListener { _, _ ->
            refreshChangedMarker()
            onChanged()
        }
        refreshChangedMarker()
    }

    fun resetToSdkDefault() {
        isChecked = sdkDefault
    }

    private fun refreshChangedMarker() {
        row.tvSettingTitle.showChangedMarker(isChanged)
    }
}

internal fun TextView.showChangedMarker(isChanged: Boolean) {
    setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, if (isChanged) R.drawable.ic_changed_dot else 0, 0)
}
