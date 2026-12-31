package com.zykrave.kikaispec.core.brand

import com.zykrave.kikaispec.BuildConfig

/**
 * Centralized branding configuration for KikaiSpec.
 * Updating app name, organization, repository link, or license here propagates
 * throughout the About screen, CSV exports, and documentation references.
 *
 * To replace the launcher icon later in Android Studio:
 * - Replace `app/src/main/res/drawable/ic_kikaispec_logo.png` (in-app logo)
 * - Replace `app/src/main/res/drawable/ic_kikaispec_fg.png` (adaptive foreground)
 * - Replace `app/src/main/res/mipmap-<density>/ic_launcher.png` & `ic_launcher_round.png`
 * - Update background hex in `app/src/main/res/drawable/ic_launcher_background.xml`
 */
object AppBranding {
    const val APP_NAME = "KikaiSpec"
    const val DEVELOPER = "ZykRave"
    const val APPLICATION_ID = "com.zykrave.app"
    const val LICENSE_NAME = "GNU General Public License v3.0"
    const val LICENSE_SHORT = "GPL-3.0"
    const val GITHUB_URL = "https://github.com/zykrave/kikaispec"
    const val GITHUB_PROFILE_URL = "https://github.com/Zykrave"
    const val TELEGRAM_WALLPAPER_URL = "https://t.me/Pixel_Purity"
    const val DISCORD_COMMUNITY_URL = "https://discord.gg/nRMsPqwfES"
    const val TELEGRAM_COMMUNITY_URL = "https://t.me/Zykrave_omniverse"
    const val PATREON_URL = "https://www.patreon.com/Zykrave/membership"
    const val FEEDBACK_FORM_URL = "https://forms.gle/Cb4SpjUZ7oD1K1Xg7"
    const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    const val SHIZUKU_GITHUB_URL = "https://github.com/RikkaApps/Shizuku"

    val versionName: String
        get() = BuildConfig.VERSION_NAME

    val versionCode: Int
        get() = BuildConfig.VERSION_CODE
}
