package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.R
import com.tbtechs.focusflow.analytics.phone.TrendDirection
import com.tbtechs.focusflow.analytics.phone.insights.InsightGroup
import com.tbtechs.focusflow.analytics.phone.insights.PhoneInsight

/** Pure grouping and wording for the Insights screen. */
internal data class InsightSection(val group: InsightGroup, val insights: List<PhoneInsight>)

/** Groups in [InsightGroup] order (summary, change, pattern, record, note); empty groups are omitted; order inside a group is kept. */
internal fun groupInsights(insights: List<PhoneInsight>): List<InsightSection> =
    InsightGroup.entries.mapNotNull { group ->
        insights.filter { it.group == group }.takeIf { it.isNotEmpty() }?.let { InsightSection(group, it) }
    }

/** The evidence lines exactly as the engine produced them. */
internal fun evidenceLines(insight: PhoneInsight): List<String> = insight.evidence

internal fun directionGlyph(direction: TrendDirection?): String = when (direction) {
    TrendDirection.UP -> "▲"
    TrendDirection.DOWN -> "▼"
    TrendDirection.FLAT -> "●"
    null -> ""
}

internal fun buildingMessage(f: PhoneFmt, completeDays: Int): String = f.text(R.string.ph_insights_building, completeDays)

/** Card title: the trend glyph (when there is one) in front of the insight's own title. */
internal fun insightCardTitle(insight: PhoneInsight): String {
    val glyph = directionGlyph(insight.direction)
    return if (glyph.isEmpty()) insight.title else "$glyph ${insight.title}"
}
