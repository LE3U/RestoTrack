package com.example.restotrack.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.restotrack.R
import com.example.restotrack.util.ViewPagerAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class OrderActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ordering_page_layout)

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        viewPager = findViewById(R.id.view_pager)

        viewPager.adapter = ViewPagerAdapter(this)
        viewPager.isUserInputEnabled = false 

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Order"
                1 -> tab.text = "Check out"
                2 -> tab.text = "Payment"
            }
        }.attach()
    }
}
