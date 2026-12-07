package com.mouzamappro.core.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CoreCommonSmokeTest {
    @Test
    fun appNameBn_matchesExpectedBengaliTitle() {
        assertThat(CoreCommonInfo.APP_NAME_BN).isEqualTo("মৌজা ম্যাপ প্রো")
    }
}
