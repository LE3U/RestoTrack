package com.example.restotrack.util

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Menu

class InventoryAdapter(
    private var menuList: List<Menu>,
    private val onDeleteClick: ((Menu) -> Unit)? = null,
    private val onAddClick: ((Menu) -> Unit)? = null,
    private val onMinusClick: ((Menu) -> Unit)? = null,
    private var selectedItems: Map<Menu, Int>? = null
) : RecyclerView.Adapter<InventoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.dish_name)
        val price: TextView = view.findViewById(R.id.dish_price)
        val image: ImageView = view.findViewById(R.id.dish_image)
        val deleteBtn: ImageView = view.findViewById(R.id.btn_delete_dish)
        val addBtn: ImageView = view.findViewById(R.id.btn_add_to_order)
        
        val layoutCounter: LinearLayout = view.findViewById(R.id.layout_counter)
        val btnPlus: ImageView = view.findViewById(R.id.btn_plus)
        val btnMinus: ImageView = view.findViewById(R.id.btn_minus)
        val tvCount: TextView = view.findViewById(R.id.tv_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.inventory_item_layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = menuList[position]
        holder.name.text = item.name
        holder.price.text = "Php ${String.format("%.2f", item.price)}"
        
        if (item.image.isNotEmpty()) {
            try {
                holder.image.setImageURI(Uri.parse(item.image))
            } catch (e: Exception) {
                holder.image.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Delete button
        if (onDeleteClick != null) {
            holder.deleteBtn.visibility = View.VISIBLE
            holder.deleteBtn.setOnClickListener { onDeleteClick.invoke(item) }
        } else {
            holder.deleteBtn.visibility = View.GONE
        }

        // Counter/Add logic
        if (onAddClick != null || onMinusClick != null) {
            val count = selectedItems?.get(item) ?: 0
            
            if (count > 0) {
                holder.addBtn.visibility = View.GONE
                holder.layoutCounter.visibility = View.VISIBLE
                holder.tvCount.text = count.toString()
            } else {
                holder.addBtn.visibility = View.VISIBLE
                holder.layoutCounter.visibility = View.GONE
            }

            holder.btnPlus.setOnClickListener { onAddClick?.invoke(item) }
            holder.btnMinus.setOnClickListener { onMinusClick?.invoke(item) }
            holder.addBtn.setOnClickListener { onAddClick?.invoke(item) }
        } else {
            holder.addBtn.visibility = View.GONE
            holder.layoutCounter.visibility = View.GONE
        }
    }

    override fun getItemCount() = menuList.size

    fun updateList(newList: List<Menu>) {
        menuList = newList
        notifyDataSetChanged()
    }

    fun updateSelectedItems(items: Map<Menu, Int>) {
        selectedItems = items
        notifyDataSetChanged()
    }
}