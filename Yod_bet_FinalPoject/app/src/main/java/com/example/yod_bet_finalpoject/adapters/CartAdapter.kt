package com.example.yod_bet_finalpoject.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.R
import com.example.yod_bet_finalpoject.utils.CartItem

class CartAdapter(
    private var items: List<CartItem>,
    private val onRemoveClick: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_cart_item_name)
        val tvPrice: TextView = itemView.findViewById(R.id.tv_cart_item_price)
        val tvQuantity: TextView = itemView.findViewById(R.id.tv_cart_item_quantity)
        val btnRemove: ImageButton = itemView.findViewById(R.id.btn_remove_cart_item)

        fun bind(item: CartItem) {
            tvName.text = item.menuItem.name
            val totalPrice = item.menuItem.price * item.quantity
            tvPrice.text = "$${"%.2f".format(totalPrice)}"
            tvQuantity.text = "Quantity: ${item.quantity}"
            
            btnRemove.setOnClickListener { onRemoveClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
