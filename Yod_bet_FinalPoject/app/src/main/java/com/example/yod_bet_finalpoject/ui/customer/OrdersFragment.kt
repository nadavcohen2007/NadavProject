package com.example.yod_bet_finalpoject.ui.customer



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.adapters.OrderAdapter
import com.example.yod_bet_finalpoject.models.*
import com.example.yod_bet_finalpoject.network.RetrofitClient
import com.example.yod_bet_finalpoject.utils.SessionManager
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private lateinit var orderAdapter: OrderAdapter
    private lateinit var tvNoOrders: TextView
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_orders, container, false)
        sessionManager = SessionManager(requireContext())
        setupViews(view)
        fetchOrders()
        return view
    }

    private fun setupViews(view: View) {
        val rvOrders = view.findViewById<RecyclerView>(R.id.rv_orders)
        tvNoOrders = view.findViewById(R.id.tv_no_orders)

        orderAdapter = OrderAdapter(emptyList()) { order ->
            OrderDetailsBottomSheet.newInstance(order)
                .show(parentFragmentManager, "order_details")
        }
        rvOrders.layoutManager = LinearLayoutManager(context)
        rvOrders.adapter = orderAdapter
    }

    private fun fetchOrders() {
        val token = sessionManager.getAuthToken()
        if (token == null) {
            tvNoOrders.text = "Please login to view orders"
            tvNoOrders.visibility = View.VISIBLE
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMyOrders("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val orders = response.body()!!
                    if (orders.isEmpty()) {
                        tvNoOrders.visibility = View.VISIBLE
                    } else {
                        tvNoOrders.visibility = View.GONE
                        orderAdapter.updateData(orders)
                    }
                } else {
                    Toast.makeText(context, "Failed to load orders", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
