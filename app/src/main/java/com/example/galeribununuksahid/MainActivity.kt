package com.example.galeribununuksahid

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var inputText: EditText
    private lateinit var btnSave: Button
    private lateinit var btnLoad: Button
    private lateinit var txtResult: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BajuAdapter
    private val listBaju = mutableListOf<Baju>()
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // init views
        inputText = findViewById(R.id.inputText)
        btnSave = findViewById(R.id.btnSave)
        btnLoad = findViewById(R.id.btnLoad)
        txtResult = findViewById(R.id.txtResult)
        recyclerView = findViewById(R.id.recyclerViewBaju)

        // firestore
        db = FirebaseFirestore.getInstance()

        // recycler
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BajuAdapter(
            listBaju,
            onEditClick = { baju -> showEditDialog(baju) },
            onDeleteClick = { baju -> confirmAndDelete(baju) },
            onItemClick = { baju ->
                val intent = Intent(this, BookingActivity::class.java)
                intent.putExtra("namaBaju", baju.nama)
                startActivity(intent)
            }
        )
        recyclerView.adapter = adapter

        // save new (create)
        btnSave.setOnClickListener {
            val nama = inputText.text.toString().trim()
            if (nama.isEmpty()) {
                txtResult.text = "Nama baju tidak boleh kosong!"
                return@setOnClickListener
            }

            val data = hashMapOf(
                "nama" to nama,
                "kategori" to "Adat",
                "harga" to 0L,
                "status" to "tersedia",
                "deskripsi" to "",
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("baju")
                .add(data)
                .addOnSuccessListener {
                    txtResult.text = "✅ Berhasil simpan: $nama"
                    inputText.text.clear()
                    loadData() // refresh list
                }
                .addOnFailureListener { e ->
                    txtResult.text = "❌ Gagal simpan: ${e.message}"
                }
        }

        // load data (read)
        btnLoad.setOnClickListener { loadData() }

        // auto load once
        loadData()
    }

    // 🔹 READ
    private fun loadData() {
        txtResult.text = "Memuat..."
        db.collection("baju")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { result ->
                val tmp = mutableListOf<Baju>()
                for (doc in result) {
                    val baju = Baju(
                        id = doc.id,
                        nama = doc.getString("nama") ?: "",
                        kategori = doc.getString("kategori") ?: "Adat",
                        harga = doc.getLong("harga") ?: 0L,
                        status = doc.getString("status") ?: "tersedia",
                        deskripsi = doc.getString("deskripsi") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                    tmp.add(baju)
                }
                adapter.replaceAll(tmp)
                txtResult.text = "✅ Data dimuat (${tmp.size})"
            }
            .addOnFailureListener { e ->
                txtResult.text = "❌ Gagal memuat: ${e.message}"
            }
    }

    // 🔹 DELETE
    private fun confirmAndDelete(baju: Baju) {
        AlertDialog.Builder(this)
            .setTitle("Hapus")
            .setMessage("Hapus '${baju.nama}' dari database?")
            .setPositiveButton("Hapus") { _, _ ->
                db.collection("baju").document(baju.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
                        loadData()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // 🔹 UPDATE
    private fun showEditDialog(baju: Baju) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20)
        }

        val edtNama = EditText(this).apply {
            setText(baju.nama)
            hint = "Nama"
        }
        val edtHarga = EditText(this).apply {
            setText(baju.harga.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Harga (angka)"
        }
        val edtStatus = EditText(this).apply {
            setText(baju.status)
            hint = "Status (tersedia/dipinjam)"
        }

        layout.addView(edtNama, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layout.addView(edtHarga, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layout.addView(edtStatus, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        AlertDialog.Builder(this)
            .setTitle("Edit Baju")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val newName = edtNama.text.toString().trim()
                val newHarga = edtHarga.text.toString().trim().toLongOrNull() ?: 0L
                val newStatus = edtStatus.text.toString().trim().ifEmpty { "tersedia" }

                val updates = hashMapOf<String, Any>(
                    "nama" to newName,
                    "harga" to newHarga,
                    "status" to newStatus,
                    "updatedAt" to System.currentTimeMillis()
                )

                db.collection("baju").document(baju.id)
                    .update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Data diupdate", Toast.LENGTH_SHORT).show()
                        loadData()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Gagal update: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
