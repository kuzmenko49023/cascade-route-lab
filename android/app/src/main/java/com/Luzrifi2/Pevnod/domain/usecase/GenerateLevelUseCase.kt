package com.Luzrifi2.Pevnod.domain.usecase

import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.domain.model.DropOutcome
import com.Luzrifi2.Pevnod.domain.model.RouteLevel
import com.Luzrifi2.Pevnod.domain.model.Segment
import com.Luzrifi2.Pevnod.domain.model.TileKind
import com.Luzrifi2.Pevnod.domain.model.stateCount
import kotlin.math.abs
import kotlin.random.Random

class GenerateLevelUseCase(private val simulate: SimulateDropUseCase) {

    operator fun invoke(levelIndex: Int, attempt: Int, daily: Boolean, dailySeed: Int): RouteLevel {
        val baseSeed = if (daily) {
            dailySeed
        } else {
            (levelIndex * GameConfig.SEED_LEVEL_FACTOR) xor (attempt * GameConfig.SEED_ATTEMPT_FACTOR)
        }
        var tries = 0
        while (tries < GameConfig.MAX_GENERATION_ATTEMPTS) {
            val candidate = build(levelIndex, attempt, baseSeed + tries * 2749, daily)
            if (candidate != null) {
                return candidate
            }
            tries += 1
        }
        return fallbackRoute(levelIndex, attempt, baseSeed, daily)
    }

    private fun build(levelIndex: Int, attempt: Int, seed: Int, daily: Boolean): RouteLevel? {
        val rows = GameConfig.ROWS
        val cols = GameConfig.COLS
        val random = Random(seed)
        val launch = random.nextInt(cols)
        var target = random.nextInt(cols)
        var guard = 0
        while (abs(target - launch) < 1 && guard < 8) {
            target = random.nextInt(cols)
            guard += 1
        }
        if (target == launch) {
            target = if (launch == 0) 1 else launch - 1
        }

        val solution = arrayOfNulls<Segment>(rows * cols)
        var column = launch
        for (row in 0 until rows) {
            val remaining = rows - row - 1
            val options = ArrayList<Int>(3)
            for (step in -1..1) {
                val next = column + step
                if (next < 0 || next >= cols) {
                    continue
                }
                if (abs(target - next) > remaining) {
                    continue
                }
                options.add(step)
            }
            if (options.isEmpty()) {
                return null
            }
            val step = options[random.nextInt(options.size)]
            val kind = pathKind(step, random)
            val state = pathState(kind, step)
            solution[row * cols + column] = Segment(kind, state, false)
            column += step
        }
        if (column != target) {
            return null
        }

        val cells = ArrayList<Segment>(rows * cols)
        var minRotations = 0
        var chargeCount = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val solved = solution[row * cols + col]
                if (solved != null) {
                    val count = solved.kind.stateCount
                    val reach = minOf(count - 1, scrambleReach(levelIndex))
                    val distance = 1 + random.nextInt(reach)
                    val scrambled = (solved.state - distance + count * 2) % count
                    minRotations += distance
                    if (solved.kind == TileKind.NODE) {
                        chargeCount += 1
                    }
                    cells.add(Segment(solved.kind, scrambled, false))
                } else {
                    cells.add(filler(random))
                }
            }
        }
        if (minRotations < 2) {
            return null
        }

        val solvedBoard = ArrayList<Segment>(rows * cols)
        for (index in cells.indices) {
            val solved = solution[index]
            solvedBoard.add(solved ?: cells[index])
        }
        val proof = simulate(solvedBoard, launch, target)
        if (proof.outcome != DropOutcome.LOCKED) {
            return null
        }
        val opening = simulate(cells, launch, target)
        if (opening.outcome == DropOutcome.LOCKED) {
            return null
        }
        if (chargeCount == 0) {
            return null
        }

        return RouteLevel(
            index = levelIndex,
            attempt = attempt,
            seed = seed,
            launchColumn = launch,
            targetPocket = target,
            moveLimit = minRotations + slackFor(levelIndex),
            minRotations = minRotations,
            cells = cells,
            fallback = false,
            daily = daily
        )
    }

    private fun pathKind(step: Int, random: Random): TileKind {
        if (step == 0) {
            return if (random.nextInt(100) < 38) TileKind.NODE else TileKind.FUNNEL
        }
        val roll = random.nextInt(100)
        return when {
            roll < 42 -> TileKind.SLIDE
            roll < 70 -> TileKind.NODE
            else -> TileKind.FUNNEL
        }
    }

    private fun pathState(kind: TileKind, step: Int): Int = when (kind) {
        TileKind.SLIDE -> if (step > 0) 0 else 1
        else -> when (step) {
            0 -> 0
            -1 -> 1
            else -> 2
        }
    }

    private fun filler(random: Random): Segment {
        val roll = random.nextInt(100)
        val kind = when {
            roll < 18 -> TileKind.WALL
            roll < 33 -> TileKind.NODE
            roll < 66 -> TileKind.SLIDE
            else -> TileKind.FUNNEL
        }
        if (kind == TileKind.WALL) {
            return Segment(kind, 0, true)
        }
        return Segment(kind, random.nextInt(kind.stateCount), random.nextInt(100) < 20)
    }

    private fun scrambleReach(levelIndex: Int): Int = when {
        levelIndex <= 4 -> 1
        levelIndex <= 10 -> 2
        else -> 3
    }

    private fun slackFor(levelIndex: Int): Int = when {
        levelIndex <= 8 -> 4
        levelIndex <= 16 -> 3
        else -> 2
    }

    private fun fallbackRoute(levelIndex: Int, attempt: Int, seed: Int, daily: Boolean): RouteLevel {
        val rows = GameConfig.ROWS
        val cols = GameConfig.COLS
        val walls = setOf(1 * cols + 4, 3 * cols + 1, 4 * cols + 2)
        val bolts = setOf(2 * cols + 5, 5 * cols + 0)
        val cells = ArrayList<Segment>(rows * cols)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col
                when {
                    row == col -> cells.add(Segment(TileKind.SLIDE, 1, false))
                    walls.contains(index) -> cells.add(Segment(TileKind.WALL, 0, true))
                    index == 2 * cols + 1 -> cells.add(Segment(TileKind.NODE, 0, false))
                    index == 4 * cols + 5 -> cells.add(Segment(TileKind.NODE, 0, false))
                    else -> cells.add(Segment(TileKind.FUNNEL, 0, bolts.contains(index)))
                }
            }
        }
        return RouteLevel(
            index = levelIndex,
            attempt = attempt,
            seed = seed,
            launchColumn = 0,
            targetPocket = cols - 1,
            moveLimit = 10,
            minRotations = rows,
            cells = cells,
            fallback = true,
            daily = daily
        )
    }
}
