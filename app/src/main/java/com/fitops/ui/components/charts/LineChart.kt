package com.fitops.ui.components.charts

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.axis.formatter.DecimalFormatAxisValueFormatter
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.chart.values.ChartValues
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf

@Composable
fun LineChartComponent(
    title: String,
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    chartWidth: Dp = 300.dp,
    chartHeight: Dp = 200.dp,
    lineColor: Color = Color(0xFF2196F3),
    strokeWidth: Dp = 2.dp,
    emptyText: String = "暂无数据"
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        if (data.isEmpty()) {
            Text(
                text = emptyText,
                modifier = Modifier
                    .width(chartWidth)
                    .height(chartHeight)
            )
        } else {
            val entries = data.mapIndexed { index, (_, value) ->
                entryOf(index.toFloat(), value.toFloat())
            }

            @Suppress("RememberReturnType")
            val modelProducer = remember { ChartEntryModelProducer(entries) }
            @Suppress("RememberReturnType")
            val chartModel = remember { modelProducer.getModel()!! }

            val xAxisLabels = remember(data) { data.map { it.first } }

            val bottomAxisFormatter = remember(xAxisLabels) {
                object : AxisValueFormatter<AxisPosition.Horizontal.Bottom> {
                    override fun formatValue(value: Float, chartValues: ChartValues): CharSequence {
                        val index = value.toInt()
                        return xAxisLabels.getOrNull(index) ?: ""
                    }
                }
            }

            Chart(
                modifier = Modifier
                    .width(chartWidth)
                    .height(chartHeight),
                chart = lineChart(),
                model = chartModel,
                startAxis = rememberStartAxis(
                    valueFormatter = DecimalFormatAxisValueFormatter()
                ),
                bottomAxis = rememberBottomAxis(
                    valueFormatter = bottomAxisFormatter
                )
            )
        }
    }
}
