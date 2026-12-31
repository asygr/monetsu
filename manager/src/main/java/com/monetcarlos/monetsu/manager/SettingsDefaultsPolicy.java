package com.monetcarlos.monetsu.manager;

import java.util.List;
import java.util.function.Consumer;

/**
 * Explicit preference-only factory defaults. New keys must be deliberately
 * reviewed and added; never clear the shared preference file or match prefixes.
 */
final class SettingsDefaultsPolicy {
    private SettingsDefaultsPolicy() {}

    private static final List<String> REMOVALS = List.of(
            // Appearance and navigation; removing overrides uses the same
            // defaults as first use, rather than duplicating preference values.
            "night_mode",
            "language",
            "accent_color_hex",
            "track_color_hex", "slider_color_hex", "switch_color_hex", "classic_header", "glasmio_back_animation",
            "glass_diffusion",
            "reduce_transparency",
            "bold_text",
            "always_expand_dock",
            "hidden_dock_tabs",
            "predictive_back",
            "shake_for_guide",
            "service_subject_gender",
            "glass_hdr_highlights",
            "hdr_option_backgrounds",
            "hdr_sliders",
            "hdr_button_brightness",
            "hdr_header_brightness",
            "hdr_header_edge_brightness",
            "hdr_slider_brightness",
            "hdr_dock_brightness",
            "show_fps",
            "hide_from_recents",
            // User-facing general preferences only.
            "refresh_status_on_resume",
            "keep_screen_on_during_startup",
            "check_updates_automatically",
            "disable_update_detection",
            "update_channel",
            "termux_default_rish_uid_2000",
            "wireless_start_with_root",
            "tcp_auto_enable_after_wireless_start",
            "root_adb_fallback",
            "smart_foreground_reconnect",
            "smart_reconnect_wait_wifi",
            "caesar_mode",
            "lsposed_startup_enabled",
            "legacy_rish_keepalive",
            "pair_numeric_keyboard",
            "pair_prefer_manual",
            // Guarded implicit defaults. Do not store an explicit WIRELESS
            // selection, which is additional consent to override last launch mode.
            // Existing legacy receiver state and USB opt-outs remain untouched.
            "startup_boot_mode",
            "restore_wireless_debugging"
    );

    static List<String> removalKeys() { return REMOVALS; }

    static void removeDefaults(Consumer<String> removeKey) {
        REMOVALS.forEach(removeKey);
    }
}
