package com.example.restotrack.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.widget.ViewPager2
import com.example.restotrack.R
import com.example.restotrack.data.Data.Orders
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class PaymentPhaseActivity : Fragment(R.layout.phase_payment_page) {

    private val orderViewModel: OrderViewModel by activityViewModels()
    private var currentPhotoPath: String? = null
    private var photoUri: Uri? = null
    private lateinit var ivReceiptPreview: ImageView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(context, "Camera permission is required to take a photo of the receipt", Toast.LENGTH_LONG).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            ivReceiptPreview.visibility = View.VISIBLE
            ivReceiptPreview.setImageURI(photoUri)
        } else {
            currentPhotoPath = null
            Toast.makeText(context, "Failed to capture photo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTitle = view.findViewById<TextView>(R.id.tv_payment_title)
        val tvAmount = view.findViewById<TextView>(R.id.tv_payment_amount)
        val layoutOptions = view.findViewById<LinearLayout>(R.id.layout_payment_options)
        val layoutGcash = view.findViewById<LinearLayout>(R.id.layout_gcash_qr)
        val layoutCash = view.findViewById<LinearLayout>(R.id.layout_cash_payment)
        val layoutSuccess = view.findViewById<LinearLayout>(R.id.layout_payment_success)
        
        val btnGcash = view.findViewById<Button>(R.id.btn_pay_gcash)
        val btnCash = view.findViewById<Button>(R.id.btn_pay_cash)
        val btnConfirmGcash = view.findViewById<Button>(R.id.btn_confirm_gcash_paid)
        val btnConfirmCash = view.findViewById<Button>(R.id.btn_confirm_cash_paid)
        val btnFinish = view.findViewById<Button>(R.id.btn_finish_order)
        val btnBack = view.findViewById<Button>(R.id.btn_back_to_checkout)
        val btnTakePhoto = view.findViewById<Button>(R.id.btn_take_photo)
        
        val tvGcashNumber = view.findViewById<TextView>(R.id.tv_gcash_number)
        val ivGcashQr = view.findViewById<ImageView>(R.id.iv_gcash_qr)
        val etReference = view.findViewById<EditText>(R.id.et_gcash_reference)
        ivReceiptPreview = view.findViewById(R.id.iv_receipt_preview)

        val sharedPref = activity?.getSharedPreferences("RestoTrackPrefs", Context.MODE_PRIVATE)
        val gcashNumber = sharedPref?.getString("gcash_number", "Not Set")
        tvGcashNumber.text = "GCash: $gcashNumber"

        val context = requireContext()
        val qrFile = File(context.filesDir, "gcash_qr.png")
        if (qrFile.exists()) {
            val bitmap = BitmapFactory.decodeFile(qrFile.absolutePath)
            if (bitmap != null) {
                ivGcashQr.setImageBitmap(bitmap)
            }
        }

        orderViewModel.selectedItems.observe(viewLifecycleOwner) {
            tvAmount.text = "Amount to Pay: Php ${String.format("%.2f", orderViewModel.getTotal())}"
        }

        btnTakePhoto.setOnClickListener {
            checkPermissionAndLaunchCamera()
        }

        btnGcash.setOnClickListener {
            layoutOptions.visibility = View.GONE
            layoutGcash.visibility = View.VISIBLE
        }

        btnCash.setOnClickListener {
            layoutOptions.visibility = View.GONE
            layoutCash.visibility = View.VISIBLE
        }

        btnConfirmGcash.setOnClickListener {
            val ref = etReference.text.toString().trim()
            if (ref.isNotEmpty() && currentPhotoPath != null) {
                showSuccessLayout("GCash", ref, currentPhotoPath)
            } else if (currentPhotoPath == null) {
                Toast.makeText(context, "Please take a photo of the receipt", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Please enter the reference number", Toast.LENGTH_SHORT).show()
            }
        }

        btnConfirmCash.setOnClickListener {
            showSuccessLayout("Cash", null, null)
        }

        btnFinish.setOnClickListener {
            activity?.finish()
        }

        btnBack.setOnClickListener {
            if (layoutOptions.visibility == View.VISIBLE) {
                val viewPager = activity?.findViewById<ViewPager2>(R.id.view_pager)
                viewPager?.currentItem = 1
            } else {
                layoutOptions.visibility = View.VISIBLE
                layoutGcash.visibility = View.GONE
                layoutCash.visibility = View.GONE
                btnBack.visibility = View.VISIBLE
            }
        }
    }

    private fun checkPermissionAndLaunchCamera() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        val photoFile = createPhotoFile()
        photoFile?.also {
            photoUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                it
            )
            takePictureLauncher.launch(photoUri)
        }
    }

    private fun createPhotoFile(): File? {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = requireContext().getExternalFilesDir("Receipts")
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs()
        }
        return File.createTempFile("RECEIPT_${timeStamp}_", ".jpg", storageDir).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun showSuccessLayout(method: String, reference: String?, photoPath: String?) {
        val total = orderViewModel.getTotal()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val summaryBuilder = StringBuilder()
        orderViewModel.selectedItems.value?.forEach { (menu, count) ->
            if (count > 0) {
                summaryBuilder.append("${menu.name} x$count, ")
            }
        }
        var summary = summaryBuilder.toString()
        if (summary.endsWith(", ")) {
            summary = summary.substring(0, summary.length - 2)
        }

        val order = Orders().apply {
            this.orderDate = dateString
            this.orderTotal = total
            this.orderStatus = "Completed ($method)"
            this.orderSummary = summary
            this.referenceNumber = reference
            this.receiptPhotoPath = photoPath
        }

        orderViewModel.saveOrder(order)
        orderViewModel.clearOrder()

        val layoutGcash = view?.findViewById<LinearLayout>(R.id.layout_gcash_qr)
        val layoutCash = view?.findViewById<LinearLayout>(R.id.layout_cash_payment)
        val layoutSuccess = view?.findViewById<LinearLayout>(R.id.layout_payment_success)
        val btnBack = view?.findViewById<Button>(R.id.btn_back_to_checkout)
        val tvTitle = view?.findViewById<TextView>(R.id.tv_payment_title)
        val tvRef = view?.findViewById<TextView>(R.id.tv_success_reference)

        tvTitle?.text = "Transaction Details"
        layoutGcash?.visibility = View.GONE
        layoutCash?.visibility = View.GONE
        layoutSuccess?.visibility = View.VISIBLE
        btnBack?.visibility = View.GONE

        if (reference != null) {
            tvRef?.visibility = View.VISIBLE
            tvRef?.text = "Ref: $reference"
        } else {
            tvRef?.visibility = View.GONE
        }

        view?.findViewById<TextView>(R.id.tv_success_total)?.text = "Total: Php ${String.format("%.2f", total)}"
        view?.findViewById<TextView>(R.id.tv_success_method)?.text = "Method: $method"
        view?.findViewById<TextView>(R.id.tv_success_date)?.text = "Date: $dateString"
    }
}
