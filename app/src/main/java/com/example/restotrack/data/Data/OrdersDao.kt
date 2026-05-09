package com.example.restotrack.data.Data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface OrdersDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Orders)

    @Query("SELECT * FROM orders WHERE orderDate = :orderDate")
    fun getOrdersByDate(orderDate: String): LiveData<List<Orders>>

    @Query("SELECT * FROM orders WHERE orderStatus = :orderStatus")
    fun getOrdersByStatus(orderStatus: String): LiveData<List<Orders>>

    @Query("SELECT * FROM orders WHERE orderTotal = :orderTotal")
    fun getOrdersByTotal(orderTotal: Double): LiveData<List<Orders>>

    @Query("SELECT * FROM orders")
    fun getAllOrders(): LiveData<List<Orders>>


}