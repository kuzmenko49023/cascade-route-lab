package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.model.DropOutcome
import com.Luzrifi2.Pevnod.domain.model.DropResult
import com.Luzrifi2.Pevnod.domain.model.DropStep
import com.Luzrifi2.Pevnod.domain.model.Segment
import com.Luzrifi2.Pevnod.domain.model.TileKind

class SimulateDropUseCase {

    operator fun invoke(cells: List<Segment>, launchColumn: Int, targetPocket: Int): DropResult {
        val steps = ArrayList<DropStep>(GameConfig.ROWS + 1)
        var column = launchColumn
        var flux = 0
        for (row in 0 until GameConfig.ROWS) {
            val segment = cells[row * GameConfig.COLS + column]
            val charged = segment.kind == TileKind.NODE
            if (charged) {
                flux += 1
            }
            val delta = deltaFor(segment)
            if (delta == null) {
                steps.add(DropStep(row, column, charged, true))
                return DropResult(steps, column, DropOutcome.SEALED, flux)
            }
            steps.add(DropStep(row, column, charged, false))
            val next = column + delta
            column = if (next < 0 || next >= GameConfig.COLS) column else next
        }
        steps.add(DropStep(GameConfig.ROWS, column, false, false))
        val outcome = if (column == targetPocket) DropOutcome.LOCKED else DropOutcome.OFF_TARGET
        return DropResult(steps, column, outcome, flux)
    }

    private fun deltaFor(segment: Segment): Int? = when (segment.kind) {
        TileKind.WALL -> null
        TileKind.SLIDE -> if (segment.state == 0) 1 else -1
        TileKind.FUNNEL, TileKind.NODE -> when (segment.state) {
            0 -> 0
            1 -> -1
            2 -> 1
            else -> null
        }
    }
}
