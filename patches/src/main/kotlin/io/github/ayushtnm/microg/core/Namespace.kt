package io.github.ayushtnm.microg.core

import app.morphe.patcher.patch.stringOption
import java.util.Collections

/** The name of Morphe's own microG since Morphe Patches 2.8.0. The tables and inventories are written with it. */
private const val MORPHE = "app.morphe"

/** The name ReVanced uses, and Morphe Patches until 2.7.0. */
private const val REVANCED = "app.revanced"

/** The start of every name the companion takes. The apps look for one exact name, so only these two make sense. */
internal val companionName =
    stringOption(
        key = "companionName",
        default = MORPHE,
        values = mapOf("Morphe ($MORPHE)" to MORPHE, "ReVanced ($REVANCED)" to REVANCED),
        title = "Package name",
        description = "The name under which YouTube and YouTube Music look for microG. Morphe Patches 2.8.0 and later use $MORPHE. " +
            "Choose $REVANCED only for apps patched with Morphe Patches 2.7.0 or older.",
        required = true,
    ) { it == MORPHE || it == REVANCED }

/** [text] of a reviewed table, which is written with [MORPHE], under the chosen name. */
internal fun named(text: String): String = text.replace(MORPHE, Namespace.BASE)

/** The opposite of [named]. */
internal fun reviewed(text: String): String = text.replace(Namespace.BASE, MORPHE)

/**
 * The one namespace every owned identity of the patched app moves to: the chosen [companionName].
 *
 * Each map is indexed by the full original literal of the verified release (see [Release]) and
 * holds its target. Targets are built here from those frozen source keys, never by replacing prefixes in
 * data a patch encounters. A row of a patch selects a map and calls [Map.getValue]: there is no fallback.
 */
internal object Namespace {
    val BASE: String get() = companionName.value ?: MORPHE
    val PACKAGE: String get() = "$BASE.android.gms"
    val WORK: String get() = "$BASE.work"
    val UNSTABLE: String get() = "$BASE.unstable"
    val TREE: String get() = "$BASE.android.googleapps.permission.GOOGLE_AUTH"
    val GSERVICES: String get() = "$BASE.android.gsf.gservices"

    private const val GOOGLE = "com.google"
    private const val MICROG = "org.microg"

    /** The application ID. */
    val packages: Map<String, String> by PerVersion { frozenMap(listOf(Release.PACKAGE_NAME to PACKAGE)) }

    /** Account types: `com.google` and `com.google.work`. */
    val accounts: Map<String, String> by PerVersion { frozenMap(Release.ACCOUNT_TYPES.map { it to replaceLeading(it, GOOGLE) }) }

    /** Provider authorities. The bare `subscribedfeeds` authority takes the name clients expect. */
    val authorities: Map<String, String> by PerVersion {
        frozenMap(
            Release.AUTHORITIES.map { authority ->
                authority to
                    if (authority == Release.SUBSCRIBED_FEEDS_AUTHORITY) {
                        "$BASE.android.gsf.$authority"
                    } else {
                        replaceLeading(authority, GOOGLE)
                    }
            },
        )
    }

    /** Declared permissions. */
    val permissions: Map<String, String> by PerVersion { frozenMap(Release.PERMISSIONS.map { it to replaceOwned(it) }) }

    /** Declared permission groups. */
    val groups: Map<String, String> by PerVersion { frozenMap(Release.GROUPS.map { it to replaceOwned(it) }) }

    /** Declared permission trees. */
    val trees: Map<String, String> by PerVersion { frozenMap(Release.TREES.map { it to replaceOwned(it) }) }

    /** Named processes that are not private to the app. */
    val processes: Map<String, String> by PerVersion { frozenMap(Release.PROCESSES.map { it to UNSTABLE }) }

    /** Declared shared libraries, which take the application ID. */
    val libraries: Map<String, String> by PerVersion { frozenMap(Release.LIBRARIES.map { it to PACKAGE }) }

    /**
     * Every target code may need: the union of the maps above, the permission tree as code builds
     * permission names from it (with a trailing dot), the account-type prefix (the default account type
     * with a trailing dot, for proven local account-type prefix checks only), the gservices URIs, and the
     * self aliases.
     * Membership does not authorize a code site; only a reviewed site does.
     */
    val dexTargets: Map<String, String> by PerVersion {
        union(
            packages,
            accounts,
            authorities,
            permissions,
            groups,
            trees,
            processes,
            libraries,
            frozenMap(Release.TREES.map { "$it." to "${trees.getValue(it)}." }),
            frozenMap(listOf(Release.ACCOUNT_TYPE_PREFIX to accounts.getValue(GOOGLE) + ".")),
            frozenMap(
                Release.GSERVICES_URI_SUFFIXES.map { suffix ->
                    "${Release.GSERVICES_URI}$suffix" to "content://$GSERVICES$suffix"
                },
            ),
            frozenMap(Release.CONDITIONAL_SELF_ALIASES.map { it to PACKAGE }),
        ).also { targets ->
            check(trees.values.single() == TREE) { "Tree target drift" }
            check(authorities.getValue("com.google.android.gsf.gservices") == GSERVICES) { "Gservices target drift" }
            check(accounts.getValue("com.google.work") == WORK) { "Work account target drift" }
            check(targets.getValue(Release.ACCOUNT_TYPE_PREFIX) == "$BASE.") { "Account type prefix target drift" }
        }
    }

    /** Replaces the leading [prefix] of [source] with [BASE], failing unless [source] starts with it. */
    private fun replaceLeading(
        source: String,
        prefix: String,
    ): String {
        require(source == prefix || source.startsWith("$prefix.")) { "Unexpected source key" }
        return BASE + source.substring(prefix.length)
    }

    private fun replaceOwned(source: String) = replaceLeading(source, if (source.startsWith("$MICROG.")) MICROG else GOOGLE)

    /** The union of [maps]. A key with two different targets fails construction. */
    private fun union(vararg maps: Map<String, String>): Map<String, String> {
        val union = LinkedHashMap<String, String>()
        maps.forEach { map ->
            map.forEach { (source, target) ->
                val previous = union.putIfAbsent(source, target)
                require(previous == null || previous == target) { "Conflicting targets for one source key" }
            }
        }
        return Collections.unmodifiableMap(union)
    }
}
