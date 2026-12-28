package org.telegram.messenger.lupygram;

import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * LupyGram ghost mode + anti-delete preferences and local records.
 * All toggles default off; nothing is sent to the server from here.
 */
public final class LupyGhost {

    public static final String KEY_HIDE_ONLINE = "lupyHideOnline";
    public static final String KEY_HIDE_TYPING = "lupyHideTyping";
    public static final String KEY_HIDE_READ = "lupyHideRead";
    public static final String KEY_HIDE_STORY_VIEWS = "lupyHideStoryViews";
    public static final String KEY_ANTI_DELETE = "lupyAntiDelete";
    public static final String KEY_EDIT_HISTORY = "lupyEditHistory";
    public static final String KEY_HIDE_SPONSORED = "lupyHideSponsored";
    // Turbo-style extras, all default off
    public static final String KEY_ANTI_DELETE_PRIVATE_GROUP = "lupyAntiDeletePrivateGroup";
    public static final String KEY_ANTI_DELETE_CHANNEL = "lupyAntiDeleteChannel";
    public static final String KEY_DOWNLOAD_BOOST = "lupyDownloadBoost";
    public static final String KEY_UPLOAD_BOOST = "lupyUploadBoost";
    public static final String KEY_LOCAL_PREMIUM = "lupyLocalPremium";
    public static final String KEY_UNLIMITED_PINNED = "lupyUnlimitedPinned";
    public static final String KEY_GHOST_INDICATOR = "lupyGhostIndicator";
    public static final String KEY_READ_ON_INTERACT = "lupyReadOnInteract";
    public static final String KEY_SEND_WITHOUT_SOUND = "lupySendWithoutSound";
    public static final String KEY_TRANSLATE_BUTTON = "lupyTranslateButton";
    public static final String KEY_VOICE_TO_TEXT = "lupyVoiceToText";
    // Premium Elements (Turbo parity): show/hide premium UI, default ON like Turbo
    public static final String KEY_PE_EMOJI_STATUS = "lupyPeEmojiStatus";
    public static final String KEY_PE_EMOJI_REPLIES = "lupyPeEmojiReplies";
    public static final String KEY_PE_CUSTOM_COLOR = "lupyPeCustomColor";
    public static final String KEY_PE_CUSTOM_WALLPAPER = "lupyPeCustomWallpaper";
    public static final String KEY_PE_VIDEO_AVATAR = "lupyPeVideoAvatar";
    public static final String KEY_PE_STAR_REACTIONS = "lupyPeStarReactions";
    public static final String KEY_PE_STICKER_EFFECTS = "lupyPeStickerEffects";
    public static final String KEY_PE_BOOSTS = "lupyPeBoosts";

    private static final String KEY_DELETED_IDS = "lupyDeletedIds";
    private static final String KEY_EDIT_LOG = "lupyEditLog";
    private static final int MAX_EDIT_LOG_CHARS = 200_000;
    private static final int MAX_DELETED_IDS = 5_000;

    private static final java.util.Set<Long> interactedDialogs =
            java.util.Collections.synchronizedSet(new HashSet<>());

    private LupyGhost() {
    }

    /** Read-on-interact: sending in a dialog allows its read receipts again. */
    public static void noteInteract(long dialogId) {
        if (dialogId != 0) {
            interactedDialogs.add(dialogId);
        }
    }

    public static boolean hideReadFor(long dialogId) {
        return hideRead() && !(readOnInteract() && interactedDialogs.contains(dialogId));
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", android.content.Context.MODE_PRIVATE);
    }

    private static boolean get(String key) {
        try {
            return prefs().getBoolean(key, false);
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean hideOnline() {
        return get(KEY_HIDE_ONLINE);
    }

    public static boolean hideTyping() {
        return get(KEY_HIDE_TYPING);
    }

    public static boolean hideRead() {
        return get(KEY_HIDE_READ);
    }

    public static boolean hideStoryViews() {
        return get(KEY_HIDE_STORY_VIEWS);
    }

    public static boolean antiDelete() {
        return get(KEY_ANTI_DELETE);
    }

    public static boolean editHistory() {
        return get(KEY_EDIT_HISTORY);
    }

    public static boolean hideSponsored() {
        return get(KEY_HIDE_SPONSORED);
    }

    /** Category sub-toggles default on, but only act while master anti-delete is on. */
    public static boolean antiDeletePrivateGroup() {
        try { return prefs().getBoolean(KEY_ANTI_DELETE_PRIVATE_GROUP, true); } catch (Throwable e) { return true; }
    }
    public static boolean antiDeleteChannel() {
        try { return prefs().getBoolean(KEY_ANTI_DELETE_CHANNEL, true); } catch (Throwable e) { return true; }
    }
    public static boolean downloadBoost() { return get(KEY_DOWNLOAD_BOOST); }
    public static boolean uploadBoost() { return get(KEY_UPLOAD_BOOST); }
    /** Local premium look only: unlocks client UI, never server Premium. */
    public static boolean localPremium() { return get(KEY_LOCAL_PREMIUM); }
    public static boolean unlimitedPinned() { return get(KEY_UNLIMITED_PINNED); }
    public static boolean ghostIndicator() { return get(KEY_GHOST_INDICATOR); }
    public static boolean readOnInteract() { return get(KEY_READ_ON_INTERACT); }
    public static boolean sendWithoutSound() { return get(KEY_SEND_WITHOUT_SOUND); }
    public static boolean translateButton() { return get(KEY_TRANSLATE_BUTTON); }
    public static boolean voiceToText() { return get(KEY_VOICE_TO_TEXT); }
    private static boolean getDefaultTrue(String key) {
        try { return prefs().getBoolean(key, true); } catch (Throwable e) { return true; }
    }
    public static boolean peEmojiStatus() { return getDefaultTrue(KEY_PE_EMOJI_STATUS); }
    public static boolean peEmojiReplies() { return getDefaultTrue(KEY_PE_EMOJI_REPLIES); }
    public static boolean peCustomColor() { return getDefaultTrue(KEY_PE_CUSTOM_COLOR); }
    public static boolean peCustomWallpaper() { return getDefaultTrue(KEY_PE_CUSTOM_WALLPAPER); }
    public static boolean peVideoAvatar() { return getDefaultTrue(KEY_PE_VIDEO_AVATAR); }
    public static boolean peStarReactions() { return getDefaultTrue(KEY_PE_STAR_REACTIONS); }
    public static boolean peStickerEffects() { return getDefaultTrue(KEY_PE_STICKER_EFFECTS); }
    public static boolean peBoosts() { return getDefaultTrue(KEY_PE_BOOSTS); }

    public static int ghostActiveCount() {
        int n = 0;
        if (hideOnline()) n++;
        if (hideTyping()) n++;
        if (hideRead()) n++;
        if (hideStoryViews()) n++;
        if (antiDelete()) n++;
        if (editHistory()) n++;
        if (hideSponsored()) n++;
        return n;
    }

    public static String editLog() {
        try { return prefs().getString(KEY_EDIT_LOG, ""); } catch (Throwable e) { return ""; }
    }

    public static int deletedCount() {
        try {
            Set<String> ids = prefs().getStringSet(KEY_DELETED_IDS, null);
            return ids == null ? 0 : ids.size();
        } catch (Throwable e) { return 0; }
    }

    /** Record message ids the server tried to delete so the UI can mark them later. */
    public static void recordDeleted(long dialogId, List<Integer> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }
        try {
            SharedPreferences p = prefs();
            Set<String> ids = new HashSet<>(p.getStringSet(KEY_DELETED_IDS, new HashSet<>()));
            for (Integer id : messageIds) {
                if (id != null) {
                    ids.add(dialogId + ":" + id);
                }
            }
            // Bound the record: an ever-growing StringSet bloats the prefs
            // file that every toggle read touches. Oldest marks are dropped.
            while (ids.size() > MAX_DELETED_IDS) {
                java.util.Iterator<String> it = ids.iterator();
                it.next();
                it.remove();
            }
            p.edit().putStringSet(KEY_DELETED_IDS, ids).apply();
        } catch (Exception ignored) {
        }
    }

    public static boolean wasDeleted(long dialogId, int messageId) {
        try {
            Set<String> ids = prefs().getStringSet(KEY_DELETED_IDS, null);
            return ids != null && ids.contains(dialogId + ":" + messageId);
        } catch (Throwable e) {
            return false;
        }
    }

    /** Keep the pre-edit text locally, newest first, capped in size. */
    public static void recordEdit(long dialogId, int messageId, String oldText, String newText) {
        if (oldText == null || oldText.isEmpty() || oldText.equals(newText)) {
            return;
        }
        try {
            SharedPreferences p = prefs();
            String entry = System.currentTimeMillis() + "\t" + dialogId + "\t" + messageId + "\t"
                    + oldText.replace("\n", " ") + "\n";
            String log = entry + p.getString(KEY_EDIT_LOG, "");
            if (log.length() > MAX_EDIT_LOG_CHARS) {
                log = log.substring(0, MAX_EDIT_LOG_CHARS);
            }
            p.edit().putString(KEY_EDIT_LOG, log).apply();
        } catch (Exception ignored) {
        }
    }
}
