package com.example.restotrack.util

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.restotrack.Repository.MenuRespository
import com.example.restotrack.data.Data.Database
import com.example.restotrack.data.Data.Menu
import kotlinx.coroutines.launch

class MenuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MenuRespository
    val allMenu: LiveData<List<Menu>>

    init {
        val menuDao = Database.getDatabase(application).menuDao()
        repository = MenuRespository(menuDao)
        allMenu = repository.allMenu
    }

    fun insert(menu: Menu) = viewModelScope.launch {
        repository.insert(menu)
    }

    fun delete(menu: Menu) = viewModelScope.launch {
        repository.delete(menu)
    }
}