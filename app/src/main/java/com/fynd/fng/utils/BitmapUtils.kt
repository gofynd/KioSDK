package com.fynd.fng.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BitmapUtils {
    /**
     * Creates a sample receipt bitmap for testing printer functionality
     */
    fun createTestReceiptBitmap(): Bitmap {
        val width = 576 // Standard thermal printer width in pixels (72mm at 203 DPI)
        val height = 800 // Height for receipt
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // White background
        canvas.drawColor(Color.WHITE)
        
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
        }
        
        var yPos = 40f
        val leftMargin = 30f
        val centerX = width / 2f
        
        // Store Header
        paint.apply {
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("KIOSK SAMPLE STORE", centerX, yPos, paint)
        yPos += 35f
        
        // Store Details
        paint.apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("123 Main Street", centerX, yPos, paint)
        yPos += 25f
        canvas.drawText("City, State 12345", centerX, yPos, paint)
        yPos += 25f
        canvas.drawText("Tel: (123) 456-7890", centerX, yPos, paint)
        yPos += 35f
        
        // Divider line
        canvas.drawLine(leftMargin, yPos, width - leftMargin, yPos, paint.apply { strokeWidth = 2f })
        yPos += 25f
        
        // Receipt Header
        paint.apply {
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("RECEIPT", leftMargin, yPos, paint)
        yPos += 30f
        
        // Date and Time
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val currentDateTime = dateFormat.format(Date())
        
        paint.apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("Date: $currentDateTime", leftMargin, yPos, paint)
        yPos += 25f
        canvas.drawText("Receipt #: TST-${System.currentTimeMillis() % 100000}", leftMargin, yPos, paint)
        yPos += 35f
        
        // Divider
        canvas.drawLine(leftMargin, yPos, width - leftMargin, yPos, paint.apply { strokeWidth = 1f })
        yPos += 25f
        
        // Items Header
        paint.apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ITEM", leftMargin, yPos, paint)
        canvas.drawText("QTY", width - 200f, yPos, paint)
        canvas.drawText("PRICE", width - 100f, yPos, paint.apply { textAlign = Paint.Align.RIGHT })
        yPos += 25f
        
        // Divider
        canvas.drawLine(leftMargin, yPos, width - leftMargin, yPos, paint.apply { 
            strokeWidth = 1f
            textAlign = Paint.Align.LEFT
        })
        yPos += 25f
        
        // Sample Items
        paint.apply {
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        
        val items = listOf(
            Triple("Test Item 1", "2", "$10.00"),
            Triple("Test Item 2", "1", "$15.50"),
            Triple("Test Item 3", "3", "$7.25")
        )
        
        items.forEach { (item, qty, price) ->
            canvas.drawText(item, leftMargin, yPos, paint)
            canvas.drawText(qty, width - 200f, yPos, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(price, width - leftMargin, yPos, paint)
            paint.textAlign = Paint.Align.LEFT
            yPos += 25f
        }
        
        yPos += 10f
        
        // Divider
        canvas.drawLine(leftMargin, yPos, width - leftMargin, yPos, paint.apply { strokeWidth = 1f })
        yPos += 25f
        
        // Totals
        paint.apply {
            textSize = 16f
        }
        canvas.drawText("Subtotal:", leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("$49.00", width - leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.LEFT
        yPos += 25f
        
        canvas.drawText("Tax (10%):", leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("$4.90", width - leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.LEFT
        yPos += 30f
        
        // Total
        paint.apply {
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("TOTAL:", leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("$53.90", width - leftMargin, yPos, paint)
        paint.textAlign = Paint.Align.LEFT
        yPos += 35f
        
        // Divider
        canvas.drawLine(leftMargin, yPos, width - leftMargin, yPos, paint.apply { strokeWidth = 2f })
        yPos += 30f
        
        // Payment Info
        paint.apply {
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Payment Method: Cash", centerX, yPos, paint)
        yPos += 40f
        
        // Footer
        paint.apply {
            textSize = 14f
        }
        canvas.drawText("Thank you for your purchase!", centerX, yPos, paint)
        yPos += 25f
        canvas.drawText("Powered by Kio SDK", centerX, yPos, paint)
        yPos += 30f
        
        // Barcode placeholder (simple representation)
        paint.apply {
            textSize = 12f
        }
        canvas.drawText("* * * TEST RECEIPT * * *", centerX, yPos, paint)
        
        return bitmap
    }
}

