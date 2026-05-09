package com.example.restotrack.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Orders
import com.example.restotrack.util.ExcelExporter
import com.example.restotrack.util.OrderHistoryAdapter
import com.example.restotrack.util.OrderViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

class OrderHistoryActivity : AppCompatActivity() {
    private lateinit var adapter: OrderHistoryAdapter
    private lateinit var lineChart: LineChart
    private val orderViewModel: OrderViewModel by viewModels()
    private var allOrders: List<Orders> = emptyList()
    private var currentFilterId: Int = R.id.chip_today

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.order_history_layout)

        lineChart = findViewById(R.id.order_chart)
        setupChart()

        val recyclerView = findViewById<RecyclerView>(R.id.rv_order_history)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = OrderHistoryAdapter(emptyList())
        recyclerView.adapter = adapter

        orderViewModel.allOrders.observe(this) { orders ->
            allOrders = orders
            filterOrders(currentFilterId)
        }

        findViewById<ChipGroup>(R.id.chip_group_filter).setOnCheckedChangeListener { _, checkedId ->
            currentFilterId = checkedId
            filterOrders(checkedId)
        }

        findViewById<ImageView>(R.id.btn_export_history).setOnClickListener {
            if (allOrders.isNotEmpty()) {
                ExcelExporter.exportOrdersToExcel(this, allOrders)
            }
        }

        findViewById<TextView>(R.id.exit_history).setOnClickListener {
            finish()
        }
    }

    private fun setupChart() {
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.setExtraOffsets(15f, 15f, 15f, 15f)

        val xAxis = lineChart.xAxis
        xAxis.textColor = Color.WHITE
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)

        val leftAxis = lineChart.axisLeft
        leftAxis.textColor = Color.WHITE
        leftAxis.gridColor = Color.parseColor("#40FFFFFF")
        leftAxis.axisMinimum = 0f
        leftAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String = "₱${value.toInt()}"
        }

        lineChart.axisRight.isEnabled = false
        lineChart.legend.textColor = Color.WHITE
        lineChart.animateX(800)
    }

    private fun filterOrders(chipId: Int) {
        val calendar = Calendar.getInstance()
        val now = calendar.time
        
        val filtered = when (chipId) {
            R.id.chip_today -> {
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now)
                allOrders.filter { it.orderDate.startsWith(todayStr) }
            }
            R.id.chip_week -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                allOrders.filter { isAfter(it.orderDate, calendar.time) }
            }
            R.id.chip_month -> {
                val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(now)
                allOrders.filter { it.orderDate.startsWith(currentMonth) }
            }
            R.id.chip_year -> {
                val currentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(now)
                allOrders.filter { it.orderDate.startsWith(currentYear) }
            }
            else -> allOrders
        }

        adapter.updateOrders(filtered.reversed())
        updateChart(filtered, chipId)
    }

    private fun isAfter(dateStr: String, threshold: Date): Boolean {
        if (dateStr.length < 10) return false
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr.substring(0, 10))
            date?.after(threshold) ?: false
        } catch (e: Exception) { false }
    }

    private fun updateChart(orders: List<Orders>, chipId: Int) {
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()
        val calendar = Calendar.getInstance()

        when (chipId) {
            R.id.chip_today -> {
                val hourlyData = orders.groupBy { 
                    if (it.orderDate.length >= 13) it.orderDate.substring(11, 13) else "00"
                }.mapValues { it.value.sumOf { o -> o.orderTotal } }
                for (h in 0..23) {
                    val hStr = String.format(Locale.getDefault(), "%02d", h)
                    entries.add(Entry(h.toFloat(), (hourlyData[hStr] ?: 0.0).toFloat()))
                    labels.add("${h}h")
                }
            }
            R.id.chip_week -> {
                val dailyData = orders.groupBy { 
                    if (it.orderDate.length >= 10) it.orderDate.substring(0, 10) else ""
                }.mapValues { it.value.sumOf { o -> o.orderTotal } }
                calendar.add(Calendar.DAY_OF_YEAR, -6)
                for (i in 0..6) {
                    val dStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
                    labels.add(SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time))
                    entries.add(Entry(i.toFloat(), (dailyData[dStr] ?: 0.0).toFloat()))
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            R.id.chip_month -> {
                val dailyData = orders.groupBy { 
                    if (it.orderDate.length >= 10) it.orderDate.substring(8, 10) else ""
                }.mapValues { it.value.sumOf { o -> o.orderTotal } }
                val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                for (d in 1..maxDays) {
                    val dStr = String.format(Locale.getDefault(), "%02d", d)
                    entries.add(Entry(d.toFloat(), (dailyData[dStr] ?: 0.0).toFloat()))
                    labels.add(d.toString())
                }
            }
            R.id.chip_year -> {
                val monthlyData = orders.groupBy { 
                    if (it.orderDate.length >= 7) it.orderDate.substring(5, 7) else ""
                }.mapValues { it.value.sumOf { o -> o.orderTotal } }
                val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                for (m in 1..12) {
                    val mStr = String.format(Locale.getDefault(), "%02d", m)
                    entries.add(Entry(m.toFloat(), (monthlyData[mStr] ?: 0.0).toFloat()))
                    labels.add(monthNames[m-1])
                }
            }
        }

        lineChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val idx = value.toInt()
                return when (chipId) {
                    R.id.chip_today -> if (idx % 4 == 0 && idx < labels.size) labels[idx] else ""
                    R.id.chip_month -> if (idx % 5 == 0 && idx < labels.size) labels[idx] else ""
                    R.id.chip_year -> if (idx > 0 && idx <= 12) labels[idx-1] else ""
                    else -> if (idx >= 0 && idx < labels.size) labels[idx] else ""
                }
            }
        }

        val dataSet = LineDataSet(entries, "Revenue")
        dataSet.color = Color.CYAN
        dataSet.setCircleColor(Color.WHITE)
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.CYAN
        dataSet.fillAlpha = 50
        dataSet.valueTextColor = Color.WHITE
        
        lineChart.data = LineData(dataSet)
        lineChart.invalidate()
    }
}