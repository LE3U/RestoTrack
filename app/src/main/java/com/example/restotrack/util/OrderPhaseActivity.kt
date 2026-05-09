package com.example.restotrack.util

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.restotrack.R
import com.example.restotrack.util.MenuViewModel

class OrderPhaseActivity : Fragment(R.layout.phase_order_page) {

    private lateinit var adapter: InventoryAdapter
    private val orderViewModel: OrderViewModel by activityViewModels()
    private val menuViewModel: MenuViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_order_items)
        val cancelButton = view.findViewById<Button>(R.id.cancel_phase1)
        val placeOrderButton = view.findViewById<Button>(R.id.btn_place_order)

        adapter = InventoryAdapter(
            menuList = emptyList(),
            onAddClick = { menu -> orderViewModel.addItem(menu) },
            onMinusClick = { menu -> orderViewModel.removeItem(menu) },
            selectedItems = orderViewModel.selectedItems.value
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        // Observe menu from database
        menuViewModel.allMenu.observe(viewLifecycleOwner) { menuList ->
            adapter.updateList(menuList)
        }

        // Observe selected items to update counters
        orderViewModel.selectedItems.observe(viewLifecycleOwner) { items ->
            adapter.updateSelectedItems(items)
        }

        cancelButton.setOnClickListener {
            activity?.finish()
        }

        placeOrderButton.setOnClickListener {
            if (orderViewModel.getTotal() > 0) {
                val viewPager = activity?.findViewById<ViewPager2>(R.id.view_pager)
                viewPager?.currentItem = 1
            } else {
                Toast.makeText(context, "Please select at least one item", Toast.LENGTH_SHORT).show()
            }
        }
    }
}