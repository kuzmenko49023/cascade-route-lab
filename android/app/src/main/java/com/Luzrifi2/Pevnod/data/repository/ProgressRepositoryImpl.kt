package com.Luzrifi2.Pevnod.data.repository

import com.Luzrifi2.Pevnod.data.local.PreferencesStore
import com.Luzrifi2.Pevnod.data.sample.SampleData
import com.Luzrifi2.Pevnod.domain.model.PlayerProfile
import com.Luzrifi2.Pevnod.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val store: PreferencesStore) : ProgressRepository {

    override fun load(): PlayerProfile = PlayerProfile(
        currentLevel = store.readInt(KEY_LEVEL, 1),
        clearedLevels = decodeInts(store.readText(KEY_CLEARED, "")),
        starsByLevel = decodeStars(store.readText(KEY_STARS, "")),
        flux = store.readInt(KEY_FLUX, 0),
        bestEfficiency = store.readInt(KEY_EFFICIENCY, 0),
        equippedCore = store.readText(KEY_EQUIPPED, SampleData.DEFAULT_CORE),
        ownedCores = decodeText(store.readText(KEY_OWNED, SampleData.DEFAULT_CORE)),
        lastRoute = store.readInt(KEY_LAST_ROUTE, 0),
        lastStars = store.readInt(KEY_LAST_STARS, 0)
    )

    override fun save(profile: PlayerProfile) {
        store.writeInt(KEY_LEVEL, profile.currentLevel)
        store.writeText(KEY_CLEARED, profile.clearedLevels.sorted().joinToString(","))
        store.writeText(KEY_STARS, encodeStars(profile.starsByLevel))
        store.writeInt(KEY_FLUX, profile.flux)
        store.writeInt(KEY_EFFICIENCY, profile.bestEfficiency)
        store.writeText(KEY_EQUIPPED, profile.equippedCore)
        store.writeText(KEY_OWNED, profile.ownedCores.joinToString(","))
        store.writeInt(KEY_LAST_ROUTE, profile.lastRoute)
        store.writeInt(KEY_LAST_STARS, profile.lastStars)
    }

    override fun reset() {
        store.clearKeys(
            listOf(
                KEY_LEVEL, KEY_CLEARED, KEY_STARS, KEY_FLUX, KEY_EFFICIENCY,
                KEY_EQUIPPED, KEY_OWNED, KEY_LAST_ROUTE, KEY_LAST_STARS
            )
        )
    }

    private fun encodeStars(stars: Map<Int, Int>): String =
        stars.entries.joinToString(",") { entry -> entry.key.toString() + ":" + entry.value.toString() }

    private fun decodeInts(raw: String): Set<Int> {
        if (raw.isBlank()) {
            return emptySet()
        }
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    private fun decodeText(raw: String): Set<String> {
        if (raw.isBlank()) {
            return setOf(SampleData.DEFAULT_CORE)
        }
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    private fun decodeStars(raw: String): Map<Int, Int> {
        if (raw.isBlank()) {
            return emptyMap()
        }
        val result = HashMap<Int, Int>()
        for (chunk in raw.split(",")) {
            val parts = chunk.split(":")
            if (parts.size != 2) {
                continue
            }
            val level = parts[0].trim().toIntOrNull()
            val stars = parts[1].trim().toIntOrNull()
            if (level != null && stars != null) {
                result[level] = stars
            }
        }
        return result
    }

    private companion object {
        const val KEY_LEVEL = "profile_level"
        const val KEY_CLEARED = "profile_cleared"
        const val KEY_STARS = "profile_stars"
        const val KEY_FLUX = "profile_flux"
        const val KEY_EFFICIENCY = "profile_efficiency"
        const val KEY_EQUIPPED = "profile_equipped"
        const val KEY_OWNED = "profile_owned"
        const val KEY_LAST_ROUTE = "profile_last_route"
        const val KEY_LAST_STARS = "profile_last_stars"
    }
}
