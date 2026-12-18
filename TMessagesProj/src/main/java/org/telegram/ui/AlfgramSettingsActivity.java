package org.telegram.ui;

import android.view.View;

import org.telegram.messenger.AlfgramConfig;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class AlfgramSettingsActivity extends UniversalFragment {

    @Override
    protected CharSequence getTitle() {
        return "Alfgram Settings";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Privacy & Ghost"));
        items.add(SettingsActivity.SettingCell.Factory.of(901, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, "Ghost Mode", "Master switch for granular Ghost options below", AlfgramConfig.isGhostMode() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(919, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, "Ghost: Don't Read Messages", "Hide read receipts (blue checkmarks)", AlfgramConfig.isGhostDontRead() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(920, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, "Ghost: Don't Read Stories", "View stories without marking them seen", AlfgramConfig.isGhostDontReadStories() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(921, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, "Ghost: Don't Send Typing", "Hide typing/recording status (OFF to send typing)", AlfgramConfig.isGhostDontSendTyping() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(922, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, "Ghost: Stay Offline", "Prevent showing online status while active", AlfgramConfig.isGhostStayOffline() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(909, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, "Read on Send", "Mark chat read when you reply in Ghost Mode", AlfgramConfig.isSendReadOnAction() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(902, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_chat, "Anti-Delete", "Keep messages deleted by others with tag", AlfgramConfig.isAntiDelete() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(908, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_chat, "Edit History", "Keep previous text on edited messages", AlfgramConfig.isEditHistory() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(903, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_data, "Save Restricted", "Allow saving & copying from restricted chats", AlfgramConfig.isSaveRestricted() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(910, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_data, "Keep View-Once Media", "Prevent expiring photos/videos from self-destructing", AlfgramConfig.isKeepExpiringMedia() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(914, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, "Hide Phone Number", "Mask your phone number in Settings & Profile", AlfgramConfig.isHidePhoneNumber() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(907, IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.settings_sounds, "Confirm Before Call", "Ask confirmation before starting a call", AlfgramConfig.isConfirmCalls() ? "ON" : "OFF"));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Interface & Appearance"));
        items.add(SettingsActivity.SettingCell.Factory.of(918, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_language, "Vazirmatn Font", "Use modern Vazirmatn font across Alfgram (restart to apply)", AlfgramConfig.isCustomFont() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(904, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_chat, "Show Seconds", "Show seconds in message timestamps", AlfgramConfig.isShowSeconds() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(915, IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.settings_account, "Show ID & DC", "Display numeric ID and DC in profiles", AlfgramConfig.isShowIdAndDc() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(905, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_power, "Hide Stories", "Hide stories bar for cleaner & faster UI", AlfgramConfig.isHideStories() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(916, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_folders, "Hide All Chats Tab", "Hide All Chats tab when custom folders exist", AlfgramConfig.isHideAllChatsTab() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(911, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_folders, "Hide Similar Channels", "Remove recommended channels section", AlfgramConfig.isHideSimilarChannels() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(906, IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom, R.drawable.settings_folders, "Disable Next Channel", "Stop jumping to next channel on scroll", AlfgramConfig.isDisableNextChannel() ? "ON" : "OFF"));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Chat & Media"));
        items.add(SettingsActivity.SettingCell.Factory.of(923, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_language, "Free Message Translator", "Translate messages & chats for free without Premium", AlfgramConfig.isFreeTranslator() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(912, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_chat, "Forward No-Quote", "Always forward messages without sender name", AlfgramConfig.isForwardNoQuote() ? "ON" : "OFF"));
        items.add(SettingsActivity.SettingCell.Factory.of(917, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_chat, "Double-Tap Action", "Action when double-tapping a message", AlfgramConfig.getDoubleTapActionLabel()));
        items.add(SettingsActivity.SettingCell.Factory.of(913, IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom, R.drawable.settings_sounds, "Disable Proximity Sensor", "Prevent screen-off / earpiece switch on voice notes", AlfgramConfig.isDisableProximity() ? "ON" : "OFF"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 901: AlfgramConfig.toggleGhostMode(); break;
            case 902: AlfgramConfig.toggleAntiDelete(); break;
            case 903: AlfgramConfig.toggleSaveRestricted(); break;
            case 904: AlfgramConfig.toggleShowSeconds(); break;
            case 905: AlfgramConfig.toggleHideStories(); break;
            case 906: AlfgramConfig.toggleDisableNextChannel(); break;
            case 907: AlfgramConfig.toggleConfirmCalls(); break;
            case 908: AlfgramConfig.toggleEditHistory(); break;
            case 909: AlfgramConfig.toggleSendReadOnAction(); break;
            case 910: AlfgramConfig.toggleKeepExpiringMedia(); break;
            case 911: AlfgramConfig.toggleHideSimilarChannels(); break;
            case 912: AlfgramConfig.toggleForwardNoQuote(); break;
            case 913: AlfgramConfig.toggleDisableProximity(); break;
            case 914: AlfgramConfig.toggleHidePhoneNumber(); break;
            case 915: AlfgramConfig.toggleShowIdAndDc(); break;
            case 916: AlfgramConfig.toggleHideAllChatsTab(); break;
            case 917: AlfgramConfig.cycleDoubleTapAction(); break;
            case 918:
                boolean enabled = AlfgramConfig.toggleCustomFont();
                AndroidUtilities.clearTypefaceCache();
                if (org.telegram.ui.ActionBar.Theme.chat_msgTextPaint != null) {
                    org.telegram.ui.ActionBar.Theme.chat_msgTextPaint.setTypeface(
                            enabled ? AndroidUtilities.getTypeface("fonts/vazirmatn_regular.ttf") : android.graphics.Typeface.DEFAULT
                    );
                }
                break;
            case 919: AlfgramConfig.toggleGhostDontRead(); break;
            case 920: AlfgramConfig.toggleGhostDontReadStories(); break;
            case 921: AlfgramConfig.toggleGhostDontSendTyping(); break;
            case 922: AlfgramConfig.toggleGhostStayOffline(); break;
            case 923: AlfgramConfig.toggleFreeTranslator(); break;
            default:
                return;
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
