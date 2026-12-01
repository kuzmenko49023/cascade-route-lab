package com.Luzrifi2.Pevnod.data.repository

import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.data.local.PreferencesStore
import com.Luzrifi2.Pevnod.domain.model.DailyRecord
import com.Luzrifi2.Pevnod.domain.repository.DailyRepository

class DailyRepositoryImpl(private val store: PreferencesStore) : DailyRepository {

    override fun load(today: Long): DailyRecord {
        val storedDay = store.readLong(KEY_DAY, 0L)
        val rawHistory = store.readText(KEY_HISTORY, "")
        val parsed = decodeHistory(rawHistory)
        val corrupted = parsed == null
        val history = parsed ?: emptyHistory()
        if (storedDay == 0L) {
            return DailyRecord(today, false, 0, 0, history, corrupted)
        }
        if (storedDay == today) {
            return DailyRecord(
                epochDay = today,
                playedToday = store.readBoolean(KEY_PLAYED, false),
                stars = store.readInt(KEY_STARS, 0),
                streak = store.readInt(KEY_STREAK, 0),
                history = history,
                corrupted = corrupted
            )
        }
        val gap = (today - storedDay).toInt()
        val keepStreak = gap == 1 && store.readBoolean(KEY_PLAYED, false)
        return DailyRecord(
            epochDay = today,
            playedToday = false,
            stars = 0,
            streak = if (keepStreak) store.readInt(KEY_STREAK, 0) else 0,
            history = shift(history, gap),
            corrupted = corrupted
        )
    }

    override fun save(record: DailyRecord) {
        store.writeLong(KEY_DAY, record.epochDay)
        store.writeBoolean(KEY_PLAYED, record.playedToday)
        store.writeInt(KEY_STARS, record.stars)
        store.writeInt(KEY_STREAK, record.streak)
        store.writeText(KEY_HISTORY, record.history.joinToString(","))
    }

    override fun rebuild(today: Long): DailyRecord {
        val clean = DailyRecord(today, false, 0, 0, emptyHistory(), false)
        save(clean)
        return clean
    }

    private fun emptyHistory(): List<Int> = List(GameConfig.STREAK_WINDOW) { 0 }

    private fun decodeHistory(raw: String): List<Int>? {
        if (raw.isBlank()) {
            return emptyHistory()
        }
        val parts = raw.split(",").map { chunk -> chunk.trim().toIntOrNull() }
        if (parts.size != GameConfig.STREAK_WINDOW) {
            return null
        }
        val cleaned = ArrayList<Int>(GameConfig.STREAK_WINDOW)
        for (value in parts) {
            if (value == null || value < 0 || value > 2) {
                return null
            }
            cleaned.add(value)
        }
        return cleaned
    }

    private fun shift(history: List<Int>, gap: Int): List<Int> {
        if (gap <= 0) {
            return history
        }
        val steps = if (gap > GameConfig.STREAK_WINDOW) GameConfig.STREAK_WINDOW else gap
        val shifted = ArrayList<Int>(GameConfig.STREAK_WINDOW)
        shifted.addAll(history.drop(steps))
        while (shifted.size < GameConfig.STREAK_WINDOW) {
            shifted.add(0)
        }
        return shifted
    }

    private companion object {
        const val KEY_DAY = "daily_day"
        const val KEY_PLAYED = "daily_played"
        const val KEY_STARS = "daily_stars"
        const val KEY_STREAK = "daily_streak"
        const val KEY_HISTORY = "daily_history"
    }
}
