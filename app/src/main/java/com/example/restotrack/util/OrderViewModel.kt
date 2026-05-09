package com.example.restotrack.util

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.restotrack.Repository.OrdersRespository
import com.example.restotrack.data.Data.Database
import com.example.restotrack.data.Data.Menu
import com.example.restotrack.data.Data.Orders
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: OrdersRespository
    val allOrders: LiveData<List<Orders>>

    private val _selectedItems = MutableLiveData<MutableMap<Menu, Int>>(mutableMapOf())
    val selectedItems: LiveData<MutableMap<Menu, Int>> = _selectedItems

    init {
        val ordersDao = Database.getDatabase(application).ordersDao()
        repository = OrdersRespository(ordersDao)
        allOrders = repository.allOrders
    }

    fun getOrdersByDate(date: String): LiveData<List<Orders>> {
        return repository.getOrdersByDate(date)
    }

    fun getOrdersByStatus(status: String): LiveData<List<Orders>> {
        return repository.getOrdersByStatus(status)
    }

    fun getOrdersByTotal(total: Double): LiveData<List<Orders>> {
        return repository.getOrdersByTotal(total)
    }

    fun addItem(menu: Menu) {
        val current = _selectedItems.value ?: mutableMapOf()
        current[menu] = (current[menu] ?: 0) + 1
        _selectedItems.value = current
    }

    fun removeItem(menu: Menu) {
        val current = _selectedItems.value ?: mutableMapOf()
        val count = current[menu] ?: 0
        if (count > 1) {
            current[menu] = count - 1
        } else {
            current.remove(menu)
        }
        _selectedItems.value = current
    }

    fun clearOrder() {
        _selectedItems.value = mutableMapOf()
    }

    fun getTotal(): Double {
        var total = 0.0
        _selectedItems.value?.forEach { (menu, count) ->
            total += menu.price * count
        }
        return total
    }

    fun saveOrder(order: Orders) = viewModelScope.launch {
        repository.insert(order)
    }
}