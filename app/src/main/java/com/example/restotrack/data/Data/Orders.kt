package com.example.restotrack.data.Data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
class Orders {
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
    var orderDate: String = ""
    var orderStatus: String = ""
    var orderTotal: Double = 0.0
    var orderSummary: String = "" 
    var referenceNumber: String? = null // For GCash reference verification
    var receiptPhotoPath: String? = null // Path to the photo of the GCash receipt
}
