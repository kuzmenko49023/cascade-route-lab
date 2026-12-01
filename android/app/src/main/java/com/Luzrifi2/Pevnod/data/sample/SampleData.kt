package com.Luzrifi2.Pevnod.data.sample

import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.domain.model.CoreSkin

object SampleData {

    const val DEFAULT_CORE = "ion"

    val cores: List<CoreSkin> = listOf(
        CoreSkin("ion", R.string.core_ion, 0xFF00F5FF, 0, 0),
        CoreSkin("ember", R.string.core_ember, 0xFFFF7A3D, 3, 20),
        CoreSkin("prism", R.string.core_prism, 0xFFB388FF, 6, 40),
        CoreSkin("null", R.string.core_null, 0xFF8A93AD, 9, 60),
        CoreSkin("halo", R.string.core_halo, 0xFFF5D77A, 12, 80),
        CoreSkin("quartz", R.string.core_quartz, 0xFFE6F2FF, 16, 110),
        CoreSkin("volt", R.string.core_volt, 0xFF9CFF57, 20, 150),
        CoreSkin("apex", R.string.core_apex, 0xFFFF006E, 24, 190)
    )

    val routeTitles: List<Int> = listOf(
        R.string.route_title_1,
        R.string.route_title_2,
        R.string.route_title_3,
        R.string.route_title_4,
        R.string.route_title_5,
        R.string.route_title_6,
        R.string.route_title_7,
        R.string.route_title_8
    )

    fun titleFor(levelIndex: Int): Int {
        val span = routeTitles.size
        val slot = (levelIndex - 1) % span
        return routeTitles[if (slot < 0) slot + span else slot]
    }
}
