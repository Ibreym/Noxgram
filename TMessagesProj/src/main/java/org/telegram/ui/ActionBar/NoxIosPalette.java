package org.telegram.ui.ActionBar;

import android.util.SparseIntArray;

/**
 * Noxgram: the iOS palette laid over the built-in themes (Blue, Day, Arctic Blue are light; Dark Blue, Night are dark).
 * Theme.getColor answers these keys from here; custom and cloud themes keep their own colors.
 *
 * Dark: background #000000, cards #1C1C1E, accent #0A84FF.
 * Light: background #F2F2F7, cards #FFFFFF, accent #007AFF.
 * Switches #34C759; incoming bubbles #262628 / #E9E9EB; outgoing bubbles in the accent color.
 */
public final class NoxIosPalette {

    public static final int ACCENT_DARK = 0xFF0A84FF;
    public static final int ACCENT_LIGHT = 0xFF007AFF;
    public static final int SWITCH_GREEN = 0xFF34C759;

    private static SparseIntArray light;
    private static SparseIntArray dark;

    private NoxIosPalette() {
    }

    static boolean isBuiltin(Theme.ThemeInfo theme) {
        if (theme == null || theme.name == null) {
            return false;
        }
        switch (theme.name) {
            case "Blue":
            case "Day":
            case "Arctic Blue":
            case "Dark Blue":
            case "Night":
                return true;
            default:
                return false;
        }
    }

    /** The overrides for this theme, null for a theme the palette does not touch. */
    static SparseIntArray table(Theme.ThemeInfo theme) {
        if (!isBuiltin(theme)) {
            return null;
        }
        if (light == null || dark == null) {
            build();
        }
        return theme.isDark() ? dark : light;
    }

    private static void put(int key, int lightColor, int darkColor) {
        light.put(key, lightColor);
        dark.put(key, darkColor);
    }

    private static void putDark(int key, int darkColor) {
        dark.put(key, darkColor);
    }

    /**
     * The chat list: white on light, pure black on dark (iOS), where the cards of the other screens stay #1C1C1E.
     * Only for the built-in themes the palette covers, the color otherwise.
     */
    public static int chatListColor(int key, int color) {
        if (key != Theme.key_windowBackgroundWhite) {
            return color;
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (isBuiltin(theme) && theme.isDark()) {
            return 0xFF000000;
        }
        return color;
    }

    private static void putAll(int lightColor, int darkColor, int... keys) {
        for (int key : keys) {
            put(key, lightColor, darkColor);
        }
    }

    private static synchronized void build() {
        if (light != null && dark != null) {
            return;
        }
        light = new SparseIntArray();
        dark = new SparseIntArray();

        final int accentL = ACCENT_LIGHT;
        final int accentD = ACCENT_DARK;
        final int accentPressedL = 0xFF0062CC;
        final int accentPressedD = 0xFF0071E0;

        // backgrounds: grouped background and cards
        putAll(0xFFF2F2F7, 0xFF000000, Theme.key_windowBackgroundGray, Theme.key_graySection);
        putAll(0xFFFFFFFF, 0xFF1C1C1E, Theme.key_windowBackgroundWhite);
        put(Theme.key_divider, 0xFFC6C6C8, 0xFF38383A);

        // neutral surfaces: no blue tint on the dark headers, menus and the glass (iOS system materials)
        putDark(Theme.key_actionBarDefault, 0xFF000000);
        putDark(Theme.key_actionBarDefaultArchived, 0xFF000000);
        putDark(Theme.key_actionBarActionModeDefault, 0xFF000000);
        putDark(Theme.key_avatar_backgroundActionBarBlue, 0xFF1C1C1E);
        putDark(Theme.key_chats_menuBackground, 0xFF1C1C1E);
        put(Theme.key_actionBarDefaultSubmenuBackground, 0xFFFFFFFF, 0xFF3A3A3C);
        put(Theme.key_actionBarDefaultSubmenuSeparator, 0xFFE5E5EA, 0xFF545458);
        put(Theme.key_dialogBackground, 0xFFFFFFFF, 0xFF1C1C1E);
        put(Theme.key_dialogBackgroundGray, 0xFFF2F2F7, 0xFF000000);
        put(Theme.key_glass_targetMainTabs, 0xFFF9F9F9, 0xFF1C1C1E);
        put(Theme.key_glass_targetMainTopPanel, 0xFFF9F9F9, 0xFF1C1C1E);
        put(Theme.key_chat_messagePanelBackground, 0xFFF9F9F9, 0xFF1C1C1E);
        put(Theme.key_chat_topPanelBackground, 0xFFF9F9F9, 0xFF1C1C1E);
        put(Theme.key_undo_background, 0xF2252527, 0xF2252527);
        put(Theme.key_chats_menuItemText, 0xFF000000, 0xFFFFFFFF);
        put(Theme.key_text_RedRegular, 0xFFFF3B30, 0xFFFF453A);
        // the segmented tabs of a profile: the chosen one in the text color on its pill, as on iOS
        put(Theme.key_profile_tabSelectedText, 0xFF000000, 0xFFFFFFFF);
        // pinned chats on a grey ground, the archive a grey circle, as on iOS
        put(Theme.key_chats_pinnedOverlay, 0xFFF2F2F7, 0xFF1C1C1E);
        put(Theme.key_chats_pinnedIcon, 0xFFA8A8AD, 0xFF8E8E93);
        putAll(0xFFB6B6BB, 0xFF5E5E62, Theme.key_avatar_backgroundArchived, Theme.key_avatar_backgroundArchivedHidden);
        put(Theme.key_text_RedBold, 0xFFFF3B30, 0xFFFF453A);

        // the chat list in iOS system colors: secondary text grey, media and service lines grey (not the accent),
        // the sender in a group in the label color, a draft in red, muted counts a soft grey
        final int secondaryL = 0xFF8E8E93, secondaryD = 0xFF8D8D93;
        putAll(secondaryL, secondaryD,
            Theme.key_chats_date,
            Theme.key_chats_message,
            Theme.key_chats_message_threeLines,
            Theme.key_chats_attachMessage,
            Theme.key_chats_actionMessage,
            Theme.key_chats_messageArchived,
            Theme.key_chats_muteIcon,
            Theme.key_windowBackgroundWhiteGrayText,
            Theme.key_windowBackgroundWhiteGrayText2
        );
        putAll(0xFF000000, 0xFFFFFFFF,
            Theme.key_chats_name,
            Theme.key_chats_nameArchived,
            Theme.key_chats_nameMessage,
            Theme.key_chats_nameMessage_threeLines,
            Theme.key_windowBackgroundWhiteBlackText
        );
        put(Theme.key_chats_draft, 0xFFFF3B30, 0xFFFF453A);
        put(Theme.key_chats_onlineCircle, 0xFF34C759, 0xFF30D158); // the green online dot of iOS
        put(Theme.key_chats_unreadCounterMuted, 0xFFB9B9BE, 0xFF5B5B5F);
        putAll(accentL, accentD, Theme.key_chats_sentCheck, Theme.key_chats_sentReadCheck);

        // accent
        putAll(accentL, accentD,
            Theme.key_featuredStickers_addButton,
            Theme.key_windowBackgroundWhiteBlueText,
            Theme.key_windowBackgroundWhiteBlueText2,
            Theme.key_windowBackgroundWhiteBlueText3,
            Theme.key_windowBackgroundWhiteBlueText4,
            Theme.key_windowBackgroundWhiteBlueText5,
            Theme.key_windowBackgroundWhiteBlueText6,
            Theme.key_windowBackgroundWhiteBlueText7,
            Theme.key_windowBackgroundWhiteBlueHeader,
            Theme.key_windowBackgroundWhiteBlueIcon,
            Theme.key_windowBackgroundWhiteBlueButton,
            Theme.key_windowBackgroundWhiteLinkText,
            Theme.key_checkbox,
            Theme.key_checkboxSquareBackground,
            Theme.key_radioBackgroundChecked,
            Theme.key_player_progress,
            Theme.key_chats_actionBackground,
            Theme.key_chats_unreadCounter,
            Theme.key_chat_messagePanelSend,
            Theme.key_chat_messagePanelVoiceBackground,
            Theme.key_chat_recordedVoiceBackground,
            Theme.key_chat_goDownButtonCounterBackground,
            Theme.key_dialogTextBlue,
            Theme.key_dialogButton,
            Theme.key_dialogTextLink
        );
        putAll(accentPressedL, accentPressedD, Theme.key_featuredStickers_addButtonPressed, Theme.key_chats_actionPressedBackground);

        // switches and sliders
        putAll(SWITCH_GREEN, SWITCH_GREEN, Theme.key_switchTrackChecked, Theme.key_switch2TrackChecked);
        putAll(0xFFE9E9EA, 0xFF39393D, Theme.key_switchTrack, Theme.key_switch2Track);
        put(Theme.key_player_progressBackground, 0xFFE5E5EA, 0xFF3A3A3C);

        // incoming bubbles
        put(Theme.key_chat_inBubble, 0xFFE9E9EB, 0xFF262628);
        put(Theme.key_chat_inBubbleSelected, 0xFFDADADE, 0xFF333336);
        putAll(0x00000000, 0x00000000, Theme.key_chat_inBubbleShadow);

        // outgoing bubbles: the accent, with white content
        put(Theme.key_chat_outBubble, accentL, accentD);
        put(Theme.key_chat_outBubbleSelected, accentPressedL, accentPressedD);
        putAll(0x00000000, 0x00000000,
            Theme.key_chat_outBubbleShadow,
            Theme.key_chat_outBubbleGradient1,
            Theme.key_chat_outBubbleGradient2,
            Theme.key_chat_outBubbleGradient3,
            Theme.key_chat_outBubbleGradientAnimated
        );
        putAll(0xFFFFFFFF, 0xFFFFFFFF,
            Theme.key_chat_messageTextOut,
            Theme.key_chat_messageLinkOut,
            Theme.key_chat_outReplyNameText,
            Theme.key_chat_outForwardedNameText,
            Theme.key_chat_outViaBotNameText,
            Theme.key_chat_outReplyLine,
            Theme.key_chat_outReplyLine2,
            Theme.key_chat_outPreviewLine,
            Theme.key_chat_outSiteNameText,
            Theme.key_chat_outContactNameText,
            Theme.key_chat_outFileNameText,
            Theme.key_chat_outAudioTitleText,
            Theme.key_chat_outInstant,
            Theme.key_chat_outInstantSelected,
            Theme.key_chat_outPreviewInstantText,
            Theme.key_chat_outPsaNameText,
            Theme.key_chat_outQuote,
            Theme.key_chat_outAdminText,
            Theme.key_chat_outAdminSelectedText,
            Theme.key_chat_outTextSelectionCursor,
            Theme.key_chat_outAudioSeekbarFill,
            Theme.key_chat_outVoiceSeekbarFill,
            Theme.key_chat_outAudioProgress,
            Theme.key_chat_outAudioSelectedProgress,
            Theme.key_chat_outLoader,
            Theme.key_chat_outLoaderSelected,
            Theme.key_chat_outFileBackground,
            Theme.key_chat_outFileBackgroundSelected,
            Theme.key_chat_outContactBackground,
            Theme.key_chat_outLocationIcon,
            Theme.key_chat_outSentCheckRead,
            Theme.key_chat_outSentCheckReadSelected,
            Theme.key_chat_outReactionButtonText,
            Theme.key_chat_outArticleDetailsArrow
        );
        putAll(0xB3FFFFFF, 0xB3FFFFFF,
            Theme.key_chat_outTimeText,
            Theme.key_chat_outTimeSelectedText,
            Theme.key_chat_outViews,
            Theme.key_chat_outViewsSelected,
            Theme.key_chat_outSentCheck,
            Theme.key_chat_outSentCheckSelected,
            Theme.key_chat_outSentClock,
            Theme.key_chat_outSentClockSelected,
            Theme.key_chat_outMenu,
            Theme.key_chat_outMenuSelected,
            Theme.key_chat_outReplyMessageText,
            Theme.key_chat_outReplyMediaMessageText,
            Theme.key_chat_outReplyMediaMessageSelectedText,
            Theme.key_chat_outContactPhoneText,
            Theme.key_chat_outContactPhoneSelectedText,
            Theme.key_chat_outFileInfoText,
            Theme.key_chat_outFileInfoSelectedText,
            Theme.key_chat_outAudioPerformerText,
            Theme.key_chat_outAudioPerformerSelectedText,
            Theme.key_chat_outAudioDurationText,
            Theme.key_chat_outAudioDurationSelectedText,
            Theme.key_chat_outVenueInfoText,
            Theme.key_chat_outVenueInfoSelectedText
        );
        putAll(0x66FFFFFF, 0x66FFFFFF,
            Theme.key_chat_outAudioSeekbar,
            Theme.key_chat_outAudioSeekbarSelected,
            Theme.key_chat_outVoiceSeekbar,
            Theme.key_chat_outVoiceSeekbarSelected,
            Theme.key_chat_outAudioCacheSeekbar,
            Theme.key_chat_outDivider,
            Theme.key_chat_outTableBorder,
            Theme.key_chat_outArticleDetailsLine
        );
        putAll(accentL, accentD,
            Theme.key_chat_outMediaIcon,
            Theme.key_chat_outMediaIconSelected,
            Theme.key_chat_outContactIcon,
            Theme.key_chat_outFileProgress,
            Theme.key_chat_outFileProgressSelected,
            Theme.key_chat_outReactionButtonTextSelected
        );
        putAll(0x4DFFFFFF, 0x4DFFFFFF, Theme.key_chat_outTextSelectionHighlight);
        putAll(0x33FFFFFF, 0x33FFFFFF, Theme.key_chat_outLinkSelectBackground, Theme.key_chat_outReactionButtonBackground);
        putAll(0x26000000, 0x26000000, Theme.key_chat_outCodeBackground, Theme.key_chat_outArticleCodeBackground);
        putAll(0x14FFFFFF, 0x14FFFFFF, Theme.key_chat_outTableBackground);
    }
}
