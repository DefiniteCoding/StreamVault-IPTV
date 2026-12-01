package com.streamvault.core.ui.design

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ScrollToTopDecisionTest {

    @Test
    fun `animates when the first item is still the first visible one`() {
        assertThat(shouldJumpToTop(firstVisibleItemIndex = 0)).isFalse()
    }

    @Test
    fun `jumps as soon as the first item has scrolled out of view`() {
        assertThat(shouldJumpToTop(firstVisibleItemIndex = 1)).isTrue()
        assertThat(shouldJumpToTop(firstVisibleItemIndex = 40)).isTrue()
    }
}
