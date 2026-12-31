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
    const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    const val SHIZUKU_GITHUB_URL = "https://github.com/RikkaApps/Shizuku"

    val versionName: String
        get() = BuildConfig.VERSION_NAME

    val versionCode: Int
        get() = BuildConfig.VERSION_CODE
}
