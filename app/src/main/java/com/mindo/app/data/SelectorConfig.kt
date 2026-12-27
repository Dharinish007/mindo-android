package com.mindo.app.data

/**
 * Centralized package & view-ID selector registry.
 * Keeping every third-party UI heuristic here makes future updates a single-file fix
 * whenever YouTube, Instagram, or TikTok renames internal layout IDs.
 */
object SelectorConfig {
    const val PKG_YOUTUBE = "com.google.android.youtube"
    const val PKG_INSTAGRAM = "com.instagram.android"
    val PKGS_TIKTOK = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")

    val ALL_TRACKED_PACKAGES: Set<String> = setOf(PKG_YOUTUBE, PKG_INSTAGRAM) + PKGS_TIKTOK

    // YouTube Shorts indicators (checked BEFORE long-form player IDs)
    val YT_SHORTS_VIEW_IDS = listOf(
        "reel_recycler",
        "reel_player_page_container",
        "reel_watch_fragment",
        "shorts_container",
        "reel_progress_bar",
        "reel_dyn_share_button",
        "reel_dyn_like_button",
    )

    // YouTube regular long-format video indicators
    val YT_LONG_VIEW_IDS = listOf(
        "watch_player",
        "player_fragment_container",
        "watch_while_time_bar",
        "player_view",
        "player_control_play_pause_replay_button",
        "floaty_bar_controls_view",
    )

    // Instagram Reels indicators (DMs & Feed remain unblocked — DM-safe by design!)
    val IG_REELS_VIEW_IDS = listOf(
        "clips_viewer_view_pager",
        "clips_viewer_container",
        "clips_video_container",
        "clips_media_info_component",
        "clips_like_button",
        "clips_comment_button",
        "clips_audio_attribution",
    )

    // Screens where Instagram should NEVER be treated as Reels (keeps DMs safe)
    val IG_SAFE_VIEW_IDS = listOf(
        "direct_inbox",
        "direct_thread",
        "message_list",
        "row_thread_composer",
    )
}
