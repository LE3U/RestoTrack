package com.example.restotrack.data.Data

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "menu")
class Menu {
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
    var name: String = ""
    var price: Double = 0.0
    var image: String = ""
}