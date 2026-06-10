package com.example.yod_bet_finalpoject.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.R
import com.example.yod_bet_finalpoject.models.Order

class OrderAdapter(
    private var orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tv_order_id)
        val tvDate: TextView = itemView.findViewById(R.id.tv_order_date)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_order_status)
        val tvTotal: TextView = itemView.findViewById(R.id.tv_order_total)

        fun bind(order: Order, onItemClick: (Order) -> Unit) {
            tvOrderId.text = "Order #${order.id}"
            tvDate.text = order.createdAt.take(19).replace("T", " ") // Simple formatting
            tvStatus.text = order.status
            tvTotal.text = "$${order.totalPrice}"
            
            itemView.setOnClickListener { onItemClick(order) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position], onItemClick)
    }

    override fun getItemCount() = orders.size

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
