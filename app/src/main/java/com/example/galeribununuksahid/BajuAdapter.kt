package com.example.galeribununuksahid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BajuAdapter(
    private val bajuList: MutableList<Baju>,
    private val onEditClick: (Baju) -> Unit,
    private val onDeleteClick: (Baju) -> Unit,
    private val onItemClick: (Baju) -> Unit // 🔹 tambahan untuk booking
) : RecyclerView.Adapter<BajuAdapter.BajuViewHolder>() {

    inner class BajuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaBaju)
        val tvDetail: TextView = itemView.findViewById(R.id.tvDetail)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BajuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_baju, parent, false)
        return BajuViewHolder(view)
    }

    override fun onBindViewHolder(holder: BajuViewHolder, position: Int) {
        val baju = bajuList[position]
        holder.tvNama.text = baju.nama
        holder.tvDetail.text = "${baju.kategori} • Rp ${baju.harga} • ${baju.status}"

        // 🔹 event CRUD
        holder.btnEdit.setOnClickListener { onEditClick(baju) }
        holder.btnDelete.setOnClickListener { onDeleteClick(baju) }

        // 🔹 event Booking (klik item biasa)
        holder.itemView.setOnClickListener { onItemClick(baju) }
    }

    override fun getItemCount(): Int = bajuList.size

    // helper untuk update list dari luar
    fun replaceAll(newList: List<Baju>) {
        bajuList.clear()
        bajuList.addAll(newList)
        notifyDataSetChanged()
    }
}
