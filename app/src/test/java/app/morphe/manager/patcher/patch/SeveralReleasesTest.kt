/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package app.morphe.manager.patcher.patch

import app.morphe.manager.domain.bundles.BundledAppTarget
import app.morphe.manager.domain.bundles.patchableAt
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.SupportedAbi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SeveralReleasesTest {
    // Two releases of 2.0, as a bundle declares them
    private val targets = listOf(
        AppTarget(version = "2.0", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 202, SupportedAbi.X86_64 to 212)),
        AppTarget(version = "2.0", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 201)),
        AppTarget(version = "1.0", versionCode = 100),
        AppTarget(version = "0.9"),
    )

    @Test
    fun `every release of a version is an allowed build`() {
        assertEquals<Map<String, Set<Int>>?>(mapOf("2.0" to setOf(202, 212, 201), "1.0" to setOf(100)), targets.buildCodesByVersion())
    }

    @Test
    fun `a version with a release that names no build takes any`() {
        val anyBuild = listOf(AppTarget(version = "2.0", versionCode = 201), AppTarget(version = "2.0"))
        assertNull(anyBuild.buildCodesByVersion())
    }

    @Test
    fun `each ABI is offered its newest release`() {
        val codes = targets.abiBuildCodesByVersion()!!
        assertEquals<Map<SupportedAbi, Int>?>(mapOf(SupportedAbi.ARM64_V8A to 202, SupportedAbi.X86_64 to 212), codes["2.0"])
        assertEquals<Map<SupportedAbi, Int>?>(SupportedAbi.entries.associateWith { 100 }, codes["1.0"])
        assertNull(codes["0.9"])
    }

    @Test
    fun `an older release stays patchable`() {
        val version = BundledAppTarget(
            target = AppTarget(version = "2.0", versionCodes = targets.abiBuildCodesByVersion()!!["2.0"]),
            bundleUid = 0,
            bundleName = "Test",
            buildCodes = targets.buildCodesByVersion()!!["2.0"],
        )
        assertTrue(listOf(version).patchableAt("2.0", 201))
        assertTrue(listOf(version).patchableAt("2.0", 202))
        assertFalse(listOf(version).patchableAt("2.0", 200))
        assertFalse(listOf(version).patchableAt("1.0", 201))
    }
}
