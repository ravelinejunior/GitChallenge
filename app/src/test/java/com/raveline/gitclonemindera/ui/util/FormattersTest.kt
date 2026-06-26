package com.raveline.gitclonemindera.ui.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class FormattersTest {

    @Test
    fun `compact count keeps small numbers as-is`() {
        // Given/When/Then
        assertThat(0.toCompactCount()).isEqualTo("0")
        assertThat(999.toCompactCount()).isEqualTo("999")
    }

    @Test
    fun `compact count abbreviates thousands and millions`() {
        // Given/When/Then
        assertThat(1_000.toCompactCount()).isEqualTo("1k")
        assertThat(1_500.toCompactCount()).isEqualTo("1.5k")
        assertThat(12_345.toCompactCount()).isEqualTo("12.3k")
        assertThat(1_000_000.toCompactCount()).isEqualTo("1M")
        assertThat(2_500_000.toCompactCount()).isEqualTo("2.5M")
    }

    @Test
    fun `relative label falls back to dash when null`() {
        // Given
        val instant: Instant? = null

        // When
        val result = instant.toRelativeUpdatedLabel()

        // Then
        assertThat(result).isEqualTo("—")
    }

    @Test
    fun `relative label formats elapsed time buckets`() {
        // Given
        val now = Instant.parse("2026-06-22T12:00:00Z")

        // When/Then
        assertThat(now.toRelativeUpdatedLabel(now)).isEqualTo("just now")
        assertThat(now.minus(5, ChronoUnit.MINUTES).toRelativeUpdatedLabel(now)).isEqualTo("5m ago")
        assertThat(now.minus(3, ChronoUnit.HOURS).toRelativeUpdatedLabel(now)).isEqualTo("3h ago")
        assertThat(now.minus(2, ChronoUnit.DAYS).toRelativeUpdatedLabel(now)).isEqualTo("2d ago")
    }

    @Test
    fun `relative label covers month and year buckets`() {
        // Given
        val now = Instant.parse("2026-06-22T12:00:00Z")

        // When/Then
        assertThat(now.minus(45, ChronoUnit.DAYS).toRelativeUpdatedLabel(now)).isEqualTo("1mo ago")
        assertThat(now.minus(400, ChronoUnit.DAYS).toRelativeUpdatedLabel(now)).isEqualTo("1y ago")
    }

    @Test
    fun `relative label clamps future timestamps to just now`() {
        // Given
        val now = Instant.parse("2026-06-22T12:00:00Z")

        // When
        val result = now.plus(10, ChronoUnit.MINUTES).toRelativeUpdatedLabel(now)

        // Then
        assertThat(result).isEqualTo("just now")
    }
}
