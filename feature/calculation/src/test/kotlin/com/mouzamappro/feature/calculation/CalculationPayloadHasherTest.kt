package com.mouzamappro.feature.calculation

import com.google.common.truth.Truth.assertThat
import com.mouzamappro.feature.calculation.domain.CalculationPayloadHasher
import com.mouzamappro.feature.calculation.domain.CreateCalculationInput
import com.mouzamappro.feature.calculation.domain.PlotInput
import com.mouzamappro.feature.calculation.domain.PlotPoint
import org.junit.Test
import java.security.MessageDigest

class CalculationPayloadHasherTest {

    private fun sampleInput(
        name: String = "দাগ ১০১",
        mapName: String? = null,
        scalePxPerUnit: Double? = null,
        imageWidth: Int? = null,
        imageHeight: Int? = null,
        shotok: Double = 2.5,
    ) = CreateCalculationInput(
        name = name,
        mapName = mapName,
        scaleType = "link",
        scalePxPerUnit = scalePxPerUnit,
        imageWidth = imageWidth,
        imageHeight = imageHeight,
        plots = listOf(
            PlotInput(
                plotNumber = "101",
                points = listOf(
                    PlotPoint(0.0, 0.0),
                    PlotPoint(100.0, 0.0),
                    PlotPoint(100.0, 50.5),
                ),
                areaSqLink = 2500.0,
                areaShotok = shotok,
                areaKatha = 1.515,
            ),
        ),
        clientMutationId = "ignored-in-hash-1",
    )

    @Test
    fun `canonicalJson matches backend key ordering and explicit nulls with JS number parity`() {
        val canonical = CalculationPayloadHasher.canonicalJson(sampleInput())

        assertThat(canonical).isEqualTo(
            """{"name":"দাগ ১০১","mapName":null,"scaleType":"link","scalePxPerUnit":null,"imageWidth":null,"imageHeight":null,"plots":[{"plotNumber":"101","points":[{"x":0,"y":0},{"x":100,"y":0},{"x":100,"y":50.5}],"areaSqLink":2500,"areaShotok":2.5,"areaKatha":1.515}]}""",
        )

        val expectedSha = MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        assertThat(CalculationPayloadHasher.hash(sampleInput())).isEqualTo(expectedSha)
        assertThat(expectedSha).hasLength(64)
    }

    @Test
    fun `hash is deterministic regardless of clientMutationId`() {
        val first = sampleInput().copy(clientMutationId = "mut-1")
        val second = sampleInput().copy(clientMutationId = "mut-2")

        assertThat(CalculationPayloadHasher.hash(first))
            .isEqualTo(CalculationPayloadHasher.hash(second))
    }

    @Test
    fun `hash changes when nullable metadata or plot area changes`() {
        val baseHash = CalculationPayloadHasher.hash(sampleInput())
        val withMapHash = CalculationPayloadHasher.hash(sampleInput(mapName = "mouza.png"))
        val withWidthHash = CalculationPayloadHasher.hash(sampleInput(imageWidth = 1200))
        val withPlotDiffHash = CalculationPayloadHasher.hash(sampleInput(shotok = 2.75))

        assertThat(withMapHash).isNotEqualTo(baseHash)
        assertThat(withWidthHash).isNotEqualTo(baseHash)
        assertThat(withPlotDiffHash).isNotEqualTo(baseHash)
    }
}
