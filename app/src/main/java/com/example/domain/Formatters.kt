package com.example.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
  private val localeId = Locale.forLanguageTag("id-ID")

  fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(localeId)
    formatter.maximumFractionDigits = 0
    return "Rp ${formatter.format(amount)}"
  }

  fun formatAngka(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(localeId)
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
  }

  fun formatTanggal(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", localeId)
    return sdf.format(Date(millis))
  }

  fun formatTanggalWaktu(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
    return sdf.format(Date(millis))
  }

  fun parseNominal(input: String): Long {
    val digits = input.filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
  }
}
