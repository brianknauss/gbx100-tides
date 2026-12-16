package io.github.brianknauss.gbx100tides.provider

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards against committing error pages as fixtures (as happened in the first capture).
 * Real parsing tests come with the CO-OPS client.
 */
class FixtureSmokeTest {
    private val dir = File(System.getProperty("fixtures.dir") ?: error("fixtures.dir not set"))

    private fun read(name: String) = File(dir, name).readText()

    @Test
    fun predictionFixturesHavePredictions() {
        listOf("9413745_hilo.json", "9413450_hilo.json", "9413450_hourly.json").forEach {
            val text = read(it)
            assertTrue("$it is not JSON", text.trimStart().startsWith("{"))
            assertTrue("$it lacks predictions", text.contains("\"predictions\""))
            assertFalse("$it is an API error", text.contains("\"error\""))
        }
    }

    @Test
    fun metadataFixturesAreStationLists() {
        listOf("9413745_meta.json", "9413450_meta.json").forEach {
            val text = read(it)
            assertTrue("$it is not JSON", text.trimStart().startsWith("{"))
            assertTrue("$it lacks stations", text.contains("\"stations\""))
        }
    }
}
