package com.mouzamappro.core.designsystem.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MultiSelectHelperTest {

    @Test
    fun `mergeLabels caches labels across paginated option changes`() {
        val page1 = listOf(
            MultiSelectOption(value = "dhaka", label = "ঢাকা"),
            MultiSelectOption(value = "rajshahi", label = "রাজশাহী"),
        )
        val cacheAfterPage1 = MultiSelectHelper.mergeLabels(emptyMap(), page1)

        val page2 = listOf(
            MultiSelectOption(value = "khulna", label = "খুলনা"),
        )
        val cacheAfterPage2 = MultiSelectHelper.mergeLabels(cacheAfterPage1, page2)

        assertThat(MultiSelectHelper.resolveLabel("dhaka", page2, cacheAfterPage2)).isEqualTo("ঢাকা")
        assertThat(MultiSelectHelper.resolveLabel("khulna", page2, cacheAfterPage2)).isEqualTo("খুলনা")
        assertThat(MultiSelectHelper.resolveLabel("unknown", page2, cacheAfterPage2)).isEqualTo("unknown")
    }

    @Test
    fun `toggleSelection adds unselected value and removes selected value`() {
        val initial = listOf("a", "b")
        assertThat(MultiSelectHelper.toggleSelection(initial, "c")).containsExactly("a", "b", "c").inOrder()
        assertThat(MultiSelectHelper.toggleSelection(initial, "a")).containsExactly("b")
    }
}
