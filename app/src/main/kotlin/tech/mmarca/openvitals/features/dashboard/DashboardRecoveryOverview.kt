package tech.mmarca.openvitals.features.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import tech.mmarca.healthcalculations.insights.BodyEnergyPrimaryInfluence
import tech.mmarca.healthcalculations.insights.BodyEnergyTimeline
import tech.mmarca.openvitals.R
import tech.mmarca.openvitals.core.presentation.UnitFormatter
import tech.mmarca.openvitals.features.bodyenergy.confidenceLabelRes
import tech.mmarca.openvitals.domain.model.hasUsableScore
import tech.mmarca.openvitals.features.bodyenergy.toBodyEnergyDisplayState
import tech.mmarca.openvitals.ui.components.MetricLinePlot
import tech.mmarca.openvitals.ui.components.MetricLinePlotPoint
import tech.mmarca.openvitals.ui.components.OpenVitalsCard
import tech.mmarca.openvitals.ui.theme.LayoutMetrics
import tech.mmarca.openvitals.ui.theme.Spacing

private val RecoveryChartHeight = 76.dp

@Composable
internal fun DashboardRecoveryOverview(
    energy: DashboardWidgetDisplayModel?,
    sleep: DashboardWidgetDisplayModel?,
    timeline: BodyEnergyTimeline?,
    unitFormatter: UnitFormatter,
    onOpenMetric: (DashboardWidgetId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    OpenVitalsCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            energy?.let {
                DashboardEnergySummary(it, timeline, unitFormatter, onOpenMetric)
            }
            if (energy != null && sleep != null) HorizontalDivider(color = colors.outlineVariant)
            sleep?.let {
                RecoveryMetricLink(R.string.metric_sleep, it.recoveryValue(R.string.message_no_sleep_day)) {
                    onOpenMetric(DashboardWidgetId.SLEEP)
                }
                if (!it.isLoading && !it.degraded) it.sleepScore?.let { score ->
                    RecoverySupportingText(
                        stringResource(R.string.recovery_sleep_score) + " · " + unitFormatter.count(score.score) + "/100",
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardEnergySummary(
    model: DashboardWidgetDisplayModel,
    timeline: BodyEnergyTimeline?,
    unitFormatter: UnitFormatter,
    onOpenMetric: (DashboardWidgetId) -> Unit,
) {
    val title = stringResource(R.string.metric_body_energy)
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
    val usableTimeline = timeline?.takeIf {
        !model.isLoading && !model.degraded && !model.isNotSetUp && it.hasUsableScore
    }
    if (usableTimeline != null) {
        val display = remember(usableTimeline) { usableTimeline.toBodyEnergyDisplayState() }
        val points = remember(display) {
            display.chartPoints.mapIndexed { index, point ->
                MetricLinePlotPoint(
                    xFraction = point.xFraction,
                    value = point.score,
                    synthetic = usableTimeline.points[index].primaryInfluence == BodyEnergyPrimaryInfluence.NO_DATA,
                )
            }
        }
        Text(
            text = "${unitFormatter.count(usableTimeline.currentScore)}/100",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        RecoverySupportingText(
            stringResource(R.string.body_energy_timeline_estimated) + " · " +
                stringResource(R.string.body_energy_timeline_confidence) + ": " +
                stringResource(confidenceLabelRes(usableTimeline.confidence)),
        )
        MetricLinePlot(
            points = points,
            minValue = 0.0,
            maxValue = 100.0,
            accentColor = MaterialTheme.colorScheme.primary,
            chartHeight = RecoveryChartHeight,
            valueFormatter = { unitFormatter.count(it.roundToInt()) },
            drawPoints = false,
            title = title,
            modifier = Modifier.fillMaxWidth(),
        )
        RecoverySupportingText(
            stringResource(R.string.chart_body_energy_influences, usableTimeline.charged, usableTimeline.drained),
        )
    } else {
        RecoverySupportingText(
            if (model.isNotSetUp && !model.isLoading) {
                stringResource(R.string.body_energy_not_set_up)
            } else {
                model.recoveryValue(R.string.body_energy_timeline_no_data, showValue = false)
            },
        )
    }
    val actionLabel = if (model.isNotSetUp && !model.isLoading) {
        R.string.body_energy_calibration_title
    } else {
        R.string.action_details
    }
    TextButton(
        onClick = { onOpenMetric(DashboardWidgetId.BODY_ENERGY) },
        modifier = Modifier.heightIn(min = LayoutMetrics.minTouchTarget),
    ) {
        Text(stringResource(actionLabel))
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun RecoveryMetricLink(titleRes: Int, value: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = LayoutMetrics.minTouchTarget),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
                Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun DashboardWidgetDisplayModel.recoveryValue(missingRes: Int, showValue: Boolean = true): String =
    when {
        isLoading -> stringResource(R.string.loading)
        degraded -> stringResource(R.string.no_data)
        showValue && hasValue -> value?.text ?: stringResource(missingRes)
        else -> stringResource(missingRes)
    }

@Composable
private fun RecoverySupportingText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
