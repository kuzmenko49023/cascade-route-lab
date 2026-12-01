package com.Luzrifi2.Pevnod.domain.model

enum class TileKind { SLIDE, FUNNEL, NODE, WALL }

val TileKind.stateCount: Int
    get() = when (this) {
        TileKind.SLIDE -> 2
        TileKind.FUNNEL -> 4
        TileKind.NODE -> 4
        TileKind.WALL -> 1
    }

data class Segment(
    val kind: TileKind,
    val state: Int,
    val locked: Boolean
)

data class RouteLevel(
    val index: Int,
    val attempt: Int,
    val seed: Int,
    val launchColumn: Int,
    val targetPocket: Int,
    val moveLimit: Int,
    val minRotations: Int,
    val cells: List<Segment>,
    val fallback: Boolean,
    val daily: Boolean
)

data class DropStep(
    val row: Int,
    val column: Int,
    val charged: Boolean,
    val blocked: Boolean
)

enum class DropOutcome { LOCKED, OFF_TARGET, SEALED }

data class DropResult(
    val steps: List<DropStep>,
    val landedColumn: Int,
    val outcome: DropOutcome,
    val fluxGained: Int
)

data class RunResult(
    val levelIndex: Int,
    val daily: Boolean,
    val outcome: DropOutcome,
    val stars: Int,
    val movesLeft: Int,
    val moveLimit: Int,
    val fluxGained: Int,
    val landedColumn: Int,
    val targetPocket: Int,
    val launchColumn: Int,
    val path: List<DropStep>,
    val cells: List<Segment>
)
