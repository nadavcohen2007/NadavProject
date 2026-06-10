package com.example.yod_bet_finalpoject.ui.customer



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yod_bet_finalpoject.models.Order
import com.example.yod_bet_finalpoject.models.OrderItem
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class OrderDetailsBottomSheet : BottomSheetDialogFragment() {

    private var order: Order? = null

    companion object {
        fun newInstance(order: Order): OrderDetailsBottomSheet {
            val fragment = OrderDetailsBottomSheet()
            fragment.order = order
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_order_details, container, false)
        setupViews(view)
        return view
    }

    private fun setupViews(view: View) {
        val currentOrder = order ?: return

        view.findViewById<TextView>(R.id.tv_bs_order_id).text = "Order #${currentOrder.id}"
        view.findViewById<TextView>(R.id.tv_bs_order_status).text = "Status: ${currentOrder.status}"
        view.findViewById<TextView>(R.id.tv_bs_total).text = "$${"%.2f".format(currentOrder.totalPrice)}"

        val rvItems = view.findViewById<RecyclerView>(R.id.rv_bs_items)
        rvItems.layoutManager = LinearLayoutManager(context)
        
        // Simplified: use a basic adapter for items
        // In a real app, we'd have a specific OrderItemsAdapter
    }
}
