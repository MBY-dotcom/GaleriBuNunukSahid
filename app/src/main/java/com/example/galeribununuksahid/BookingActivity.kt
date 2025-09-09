package com.example.galeribununuksahid

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class BookingActivity : AppCompatActivity() {

    private lateinit var txtNamaBaju: TextView
    private lateinit var inputNamaPemesan: EditText
    private lateinit var inputTanggal: EditText
    private lateinit var inputDurasi: EditText
    private lateinit var inputKontak: EditText
    private lateinit var btnBooking: Button
    private lateinit var db: FirebaseFirestore

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        txtNamaBaju = findViewById(R.id.txtNamaBaju)
        inputNamaPemesan = findViewById(R.id.inputNamaPemesan)
        inputTanggal = findViewById(R.id.inputTanggal)
        inputDurasi = findViewById(R.id.inputDurasi)
        inputKontak = findViewById(R.id.inputKontak)
        btnBooking = findViewById(R.id.btnBooking)

        db = FirebaseFirestore.getInstance()

        // Ambil nama baju dari Intent
        val namaBaju = intent.getStringExtra("namaBaju") ?: "Tidak diketahui"
        txtNamaBaju.text = getString(R.string.booking_for, namaBaju)

        // DatePicker ketika klik field tanggal
        inputTanggal.setOnClickListener { showDatePicker() }

        btnBooking.setOnClickListener {
            val namaPemesan = inputNamaPemesan.text.toString().trim()
            val tanggal = inputTanggal.text.toString().trim()
            val durasiStr = inputDurasi.text.toString().trim()
            val kontak = inputKontak.text.toString().trim()

            if (namaPemesan.isEmpty() || tanggal.isEmpty() || durasiStr.isEmpty()) {
                Toast.makeText(this, "Isi semua data yang wajib.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val durasi = durasiStr.toIntOrNull() ?: 1

            val bookingData = hashMapOf(
                "namaBaju" to namaBaju,
                "namaPemesan" to namaPemesan,
                "tanggal" to tanggal,
                "durasi" to durasi,
                "kontak" to kontak,
                "status" to "pending",            // default status
                "createdAt" to System.currentTimeMillis()
            )

            // Simpan ke koleksi 'pemesanan'
            db.collection("pemesanan")
                .add(bookingData)
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ Pemesanan tersimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun showDatePicker() {
        val now = Calendar.getInstance()
        val dp = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            inputTanggal.setText(dateFormat.format(cal.time))
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))

        dp.datePicker.minDate = System.currentTimeMillis() - 1000 // tidak boleh pilih masa lalu
        dp.show()
    }
}
