package com.sendbird.sdk.aiagent.sample.views

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import androidx.annotation.StringRes
import androidx.core.widget.doAfterTextChanged
import com.sendbird.sdk.aiagent.messenger.consts.DeferredMarkdownElement
import com.sendbird.sdk.aiagent.messenger.consts.LaunchMode
import com.sendbird.sdk.aiagent.messenger.consts.ScrollMode
import com.sendbird.sdk.aiagent.messenger.model.LauncherLocation
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.databinding.SampleLayoutSelectAppInfoBinding
import com.sendbird.sdk.aiagent.sample.databinding.SampleViewSettingsSwitchRowBinding
import com.sendbird.sdk.aiagent.sample.model.SampleContextOptions
import com.sendbird.sdk.aiagent.sample.model.SampleConversationOptions
import com.sendbird.sdk.aiagent.sample.model.SampleLauncherOptions

internal class AppInfoSettings(private val binding: SampleLayoutSelectAppInfoBinding) {
    private val context get() = binding.root.context
    private val locationChoices: Map<LauncherLocation, RadioButton> by lazy {
        with(binding) {
            mapOf(
                LauncherLocation.TOP_START to rbLocationTopStart,
                LauncherLocation.TOP_END to rbLocationTopEnd,
                LauncherLocation.BOTTOM_START to rbLocationBottomStart,
                LauncherLocation.BOTTOM_END to rbLocationBottomEnd,
            )
        }
    }
    private val marginFields: List<EditText> by lazy {
        with(binding) { listOf(etLauncherMarginStart, etLauncherMarginTop, etLauncherMarginEnd, etLauncherMarginBottom) }
    }
    private var launcherLocation = LauncherLocation.BOTTOM_END
    private var isSyncingMargins = false
    private var isInitialized = false

    private val conversationDefaults = SampleConversationOptions()
    private lateinit var appInfoPanel: SettingsPanel
    private lateinit var contextPanel: SettingsPanel
    private lateinit var launcherPanel: SettingsPanel
    private lateinit var headerPanel: SettingsPanel
    private lateinit var listPanel: SettingsPanel
    private lateinit var inputPanel: SettingsPanel
    private lateinit var unreadBadge: SettingSwitch
    private lateinit var headerProfile: SettingSwitch
    private lateinit var messageReceiptState: SettingSwitch
    private lateinit var senderProfile: SettingSwitch
    private lateinit var messageFooter: SettingSwitch
    private lateinit var newMessageIndicator: SettingSwitch
    private lateinit var cameraPhoto: SettingSwitch
    private lateinit var galleryPhoto: SettingSwitch
    private lateinit var file: SettingSwitch
    private val listSwitches by lazy { listOf(messageReceiptState, senderProfile, messageFooter, newMessageIndicator) }
    private val inputSwitches by lazy { listOf(cameraPhoto, galleryPhoto, file) }

    fun initialize(
        savedInstanceState: Bundle?,
        launcherOptions: SampleLauncherOptions,
        conversationOptions: SampleConversationOptions,
        contextOptions: SampleContextOptions,
    ) {
        binding.etAppId.doAfterTextChanged { refreshPanels() }
        initPanels()
        initContextOptions(contextOptions)
        initLauncherOptions(
            savedInstanceState?.getString(STATE_LAUNCHER_OPTIONS)?.let { SampleLauncherOptions.fromJsonOrNull(it) }
                ?: launcherOptions
        )
        initConversationOptions(
            savedInstanceState?.getString(STATE_CONVERSATION_OPTIONS)?.let { SampleConversationOptions.fromJsonOrNull(it) }
                ?: conversationOptions
        )
        isInitialized = true
        refreshPanels()
    }

    // Included switch rows share one view id and opt out of automatic view state saving.
    fun saveInstanceState(outState: Bundle) {
        outState.putString(STATE_LAUNCHER_OPTIONS, readLauncherOptions().toJson().toString())
        outState.putString(STATE_CONVERSATION_OPTIONS, readConversationOptions().toJson().toString())
    }

    private fun initPanels() {
        with(binding) {
            appInfoPanel = SettingsPanel(appInfoPanelHeader, llAppInfoPanelBody, R.string.sample_text_settings_panel_app_info, isExpanded = true)
            contextPanel = SettingsPanel(contextPanelHeader, llContextPanelBody, R.string.sample_text_settings_panel_context, isExpanded = false)
            launcherPanel = SettingsPanel(launcherPanelHeader, llLauncherPanelBody, R.string.sample_text_settings_panel_launcher, isExpanded = false)
            headerPanel = SettingsPanel(headerPanelHeader, llHeaderPanelBody, R.string.sample_text_settings_panel_header, isExpanded = false)
            listPanel = SettingsPanel(listPanelHeader, llListPanelBody, R.string.sample_text_settings_panel_list, isExpanded = false)
            inputPanel = SettingsPanel(inputPanelHeader, llInputPanelBody, R.string.sample_text_settings_panel_input, isExpanded = false)

            unreadBadge = settingSwitch(
                rowLauncherUnreadBadge,
                R.string.sample_text_settings_unread_badge,
                R.string.sample_text_settings_property_unread_badge,
                SDK_DEFAULT_UNREAD_BADGE_ENABLED,
            )
            with(conversationDefaults) {
                headerProfile = settingSwitch(
                    rowHeaderProfile,
                    R.string.sample_text_settings_header_profile,
                    R.string.sample_text_settings_property_header_profile,
                    showHeaderProfile,
                )
                messageReceiptState = settingSwitch(
                    rowMessageReceiptState,
                    R.string.sample_text_settings_receipt_state,
                    R.string.sample_text_settings_property_receipt_state,
                    enableMessageReceiptState,
                )
                senderProfile = settingSwitch(
                    rowSenderProfile,
                    R.string.sample_text_settings_sender_profile,
                    R.string.sample_text_settings_property_sender_profile,
                    showSenderProfile,
                )
                messageFooter = settingSwitch(
                    rowMessageFooter,
                    R.string.sample_text_settings_message_footer,
                    R.string.sample_text_settings_property_message_footer,
                    showMessageFooterView,
                )
                newMessageIndicator = settingSwitch(
                    rowNewMessageIndicator,
                    R.string.sample_text_settings_new_message_indicator,
                    R.string.sample_text_settings_property_new_message_indicator,
                    enableNewMessageIndicator,
                )
                cameraPhoto = settingSwitch(
                    rowCameraPhoto,
                    R.string.sample_text_settings_camera_photo,
                    R.string.sample_text_settings_property_camera_photo,
                    enableCameraPhoto,
                )
                galleryPhoto = settingSwitch(
                    rowGalleryPhoto,
                    R.string.sample_text_settings_gallery_photo,
                    R.string.sample_text_settings_property_gallery_photo,
                    enableGalleryPhoto,
                )
                file = settingSwitch(
                    rowFile,
                    R.string.sample_text_settings_file,
                    R.string.sample_text_settings_property_file,
                    enableFile,
                )
            }
        }
    }

    private fun settingSwitch(
        row: SampleViewSettingsSwitchRowBinding,
        @StringRes title: Int,
        @StringRes property: Int,
        sdkDefault: Boolean,
    ) = SettingSwitch(row, title, property, sdkDefault, ::refreshPanels)

    private fun initContextOptions(options: SampleContextOptions) {
        with(binding) {
            etContextLanguage.hint = SampleContextOptions.sdkDefaultLanguage
            setContextOptions(options)
            for (field in listOf(etContextLanguage, etContextCountry, etContextData)) {
                field.doAfterTextChanged { refreshPanels() }
            }
            btnContextPanelReset.setOnClickListener { setContextOptions(SampleContextOptions()) }
        }
    }

    private fun setContextOptions(options: SampleContextOptions) {
        with(binding) {
            etContextLanguage.setText(options.language)
            etContextCountry.setText(options.country)
            etContextData.setText(SampleContextOptions.formatContext(options.context))
        }
    }

    private fun initLauncherOptions(options: SampleLauncherOptions) {
        with(binding) {
            for ((location, choice) in locationChoices) {
                choice.setOnCheckedChangeListener { _, isChecked -> if (isChecked) selectLauncherLocation(location) }
            }
            selectLauncherLocation(options.location)
            rgLauncherLaunchMode.check(
                if (options.launchMode == LaunchMode.EXPANDED) R.id.rbLaunchModeExpanded else R.id.rbLaunchModeAnchored
            )
            rgLauncherLaunchMode.setOnCheckedChangeListener { _, _ -> refreshPanels() }

            etLauncherMarginStart.setText(options.marginStart.toString())
            etLauncherMarginTop.setText(options.marginTop.toString())
            etLauncherMarginEnd.setText(options.marginEnd.toString())
            etLauncherMarginBottom.setText(options.marginBottom.toString())
            for (field in marginFields) {
                field.doAfterTextChanged { text ->
                    if (swLauncherMarginLinked.isChecked && !isSyncingMargins) {
                        isSyncingMargins = true
                        for (other in marginFields) if (other !== field) other.setText(text)
                        isSyncingMargins = false
                    }
                    refreshPanels()
                }
            }
            btnLauncherMarginReset.setOnClickListener {
                for (field in marginFields) field.setText(SampleLauncherOptions.DEFAULT_MARGIN.toString())
            }
            unreadBadge.isChecked = options.unreadBadgeEnabled
        }
    }

    private fun initConversationOptions(options: SampleConversationOptions) {
        with(binding) {
            setConversationOptions(options)
            rgScrollMode.setOnCheckedChangeListener { _, _ -> refreshPanels() }
            cbDeferredImage.setOnCheckedChangeListener { _, _ -> refreshPanels() }
            cbDeferredLink.setOnCheckedChangeListener { _, _ -> refreshPanels() }

            btnHeaderPanelReset.setOnClickListener { headerProfile.resetToSdkDefault() }
            btnListPanelReset.setOnClickListener {
                for (setting in listSwitches) setting.resetToSdkDefault()
                rgScrollMode.check(R.id.rbScrollModeAuto)
                cbDeferredImage.isChecked = false
                cbDeferredLink.isChecked = false
            }
            btnInputPanelReset.setOnClickListener { for (setting in inputSwitches) setting.resetToSdkDefault() }
        }
    }

    private fun setConversationOptions(options: SampleConversationOptions) {
        with(options) {
            headerProfile.isChecked = showHeaderProfile
            messageReceiptState.isChecked = enableMessageReceiptState
            senderProfile.isChecked = showSenderProfile
            messageFooter.isChecked = showMessageFooterView
            newMessageIndicator.isChecked = enableNewMessageIndicator
            cameraPhoto.isChecked = enableCameraPhoto
            galleryPhoto.isChecked = enableGalleryPhoto
            file.isChecked = enableFile
            binding.rgScrollMode.check(if (scrollMode == ScrollMode.FIX) R.id.rbScrollModeFix else R.id.rbScrollModeAuto)
            binding.cbDeferredImage.isChecked = DeferredMarkdownElement.IMAGE in deferredMarkdownElements
            binding.cbDeferredLink.isChecked = DeferredMarkdownElement.LINK in deferredMarkdownElements
        }
    }

    // The SDK applies only the two margins on the sides the launcher touches.
    private fun selectLauncherLocation(location: LauncherLocation) {
        launcherLocation = location
        for ((choiceLocation, choice) in locationChoices) choice.isChecked = choiceLocation == location

        val isTop = location.isTop()
        val isStart = location.isStart()
        with(binding) {
            setMarginEdgeActive(llLauncherMarginTop, etLauncherMarginTop, isTop)
            setMarginEdgeActive(llLauncherMarginBottom, etLauncherMarginBottom, !isTop)
            setMarginEdgeActive(llLauncherMarginStart, etLauncherMarginStart, isStart)
            setMarginEdgeActive(llLauncherMarginEnd, etLauncherMarginEnd, !isStart)
        }
        refreshPanels()
    }

    private fun setMarginEdgeActive(container: View, field: EditText, isActive: Boolean) {
        container.alpha = if (isActive) 1f else INACTIVE_MARGIN_ALPHA
        field.isEnabled = isActive
    }

    private fun refreshPanels() {
        if (!isInitialized) return
        with(binding) {
            appInfoPanel.update(
                context.getString(R.string.sample_text_settings_app_info_summary, sRegion.selectedItem?.toString().orEmpty(), etAppId.text),
                changedCount = 0,
            )
            refreshContextPanel()
            refreshLauncherPanel()

            headerPanel.update(
                context.getString(R.string.sample_text_settings_header_summary, onOff(headerProfile.isChecked)),
                changedCount = if (headerProfile.isChanged) 1 else 0,
            )

            val options = readConversationOptions()
            val isScrollModeChanged = options.scrollMode != conversationDefaults.scrollMode
            val isDeferredChanged = options.deferredMarkdownElements != conversationDefaults.deferredMarkdownElements
            tvScrollModeTitle.showChangedMarker(isScrollModeChanged)
            tvDeferredMarkdownTitle.showChangedMarker(isDeferredChanged)
            val changedListTitles = listSwitches.filter { it.isChanged }.map { context.getString(it.title) } +
                listOfNotNull(
                    context.getString(R.string.sample_text_settings_scroll_mode).takeIf { isScrollModeChanged },
                    context.getString(R.string.sample_text_settings_deferred_markdown).takeIf { isDeferredChanged },
                )
            listPanel.update(
                if (changedListTitles.isEmpty()) {
                    context.getString(R.string.sample_text_settings_sdk_default)
                } else {
                    context.getString(R.string.sample_text_settings_changed_summary, changedListTitles.joinToString(", "))
                },
                changedCount = changedListTitles.size,
            )

            val enabledAttachments = inputSwitches.filter { it.isChecked }.map { context.getString(it.title) }
            inputPanel.update(
                enabledAttachments.joinToString(SUMMARY_SEPARATOR).ifEmpty { context.getString(R.string.sample_text_settings_input_summary_none) },
                changedCount = inputSwitches.count { it.isChanged },
            )
        }
    }

    private fun refreshContextPanel() {
        val options = readContextOptions()
        val sdkDefault = SampleContextOptions()
        // Lines without a key, and earlier lines whose key repeats, are not sent.
        val ignoredLineCount = binding.etContextData.text.lines().count { it.isNotBlank() } - options.context.size
        val summary = listOfNotNull(
            options.language.ifBlank { SampleContextOptions.sdkDefaultLanguage },
            options.country.ifBlank { null },
            context.getString(R.string.sample_text_settings_context_keys, options.context.size).takeIf { options.context.isNotEmpty() },
            context.getString(R.string.sample_text_settings_context_ignored, ignoredLineCount).takeIf { ignoredLineCount > 0 },
        ).joinToString(SUMMARY_SEPARATOR)
        contextPanel.update(
            summary,
            changedCount = listOf(
                options.language != sdkDefault.language,
                options.country != sdkDefault.country,
                options.context != sdkDefault.context,
            ).count { it },
        )
    }

    private fun refreshLauncherPanel() {
        val options = readLauncherOptions()
        val sdkDefault = SampleLauncherOptions()
        val horizontalMargin = if (options.location.isStart()) options.marginStart else options.marginEnd
        val verticalMargin = if (options.location.isTop()) options.marginTop else options.marginBottom
        val changedCount = listOf(
            options.location != sdkDefault.location,
            options.launchMode != sdkDefault.launchMode,
            options.marginStart != sdkDefault.marginStart,
            options.marginTop != sdkDefault.marginTop,
            options.marginEnd != sdkDefault.marginEnd,
            options.marginBottom != sdkDefault.marginBottom,
            unreadBadge.isChanged,
        ).count { it }
        launcherPanel.update(
            context.getString(
                R.string.sample_text_settings_launcher_summary,
                locationChoices.getValue(options.location).text,
                (if (options.launchMode == LaunchMode.EXPANDED) binding.rbLaunchModeExpanded else binding.rbLaunchModeAnchored).text,
                if (horizontalMargin == verticalMargin) "$horizontalMargin" else "$horizontalMargin/$verticalMargin",
                onOff(options.unreadBadgeEnabled),
            ),
            changedCount,
        )
    }

    private fun onOff(isOn: Boolean): String =
        context.getString(if (isOn) R.string.sample_text_settings_on else R.string.sample_text_settings_off)

    fun readContextOptions(): SampleContextOptions {
        with(binding) {
            return SampleContextOptions(
                language = etContextLanguage.text.toString().trim(),
                country = etContextCountry.text.toString().trim().uppercase(),
                context = SampleContextOptions.parseContext(etContextData.text),
            )
        }
    }

    fun readLauncherOptions(): SampleLauncherOptions {
        with(binding) {
            return SampleLauncherOptions(
                location = launcherLocation,
                launchMode = if (rbLaunchModeExpanded.isChecked) LaunchMode.EXPANDED else LaunchMode.ANCHORED,
                marginStart = etLauncherMarginStart.marginValue(),
                marginTop = etLauncherMarginTop.marginValue(),
                marginEnd = etLauncherMarginEnd.marginValue(),
                marginBottom = etLauncherMarginBottom.marginValue(),
                unreadBadgeEnabled = unreadBadge.isChecked,
            )
        }
    }

    fun readConversationOptions(): SampleConversationOptions {
        with(binding) {
            return SampleConversationOptions(
                showHeaderProfile = headerProfile.isChecked,
                enableMessageReceiptState = messageReceiptState.isChecked,
                showSenderProfile = senderProfile.isChecked,
                showMessageFooterView = messageFooter.isChecked,
                enableNewMessageIndicator = newMessageIndicator.isChecked,
                scrollMode = if (rbScrollModeFix.isChecked) ScrollMode.FIX else ScrollMode.AUTO,
                deferredMarkdownElements = buildSet {
                    if (cbDeferredImage.isChecked) add(DeferredMarkdownElement.IMAGE)
                    if (cbDeferredLink.isChecked) add(DeferredMarkdownElement.LINK)
                },
                enableCameraPhoto = cameraPhoto.isChecked,
                enableGalleryPhoto = galleryPhoto.isChecked,
                enableFile = file.isChecked,
            )
        }
    }

    private fun EditText.marginValue(): Int = text.toString().toIntOrNull() ?: 0

    private fun LauncherLocation.isTop() = this == LauncherLocation.TOP_START || this == LauncherLocation.TOP_END

    private fun LauncherLocation.isStart() = this == LauncherLocation.TOP_START || this == LauncherLocation.BOTTOM_START

    private companion object {
        const val INACTIVE_MARGIN_ALPHA = 0.3f
        const val SDK_DEFAULT_UNREAD_BADGE_ENABLED = false
        const val SUMMARY_SEPARATOR = " · "
        const val STATE_LAUNCHER_OPTIONS = "STATE_LAUNCHER_OPTIONS"
        const val STATE_CONVERSATION_OPTIONS = "STATE_CONVERSATION_OPTIONS"
    }
}
