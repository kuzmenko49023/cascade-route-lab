package com.Luzrifi2.Pevnod.domain.repository

import com.Luzrifi2.Pevnod.domain.model.CoreSkin

interface CollectionRepository {
    fun catalogue(): List<CoreSkin>
    fun coreById(id: String): CoreSkin
}
