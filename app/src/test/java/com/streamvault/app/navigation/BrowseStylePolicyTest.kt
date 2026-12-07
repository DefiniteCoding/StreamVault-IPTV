package com.streamvault.app.navigation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BrowseStylePolicyTest {
    private val player = AppRoutePatterns.PLAYER
    private val home = AppRoutePatterns.HOME
    private val settings = AppRoutePatterns.SETTINGS

    @Test
    fun browseScreensUseTheBrowseStyle() {
        assertThat(browseStyleEnabled(home, listOf(home))).isTrue()
        assertThat(browseStyleEnabled(null, emptyList())).isTrue()
    }

    @Test
    fun playerKeepsTheBrowseStyleWhileTheScreenBeforeItIsStillVisible() {
        assertThat(browseStyleEnabled(player, listOf(home, player))).isTrue()
    }

    @Test
    fun playerDropsTheBrowseStyleOnceItIsTheOnlyVisibleScreen() {
        assertThat(browseStyleEnabled(player, listOf(player))).isFalse()
        assertThat(browseStyleEnabled(player, emptyList())).isFalse()
    }

    @Test
    fun leavingThePlayerUsesTheBrowseStyleAtOnce() {
        assertThat(browseStyleEnabled(home, listOf(player, home))).isTrue()
    }

    @Test
    fun settingsAndParentalGroupsStayLegacyEvenWhileABrowseScreenIsVisible() {
        assertThat(browseStyleEnabled(settings, listOf(home, settings))).isFalse()
        assertThat(browseStyleEnabled("parental_control_groups/1", listOf(home, "parental_control_groups/1"))).isFalse()
    }

    @Test
    fun playerOverSettingsDoesNotCountSettingsAsABrowseScreen() {
        assertThat(browseStyleEnabled(player, listOf(settings, player))).isFalse()
    }
}
