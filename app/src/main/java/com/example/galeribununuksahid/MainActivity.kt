package com.example.galeribununuksahid

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var inputText: EditText
    private lateinit var btnSave: Button
    private lateinit var btnLoad: Button
    private lateinit var txtResult: TextView
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔹 Inisialisasi view
        inputText = findViewById(R.id.inputText)
        btnSave = findViewById(R.id.btnSave)
        btnLoad = findViewById(R.id.btnLoad)
        txtResult = findViewById(R.id.txtResult)

        // 🔹 Inisialisasi Firestore
        db = FirebaseFirestore.getInstance()

        // ✅ Event klik tombol Simpan
        btnSave.setOnClickListener {
            val namaBaju = inputText.text.toString().trim()

            if (namaBaju.isEmpty()) {
                txtResult.text = "Nama baju tidak boleh kosong!"
                return@setOnClickListener
            }

            // Simpan data ke Firestore (collection "baju")
            val data = hashMapOf(
                "nama" to namaBaju,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("baju")
                .add(data)
                .addOnSuccessListener {
                    txtResult.text = "✅ Berhasil simpan: $namaBaju"
                    inputText.text.clear()
                }
                .addOnFailureListener { e ->
                    txtResult.text = "❌ Gagal: ${e.message}"
                }
        }

        // ✅ Event klik tombol Muat Data
        btnLoad.setOnClickListener {
            db.collection("baju")
                .get()
                .addOnSuccessListener { result ->
                    val sb = StringBuilder()
                    for (doc in result) {
                        val nama = doc.getString("nama") ?: "-"
                        sb.append("• $nama\n")
                    }
                    txtResult.text = if (sb.isEmpty()) {
                        "Tidak ada data di Firestore"
                    } else {
                        sb.toString()
                    }
                }
                .addOnFailureListener { e ->
                    txtResult.text = "❌ Error: ${e.message}"
                }
        }
    }
}
