package com.monetcarlos.monetsu.manager;

import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class SettingsDefaultsPolicyTest {
    @Test public void allowlistMatchesExplicitFactoryDefaultsScope() {
        Set<String> expected = Set.of(
                "night_mode", "language", "accent_color_hex", "track_color_hex", "slider_color_hex", "switch_color_hex", "classic_header", "glasmio_back_animation",
                "glass_diffusion", "reduce_transparency", "bold_text", "always_expand_dock",
                "hidden_dock_tabs", "predictive_back", "shake_for_guide", "service_subject_gender",
                "glass_hdr_highlights", "hdr_option_backgrounds", "hdr_sliders",
                "hdr_button_brightness", "hdr_header_brightness", "hdr_header_edge_brightness",
                "hdr_slider_brightness", "hdr_dock_brightness", "show_fps", "hide_from_recents",
                "refresh_status_on_resume", "keep_screen_on_during_startup", "check_updates_automatically", "disable_update_detection",
                "update_channel", "termux_default_rish_uid_2000", "wireless_start_with_root", "tcp_auto_enable_after_wireless_start", "root_adb_fallback", "smart_foreground_reconnect", "smart_reconnect_wait_wifi", "caesar_mode", "lsposed_startup_enabled",
                "legacy_rish_keepalive", "pair_numeric_keyboard", "pair_prefer_manual", "startup_boot_mode", "restore_wireless_debugging");
        assertEquals(expected, Set.copyOf(SettingsDefaultsPolicy.removalKeys()));
        assertEquals(expected.size(), SettingsDefaultsPolicy.removalKeys().size());
    }

    @Test public void resetPreservesAuthorityAndRuntimeMetadata() {
        Map<String, Object> protectedData = new HashMap<>();
        for (String key : Set.of(
                "adbkey", "wireless_pairing_confirmed", "legacy_tcp_authorized", "mode",
                "startup_last_boot_job", "startup_last_connected_boot", "startup_foreground_attempt_boot",
                "startup_boot_attempt_count", "service_manually_stopped_on_boot", "last_usb_debugging_boot",
                "disable_usb_debugging_at_boot", "enable_usb_on_manual_start", "disable_usb_debugging_after_start",
                "root_drop_to_shell", "recover_on_disconnect", "guard_service_process", "offline_start_enabled",
                "wireless_port", "tcp_config_port", "tcp_requested_port", "tcp_owned", "tcp_verified",
                "tcp_last_authenticated_port", "assist_wireless_pairing", "setup_completed_for_update",
                "first_opened_at", "first_use_help_seen_v1", "runtime_logging_enabled",
                "launcher_icon_style", "pending_launcher_icon_pin", "glass_compatibility", "glass_last_probe",
                "start_on_boot", "android_permission_granted", "app_authorizations", "identity_protection",
                "saved_commands", "plugin_settings", "unknown_future_setting")) {
            protectedData.put(key, "keep-" + key);
        }
        Map<String, Object> prefs = new HashMap<>(protectedData);
        SettingsDefaultsPolicy.removalKeys().forEach(key -> prefs.put(key, "override-" + key));

        SettingsDefaultsPolicy.removeDefaults(prefs::remove);
        assertEquals(protectedData, prefs);
        // Repeated resets are safe and never affect other settings.
        SettingsDefaultsPolicy.removeDefaults(prefs::remove);
        assertEquals(protectedData, prefs);
    }

    @Test public void bootDefaultsAreImplicitNotExtraAuthorization() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("startup_boot_mode", "TCP");
        prefs.put("restore_wireless_debugging", false);
        prefs.put("mode", 0); // Last service was Root, not wireless.
        prefs.put("wireless_pairing_confirmed", true);
        prefs.put("disable_usb_debugging_at_boot", true);
        SettingsDefaultsPolicy.removeDefaults(prefs::remove);
        assertFalse(prefs.containsKey("startup_boot_mode"));
        assertFalse(prefs.containsKey("restore_wireless_debugging"));
        assertEquals(0, prefs.get("mode"));
        assertEquals(true, prefs.get("wireless_pairing_confirmed"));
        assertEquals(true, prefs.get("disable_usb_debugging_at_boot"));
    }
}
