package com.example.restotrack.Repository

import androidx.lifecycle.LiveData
import com.example.restotrack.data.Data.Orders
import com.example.restotrack.data.Data.OrdersDao

class OrdersRespository(private val ordersDao: OrdersDao) {

    val allOrders: LiveData<List<Orders>> = ordersDao.getAllOrders()

    suspend fun insert(order: Orders) {
        ordersDao.insertOrder(order)
    }

    fun getOrdersByDate(date: String): LiveData<List<Orders>> {
        return ordersDao.getOrdersByDate(date)
    }

    fun getOrdersByStatus(status: String): LiveData<List<Orders>> {
        return ordersDao.getOrdersByStatus(status)
    }

    fun getOrdersByTotal(total: Double): LiveData<List<Orders>> {
        return ordersDao.getOrdersByTotal(total)
    }
}