package com.example.yod_bet_finalpoject.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.R
import com.example.yod_bet_finalpoject.models.MenuItem

class MenuItemAdapter(
    private var items: List<MenuItem>,
    private val onItemClick: (MenuItem) -> Unit,
    private val onAddToCartClick: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder>() {

    inner class MenuItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_food_name)
        val tvDesc: TextView = itemView.findViewById(R.id.tv_food_desc)
        val tvPrice: TextView = itemView.findViewById(R.id.tv_food_price)
        val btnAdd: android.widget.Button = itemView.findViewById(R.id.btn_add_to_cart)
        val ivImage: ImageView = itemView.findViewById(R.id.iv_food_image)
        val ivFavorite: ImageView = itemView.findViewById(R.id.iv_favorite)

        fun bind(item: MenuItem) {
            tvName.text = item.name
            tvDesc.text = item.description
            tvPrice.text = "$${item.price}"
            
            // Set unique transition name for shared element
            ivImage.transitionName = "food_image_${item.id}"
            
            // Handle favorites
            updateFavoriteIcon(item.id)
            ivFavorite.setOnClickListener {
                com.example.yod_bet_finalpoject.utils.FavoritesManager.toggleFavorite(item.id)
                updateFavoriteIcon(item.id)
            }

            // Load image using Glide
            if (item.imageUrl != null) {
                com.bumptech.glide.Glide.with(itemView.context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background) 
                    .error(R.drawable.ic_launcher_background) 
                    .into(ivImage)
            } else {
                ivImage.setImageResource(R.drawable.ic_launcher_background)
            }

            itemView.setOnClickListener { onItemClick(item) }
            btnAdd.setOnClickListener { onAddToCartClick(item) }
        }

        private fun updateFavoriteIcon(itemId: Int) {
            val isFav = com.example.yod_bet_finalpoject.utils.FavoritesManager.isFavorite(itemId)
            ivFavorite.setImageResource(
                if (isFav) android.R.drawable.btn_star_big_on 
                else android.R.drawable.btn_star_big_off
            )
            ivFavorite.setColorFilter(
                if (isFav) android.graphics.Color.YELLOW 
                else android.graphics.Color.WHITE
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuItemViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu_food, parent, false)
        return MenuItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<MenuItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
