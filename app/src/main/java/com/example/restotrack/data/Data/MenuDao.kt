package com.example.restotrack.data.Data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface MenuDao {

    @Query("SELECT * FROM menu WHERE name = :name AND price = :price AND image = :image")
    fun addDish(name: String, price: Double, image: String): LiveData<Menu?>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertMenu(menu: Menu)

    @Delete
    suspend fun deleteMenu(menu: Menu)

    @Query("SELECT * FROM menu")
    fun getAllMenu(): LiveData<List<Menu>>


}