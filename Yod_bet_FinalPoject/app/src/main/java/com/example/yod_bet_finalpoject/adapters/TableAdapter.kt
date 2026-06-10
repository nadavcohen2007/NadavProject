package com.example.yod_bet_finalpoject.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.R
import com.example.yod_bet_finalpoject.models.Table

class TableAdapter(private val onTableClick: (Table) -> Unit) :
    ListAdapter<Table, TableAdapter.TableViewHolder>(TableDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table, parent, false)
        return TableViewHolder(view)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        val table = getItem(position)
        holder.bind(table, onTableClick)
    }

    class TableViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardBackground: LinearLayout = itemView.findViewById(R.id.layout_background)
        private val tvNumber: TextView = itemView.findViewById(R.id.tv_table_number)
        private val tvCapacity: TextView = itemView.findViewById(R.id.tv_capacity)
        private val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        private val tvPrice: TextView = itemView.findViewById(R.id.tv_price)

        fun bind(table: Table, onClick: (Table) -> Unit) {
            tvNumber.text = table.tableNumber.toString()
            tvCapacity.text = "${table.capacity} Seats"
            tvStatus.text = table.status

            // Set color based on status
            val context = itemView.context
            val (bgColor, statusText) = when (table.status) {
                "Available" -> ContextCompat.getColor(context, R.color.colorSuccess) to "Available"
                "Occupied" -> ContextCompat.getColor(context, R.color.colorError) to "Occupied"
                "Reserved" -> ContextCompat.getColor(context, R.color.colorWarning) to "Reserved"
                "NeedsCleaning" -> ContextCompat.getColor(context, R.color.colorDivider) to "Cleaning"
                else -> ContextCompat.getColor(context, R.color.colorPrimaryDark) to table.status
            }

            cardBackground.setBackgroundColor(bgColor)
            tvStatus.text = statusText

            if (table.status == "Occupied" && table.currentTotal != null) {
                tvPrice.visibility = View.VISIBLE
                tvPrice.text = "₪ %.2f".format(table.currentTotal)
            } else {
                tvPrice.visibility = View.GONE
            }

            itemView.setOnClickListener { onClick(table) }
        }
    }

    class TableDiffCallback : DiffUtil.ItemCallback<Table>() {
        override fun areItemsTheSame(oldItem: Table, newItem: Table): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Table, newItem: Table): Boolean = oldItem == newItem
    }
}
