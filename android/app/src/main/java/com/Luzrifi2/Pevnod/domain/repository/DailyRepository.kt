package com.Luzrifi2.Pevnod.domain.repository

import com.Luzrifi2.Pevnod.domain.model.DailyRecord

interface DailyRepository {
    fun load(today: Long): DailyRecord
    fun save(record: DailyRecord)
    fun rebuild(today: Long): DailyRecord
}
