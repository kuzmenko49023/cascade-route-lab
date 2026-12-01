package com.Luzrifi2.Pevnod.data.repository

import com.Luzrifi2.Pevnod.data.sample.SampleData
import com.Luzrifi2.Pevnod.domain.model.CoreSkin
import com.Luzrifi2.Pevnod.domain.repository.CollectionRepository

class CollectionRepositoryImpl : CollectionRepository {

    override fun catalogue(): List<CoreSkin> = SampleData.cores

    override fun coreById(id: String): CoreSkin =
        SampleData.cores.firstOrNull { skin -> skin.id == id } ?: SampleData.cores.first()
}
