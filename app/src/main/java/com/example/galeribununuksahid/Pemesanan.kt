package com.example.galeribununuksahid

data class Pemesanan(
    val id: String = "",
    val namaBaju: String = "",
    val namaPemesan: String = "",
    val tanggal: String = "",
    val durasi: Int = 0,
    val kontak: String = "",
    val status: String = "pending",
    val createdAt: Long = 0L
)
