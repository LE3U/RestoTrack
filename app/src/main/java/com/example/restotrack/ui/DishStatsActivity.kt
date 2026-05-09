package com.example.restotrack.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Orders
import com.example.restotrack.util.ExcelExporter
import com.example.restotrack.util.OrderViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

class DishStatsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val orderViewModel: OrderViewModel by viewModels()
    private var allOrders: List<Orders> = emptyList()
    private var sortedDishes: List<Pair<String, Int>> = emptyList()
    private var currentFilterTitle: String = "This Week"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dish_stats)

        recyclerView = findViewById(R.id.rv_top_dishes)
        recyclerView.layoutManager = LinearLayoutManager(this)

        orderViewModel.allOrders.observe(this) { orders ->
            allOrders = orders
            calculateStats(R.id.chip_stats_week) 
        }

        val chipGroup = findViewById<ChipGroup>(R.id.chip_group_stats)
        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            currentFilterTitle = chip?.text?.toString() ?: "Stats"
            calculateStats(checkedId)
        }

        findViewById<ImageView>(R.id.btn_export_stats).setOnClickListener {
            if (sortedDishes.isNotEmpty()) {
                ExcelExporter.exportDishStatsToExcel(this, sortedDishes, currentFilterTitle)
            }
        }

        findViewById<TextView>(R.id.exit_stats).setOnClickListener {
            finish()
        }
    }

    private fun calculateStats(chipId: Int) {
        val calendar = Calendar.getInstance()
        val now = calendar.time

        val filteredOrders = when (chipId) {
            R.id.chip_stats_week -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                allOrders.filter { isAfter(it.orderDate, calendar.time) }
            }
            R.id.chip_stats_month -> {
                val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(now)
                allOrders.filter { it.orderDate.startsWith(currentMonth) }
            }
            R.id.chip_stats_year -> {
                val currentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(now)
                allOrders.filter { it.orderDate.startsWith(currentYear) }
            }
            else -> allOrders
        }

        val dishCounts = mutableMapOf<String, Int>()

        filteredOrders.forEach { order ->
            val summary = order.orderSummary
            if (summary.isNotEmpty()) {
                val items = summary.split(", ")
                items.forEach { item ->
                    val parts = item.split(" x")
                    if (parts.size == 2) {
                        val name = parts[0]
                        val qty = parts[1].toIntOrNull() ?: 0
                        dishCounts[name] = (dishCounts[name] ?: 0) + qty
                    }
                }
            }
        }

        sortedDishes = dishCounts.toList().sortedByDescending { it.second }
        recyclerView.adapter = TopDishesAdapter(sortedDishes)
    }

    private fun isAfter(dateStr: String, threshold: Date): Boolean {
        if (dateStr.isEmpty()) return false
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
            date?.after(threshold) ?: false
        } catch (e: Exception) { false }
    }

    class TopDishesAdapter(private val dishes: List<Pair<String, Int>>) :
        RecyclerView.Adapter<TopDishesAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val rank: TextView = view.findViewById(R.id.tv_rank)
            val name: TextView = view.findViewById(R.id.tv_dish_name)
            val count: TextView = view.findViewById(R.id.tv_sold_count)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_top_dish, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val (name, count) = dishes[position]
            holder.rank.text = (position + 1).toString()
            holder.name.text = name
            holder.count.text = "$count Sold"
        }

        override fun getItemCount() = dishes.size
    }
}