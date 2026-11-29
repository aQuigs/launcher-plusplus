package com.sqftware.orbitlauncher.domain

/** Whose icons apps wear in a theme that draws its own: the [Themed] ones, or the apps' [Own]. */
enum class AppIcons { Themed, Own }

typealias AppIconPicks = ThemePicks<AppIcons>

/** No choice of icons made in any theme, so each draws them its way. */
fun AppIconPicks(): AppIconPicks = ThemePicks({ AppIcons.entries })
