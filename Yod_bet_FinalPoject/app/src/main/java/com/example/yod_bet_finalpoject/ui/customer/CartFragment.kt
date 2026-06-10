package com.example.yod_bet_finalpoject.ui.customer



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import com.example.yod_bet_finalpoject.adapters.CartAdapter
import com.example.yod_bet_finalpoject.models.CreateOrderItemRequest
import com.example.yod_bet_finalpoject.models.CreateOrderRequest
import com.example.yod_bet_finalpoject.network.RetrofitClient
import com.example.yod_bet_finalpoject.utils.CartManager
import com.example.yod_bet_finalpoject.utils.SessionManager
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var cartAdapter: CartAdapter
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: Button
    private lateinit var etTableNumber: com.google.android.material.textfield.TextInputEditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)
        sessionManager = SessionManager(requireContext())
        setupViews(view)
        observeCart()
        return view
    }

    private fun setupViews(view: View) {
        val rvCartItems = view.findViewById<RecyclerView>(R.id.rv_cart_items)
        tvTotalPrice = view.findViewById(R.id.tv_total_price)
        btnCheckout = view.findViewById(R.id.btn_checkout)
        etTableNumber = view.findViewById(R.id.et_table_number)

        cartAdapter = CartAdapter(emptyList()) { item ->
            CartManager.removeFromCart(item)
        }
        rvCartItems.layoutManager = LinearLayoutManager(context)
        rvCartItems.adapter = cartAdapter

        btnCheckout.setOnClickListener {
            placeOrder()
        }
    }

    private fun observeCart() {
        lifecycleScope.launch {
            CartManager.cartItems.collect { items ->
                cartAdapter.updateData(items)
                val total = CartManager.getTotalPrice()
                tvTotalPrice.text = "$${"%.2f".format(total)}"
            }
        }

        lifecycleScope.launch {
            CartManager.selectedTableNumber.collect { tableNumber ->
                if (tableNumber != null && tableNumber != -1) {
                    etTableNumber.setText(tableNumber.toString())
                }
            }
        }
    }
    private fun placeOrder() {
        val items = CartManager.cartItems.value
        if (items.isEmpty()) return

        val token = sessionManager.getAuthToken()
        if (token == null) {
            Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val tableNumStr = etTableNumber.text.toString()
        val tableNum = if (tableNumStr.isNotEmpty()) tableNumStr.toInt() else 1

        val orderItems = items.map { 
            CreateOrderItemRequest(it.menuItem.id, it.quantity, it.note) 
        }
        val request = CreateOrderRequest(tableNumber = tableNum, items = orderItems)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.placeOrder("Bearer $token", request)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Order Placed Successfully!", Toast.LENGTH_LONG).show()
                    CartManager.clearCart()
                    findNavController().navigate(R.id.nav_orders)
                } else {
                    Toast.makeText(context, "Failed to place order", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
