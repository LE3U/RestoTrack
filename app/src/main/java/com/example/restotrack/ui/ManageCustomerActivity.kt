package com.example.restotrack.ui

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.restotrack.R
import java.io.File
import java.io.FileOutputStream

class ManageCustomerActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var ivQrCode: ImageView

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivQrCode.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_customer)

        val etGcashNumber = findViewById<EditText>(R.id.et_gcash_number)
        ivQrCode = findViewById(R.id.iv_manage_gcash_qr)
        val btnSelectQr = findViewById<Button>(R.id.btn_select_qr)
        val btnSave = findViewById<Button>(R.id.btn_save_gcash)
        val btnExit = findViewById<TextView>(R.id.exit_manage_customer)

        val sharedPref = getSharedPreferences("RestoTrackPrefs", Context.MODE_PRIVATE)
        
        // Load existing data
        val savedNumber = sharedPref.getString("gcash_number", "")
        etGcashNumber.setText(savedNumber)
        
        // Load saved QR code from internal storage if it exists
        val qrFile = File(filesDir, "gcash_qr.png")
        if (qrFile.exists()) {
            ivQrCode.setImageURI(Uri.fromFile(qrFile))
        }

        btnSelectQr.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        btnSave.setOnClickListener {
            val newNumber = etGcashNumber.text.toString()
            if (newNumber.length == 11) {
                // Save number
                with(sharedPref.edit()) {
                    putString("gcash_number", newNumber)
                    apply()
                }
                
                // Save image to internal storage if a new one was selected
                selectedImageUri?.let { uri ->
                    saveImageToInternalStorage(uri)
                }
                
                Toast.makeText(this, "Store settings saved successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a valid 11-digit number", Toast.LENGTH_SHORT).show()
            }
        }

        btnExit.setOnClickListener {
            finish()
        }
    }

    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val outputFile = File(filesDir, "gcash_qr.png")
            val outputStream = FileOutputStream(outputFile)
            
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to save QR code image", Toast.LENGTH_SHORT).show()
        }
    }
}