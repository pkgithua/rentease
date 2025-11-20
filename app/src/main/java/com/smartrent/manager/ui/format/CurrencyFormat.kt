package com.smartrent.manager.ui.format

import java.text.NumberFormat
import java.util.Locale

private val kenyaLocale = Locale("sw", "KE")
private val currencyFormatter: NumberFormat = NumberFormat.getCurrencyInstance(kenyaLocale)

fun formatCurrency(amount: Double): String = currencyFormatter.format(amount)

