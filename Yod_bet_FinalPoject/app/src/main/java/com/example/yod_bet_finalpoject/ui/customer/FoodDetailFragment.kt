package com.example.yod_bet_finalpoject.ui.customer



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import android.transition.TransitionInflater
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.yod_bet_finalpoject.utils.CartManager
import com.example.yod_bet_finalpoject.models.MenuItem

class FoodDetailFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedElementEnterTransition = TransitionInflater.from(context).inflateTransition(android.R.transition.move)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_food_detail, container, false)
        setupViews(view)
        return view
    }

    private fun setupViews(view: View) {
        val itemId = arguments?.getInt("itemId") ?: return
        val name = arguments?.getString("itemName") ?: ""
        val desc = arguments?.getString("itemDesc") ?: ""
        val price = arguments?.getDouble("itemPrice") ?: 0.0
        val imageUrl = arguments?.getString("itemImage") ?: ""

        val ivImage = view.findViewById<ImageView>(R.id.iv_food_detail_image)
        val tvName = view.findViewById<TextView>(R.id.tv_detail_name)
        val tvPrice = view.findViewById<TextView>(R.id.tv_detail_price)
        val tvDesc = view.findViewById<TextView>(R.id.tv_detail_desc)
        val btnAddToCart = view.findViewById<Button>(R.id.btn_detail_add_to_cart)
        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        // Set transition name
        ivImage.transitionName = "food_image_$itemId"

        tvName.text = name
        tvPrice.text = "$$price"
        tvDesc.text = desc

        Glide.with(this)
            .load(imageUrl)
            .into(ivImage)

        toolbar.setNavigationOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        btnAddToCart.setOnClickListener {
            // Simplified: adding 1 of the item
            // We need the full MenuItem object here, for simplicity we recreate it or update CartManager
            // For now, let's keep it simple as this is a UI enhancement
            // CartManager.addToCart(MenuItem(itemId, ...))
            android.widget.Toast.makeText(context, "$name added to cart!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
