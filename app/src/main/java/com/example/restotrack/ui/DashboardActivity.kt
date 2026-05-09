package com.example.restotrack.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.restotrack.R
import com.example.restotrack.data.Data.Database
import com.google.android.material.navigation.NavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dashboard_page_layout)

        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val logoBtn = findViewById<ImageView>(R.id.dashboard_logo)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        
        val cardInventory = findViewById<CardView>(R.id.card_inventory)
        val cardNewOrder = findViewById<CardView>(R.id.card_new_order)
        val cardOrderHistory = findViewById<CardView>(R.id.card_order_history)
        val cardDishStats = findViewById<CardView>(R.id.card_dish_stats)

        val ordersTodayText = findViewById<TextView>(R.id.orders_today)
        val incomeTodayText = findViewById<TextView>(R.id.income_today)

        val userStatus = intent.getStringExtra("USER_STATUS") ?: "employee"
        val isOwner = userStatus == "owner"
        
        // Hide Manage Store if not owner
        val menu = navView.menu
        val manageStoreItem = menu.findItem(R.id.nav_manage_store)
        manageStoreItem?.isVisible = isOwner
        
        cardOrderHistory.visibility = if (isOwner) View.VISIBLE else View.GONE
        cardDishStats.visibility = if (isOwner) View.VISIBLE else View.GONE

        logoBtn.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        val userName = intent.getStringExtra("USER_NAME") ?: getString(R.string.default_user)
        val greetingText = findViewById<TextView>(R.id.greeting_text)
        greetingText.text = getString(R.string.greeting_format, userName)

        val database = Database.getDatabase(this)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        database.ordersDao().getAllOrders().observe(this) { allOrders ->
            val todayOrders = allOrders.filter { it.orderDate.startsWith(today) }
            ordersTodayText.text = todayOrders.size.toString()
            val totalIncome = todayOrders.sumOf { it.orderTotal }
            incomeTodayText.text = "Php ${String.format("%.2f", totalIncome)}"
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_dashboard -> { }
                R.id.nav_order_history -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                }
                R.id.nav_manage_store -> {
                    startActivity(Intent(this, ManageStoreActivity::class.java))
                }
                R.id.nav_logout -> {
                    AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes") { _, _ ->
                            startActivity(Intent(this, LogInActivity::class.java))
                            finish()
                        }
                        .setNegativeButton("No", null)
                        .show()
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        cardInventory.setOnClickListener {
            val intent = Intent(this, InventoryActivity::class.java)
            intent.putExtra("USER_STATUS", userStatus)
            startActivity(intent)
        }

        cardNewOrder.setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
        }

        cardOrderHistory.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        cardDishStats.setOnClickListener {
            startActivity(Intent(this, DishStatsActivity::class.java))
        }
    }
}