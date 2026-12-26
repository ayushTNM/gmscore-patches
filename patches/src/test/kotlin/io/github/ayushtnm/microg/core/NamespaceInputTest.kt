package io.github.ayushtnm.microg.core

import app.morphe.patcher.patch.OptionException
import io.github.ayushtnm.microg.dex.CodeSites
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The namespace against a literal table written from the contract, independent of how Namespace
 * builds its targets.
 */
class NamespaceInputTest {
    private val authorities =
        mapOf(
            "com.google.android.gsf.gservices" to "app.morphe.android.gsf.gservices",
            "com.google.settings" to "app.morphe.settings",
            "subscribedfeeds" to "app.morphe.android.gsf.subscribedfeeds",
            "com.google.android.gms.fileprovider" to "app.morphe.android.gms.fileprovider",
            "com.google.android.gms.auth.accounts" to "app.morphe.android.gms.auth.accounts",
            "com.google.android.gms.chimera" to "app.morphe.android.gms.chimera",
            "com.google.android.gms.fonts" to "app.morphe.android.gms.fonts",
            "com.google.android.gms.phenotype" to "app.morphe.android.gms.phenotype",
            "com.google.android.gms.microg.location.export" to "app.morphe.android.gms.microg.location.export",
            "com.google.android.gms.microg.profile" to "app.morphe.android.gms.microg.profile",
            "com.google.android.gms.microg.exposure.export" to "app.morphe.android.gms.microg.exposure.export",
            "com.google.android.gms.microg.settings" to "app.morphe.android.gms.microg.settings",
            "com.google.android.gms.androidx-startup" to "app.morphe.android.gms.androidx-startup",
        )

    private val permissions =
        mapOf(
            "com.google.android.providers.gsf.permission.READ_GSERVICES" to "app.morphe.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.android.c2dm.permission.RECEIVE" to "app.morphe.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND" to "app.morphe.android.c2dm.permission.SEND",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE" to "app.morphe.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely" to
                "app.morphe.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION" to "app.morphe.android.gms.permission.ACTIVITY_RECOGNITION",
            "com.google.android.gms.permission.AD_ID" to "app.morphe.android.gms.permission.AD_ID",
            "com.google.android.gms.permission.AD_ID_NOTIFICATION" to "app.morphe.android.gms.permission.AD_ID_NOTIFICATION",
            "com.google.android.gms.auth.api.phone.permission.SEND" to "app.morphe.android.gms.auth.api.phone.permission.SEND",
            "org.microg.gms.STATUS_BROADCAST" to "app.morphe.gms.STATUS_BROADCAST",
            "org.microg.gms.EXTENDED_ACCESS" to "app.morphe.gms.EXTENDED_ACCESS",
            "org.microg.gms.PROVISION" to "app.morphe.gms.PROVISION",
            "com.google.android.gms.permission.CAR_SPEED" to "app.morphe.android.gms.permission.CAR_SPEED",
            "com.google.android.gms.permission.CAR_FUEL" to "app.morphe.android.gms.permission.CAR_FUEL",
            "com.google.android.gms.permission.CAR_MILEAGE" to "app.morphe.android.gms.permission.CAR_MILEAGE",
            "com.google.android.gms.permission.CAR_VENDOR_EXTENSION" to "app.morphe.android.gms.permission.CAR_VENDOR_EXTENSION",
            "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE" to
                "app.morphe.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE" to "app.morphe.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
            "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK" to
                "app.morphe.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            "com.google.android.gms.permission.READ_SETTINGS" to "app.morphe.android.gms.permission.READ_SETTINGS",
            "com.google.android.gms.permission.WRITE_SETTINGS" to "app.morphe.android.gms.permission.WRITE_SETTINGS",
            "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                "app.morphe.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )

    @Test
    fun `the constants are the contract names`() {
        assertEquals("app.morphe", Namespace.BASE)
        assertEquals("app.morphe.android.gms", Namespace.PACKAGE)
        assertEquals("app.morphe.work", Namespace.WORK)
        assertEquals("app.morphe.unstable", Namespace.UNSTABLE)
        assertEquals("app.morphe.android.googleapps.permission.GOOGLE_AUTH", Namespace.TREE)
        assertEquals("app.morphe.android.gsf.gservices", Namespace.GSERVICES)
    }

    @Test
    fun `every map has exactly the contract keys and targets`() {
        assertEquals(mapOf("com.google.android.gms" to "app.morphe.android.gms"), Namespace.packages)
        assertEquals(mapOf("com.google" to "app.morphe", "com.google.work" to "app.morphe.work"), Namespace.accounts)
        assertEquals(authorities, Namespace.authorities)
        assertEquals(13, Namespace.authorities.size)
        assertEquals(permissions, Namespace.permissions)
        assertEquals(25, Namespace.permissions.size)
        assertEquals(
            mapOf("com.google.android.gms.permission.CAR_INFORMATION" to "app.morphe.android.gms.permission.CAR_INFORMATION"),
            Namespace.groups,
        )
        assertEquals(
            mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH"),
            Namespace.trees,
        )
        assertEquals(mapOf("com.google.android.gms.unstable" to "app.morphe.unstable"), Namespace.processes)
        assertEquals(mapOf("com.google.android.gms" to "app.morphe.android.gms"), Namespace.libraries)
    }

    @Test
    fun `dexTargets is the union with the tree base, the gservices URIs and the conditional self aliases`() {
        val expected =
            mapOf("com.google.android.gms" to "app.morphe.android.gms") +
                mapOf("com.google" to "app.morphe", "com.google.work" to "app.morphe.work") +
                authorities +
                permissions +
                mapOf("com.google.android.gms.permission.CAR_INFORMATION" to "app.morphe.android.gms.permission.CAR_INFORMATION") +
                mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH") +
                mapOf("com.google.android.gms.unstable" to "app.morphe.unstable") +
                mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH." to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.") +
                mapOf("com.google." to "app.morphe.") +
                mapOf(
                    "content://com.google.android.gsf.gservices" to "content://app.morphe.android.gsf.gservices",
                    "content://com.google.android.gsf.gservices/" to "content://app.morphe.android.gsf.gservices/",
                    "content://com.google.android.gsf.gservices/main" to "content://app.morphe.android.gsf.gservices/main",
                    "content://com.google.android.gsf.gservices/override" to "content://app.morphe.android.gsf.gservices/override",
                ) +
                mapOf("com.google.android.gsf" to "app.morphe.android.gms", "org.microg.gms" to "app.morphe.android.gms")
        assertEquals(expected, Namespace.dexTargets)
        // 1 package (also the library) + 2 accounts + 13 + 25 + 1 + 1 + 1 + tree base + account-type prefix + 4 URIs + 2 aliases.
        assertEquals(52, Namespace.dexTargets.size)
        assertEquals("app.morphe.", Namespace.dexTargets.getValue("com.google."))
        assertEquals("app.morphe.gms.EXTENDED_ACCESS", Namespace.dexTargets.getValue("org.microg.gms.EXTENDED_ACCESS"))
    }

    @Test
    fun `the other name changes every target and nothing else, and a third name is refused`() {
        val morphe = Namespace.dexTargets
        val rows = ResourceRows.manifest.map { it.toString() }
        val sites = CodeSites.SITES.map { it.toString() }
        try {
            companionName.value = "app.revanced"
            assertEquals(morphe.mapValues { it.value.replace("app.morphe", "app.revanced") }, Namespace.dexTargets)
            assertEquals(rows.map { it.replace("app.morphe", "app.revanced") }, ResourceRows.manifest.map { it.toString() })
            assertEquals(sites.map { it.replace("app.morphe", "app.revanced") }, CodeSites.SITES.map { it.toString() })
            assertThrows(OptionException::class.java) { companionName.value = "app.example" }
        } finally {
            companionName.reset()
        }
        assertEquals(morphe, Namespace.dexTargets)
    }

    @Test
    fun `the maps cannot be changed`() {
        listOf(
            Namespace.packages,
            Namespace.accounts,
            Namespace.authorities,
            Namespace.permissions,
            Namespace.groups,
            Namespace.trees,
            Namespace.processes,
            Namespace.libraries,
            Namespace.dexTargets,
        ).forEach { map ->
            @Suppress("UNCHECKED_CAST")
            assertThrows(UnsupportedOperationException::class.java) { (map as MutableMap<String, String>)["x"] = "y" }
        }
    }

    @Test
    fun `a duplicate source key fails construction`() {
        assertThrows(IllegalArgumentException::class.java) { frozenMap(listOf("a" to "b", "a" to "b")) }
        assertThrows(IllegalArgumentException::class.java) { frozenList("a", "a") }
    }

    @Test
    fun `a map has no fallback for an unknown key`() {
        assertThrows(NoSuchElementException::class.java) { Namespace.authorities.getValue("com.google.android.gms.unknown") }
    }
}
