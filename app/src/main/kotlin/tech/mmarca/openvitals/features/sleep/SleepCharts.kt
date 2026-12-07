package tech.mmarca.openvitals.features.sleep

import tech.mmarca.openvitals.ui.components.plotSemanticSummary
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlin.math.roundToLong
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tech.mmarca.openvitals.R
import tech.mmarca.healthcalculations.insights.SleepScoreConfidence
import tech.mmarca.healthcalculations.model.DatePeriod
import tech.mmarca.openvitals.core.period.TimeRange
import tech.mmarca.openvitals.core.presentation.DateTimeFormatterProvider
import tech.mmarca.openvitals.core.presentation.DisplayValue
import tech.mmarca.openvitals.core.presentation.UnitFormatter
import tech.mmarca.openvitals.ui.components.AutoResizeText
import tech.mmarca.openvitals.ui.components.MetricSparklineChart
import tech.mmarca.openvitals.ui.components.OpenVitalsCard
import tech.mmarca.openvitals.ui.components.SectionHeader
import tech.mmarca.openvitals.ui.components.localizedPeriodTitle
import tech.mmarca.openvitals.ui.theme.LayoutMetrics
import tech.mmarca.openvitals.ui.theme.SleepColor
import tech.mmarca.openvitals.ui.theme.Spacing
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle

private val SleepOverviewMetricCardHeight = 112.dp
private val SleepOverviewChartWidth = 168.dp
private val SleepOverviewChartHeight = 48.dp

/**
 * The overview's top cards always render; the key-metrics list is period
 * only. On the day view each card repeats what the day shows better.
 */
@Composable
internal fun SleepOverviewSectionContent(
    summary: SleepOverviewSummary,
    selectedRange: TimeRange,
    period: DatePeriod,
    unitFormatter: UnitFormatter,
    dateTimeFormatterProvider: DateTimeFormatterProvider,
    trackedNightGoalBalanceHours: Double?,
    onOpenSleepScore: (() -> Unit)?,
    onOpenSleepEfficiency: (() -> Unit)?,
    showKeyMetrics: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SleepOverviewTopCards(
            summary = summary,
            selectedRange = selectedRange,
            period = period,
            unitFormatter = unitFormatter,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            onOpenSleepScore = onOpenSleepScore,
            trackedNightGoalBalanceHours = trackedNightGoalBalanceHours,
        )
        if (!showKeyMetrics) return@Column
        SectionHeader(
            text = stringResource(R.string.activities_key_metrics),
            modifier = Modifier.padding(top = 12.dp),
        )
        SleepOverviewMetricCard(
            title = stringResource(R.string.recovery_sleep_schedule),
            value = sleepScheduleOrNoData(summary, dateTimeFormatterProvider),
            subtitle = localizedPeriodTitle(selectedRange, period),
            icon = Icons.Outlined.Schedule,
            chartValues = emptyList(),
            dates = summary.dates,
            selectedRange = selectedRange,
            valueEmphasis = SleepOverviewValueEmphasis.Small,
            modifier = metricModifier(),
            chartContent = null,
        )
        SleepOverviewMetricCard(
            title = stringResource(R.string.recovery_rem_sleep),
            value = durationOrNoData(summary.remDurationMs, unitFormatter),
            subtitle = sleepOverviewAverageSubtitle(selectedRange, period),
            icon = Icons.Outlined.DarkMode,
            chartValues = summary.remValues,
            dates = summary.dates,
            selectedRange = selectedRange,
            modifier = metricModifier(),
            chartValueFormatter = { unitFormatter.duration(it.toLong()) },
        )
        SleepOverviewMetricCard(
            title = stringResource(R.string.recovery_deep_sleep),
            value = durationOrNoData(summary.deepDurationMs, unitFormatter),
            subtitle = sleepOverviewAverageSubtitle(selectedRange, period),
            icon = Icons.Outlined.Bed,
            chartValues = summary.deepValues,
            dates = summary.dates,
            selectedRange = selectedRange,
            modifier = metricModifier(),
            chartValueFormatter = { unitFormatter.duration(it.toLong()) },
        )
        SleepOverviewMetricCard(
            title = stringResource(R.string.recovery_sleep_efficiency),
            value = sleepEfficiencyOrNoData(summary, unitFormatter),
            subtitle = sleepOverviewAverageSubtitle(selectedRange, period),
            icon = Icons.Outlined.Speed,
            chartValues = summary.efficiencyValues,
            dates = summary.dates,
            selectedRange = selectedRange,
            modifier = metricModifier(),
            chartValueFormatter = { unitFormatter.percent(it, 0).text },
            onClick = onOpenSleepEfficiency,
        )
    }
}

@Composable
private fun SleepOverviewTopCards(
    summary: SleepOverviewSummary,
    selectedRange: TimeRange,
    period: DatePeriod,
    unitFormatter: UnitFormatter,
    modifier: Modifier = Modifier,
    onOpenSleepScore: (() -> Unit)? = null,
    trackedNightGoalBalanceHours: Double?,
) {
    OpenVitalsCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val subtitle = sleepOverviewAverageSubtitle(selectedRange, period)
            Text(
                text = stringResource(R.string.recovery_sleep_duration),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = durationOrNoData(summary.sleepDurationMs, unitFormatter).text,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SleepOverviewFigure(
                    title = stringResource(R.string.sleep_stage_awake_in_bed),
                    value = if (summary.nightsWithAwakeCoverage > 0) {
                        unitFormatter.duration(summary.awakeDurationMs)
                    } else {
                        stringResource(R.string.no_data)
                    },
                    modifier = Modifier.weight(1f),
                    caption = if (selectedRange != TimeRange.DAY && summary.nightsWithAwakeCoverage > 0) {
                        val nights = summary.nightsWithAwakeCoverage
                        "${unitFormatter.count(nights)} ${pluralStringResource(R.plurals.unit_nights, nights)}"
                    } else null,
                )
                SleepOverviewFigure(
                    title = stringResource(R.string.sleep_time_in_bed),
                    value = durationOrNoData(summary.timeInBedMs, unitFormatter).text,
                    modifier = Modifier.weight(1f),
                )
            }
            trackedNightGoalBalanceHours?.let { balance ->
                val millis = (balance * 3_600_000.0).roundToLong()
                val signedDuration = when {
                    millis < 0L -> "−" + unitFormatter.duration(-millis)
                    millis > 0L -> "+" + unitFormatter.duration(millis)
                    else -> unitFormatter.duration(0L)
                }
                SleepOverviewFigure(
                    title = stringResource(R.string.stat_goal_balance),
                    value = signedDuration,
                )
                Text(
                    text = stringResource(R.string.interpretation_sleep_source),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SleepOverviewQuality(
                summary = summary,
                unitFormatter = unitFormatter,
                onOpenSleepScore = onOpenSleepScore,
            )
        }
    }
}

@Composable
private fun SleepOverviewFigure(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
        if (caption != null) {
            Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SleepOverviewQuality(
    summary: SleepOverviewSummary,
    unitFormatter: UnitFormatter,
    onOpenSleepScore: (() -> Unit)?,
) {
    val score = stringResource(R.string.recovery_sleep_score) + " · " + sleepScoreOrNoData(summary, unitFormatter).text
    if (onOpenSleepScore != null) {
        TextButton(onClick = onOpenSleepScore, modifier = Modifier.heightIn(min = LayoutMetrics.minTouchTarget)) {
            Text(score)
        }
    } else {
        Text(score, style = MaterialTheme.typography.titleMedium)
    }
    Text(
        text = sleepScoreConfidenceLabel(summary.sleepScoreConfidence),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SleepOverviewMetricCard(
    title: String,
    value: DisplayValue,
    subtitle: String,
    icon: ImageVector,
    chartValues: List<Double>,
    dates: List<LocalDate>,
    selectedRange: TimeRange,
    modifier: Modifier = Modifier,
    /** Speaks one chart value; the spoken summary uses it. */
    chartValueFormatter: (Double) -> String = { it.toString() },
    onClick: (() -> Unit)? = null,
    valueEmphasis: SleepOverviewValueEmphasis = SleepOverviewValueEmphasis.Large,
    chartContent: (@Composable () -> Unit)? = {
        SleepOverviewSparkline(
            title = title,
            values = chartValues,
            dates = dates,
            selectedRange = selectedRange,
            accentColor = SleepColor,
            valueFormatter = chartValueFormatter,
        )
    },
) {
    OpenVitalsCard(
        modifier = modifier
            .fillMaxWidth()
            .height(SleepOverviewMetricCardHeight),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = SleepColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    AutoResizeText(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(12.dp))
                SleepOverviewValue(
                    value = value,
                    emphasis = valueEmphasis,
                )
                AutoResizeText(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            chartContent?.invoke()
        }
    }
}

@Composable
private fun SleepOverviewSparkline(
    title: String,
    values: List<Double>,
    dates: List<LocalDate>,
    selectedRange: TimeRange,
    accentColor: Color,
    valueFormatter: (Double) -> String,
) {
    val locale = LocalConfiguration.current.locales[0]
    val labelDates = sleepOverviewLabelDates(dates, selectedRange)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        MetricSparklineChart(
            values = values,
            accentColor = accentColor,
            modifier = Modifier
                .width(SleepOverviewChartWidth)
                .height(SleepOverviewChartHeight),
            contentDescription = plotSemanticSummary(title, values, valueFormatter),
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.width(SleepOverviewChartWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            labelDates.forEach { date ->
                Text(
                    text = sleepOverviewSparklineLabel(date, selectedRange, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SleepOverviewValue(
    value: DisplayValue,
    emphasis: SleepOverviewValueEmphasis = SleepOverviewValueEmphasis.Large,
) {
    val valueStyle = when (emphasis) {
        SleepOverviewValueEmphasis.Large -> MaterialTheme.typography.headlineMedium
        SleepOverviewValueEmphasis.Medium -> MaterialTheme.typography.headlineSmall
        SleepOverviewValueEmphasis.Small -> MaterialTheme.typography.titleLarge
    }
    val unitStyle = when (emphasis) {
        SleepOverviewValueEmphasis.Large -> MaterialTheme.typography.bodyMedium
        SleepOverviewValueEmphasis.Medium,
        SleepOverviewValueEmphasis.Small -> MaterialTheme.typography.bodySmall
    }
    Row(verticalAlignment = Alignment.Bottom) {
        AutoResizeText(
            text = value.value,
            style = valueStyle,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        if (value.unit.isNotBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = value.unit,
                style = unitStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

@Composable
private fun sleepOverviewAverageSubtitle(
    selectedRange: TimeRange,
    period: DatePeriod,
): String =
    if (selectedRange == TimeRange.DAY) {
        localizedPeriodTitle(selectedRange, period)
    } else {
        stringResource(R.string.stat_daily_average)
    }

@Composable
private fun durationOrNoData(durationMs: Long, unitFormatter: UnitFormatter): DisplayValue =
    if (durationMs > 0L) {
        DisplayValue(unitFormatter.duration(durationMs), "")
    } else {
        DisplayValue(stringResource(R.string.no_data), "")
    }

@Composable
private fun sleepScheduleOrNoData(
    summary: SleepOverviewSummary,
    dateTimeFormatterProvider: DateTimeFormatterProvider,
): DisplayValue {
    val schedule = summary.schedule ?: return DisplayValue(stringResource(R.string.no_data), "")
    val formatter = dateTimeFormatterProvider.shortTime()
    val start = LocalTime.of(schedule.startMinute / 60, schedule.startMinute % 60)
    val end = LocalTime.of(schedule.endMinute / 60, schedule.endMinute % 60)
    return DisplayValue("${formatter.format(start)} - ${formatter.format(end)}", "")
}

@Composable
private fun sleepScoreOrNoData(summary: SleepOverviewSummary, unitFormatter: UnitFormatter): DisplayValue =
    summary.sleepScore?.let { score ->
        DisplayValue(unitFormatter.count(score), "")
    } ?: DisplayValue(stringResource(R.string.no_data), "")

@Composable
private fun sleepEfficiencyOrNoData(summary: SleepOverviewSummary, unitFormatter: UnitFormatter): DisplayValue =
    summary.sleepEfficiencyPercent?.let { efficiency ->
        unitFormatter.percent(efficiency, 0)
    } ?: DisplayValue(stringResource(R.string.no_data), "")

@Composable
private fun sleepScoreConfidenceLabel(confidence: SleepScoreConfidence): String =
    stringResource(
        when (confidence) {
            SleepScoreConfidence.HIGH -> R.string.sleep_score_confidence_high
            SleepScoreConfidence.MEDIUM -> R.string.sleep_score_confidence_medium
            SleepScoreConfidence.LOW -> R.string.sleep_score_confidence_low
            SleepScoreConfidence.NO_DATA -> R.string.sleep_score_confidence_no_data
        }
    )

private fun sleepOverviewLabelDates(
    dates: List<LocalDate>,
    selectedRange: TimeRange,
): List<LocalDate> {
    if (dates.isEmpty()) return emptyList()
    if (dates.size <= 3) return dates

    return when (selectedRange) {
        TimeRange.DAY,
        TimeRange.WEEK -> dates
        TimeRange.MONTH,
        TimeRange.YEAR -> listOf(dates.first(), dates[dates.lastIndex / 2], dates.last()).distinct()
    }
}

private fun sleepOverviewSparklineLabel(
    date: LocalDate,
    selectedRange: TimeRange,
    locale: java.util.Locale,
): String = when (selectedRange) {
    TimeRange.YEAR -> date.month.getDisplayName(TextStyle.SHORT, locale).take(3)
    TimeRange.MONTH -> date.dayOfMonth.toString()
    TimeRange.DAY,
    TimeRange.WEEK -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).take(1)
}

private enum class SleepOverviewValueEmphasis {
    Large,
    Medium,
    Small,
}
