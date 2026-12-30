package com.example.expensetracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

val CATEGORY_COLORS = listOf(
    Color(0xFF1976D2), Color(0xFF388E3C), Color(0xFFF57C00), Color(0xFF7B1FA2),
    Color(0xFF00796B), Color(0xFFC2185B), Color(0xFF5D4037), Color(0xFF455A64)
)

@Composable
fun StatsScreen(vm: ExpenseViewModel) {
    val cats by vm.categorySums.collectAsState()
    val trend by vm.monthlyTrend.collectAsState()
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Thống kê chi tiêu", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Theo phân loại (tháng này)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    if (cats.isEmpty()) {
                        Text("Chưa có dữ liệu", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val total = cats.sumOf { it.total }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Canvas(modifier = Modifier.size(140.dp)) {
                                var startAngle = -90f
                                cats.forEachIndexed { i, c ->
                                    val sweep = (c.total / total * 360.0).toFloat()
                                    drawArc(
                                        color = CATEGORY_COLORS[i % CATEGORY_COLORS.size],
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = Offset.Zero,
                                        size = Size(size.width, size.height)
                                    )
                                    startAngle += sweep
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                cats.forEachIndexed { i, c ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).background(CATEGORY_COLORS[i % CATEGORY_COLORS.size], RoundedCornerShape(2.dp)))
                                        Spacer(Modifier.width(6.dp))
                                        Text("${c.category} (${(c.total / total * 100).toInt()}%)", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Xu hướng 6 tháng", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    if (trend.isEmpty()) {
                        Text("Chưa có dữ liệu", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val maxV = (trend.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                            val barW = size.width / (trend.size * 1.5f)
                            trend.forEachIndexed { i, (_, v) ->
                                val h = (v / maxV * size.height).toFloat()
                                drawRect(
                                    color = Color(0xFF1976D2),
                                    topLeft = Offset(i * barW * 1.5f + barW * 0.25f, size.height - h),
                                    size = Size(barW, h)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Chi tiết theo phân loại", style = MaterialTheme.typography.titleMedium)
        }

        items(cats) { c ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(c.category, fontWeight = FontWeight.SemiBold)
                    Text(fmt.format(c.total), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
