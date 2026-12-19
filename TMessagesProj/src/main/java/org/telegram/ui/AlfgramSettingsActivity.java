package org.telegram.ui;

import android.view.View;

import org.telegram.messenger.AlfgramConfig;
import org.telegram.messenger.AlfgramStrings;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class AlfgramSettingsActivity extends UniversalFragment {

    @Override
    protected CharSequence getTitle() {
        String base = AlfgramStrings.settingsTitle();
        if (UserConfig.getActivatedAccountsCount() > 1) {
            TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
            if (user != null) {
                String label = user.first_name != null && !user.first_name.isEmpty()
                        ? user.first_name
                        : (user.username != null && !user.username.isEmpty() ? "@" + user.username : ("#" + (currentAccount + 1)));
                return base + " · " + label;
            }
        }
        return base;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(AlfgramStrings.headerPrivacyGhost()));
        items.add(SettingsActivity.SettingCell.Factory.of(901, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, AlfgramStrings.ghostModeTitle(), AlfgramStrings.ghostModeSub(), AlfgramStrings.onOff(AlfgramConfig.isGhostMode())));
        items.add(SettingsActivity.SettingCell.Factory.of(919, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, AlfgramStrings.ghostDontReadTitle(), AlfgramStrings.ghostDontReadSub(), AlfgramStrings.onOff(AlfgramConfig.isGhostDontRead())));
        items.add(SettingsActivity.SettingCell.Factory.of(920, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, AlfgramStrings.ghostDontReadStoriesTitle(), AlfgramStrings.ghostDontReadStoriesSub(), AlfgramStrings.onOff(AlfgramConfig.isGhostDontReadStories())));
        items.add(SettingsActivity.SettingCell.Factory.of(921, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, AlfgramStrings.ghostDontSendTypingTitle(), AlfgramStrings.ghostDontSendTypingSub(), AlfgramStrings.onOff(AlfgramConfig.isGhostDontSendTyping())));
        items.add(SettingsActivity.SettingCell.Factory.of(922, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_privacy, AlfgramStrings.ghostStayOfflineTitle(), AlfgramStrings.ghostStayOfflineSub(), AlfgramStrings.onOff(AlfgramConfig.isGhostStayOffline())));
        items.add(SettingsActivity.SettingCell.Factory.of(909, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, AlfgramStrings.readOnSendTitle(), AlfgramStrings.readOnSendSub(), AlfgramStrings.onOff(AlfgramConfig.isSendReadOnAction())));
        items.add(SettingsActivity.SettingCell.Factory.of(902, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_chat, AlfgramStrings.antiDeleteTitle(), AlfgramStrings.antiDeleteSub(), AlfgramStrings.onOff(AlfgramConfig.isAntiDelete())));
        items.add(SettingsActivity.SettingCell.Factory.of(908, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_chat, AlfgramStrings.editHistoryTitle(), AlfgramStrings.editHistorySub(), AlfgramStrings.onOff(AlfgramConfig.isEditHistory())));
        items.add(SettingsActivity.SettingCell.Factory.of(903, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_data, AlfgramStrings.saveRestrictedTitle(), AlfgramStrings.saveRestrictedSub(), AlfgramStrings.onOff(AlfgramConfig.isSaveRestricted())));
        items.add(SettingsActivity.SettingCell.Factory.of(910, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_data, AlfgramStrings.keepExpiringTitle(), AlfgramStrings.keepExpiringSub(), AlfgramStrings.onOff(AlfgramConfig.isKeepExpiringMedia())));
        items.add(SettingsActivity.SettingCell.Factory.of(914, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, AlfgramStrings.hidePhoneTitle(), AlfgramStrings.hidePhoneSub(), AlfgramStrings.onOff(AlfgramConfig.isHidePhoneNumber())));
        items.add(SettingsActivity.SettingCell.Factory.of(907, IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.settings_sounds, AlfgramStrings.confirmCallTitle(), AlfgramStrings.confirmCallSub(), AlfgramStrings.onOff(AlfgramConfig.isConfirmCalls())));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(AlfgramStrings.headerInterface()));
        items.add(SettingsActivity.SettingCell.Factory.of(918, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_language, AlfgramStrings.vazirmatnFontTitle(), AlfgramStrings.vazirmatnFontSub(), AlfgramStrings.onOff(AlfgramConfig.isCustomFont())));
        items.add(SettingsActivity.SettingCell.Factory.of(927, IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom, R.drawable.settings_chat, AlfgramStrings.hideKeyboardScrollTitle(), AlfgramStrings.hideKeyboardScrollSub(), AlfgramStrings.onOff(AlfgramConfig.isHideKeyboardOnScroll())));
        items.add(SettingsActivity.SettingCell.Factory.of(904, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_chat, AlfgramStrings.showSecondsTitle(), AlfgramStrings.showSecondsSub(), AlfgramStrings.onOff(AlfgramConfig.isShowSeconds())));
        items.add(SettingsActivity.SettingCell.Factory.of(915, IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.settings_account, AlfgramStrings.showIdDcTitle(), AlfgramStrings.showIdDcSub(), AlfgramStrings.onOff(AlfgramConfig.isShowIdAndDc())));
        items.add(SettingsActivity.SettingCell.Factory.of(905, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_power, AlfgramStrings.hideStoriesTitle(), AlfgramStrings.hideStoriesSub(), AlfgramStrings.onOff(AlfgramConfig.isHideStories())));
        items.add(SettingsActivity.SettingCell.Factory.of(916, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_folders, AlfgramStrings.hideAllChatsTitle(), AlfgramStrings.hideAllChatsSub(), AlfgramStrings.onOff(AlfgramConfig.isHideAllChatsTab())));
        items.add(SettingsActivity.SettingCell.Factory.of(924, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_privacy, AlfgramStrings.hideSponsoredTitle(), AlfgramStrings.hideSponsoredSub(), AlfgramStrings.onOff(AlfgramConfig.isHideSponsored())));
        items.add(SettingsActivity.SettingCell.Factory.of(911, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_folders, AlfgramStrings.hideSimilarTitle(), AlfgramStrings.hideSimilarSub(), AlfgramStrings.onOff(AlfgramConfig.isHideSimilarChannels())));
        items.add(SettingsActivity.SettingCell.Factory.of(906, IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom, R.drawable.settings_folders, AlfgramStrings.disableNextChannelTitle(), AlfgramStrings.disableNextChannelSub(), AlfgramStrings.onOff(AlfgramConfig.isDisableNextChannel())));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(AlfgramStrings.headerChatMedia()));
        items.add(SettingsActivity.SettingCell.Factory.of(926, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_data, AlfgramStrings.dataSaverTitle(), AlfgramStrings.dataSaverSub(), AlfgramStrings.onOff(AlfgramConfig.isDataSaver())));
        items.add(SettingsActivity.SettingCell.Factory.of(925, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_sounds, AlfgramStrings.defaultSilentSendTitle(), AlfgramStrings.defaultSilentSendSub(), AlfgramStrings.onOff(AlfgramConfig.isDefaultSilentSend())));
        items.add(SettingsActivity.SettingCell.Factory.of(923, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_language, AlfgramStrings.freeTranslatorTitle(), AlfgramStrings.freeTranslatorSub(), AlfgramStrings.onOff(AlfgramConfig.isFreeTranslator())));
        items.add(SettingsActivity.SettingCell.Factory.of(912, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.settings_chat, AlfgramStrings.forwardNoQuoteTitle(), AlfgramStrings.forwardNoQuoteSub(), AlfgramStrings.onOff(AlfgramConfig.isForwardNoQuote())));
        items.add(SettingsActivity.SettingCell.Factory.of(917, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_chat, AlfgramStrings.doubleTapTitle(), AlfgramStrings.doubleTapSub(), AlfgramConfig.getDoubleTapActionLabel()));
        items.add(SettingsActivity.SettingCell.Factory.of(913, IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom, R.drawable.settings_sounds, AlfgramStrings.disableProximityTitle(), AlfgramStrings.disableProximitySub(), AlfgramStrings.onOff(AlfgramConfig.isDisableProximity())));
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
                    android.graphics.Typeface tf = enabled ? AndroidUtilities.getTypeface("fonts/vazirmatn_medium.ttf") : android.graphics.Typeface.DEFAULT;
                    org.telegram.ui.ActionBar.Theme.chat_msgTextPaint.setTypeface(tf);
                    if (org.telegram.ui.ActionBar.Theme.chat_replyTextPaint != null) {
                        org.telegram.ui.ActionBar.Theme.chat_replyTextPaint.setTypeface(tf);
                    }
                    if (org.telegram.ui.ActionBar.Theme.chat_quoteTextPaint != null) {
                        org.telegram.ui.ActionBar.Theme.chat_quoteTextPaint.setTypeface(tf);
                    }
                }
                break;
            case 919: AlfgramConfig.toggleGhostDontRead(); break;
            case 920: AlfgramConfig.toggleGhostDontReadStories(); break;
            case 921: AlfgramConfig.toggleGhostDontSendTyping(); break;
            case 922: AlfgramConfig.toggleGhostStayOffline(); break;
            case 923: AlfgramConfig.toggleFreeTranslator(); break;
            case 924: AlfgramConfig.toggleHideSponsored(); break;
            case 925: AlfgramConfig.toggleDefaultSilentSend(); break;
            case 926: AlfgramConfig.toggleDataSaver(); break;
            case 927: AlfgramConfig.toggleHideKeyboardOnScroll(); break;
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
