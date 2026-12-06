package com.streamvault.app.navigation

import com.streamvault.core.navigation.AppDestination
import com.streamvault.domain.model.CatalogLayout
import com.streamvault.domain.model.ContentType

internal fun resolveCatalogDestination(
    layout: CatalogLayout?,
    requested: AppDestination,
    lastSplitCatalogType: ContentType,
    splitPreferenceReady: Boolean
): AppDestination = when {
    layout != CatalogLayout.SPLIT && requested in setOf(AppDestination.Movies, AppDestination.Series) ->
        AppDestination.Vod
    layout == CatalogLayout.SPLIT && requested == AppDestination.Vod && splitPreferenceReady ->
        if (lastSplitCatalogType == ContentType.SERIES) AppDestination.Series else AppDestination.Movies
    else -> requested
}

private fun drawsLegacyStyle(route: String?): Boolean {
    val value = route.orEmpty()
    return value.startsWith(AppRoutePatterns.SETTINGS) ||
        value.startsWith("parental_control_groups") ||
        value == AppRoutePatterns.PLAYER
}

/**
 * Whether the browse style applies. It is one flag for the whole NavHost, and the route becomes the player the
 * moment navigation starts, while the screen being left is still drawn for its exit fade. Switching the style off
 * then restyles that screen for a few frames (buttons turn into pills, focus rings drop). So the player route
 * keeps the browse style until no browse screen is visible any more.
 *
 * Settings and parental control groups are not covered: their entering screen is the one on show, so delaying
 * the switch would restyle the screen the user is looking at, which is worse than a flash on the one leaving.
 */
internal fun browseStyleEnabled(currentRoute: String?, visibleRoutes: List<String?>): Boolean {
    if (!drawsLegacyStyle(currentRoute)) return true
    return currentRoute == AppRoutePatterns.PLAYER &&
        visibleRoutes.any { it != AppRoutePatterns.PLAYER && !drawsLegacyStyle(it) }
}
