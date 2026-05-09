package com.example.restotrack.ui

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restotrack.R
import com.example.restotrack.data.Data.Database
import com.example.restotrack.data.Data.User
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ManageStoreActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var ivQrCode: ImageView
    private lateinit var employeeAdapter: EmployeeAdapter

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivQrCode.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_store)

        // --- GCash Section ---
        val etGcashNumber = findViewById<EditText>(R.id.et_gcash_number)
        ivQrCode = findViewById(R.id.iv_manage_gcash_qr)
        val btnSelectQr = findViewById<Button>(R.id.btn_select_qr)
        val btnSaveGcash = findViewById<Button>(R.id.btn_save_gcash)
        val btnExit = findViewById<TextView>(R.id.exit_manage_store)

        val sharedPref = getSharedPreferences("RestoTrackPrefs", Context.MODE_PRIVATE)
        
        // Load existing GCash data
        etGcashNumber.setText(sharedPref.getString("gcash_number", ""))
        val qrFile = File(filesDir, "gcash_qr.png")
        if (qrFile.exists()) {
            ivQrCode.setImageURI(Uri.fromFile(qrFile))
        }

        btnSelectQr.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        btnSaveGcash.setOnClickListener {
            val newNumber = etGcashNumber.text.toString()
            if (newNumber.length == 11) {
                with(sharedPref.edit()) {
                    putString("gcash_number", newNumber)
                    apply()
                }
                selectedImageUri?.let { saveImageToInternalStorage(it) }
                Toast.makeText(this, "GCash settings saved", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Enter a valid 11-digit number", Toast.LENGTH_SHORT).show()
            }
        }

        // --- Employee Section ---
        val rvEmployees = findViewById<RecyclerView>(R.id.rv_employees)
        rvEmployees.layoutManager = LinearLayoutManager(this)
        
        val database = Database.getDatabase(this)
        database.userDao().getAllUsers().observe(this) { users ->
            val employees = users.filter { it.status == "employee" }
            employeeAdapter = EmployeeAdapter(employees) { user -> confirmDelete(user) }
            rvEmployees.adapter = employeeAdapter
        }

        btnExit.setOnClickListener { finish() }
    }

    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(File(filesDir, "gcash_qr.png")).use { output ->
                    input.copyTo(output)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Delete Employee")
            .setMessage("Are you sure you want to delete ${user.name}?")
            .setPositiveButton("Yes") { _, _ ->
                lifecycleScope.launch {
                    Database.getDatabase(this@ManageStoreActivity).userDao().deleteUser(user)
                    Toast.makeText(this@ManageStoreActivity, "Employee deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    class EmployeeAdapter(
        private val users: List<User>,
        private val onDelete: (User) -> Unit
    ) : RecyclerView.Adapter<EmployeeAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.employee_name)
            val deleteBtn: ImageView = view.findViewById(R.id.btn_delete_employee)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_employee, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val user = users[position]
            holder.name.text = user.name
            holder.deleteBtn.setOnClickListener { onDelete(user) }
        }

        override fun getItemCount() = users.size
    }
}