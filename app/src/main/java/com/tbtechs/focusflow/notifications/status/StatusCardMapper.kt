package com.tbtechs.focusflow.notifications.status

import java.time.Instant

object StatusCardMapper {
    private val focusActions = listOf(
        StatusCardAction.DONE,
        StatusCardAction.EXTEND_15,
        StatusCardAction.EXTEND_30,
        StatusCardAction.SKIP,
    )

    fun idle(
        serviceStartMs: Long,
        clock: StatusCardClock,
        needsAttention: Boolean = false,
        healthKnown: Boolean = true,
        strings: StatusCardStrings = EnglishStatusCardStrings,
    ) = StatusCardModel(
        mode = StatusCardMode.IDLE,
        title = "FocusFlow",
        text = when {
            !healthKnown -> strings.idleChecking()
            needsAttention -> strings.idleNeedsAttention()
            else -> strings.idleOk()
        },
        subText = null,
        chronometerBaseMs = clock.elapsedRealtimeMs - (clock.wallClockMs - serviceStartMs),
        chronometerCountDown = false,
        progressPercent = null,
        actions = emptyList(),
        priority = StatusCardPriority.MIN,
        tapTarget = if (healthKnown && needsAttention) {
            StatusCardTapTarget.PERMISSIONS
        } else {
            StatusCardTapTarget.HOME
        },
    )

    fun focus(
        taskId: String,
        taskName: String,
        startTimeMs: Long,
        endTimeMs: Long,
        remainingMs: Long,
        nextName: String?,
        clock: StatusCardClock,
        strings: StatusCardStrings = EnglishStatusCardStrings,
    ): StatusCardModel {
        val endTime = Instant.ofEpochMilli(endTimeMs).atZone(clock.zoneId)
        val endLabel = strings.endTime(endTime, clock.locale)

        val totalMs = if (startTimeMs > 0L) endTimeMs - startTimeMs else remainingMs
        val elapsedMs = (totalMs - remainingMs).coerceAtLeast(0L)
        val progressPercent = if (totalMs > 0L) {
            ((elapsedMs * 100L) / totalMs).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return StatusCardModel(
            mode = StatusCardMode.FOCUS,
            title = "🎯 $taskName",
            text = strings.ends(endLabel),
            subText = nextName?.let { strings.next(it) },
            chronometerBaseMs = endTimeMs - clock.wallClockMs + clock.elapsedRealtimeMs,
            chronometerCountDown = true,
            progressPercent = progressPercent,
            actions = focusActions,
            priority = StatusCardPriority.LOW,
            taskId = taskId,
        )
    }

    fun breakTime(
        taskName: String,
        breakUntilMs: Long,
        clock: StatusCardClock,
        strings: StatusCardStrings = EnglishStatusCardStrings,
    ) = StatusCardModel(
        mode = StatusCardMode.BREAK,
        title = strings.breakTitle(taskName),
        text = strings.breakText(),
        subText = strings.breakSubText(),
        chronometerBaseMs = breakUntilMs - clock.wallClockMs + clock.elapsedRealtimeMs,
        chronometerCountDown = true,
        progressPercent = null,
        actions = emptyList(),
        priority = StatusCardPriority.LOW,
    )
}
