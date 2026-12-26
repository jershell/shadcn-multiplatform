package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import io.github.hdcharts.core.style.AxesDefaults
import io.github.hdcharts.core.style.AxisLabelDefaults
import io.github.hdcharts.core.style.AxisLinesDefaults
import io.github.hdcharts.core.style.BarChartDefaults
import io.github.hdcharts.core.style.ChartContainerDefaults
import io.github.hdcharts.core.style.GridDefaults
import io.github.hdcharts.core.style.HistogramChartDefaults
import io.github.hdcharts.core.style.LegendDefaults
import io.github.hdcharts.line.LineChartDefaults
import io.github.hdcharts.pie.PieChartDefaults
import io.github.hdcharts.radar.RadarChartDefaults
import io.github.hdcharts.stackedarea.StackedAreaChartDefaults
import io.github.hdcharts.stackedbar.StackedBarChartDefaults

private val CHART_TOKEN_GETTERS: List<@Composable () -> Color> = listOf(
    { Theme[ColorProps][ColorTokens.chartToken1] },
    { Theme[ColorProps][ColorTokens.chartToken2] },
    { Theme[ColorProps][ColorTokens.chartToken3] },
    { Theme[ColorProps][ColorTokens.chartToken4] },
    { Theme[ColorProps][ColorTokens.chartToken5] },
)

@Composable
private fun chartColors(count: Int): List<Color> =
    List(count) { i -> CHART_TOKEN_GETTERS[i % CHART_TOKEN_GETTERS.size]() }

@Composable
internal fun Modifier.chartPanel(height: Dp = BaseTokens.token256) =
    fillMaxWidth().height(height).background(
        color = Theme[ColorProps][ColorTokens.card],
        shape = RoundedCornerShape(Theme[DimProps][DimTokens.radiusLg]),
    )

@Composable
private fun container() = ChartContainerDefaults.style(
    contentPadding = BaseTokens.token16,
    styleTitle = TypographyStyles.textBaseSemiBold.copy(color = Theme[ColorProps][ColorTokens.cardForeground]),
    styleSubtitle = TypographyStyles.textSmRegular.copy(color = Theme[ColorProps][ColorTokens.mutedForeground]),
)

@Composable
private fun axes(yLabelsVisible: Boolean = true) = AxesDefaults.style(
    lines = AxisLinesDefaults.style(color = Theme[ColorProps][ColorTokens.border]),
    grid = GridDefaults.style(color = Theme[ColorProps][ColorTokens.border]),
    xLabels = AxisLabelDefaults.style(color = Theme[ColorProps][ColorTokens.mutedForeground]),
    yLabels = AxisLabelDefaults.style(visible = yLabelsVisible, color = Theme[ColorProps][ColorTokens.mutedForeground]),
)

@Composable
internal fun shadcnLineChartStyle(seriesCount: Int = 1, yLabelsVisible: Boolean = true) =
    LineChartDefaults.style(
        chartContainerStyle = container(),
        line = LineChartDefaults.line(colors = chartColors(seriesCount), alpha = 1f, bezier = true),
        axes = axes(yLabelsVisible),
        legend = LegendDefaults.style(visible = seriesCount > 1),
        zoomControlsVisible = false,
    )

@Composable
internal fun shadcnBarChartStyle() = BarChartDefaults.style(
    chartContainerStyle = container(),
    bars = BarChartDefaults.bars(color = Theme[ColorProps][ColorTokens.chartToken1], alpha = 1f),
    axes = axes(),
    selection = BarChartDefaults.selection(color = Theme[ColorProps][ColorTokens.mutedForeground]),
    zoomControlsVisible = false,
)

@Composable
internal fun shadcnStackedBarChartStyle(seriesCount: Int, legendVisible: Boolean = true) =
    StackedBarChartDefaults.style(
        chartContainerStyle = container(),
        segments = StackedBarChartDefaults.segments(colors = chartColors(seriesCount), alpha = 1f),
        axes = axes(),
        selection = StackedBarChartDefaults.selection(color = Theme[ColorProps][ColorTokens.mutedForeground]),
        legend = LegendDefaults.style(visible = legendVisible),
        zoomControlsVisible = false,
    )

@Composable
internal fun shadcnHistogramChartStyle() = HistogramChartDefaults.style(
    chartContainerStyle = container(),
    bars = HistogramChartDefaults.bars(color = Theme[ColorProps][ColorTokens.chartToken1], alpha = 1f),
    axes = axes(),
    zoomControlsVisible = false,
)

@Composable
internal fun shadcnStackedAreaChartStyle(seriesCount: Int) = StackedAreaChartDefaults.style(
    chartContainerStyle = container(),
    fill = StackedAreaChartDefaults.fill(colors = chartColors(seriesCount), alpha = 0.8f),
    axes = axes(),
    zoomControlsVisible = false,
)

@Composable
internal fun shadcnPieChartStyle(sliceCount: Int) = PieChartDefaults.style(
    chartContainerStyle = container(),
    slices = PieChartDefaults.slices(colors = chartColors(sliceCount), alpha = 1f),
    border = PieChartDefaults.border(color = Theme[ColorProps][ColorTokens.card], width = BaseTokens.token2),
)

@Composable
internal fun shadcnRadarChartStyle() = RadarChartDefaults.style(
    chartContainerStyle = container(),
    grid = RadarChartDefaults.grid(color = Theme[ColorProps][ColorTokens.border]),
    axes = RadarChartDefaults.axes(
        lineColor = Theme[ColorProps][ColorTokens.border],
        labelColor = Theme[ColorProps][ColorTokens.mutedForeground],
    ),
    polygon = RadarChartDefaults.polygon(lineColor = Theme[ColorProps][ColorTokens.chartToken1]),
    points = RadarChartDefaults.points(color = Theme[ColorProps][ColorTokens.chartToken1]),
    legend = LegendDefaults.style(visible = false),
)
