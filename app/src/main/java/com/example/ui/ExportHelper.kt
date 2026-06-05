package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportHelper {

    fun exportToCsv(context: Context, transactions: List<TransactionEntity>, currencySymbol: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val csvHeader = "Date,Type,Category,Wallet,Amount($currencySymbol),Note\n"
        val sb = StringBuilder(csvHeader)

        for (tx in transactions) {
            val dateStr = dateFormat.format(Date(tx.date))
            val noteSanitized = tx.note.replace("\"", "\"\"")
            sb.append("\"$dateStr\",\"${tx.type}\",\"${tx.category}\",\"${tx.wallet}\",${tx.amount},\"$noteSanitized\"\n")
        }

        try {
            val fileName = "HisabKitab_Report_${System.currentTimeMillis()}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)
            val fos = FileOutputStream(file)
            fos.write(sb.toString().toByteArray())
            fos.close()

            shareFile(context, file, "text/csv")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportToPdf(
        context: Context,
        transactions: List<TransactionEntity>,
        currencySymbol: String,
        totalIncome: Double,
        totalExpense: Double,
        totalBalance: Double
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 dimensions
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = 0xFF1B2C21.toInt() // Dark Fintech Green
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val subtitlePaint = Paint().apply {
            color = 0xFF4B5563.toInt()
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val headerPaint = Paint().apply {
            color = 0xFF10B981.toInt() // Primary Emerald
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val bodyPaint = Paint().apply {
            color = 0xFF111827.toInt()
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val footerPaint = Paint().apply {
            color = 0xFF4B5563.toInt()
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }

        // Draw Title Frame
        canvas.drawRect(30f, 30f, 565f, 90f, Paint().apply { color = 0xFFE6F4EA.toInt() })
        canvas.drawText("HisabKitab BD Financial Statement", 45f, 60f, titlePaint)
        
        val reportDateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText("Generated on: $reportDateStr", 45f, 78f, subtitlePaint)

        // Draw Summary Card Block
        var currentY = 120f
        canvas.drawRect(30f, currentY, 565f, currentY + 60f, Paint().apply { color = 0xFFF3F4F6.toInt() })
        canvas.drawText("Summary Stats:", 45f, currentY + 20f, headerPaint)
        
        // Income
        val textIncome = "Total Income: $currencySymbol ${String.format("%.2f", totalIncome)}"
        canvas.drawText(textIncome, 45f, currentY + 45f, bodyPaint)
        // Expense
        val textExpense = "Total Spend: $currencySymbol ${String.format("%.2f", totalExpense)}"
        canvas.drawText(textExpense, 220f, currentY + 45f, bodyPaint)
        // Net Balance
        val textBal = "Net Cash Flow: $currencySymbol ${String.format("%.2f", totalBalance)}"
        canvas.drawText(textBal, 390f, currentY + 45f, Paint(bodyPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })

        currentY += 90f

        // Draw Table Headings
        canvas.drawText("Date", 40f, currentY, headerPaint)
        canvas.drawText("Type", 120f, currentY, headerPaint)
        canvas.drawText("Category", 200f, currentY, headerPaint)
        canvas.drawText("Wallet", 310f, currentY, headerPaint)
        canvas.drawText("Amount", 400f, currentY, headerPaint)
        canvas.drawText("Note", 480f, currentY, headerPaint)

        // Line separator
        canvas.drawLine(30f, currentY + 6f, 565f, currentY + 6f, Paint().apply { color = 0xFFCCCCCC.toInt() })
        currentY += 22f

        // Populate Table (Up to 25 items on first page)
        val displayedTransactions = transactions.take(25)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (tx in displayedTransactions) {
            val dateStr = dateFormat.format(Date(tx.date))
            canvas.drawText(dateStr, 40f, currentY, bodyPaint)
            
            // Color code type
            val typePaint = Paint(bodyPaint).apply {
                color = if (tx.type == "INCOME") 0xFF10B981.toInt() else 0xFFEF4444.toInt()
            }
            canvas.drawText(tx.type, 120f, currentY, typePaint)
            canvas.drawText(tx.category, 200f, currentY, bodyPaint)
            canvas.drawText(tx.wallet, 310f, currentY, bodyPaint)
            
            val amtText = "$currencySymbol ${String.format("%.1f", tx.amount)}"
            canvas.drawText(amtText, 400f, currentY, bodyPaint)
            
            val noteTruncated = if (tx.note.length > 14) tx.note.take(12) + ".." else tx.note
            canvas.drawText(noteTruncated, 480f, currentY, bodyPaint)

            canvas.drawLine(30f, currentY + 4f, 565f, currentY + 4f, Paint().apply { color = 0xFFF3F4F6.toInt() })
            currentY += 20f
        }

        // Footer note
        canvas.drawText("Thank you for using HisabKitab BD – Your offline secure money manager.", 40f, 810f, footerPaint)

        pdfDocument.finishPage(page)

        try {
            val fileName = "HisabKitab_Statement_${System.currentTimeMillis()}.pdf"
            val file = File(context.getExternalFilesDir(null), fileName)
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            shareFile(context, file, "application/pdf")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val authority = "com.aistudio.hisabkitabbd.jxmpzq.fileprovider"
        val uri: Uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share HisabKitab File"))
    }
}
