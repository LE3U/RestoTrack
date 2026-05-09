package com.example.restotrack.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Menu
import com.example.restotrack.util.InventoryAdapter
import com.example.restotrack.util.MenuViewModel

class InventoryActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private var ivPreview: ImageView? = null
    private lateinit var adapter: InventoryAdapter
    private val menuViewModel: MenuViewModel by viewModels()

    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            selectedImageUri = it
            ivPreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inventory_page_layout)

        val userStatus = intent.getStringExtra("USER_STATUS") ?: "employee"
        val isOwner = userStatus == "owner"

        val exitBtn = findViewById<Button>(R.id.btn_back)
        val addBtn = findViewById<Button>(R.id.btn_add)
        val recyclerView = findViewById<RecyclerView>(R.id.rv_inventory)

        // Only show Add button if owner
        addBtn.visibility = if (isOwner) View.VISIBLE else View.GONE

        adapter = InventoryAdapter(
            menuList = emptyList(),
            onDeleteClick = if (isOwner) { menu -> confirmDelete(menu) } else null
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        menuViewModel.allMenu.observe(this) { menuList ->
            adapter.updateList(menuList)
        }

        exitBtn.setOnClickListener {
            finish()
        }

        addBtn.setOnClickListener {
            showAddDishDialog()
        }
    }

    private fun confirmDelete(menu: Menu) {
        AlertDialog.Builder(this)
            .setTitle("Delete Dish")
            .setMessage("Are you sure you want to delete ${menu.name}?")
            .setPositiveButton("Delete") { _, _ ->
                menuViewModel.delete(menu)
                Toast.makeText(this, "${menu.name} deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddDishDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_dish, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_dish_name)
        val etPrice = dialogView.findViewById<EditText>(R.id.et_dish_price)
        ivPreview = dialogView.findViewById(R.id.iv_dish_preview)
        val btnSelectImage = dialogView.findViewById<Button>(R.id.btn_select_image)

        selectedImageUri = null 

        btnSelectImage?.setOnClickListener {
            getImage.launch("image/*")
        }

        ivPreview?.setOnClickListener {
            getImage.launch("image/*")
        }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString().trim()
                val priceStr = etPrice.text.toString().trim()
                val imageUriString = selectedImageUri?.toString() ?: ""

                if (name.isNotEmpty() && priceStr.isNotEmpty()) {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    val newDish = Menu().apply {
                        this.name = name
                        this.price = price
                        this.image = imageUriString
                    }
                    menuViewModel.insert(newDish)
                    Toast.makeText(this, "$name added to menu", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please fill in Name and Price", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}