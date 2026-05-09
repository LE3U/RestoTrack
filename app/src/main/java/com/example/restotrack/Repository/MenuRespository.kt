package com.example.restotrack.Repository

import androidx.lifecycle.LiveData
import com.example.restotrack.data.Data.Menu
import com.example.restotrack.data.Data.MenuDao

class MenuRespository(private val menuDao: MenuDao) {

    val allMenu: LiveData<List<Menu>> = menuDao.getAllMenu()

    suspend fun insert(menu: Menu) {
        menuDao.insertMenu(menu)
    }

    suspend fun delete(menu: Menu) {
        menuDao.deleteMenu(menu)
    }
}