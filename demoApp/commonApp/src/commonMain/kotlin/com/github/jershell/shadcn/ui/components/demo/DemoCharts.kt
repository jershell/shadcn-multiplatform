package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.charts_barchart
import com.github.jershell.shadcn.demoapp.generated.resources.charts_daily_net_cash_flow
import com.github.jershell.shadcn.demoapp.generated.resources.charts_daily_support_tickets
import com.github.jershell.shadcn.demoapp.generated.resources.charts_free_plan
import com.github.jershell.shadcn.demoapp.generated.resources.charts_heating
import com.github.jershell.shadcn.demoapp.generated.resources.charts_histogram
import com.github.jershell.shadcn.demoapp.generated.resources.charts_household_energy
import com.github.jershell.shadcn.demoapp.generated.resources.charts_https_charts_hdcode_dev
import com.github.jershell.shadcn.demoapp.generated.resources.charts_jan
import com.github.jershell.shadcn.demoapp.generated.resources.charts_linechart
import com.github.jershell.shadcn.demoapp.generated.resources.charts_mon
import com.github.jershell.shadcn.demoapp.generated.resources.charts_monthly_active_subscribers_by_plan
import com.github.jershell.shadcn.demoapp.generated.resources.charts_multiline
import com.github.jershell.shadcn.demoapp.generated.resources.charts_north_america
import com.github.jershell.shadcn.demoapp.generated.resources.charts_intro
import com.github.jershell.shadcn.demoapp.generated.resources.charts_overview
import com.github.jershell.shadcn.demoapp.generated.resources.charts_performance
import com.github.jershell.shadcn.demoapp.generated.resources.charts_piechart
import com.github.jershell.shadcn.demoapp.generated.resources.charts_platform_readiness_score
import com.github.jershell.shadcn.demoapp.generated.resources.charts_q1
import com.github.jershell.shadcn.demoapp.generated.resources.charts_quarterly_revenue_by_region
import com.github.jershell.shadcn.demoapp.generated.resources.charts_radar
import com.github.jershell.shadcn.demoapp.generated.resources.charts_request_duration_distribution
import com.github.jershell.shadcn.demoapp.generated.resources.charts_stackedarea
import com.github.jershell.shadcn.demoapp.generated.resources.charts_stackedbar
import com.github.jershell.shadcn.demoapp.generated.resources.charts_text
import com.github.jershell.shadcn.demoapp.generated.resources.charts_web_store
import com.github.jershell.shadcn.demoapp.generated.resources.charts_week_1
import com.github.jershell.shadcn.demoapp.generated.resources.charts_weekly_revenue_by_channel
import io.github.hdcharts.bar.BarChart
import io.github.hdcharts.core.model.ChartValueFormatters
import io.github.hdcharts.core.model.toChartData
import io.github.hdcharts.histogram.HistogramChart
import io.github.hdcharts.line.LineChart
import io.github.hdcharts.pie.PieChart
import io.github.hdcharts.radar.RadarChart
import io.github.hdcharts.stackedarea.StackedAreaChart
import io.github.hdcharts.stackedbar.StackedBarChart
import org.jetbrains.compose.resources.stringResource

@Composable
fun DemoCharts() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DemoSection(title = stringResource(Res.string.charts_overview)) {
            P(stringResource(Res.string.charts_intro))
            P(stringResource(Res.string.charts_https_charts_hdcode_dev))
        }

        DemoSection(title = stringResource(Res.string.charts_linechart)) {
            val data = listOf(42.0, 38.0, 45.0, 51.0, 47.0, 54.0, 49.0).toChartData(
                categories = listOf(stringResource(Res.string.charts_mon), "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
            )
            LineChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnLineChartStyle(),
                title = stringResource(Res.string.charts_daily_support_tickets),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.line.LineChart
                    import io.github.hdcharts.line.LineChartDefaults

                    @Composable
                    fun SupportTickets() {
                        val data = listOf(42.0, 38.0, 45.0, 51.0, 47.0, 54.0, 49.0).toChartData(
                            categories = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        )
                        val colors = Theme[ColorProps]
                        LineChart(
                            data = data,
                            title = "Daily Support Tickets",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = LineChartDefaults.style(
                                line = LineChartDefaults.line(colors = listOf(colors[ColorTokens.chartToken1]), bezier = true),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_multiline)) {
            val items = listOf(
                stringResource(Res.string.charts_web_store) to listOf(420.0, 510.0, 480.0, 530.0, 560.0, 590.0),
                "Mobile App" to listOf(360.0, 420.0, 410.0, 460.0, 500.0, 540.0),
                "Partner Sales" to listOf(280.0, 320.0, 340.0, 360.0, 390.0, 420.0),
            )
            val data = items.toChartData(
                categories = listOf(stringResource(Res.string.charts_week_1), "Week 2", "Week 3", "Week 4", "Week 5", "Week 6"),
            )
            LineChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnLineChartStyle(seriesCount = data.series.size),
                title = stringResource(Res.string.charts_weekly_revenue_by_channel),
                selectedValueFormatter = ChartValueFormatters.prefix(stringResource(Res.string.charts_text)),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.line.LineChart
                    import io.github.hdcharts.line.LineChartDefaults

                    @Composable
                    fun RevenueByChannel() {
                        val data = listOf(
                            "Web Store" to listOf(420.0, 510.0, 480.0, 530.0, 560.0, 590.0),
                            "Mobile App" to listOf(360.0, 420.0, 410.0, 460.0, 500.0, 540.0),
                            "Partner Sales" to listOf(280.0, 320.0, 340.0, 360.0, 390.0, 420.0),
                        ).toChartData(
                            categories = listOf("Week 1", "Week 2", "Week 3", "Week 4", "Week 5", "Week 6"),
                        )
                        val colors = Theme[ColorProps]
                        val palette = listOf(
                            colors[ColorTokens.chartToken1],
                            colors[ColorTokens.chartToken2],
                            colors[ColorTokens.chartToken3],
                        )
                        LineChart(
                            data = data,
                            title = "Weekly Revenue by Channel",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = LineChartDefaults.style(
                                line = LineChartDefaults.line(colors = palette, bezier = true),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_barchart)) {
            val data = listOf(45.0, -12.0, 38.0, 27.0, -19.0, 42.0, 31.0).toChartData(
                categories = listOf(stringResource(Res.string.charts_mon), "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
            )
            BarChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnBarChartStyle(),
                title = stringResource(Res.string.charts_daily_net_cash_flow),
                selectedValueFormatter = ChartValueFormatters.prefix(stringResource(Res.string.charts_text)),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.bar.BarChart
                    import io.github.hdcharts.core.style.BarChartDefaults

                    @Composable
                    fun CashFlow() {
                        val data = listOf(45.0, -12.0, 38.0, 27.0, -19.0, 42.0, 31.0).toChartData(
                            categories = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        )
                        val colors = Theme[ColorProps]
                        BarChart(
                            data = data,
                            title = "Daily Net Cash Flow",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = BarChartDefaults.style(
                                bars = BarChartDefaults.bars(color = colors[ColorTokens.chartToken1]),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_stackedbar)) {
            val items = listOf(
                stringResource(Res.string.charts_north_america) to listOf(320.0, 340.0, 360.0, 390.0),
                "Europe" to listOf(210.0, 230.0, 245.0, 260.0),
                "Asia Pacific" to listOf(180.0, 205.0, 225.0, 250.0),
            )
            val data = items.toChartData(
                categories = listOf(stringResource(Res.string.charts_q1), "Q2", "Q3", "Q4"),
            )
            StackedBarChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnStackedBarChartStyle(seriesCount = data.series.size),
                title = stringResource(Res.string.charts_quarterly_revenue_by_region),
                selectedValueFormatter = ChartValueFormatters.prefix(stringResource(Res.string.charts_text)),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.stackedbar.StackedBarChart
                    import io.github.hdcharts.stackedbar.StackedBarChartDefaults

                    @Composable
                    fun RevenueByRegion() {
                        val data = listOf(
                            "North America" to listOf(320.0, 340.0, 360.0, 390.0),
                            "Europe" to listOf(210.0, 230.0, 245.0, 260.0),
                            "Asia Pacific" to listOf(180.0, 205.0, 225.0, 250.0),
                        ).toChartData(
                            categories = listOf("Q1", "Q2", "Q3", "Q4"),
                        )
                        val colors = Theme[ColorProps]
                        val palette = listOf(
                            colors[ColorTokens.chartToken1],
                            colors[ColorTokens.chartToken2],
                            colors[ColorTokens.chartToken3],
                        )
                        StackedBarChart(
                            data = data,
                            title = "Quarterly Revenue by Region",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = StackedBarChartDefaults.style(
                                segments = StackedBarChartDefaults.segments(colors = palette),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_histogram)) {
            val data = listOf(3.0, 6.0, 11.0, 16.0, 14.0, 9.0, 5.0).toChartData(
                categories = listOf("0-50ms", "50-100ms", "100-150ms", "150-200ms", "200-250ms", "250-300ms", "300ms+"),
            )
            HistogramChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnHistogramChartStyle(),
                title = stringResource(Res.string.charts_request_duration_distribution),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.histogram.HistogramChart
                    import io.github.hdcharts.core.style.HistogramChartDefaults

                    @Composable
                    fun RequestDurations() {
                        val data = listOf(3.0, 6.0, 11.0, 16.0, 14.0, 9.0, 5.0).toChartData(
                            categories = listOf("0-50ms", "50-100ms", "100-150ms", "150-200ms", "200-250ms", "250-300ms", "300ms+"),
                        )
                        val colors = Theme[ColorProps]
                        HistogramChart(
                            data = data,
                            title = "Request Duration Distribution",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = HistogramChartDefaults.style(
                                bars = HistogramChartDefaults.bars(color = colors[ColorTokens.chartToken1]),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_stackedarea)) {
            val items = listOf(
                stringResource(Res.string.charts_free_plan) to listOf(620.0, 650.0, 690.0, 720.0, 760.0, 800.0),
                "Standard Plan" to listOf(240.0, 260.0, 285.0, 310.0, 340.0, 365.0),
                "Premium Plan" to listOf(90.0, 95.0, 105.0, 118.0, 130.0, 142.0),
            )
            val data = items.toChartData(
                categories = listOf(stringResource(Res.string.charts_jan), "Feb", "Mar", "Apr", "May", "Jun"),
            )
            StackedAreaChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnStackedAreaChartStyle(seriesCount = data.series.size),
                title = stringResource(Res.string.charts_monthly_active_subscribers_by_plan),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.stackedarea.StackedAreaChart
                    import io.github.hdcharts.stackedarea.StackedAreaChartDefaults

                    @Composable
                    fun SubscribersByPlan() {
                        val data = listOf(
                            "Free Plan" to listOf(620.0, 650.0, 690.0, 720.0, 760.0, 800.0),
                            "Standard Plan" to listOf(240.0, 260.0, 285.0, 310.0, 340.0, 365.0),
                            "Premium Plan" to listOf(90.0, 95.0, 105.0, 118.0, 130.0, 142.0),
                        ).toChartData(
                            categories = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        )
                        val colors = Theme[ColorProps]
                        val palette = listOf(
                            colors[ColorTokens.chartToken1],
                            colors[ColorTokens.chartToken2],
                            colors[ColorTokens.chartToken3],
                        )
                        StackedAreaChart(
                            data = data,
                            title = "Monthly Active Subscribers by Plan",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = StackedAreaChartDefaults.style(
                                fill = StackedAreaChartDefaults.fill(colors = palette, alpha = 0.8f),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_piechart)) {
            val data = listOf(32.0, 21.0, 24.0, 14.0, 9.0).toChartData(
                categories = listOf(stringResource(Res.string.charts_heating), "Cooling", "Appliances", "Water Heating", "Lighting"),
            )
            PieChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnPieChartStyle(sliceCount = data.categories.size),
                title = stringResource(Res.string.charts_household_energy),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.pie.PieChart
                    import io.github.hdcharts.pie.PieChartDefaults

                    @Composable
                    fun HouseholdEnergy() {
                        val data = listOf(32.0, 21.0, 24.0, 14.0, 9.0).toChartData(
                            categories = listOf("Heating", "Cooling", "Appliances", "Water Heating", "Lighting"),
                        )
                        val colors = Theme[ColorProps]
                        val palette = listOf(
                            colors[ColorTokens.chartToken1],
                            colors[ColorTokens.chartToken2],
                            colors[ColorTokens.chartToken3],
                            colors[ColorTokens.chartToken4],
                            colors[ColorTokens.chartToken5],
                        )
                        PieChart(
                            data = data,
                            title = "Household Energy",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = PieChartDefaults.style(
                                slices = PieChartDefaults.slices(colors = palette),
                            ),
                        )
                    }
                    ```
                """,
            )
        }

        DemoSection(title = stringResource(Res.string.charts_radar)) {
            val data = listOf(84.0, 79.0, 76.0, 88.0, 82.0, 74.0).toChartData(
                categories = listOf(
                    stringResource(Res.string.charts_performance),
                    "Reliability",
                    "Usability",
                    "Security",
                    "Scalability",
                    "Observability",
                ),
            )
            RadarChart(
                data = data,
                modifier = Modifier.chartPanel(),
                style = shadcnRadarChartStyle(),
                title = stringResource(Res.string.charts_platform_readiness_score),
            )
            CodeUsage(
                markdown = """
                    ```kotlin
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.foundation.layout.height
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import com.composeunstyled.theme.Theme
                    import com.github.jershell.shadcn.theme.*
                    import io.github.hdcharts.core.model.toChartData
                    import io.github.hdcharts.radar.RadarChart
                    import io.github.hdcharts.radar.RadarChartDefaults

                    @Composable
                    fun ReadinessScore() {
                        val data = listOf(84.0, 79.0, 76.0, 88.0, 82.0, 74.0).toChartData(
                            categories = listOf(
                                "Performance",
                                "Reliability",
                                "Usability",
                                "Security",
                                "Scalability",
                                "Observability",
                            ),
                        )
                        val colors = Theme[ColorProps]
                        RadarChart(
                            data = data,
                            title = "Platform Readiness Score",
                            modifier = Modifier.fillMaxWidth().height(BaseTokens.token256),
                            style = RadarChartDefaults.style(
                                polygon = RadarChartDefaults.polygon(lineColor = colors[ColorTokens.chartToken1]),
                            ),
                        )
                    }
                    ```
                """,
            )
        }
    }
}

@Composable
private fun DemoSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        H4(title)
        content()
    }
}
