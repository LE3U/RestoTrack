package com.example.restotrack.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.restotrack.data.Data.Orders
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelExporter {

    fun exportOrdersToExcel(context: Context, orders: List<Orders>) {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Order History")

            val headerRow = sheet.createRow(0)
            headerRow.createCell(0).setCellValue("Order ID")
            headerRow.createCell(1).setCellValue("Date")
            headerRow.createCell(2).setCellValue("Summary")
            headerRow.createCell(3).setCellValue("Total (Php)")
            headerRow.createCell(4).setCellValue("Status")
            headerRow.createCell(5).setCellValue("Reference No.")
            headerRow.createCell(6).setCellValue("Receipt Path")

            orders.forEachIndexed { index, order ->
                val row = sheet.createRow(index + 1)
                row.createCell(0).setCellValue(order.id.toDouble())
                row.createCell(1).setCellValue(order.orderDate)
                row.createCell(2).setCellValue(order.orderSummary)
                row.createCell(3).setCellValue(order.orderTotal)
                row.createCell(4).setCellValue(order.orderStatus)
                row.createCell(5).setCellValue(order.referenceNumber ?: "N/A")
                row.createCell(6).setCellValue(order.receiptPhotoPath ?: "No Photo")
            }

            val datePart = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val fileName = "Orders_$datePart.xlsx"

            saveToDownloads(context, workbook, fileName)
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportDishStatsToExcel(context: Context, dishes: List<Pair<String, Int>>, title: String) {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Dish Stats")

            val headerRow = sheet.createRow(0)
            headerRow.createCell(0).setCellValue("Rank")
            headerRow.createCell(1).setCellValue("Dish Name")
            headerRow.createCell(2).setCellValue("Total Sold")

            dishes.forEachIndexed { index, dish ->
                val row = sheet.createRow(index + 1)
                row.createCell(0).setCellValue((index + 1).toDouble())
                row.createCell(1).setCellValue(dish.first)
                row.createCell(2).setCellValue(dish.second.toDouble())
            }

            val datePart = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val sanitizedTitle = title.replace(" ", "_")
            val fileName = "DishStats_${sanitizedTitle}_$datePart.xlsx"

            saveToDownloads(context, workbook, fileName)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToDownloads(context: Context, workbook: XSSFWorkbook, fileName: String) {
        val outputStream: OutputStream?
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            outputStream = uri?.let { resolver.openOutputStream(it) }
        } else {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            outputStream = FileOutputStream(file)
        }

        outputStream?.use {
            workbook.write(it)
            it.flush()
            Toast.makeText(context, "File saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
        }
        workbook.close()
    }
}
