package com.example.restotrack.util

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.restotrack.R
import com.example.restotrack.data.Data.Orders
import java.text.SimpleDateFormat
import java.util.*

class CheckoutPhaseActivity : Fragment(R.layout.phase_checkout_page) {

    private val orderViewModel: OrderViewModel by activityViewModels()
    private lateinit var adapter: InventoryAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_summary_items)
        val tvTotal = view.findViewById<TextView>(R.id.tv_total_price)
        val btnCheckout = view.findViewById<Button>(R.id.btn_checkout)
        val btnBack = view.findViewById<Button>(R.id.cancel_phase2)

        adapter = InventoryAdapter(
            menuList = emptyList(),
            onAddClick = { menu -> orderViewModel.addItem(menu) },
            onMinusClick = { menu -> orderViewModel.removeItem(menu) },
            selectedItems = orderViewModel.selectedItems.value
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        orderViewModel.selectedItems.observe(viewLifecycleOwner) { items ->
            val list = items.keys.toList()
            adapter.updateList(list)
            adapter.updateSelectedItems(items)
            tvTotal.text = "Total: Php ${String.format("%.2f", orderViewModel.getTotal())}"
        }

        btnBack.setOnClickListener {
            val viewPager = activity?.findViewById<ViewPager2>(R.id.view_pager)
            viewPager?.currentItem = 0
        }

        btnCheckout.setOnClickListener {
            val total = orderViewModel.getTotal()
            if (total > 0) {
                // Navigate to Payment Phase instead of saving immediately
                val viewPager = activity?.findViewById<ViewPager2>(R.id.view_pager)
                viewPager?.currentItem = 2
            } else {
                Toast.makeText(context, "No items to checkout", Toast.LENGTH_SHORT).show()
            }
        }
    }
}