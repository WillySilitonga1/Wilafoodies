package org.example.project.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import org.example.project.model.Transaksi
import org.example.project.model.formatRupiah
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter

var globalAndroidContext: Context? = null

actual fun exportLaporanDanShare(format: String, daftarTransaksi: List<Transaksi>) {
    val ctx = globalAndroidContext ?: return

    try {
        val cacheFolder = File(ctx.cacheDir, "laporan")
        cacheFolder.mkdirs()

        val timeStamp = System.currentTimeMillis()
        val extension = when (format) {
            "Excel" -> "csv"
            "PDF" -> "pdf"
            else -> "json"
        }
        val file = File(cacheFolder, "Laporan_WILAFOODIES_$timeStamp.$extension")

        if (format == "PDF") {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842 // Kertas A4
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var yPos = 60f
            val marginX = 40f
            val endX = pageWidth - marginX

            val colJamX = marginX + 10f
            val colKasirX = 100f
            val colItemX = 180f
            val colMetodeX = 390f
            val colTotalX = 480f

            fun buatHalamanBaru() {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPos = 60f
            }

            fun gambarHeaderTabel() {
                paint.color = Color.parseColor("#F3F4F6")
                canvas.drawRoundRect(marginX, yPos - 15f, endX, yPos + 15f, 6f, 6f, paint)

                paint.color = Color.BLACK
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10f

                canvas.drawText("Waktu", colJamX, yPos, paint)
                canvas.drawText("Kasir", colKasirX, yPos, paint)
                canvas.drawText("Item", colItemX, yPos, paint)
                canvas.drawText("Metode", colMetodeX, yPos, paint)
                canvas.drawText("Total", colTotalX, yPos, paint)

                yPos += 30f
            }

            // 1. Judul Laporan Utama
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 24f
            paint.color = Color.parseColor("#EA580C")
            canvas.drawText("Laporan Penjualan WILAFOODIES", marginX, yPos, paint)

            yPos += 40f

            // ── MENGELOMPOKKAN & MENGURUTKAN TRANSAKSI BERDASARKAN HARI ──
            // Daftar urutan kaku yang akan menjadi patokan laporan
            val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

            val transaksiPerHari = daftarTransaksi
                .groupBy { it.tanggal }
                .toList() // Ubah menjadi List agar bisa diurutkan
                .sortedBy { (tanggal, _) ->
                    // Ambil kata pertama dari "Rabu, 29 Juli 2026", yaitu "Rabu"
                    val namaHari = tanggal.split(",").firstOrNull()?.trim() ?: ""

                    // Cocokkan posisinya dengan urutanHari di atas.
                    // Jika Senin indexnya 0, Selasa 1, Rabu 2 (otomatis tersusun rapi)
                    urutanHari.indexOf(namaHari).takeIf { it != -1 } ?: 99
                }

            // Loop untuk menggambar data yang SUDAH DIURUTKAN
            transaksiPerHari.forEach { (tanggal, listTransaksiHariIni) ->

                if (yPos > pageHeight - 150f) {
                    buatHalamanBaru()
                }

                // Judul Periode Tanggal
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 14f
                paint.color = Color.DKGRAY
                canvas.drawText("Periode: $tanggal", marginX, yPos, paint)
                yPos += 25f

                gambarHeaderTabel()

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 10f
                paint.color = Color.BLACK

                listTransaksiHariIni.forEach { tx ->
                    if (yPos > pageHeight - 100f) {
                        buatHalamanBaru()
                        gambarHeaderTabel()
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        paint.textSize = 10f
                        paint.color = Color.BLACK
                    }

                    val jam = if (tx.waktu.contains("(")) tx.waktu.substringBefore(" (") else tx.waktu
                    val kasir = if (tx.waktu.contains("(")) tx.waktu.substringAfter("(").removeSuffix(")") else "-"

                    var itemText = tx.daftarItem
                    if (itemText.length > 38) itemText = itemText.take(35) + "..."

                    canvas.drawText(jam, colJamX, yPos, paint)
                    canvas.drawText(kasir, colKasirX, yPos, paint)
                    canvas.drawText(itemText, colItemX, yPos, paint)
                    canvas.drawText(tx.metode, colMetodeX, yPos, paint)
                    canvas.drawText(formatRupiah(tx.totalHarga), colTotalX, yPos, paint)

                    paint.color = Color.parseColor("#E5E7EB")
                    paint.strokeWidth = 1f
                    canvas.drawLine(marginX, yPos + 12f, endX, yPos + 12f, paint)
                    paint.color = Color.BLACK

                    yPos += 25f
                }

                // ── SUBTOTAL PER PERIODE HARI ──
                val subtotalHari = listTransaksiHariIni.sumOf { it.totalHarga }
                yPos += 5f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 11f
                paint.color = Color.parseColor("#EA580C")
                canvas.drawText("Subtotal: ${formatRupiah(subtotalHari)}", endX - 150f, yPos, paint)

                yPos += 35f // Jarak ke periode berikutnya
            }

            // 4. Kotak Ringkasan Grand Total Keseluruhan
            if (yPos > pageHeight - 120f) {
                buatHalamanBaru()
            }

            paint.color = Color.parseColor("#FFF3E0")
            canvas.drawRoundRect(marginX, yPos - 20f, endX, yPos + 50f, 12f, 12f, paint)

            paint.color = Color.BLACK
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 14f
            canvas.drawText("Ringkasan Total Keseluruhan", marginX + 15f, yPos + 5f, paint)

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 12f
            canvas.drawText("Jumlah Transaksi Keseluruhan: ${daftarTransaksi.size}", marginX + 15f, yPos + 30f, paint)

            val totalSemua = daftarTransaksi.sumOf { it.totalHarga }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 14f
            paint.color = Color.parseColor("#EA580C")
            canvas.drawText("Grand Total: ${formatRupiah(totalSemua)}", endX - 220f, yPos + 30f, paint)

            pdfDocument.finishPage(page)
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

        } else {
            val writer = FileWriter(file)
            if (format == "Excel") {
                writer.append("ID,TANGGAL,WAKTU,ITEM,METODE,TOTAL_HARGA\n")
                daftarTransaksi.forEach { tx ->
                    writer.append("${tx.id},\"${tx.tanggal}\",\"${tx.waktu}\",\"${tx.daftarItem}\",\"${tx.metode}\",${tx.totalHarga}\n")
                }
            } else if (format == "JSON") {
                val jsonString = "[\n" + daftarTransaksi.joinToString(",\n") {
                    """  {"id": ${it.id}, "tanggal": "${it.tanggal}", "waktu": "${it.waktu}", "metode": "${it.metode}", "total": ${it.totalHarga}}"""
                } + "\n]"
                writer.append(jsonString)
            }
            writer.flush()
            writer.close()
        }

        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.provider", file)
        val mimeType = when (format) {
            "Excel" -> "text/csv"
            "PDF" -> "application/pdf"
            else -> "application/json"
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan WILAFOODIES")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        ctx.startActivity(Intent.createChooser(intent, "Bagikan Laporan ke...").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })

    } catch (e: Exception) {
        e.printStackTrace()
    }
}