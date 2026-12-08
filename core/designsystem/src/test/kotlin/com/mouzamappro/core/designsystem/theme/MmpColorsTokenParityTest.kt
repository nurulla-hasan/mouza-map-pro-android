package com.mouzamappro.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MmpColorsTokenParityTest {

    @Test
    fun `light and dark brand and surface tokens match DESIGN_SYSTEM contract`() {
        assertThat(MmpLightColors.isDark).isFalse()
        assertThat(MmpLightColors.background).isEqualTo(Color(0xFFFEFCF9))
        assertThat(MmpLightColors.primary).isEqualTo(Color(0xFF008B5D))
        assertThat(MmpLightColors.clay).isEqualTo(Color(0xFFC26B49))
        assertThat(MmpLightColors.blueprint).isEqualTo(Color(0xFF0077C7))
        assertThat(MmpLightColors.border).isEqualTo(Color(0xFFE5E3DD))

        assertThat(MmpDarkColors.isDark).isTrue()
        assertThat(MmpDarkColors.background).isEqualTo(Color(0xFF111312))
        assertThat(MmpDarkColors.primary).isEqualTo(Color(0xFF29B67C))
        assertThat(MmpDarkColors.clay).isEqualTo(Color(0xFFE08764))
        assertThat(MmpDarkColors.blueprint).isEqualTo(Color(0xFF23B1F2))
        assertThat(MmpDarkColors.border).isEqualTo(Color(0xFF2B302D))
        assertThat(MmpDarkColors.input).isEqualTo(Color(0xFF333936))
    }

    @Test
    fun `print sheet tokens remain identical across light and dark modes`() {
        assertThat(MmpLightColors.sheetPaper).isEqualTo(Color(0xFFFFFFFF))
        assertThat(MmpLightColors.sheetPaper).isEqualTo(MmpDarkColors.sheetPaper)
        assertThat(MmpLightColors.sheetPlotStroke).isEqualTo(Color(0xFF00326C))
        assertThat(MmpLightColors.sheetPlotStroke).isEqualTo(MmpDarkColors.sheetPlotStroke)
        assertThat(MmpLightColors.sheetAccent).isEqualTo(Color(0xFF006035))
        assertThat(MmpLightColors.sheetAccent).isEqualTo(MmpDarkColors.sheetAccent)
    }
}
