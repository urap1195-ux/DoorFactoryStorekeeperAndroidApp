package com.example.doorfactorystorekeeper.ui.inventory

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.doorfactorystorekeeper.data.remote.dto.InventoryReportResponse
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {
    fun generateReportPdf(context: Context, report: InventoryReportResponse): File {
        val pdfDocument = PdfDocument()

        // Настройки страницы (A4)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Настройки кистей (Paint)
        val paintText = Paint().apply { color = Color.BLACK; textSize = 12f }
        val paintBold = Paint().apply { color = Color.BLACK; textSize = 14f; isFakeBoldText = true }
        val paintTitle = Paint().apply { color = Color.BLACK; textSize = 18f; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
        val paintLine = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        var y = 40f
        val marginLeft = 40f
        val pageWidth = 595f
        val contentWidth = pageWidth - marginLeft * 2

        // --- Рисуем заголовок ---
        canvas.drawText("АКТ РЕВИЗИИ ОСТАТКОВ", pageWidth / 2, y, paintTitle)
        y += 20f

        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val dateStr = try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            dateFormat.format(parser.parse(report.startedAt) ?: Date())
        } catch (e: Exception) { report.startedAt }

        canvas.drawText("Ревизия №${report.sessionId} от $dateStr", marginLeft, y, paintText)
        y += 15f
        canvas.drawText("Сотрудник: ${report.employeeName ?: "Неизвестен"}", marginLeft, y, paintText)
        y += 30f

        // --- Рисуем сводку ---
        canvas.drawText("Сводка:", marginLeft, y, paintBold)
        y += 15f
        canvas.drawText("Всего позиций: ${report.totalItems} | Посчитано: ${report.countedItems}", marginLeft, y, paintText)
        y += 15f

        val format = "%,.2f"
        canvas.drawText("Излишки: ${String.format(Locale.getDefault(), format, report.totalSurplusAmount)} руб.", marginLeft, y, paintText)
        y += 15f
        canvas.drawText("Недостачи: ${String.format(Locale.getDefault(), format, report.totalShortageAmount)} руб.", marginLeft, y, paintText)
        y += 30f

        // --- Шапка таблицы ---
        val col1 = marginLeft + 10f
        val col2 = marginLeft + 250f
        val col3 = marginLeft + 330f
        val col4 = marginLeft + 410f
        val col5 = marginLeft + 490f

        canvas.drawText("Наименование", col1, y, paintBold)
        canvas.drawText("Было", col2, y, paintBold)
        canvas.drawText("Стало", col3, y, paintBold)
        canvas.drawText("Расхожд.", col4, y, paintBold)
        y += 5f
        canvas.drawLine(marginLeft, y, pageWidth - marginLeft, y, paintLine)
        y += 15f

        // --- Строки таблицы ---
        for (item in report.items) {
            // Если страница заканчивается - создаем новую
            if (y > 800f) {
                pdfDocument.finishPage(page)
                val nextPageInfo = PdfDocument.PageInfo.Builder(595, 842, pdfDocument.pages.size + 1).create()
                page = pdfDocument.startPage(nextPageInfo)
                canvas = page.canvas
                y = 40f
            }

            // Обрезаем длинные названия
            val name = if (item.materialName.length > 35) item.materialName.substring(0, 32) + "..." else item.materialName
            canvas.drawText(name, col1, y, paintText)
            canvas.drawText(item.expectedQuantity.toString().removeSuffix(".0"), col2, y, paintText)
            canvas.drawText(item.actualQuantity?.toString()?.removeSuffix(".0") ?: "-", col3, y, paintText)

            val diff = item.difference?.toString()?.removeSuffix(".0") ?: "-"
            canvas.drawText(if (item.difference != null && item.difference > 0) "+$diff" else diff, col4, y, paintText)

            y += 20f
        }

        pdfDocument.finishPage(page)

        // --- Сохранение файла ---
        val fileName = "Акт_ревизии_${report.sessionId}.pdf"
        val file = File(context.cacheDir, fileName)
        try {
            pdfDocument.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            pdfDocument.close()
        }
        return file
    }
}