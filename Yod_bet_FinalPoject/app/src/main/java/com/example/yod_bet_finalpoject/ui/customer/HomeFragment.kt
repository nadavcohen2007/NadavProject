package com.example.yod_bet_finalpoject.ui.customer



import com.example.yod_bet_finalpoject.R
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.adapters.CategoryAdapter
import com.example.yod_bet_finalpoject.adapters.MenuItemAdapter
import com.example.yod_bet_finalpoject.models.*
import com.example.yod_bet_finalpoject.network.RetrofitClient
import com.example.yod_bet_finalpoject.utils.CartManager
import com.example.yod_bet_finalpoject.utils.SessionManager
import com.example.yod_bet_finalpoject.ui.auth.LoginActivity
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var menuItemAdapter: MenuItemAdapter
    private lateinit var rvCategories: RecyclerView
    private lateinit var rvPopularItems: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        
        val tableNumber = arguments?.getInt("tableNumber", -1) ?: -1
        if (tableNumber != -1) {
            CartManager.setSelectedTable(tableNumber)
            Toast.makeText(context, "Ordering for Table $tableNumber", Toast.LENGTH_SHORT).show()
        }

        setupViews(view)
        fetchCategories()
        fetchMenuItems(null) // Fetch all initially

        return view
    }

    private fun setupViews(view: View) {
        rvCategories = view.findViewById(R.id.rv_categories)
        rvPopularItems = view.findViewById(R.id.rv_popular_items)

        // Setup Categories
        rvCategories.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        categoryAdapter = CategoryAdapter(emptyList()) { category ->
            fetchMenuItems(category.id)
        }
        rvCategories.adapter = categoryAdapter

        // Setup Menu Items
        rvPopularItems.layoutManager = GridLayoutManager(context, 2)
        menuItemAdapter = MenuItemAdapter(emptyList(), 
            onItemClick = { item -> 
                navigateToDetail(item)
            },
            onAddToCartClick = { item ->
                CartManager.addToCart(item)
                Toast.makeText(context, "Added ${item.name} to Cart", Toast.LENGTH_SHORT).show()
            }
        )
        rvPopularItems.adapter = menuItemAdapter

        // Logout
        view.findViewById<View>(R.id.btn_logout).setOnClickListener {
            // Clear session
            val sessionManager = SessionManager(requireContext())
            sessionManager.clearSession()
            
            // Navigate to Login Activity
            val intent = android.content.Intent(requireContext(), LoginActivity::class.java)
            // Clear back stack so user can't go back
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun fetchCategories() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getCategories()
                if (response.isSuccessful && response.body() != null) {
                    categoryAdapter.updateData(response.body()!!)
                }
            } catch (e: Exception) {
                // Ignore for now or show error
            }
        }
    }

    private fun fetchMenuItems(categoryId: Int?) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMenuItems(categoryId)
                if (response.isSuccessful && response.body() != null) {
                    menuItemAdapter.updateData(response.body()!!)
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun navigateToDetail(item: MenuItem) {
        val bundle = Bundle().apply {
            putInt("itemId", item.id)
            putString("itemName", item.name)
            putString("itemDesc", item.description)
            putDouble("itemPrice", item.price)
            putString("itemImage", item.imageUrl)
        }
        findNavController().navigate(R.id.nav_food_detail, bundle)
    }
}
