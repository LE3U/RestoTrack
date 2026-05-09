package com.example.restotrack.util

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Orders
import java.io.File

class OrderHistoryAdapter(private var orders: List<Orders>) :
    RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val orderId: TextView = view.findViewById(R.id.tv_order_id)
        val orderDate: TextView = view.findViewById(R.id.tv_order_date)
        val orderSummary: TextView = view.findViewById(R.id.tv_order_summary)
        val orderTotal: TextView = view.findViewById(R.id.tv_order_total)
        val orderStatus: TextView = view.findViewById(R.id.tv_order_status)
        val btnViewReceipt: Button = view.findViewById(R.id.btn_view_receipt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderId.text = "Order #${order.id}"
        holder.orderDate.text = order.orderDate
        holder.orderSummary.text = if (order.orderSummary.isNotEmpty()) order.orderSummary else "No details available"
        holder.orderTotal.text = "Php ${String.format("%.2f", order.orderTotal)}"
        holder.orderStatus.text = order.orderStatus
        
        if (order.receiptPhotoPath != null) {
            holder.btnViewReceipt.visibility = View.VISIBLE
            holder.btnViewReceipt.setOnClickListener {
                showReceiptDialog(holder.itemView.context, order.receiptPhotoPath!!)
            }
        } else {
            holder.btnViewReceipt.visibility = View.GONE
        }
    }

    private fun showReceiptDialog(context: android.content.Context, photoPath: String) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_view_receipt, null)
        val imageView = dialogView.findViewById<ImageView>(R.id.iv_full_receipt)
        
        val file = File(photoPath)
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            imageView.setImageBitmap(bitmap)
        }

        AlertDialog.Builder(context)
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }

    override fun getItemCount() = orders.size

    fun updateOrders(newOrders: List<Orders>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}