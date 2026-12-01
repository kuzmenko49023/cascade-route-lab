package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.domain.model.Segment
import com.Luzrifi2.Pevnod.domain.model.TileKind
import com.Luzrifi2.Pevnod.domain.model.stateCount

class RotateSegmentUseCase {

    operator fun invoke(cells: List<Segment>, index: Int): List<Segment>? {
        if (index < 0 || index >= cells.size) {
            return null
        }
        val segment = cells[index]
        if (segment.locked || segment.kind == TileKind.WALL) {
            return null
        }
        val rotated = cells.toMutableList()
        rotated[index] = segment.copy(state = (segment.state + 1) % segment.kind.stateCount)
        return rotated
    }
}
