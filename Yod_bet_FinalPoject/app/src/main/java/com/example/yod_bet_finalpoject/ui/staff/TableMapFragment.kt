package com.example.yod_bet_finalpoject.ui.staff



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.yod_bet_finalpoject.adapters.TableAdapter
import com.example.yod_bet_finalpoject.databinding.FragmentTableMapBinding
import com.example.yod_bet_finalpoject.utils.SessionManager
import com.example.yod_bet_finalpoject.viewmodels.TableMapViewModel
import com.google.android.material.chip.Chip
import androidx.navigation.fragment.findNavController

class TableMapFragment : Fragment() {

    private var _binding: FragmentTableMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TableMapViewModel by viewModels()
    private lateinit var adapter: TableAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTableMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val token = sessionManager.getAuthToken() ?: ""

        setupRecyclerView()
        setupObservers()

        viewModel.loadTables(token)
        viewModel.loadSections(token)
    }

    private fun setupRecyclerView() {
        adapter = TableAdapter { table ->
            if (table.status == "Occupied") {
                showTableManagementDialog(table)
            } else {
                navigateToMenu(table.tableNumber)
            }
        }
        binding.rvTables.adapter = adapter
    }

    private fun showTableManagementDialog(table: com.example.yod_bet_finalpoject.models.Table) {
        val options = arrayOf("Order More", "Close Table")
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Table ${table.tableNumber} Management")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> navigateToMenu(table.tableNumber)
                    1 -> closeTable(table)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToMenu(tableNumber: Int) {
        val bundle = Bundle().apply {
            putInt("tableNumber", tableNumber)
        }
        findNavController().navigate(R.id.nav_menu, bundle)
    }

    private fun closeTable(table: com.example.yod_bet_finalpoject.models.Table) {
        val token = sessionManager.getAuthToken() ?: ""
        viewModel.updateTableStatus(token, table.id, "Available")
        Toast.makeText(context, "Table ${table.tableNumber} is now available", Toast.LENGTH_SHORT).show()
    }

    private fun setupObservers() {
        viewModel.tables.observe(viewLifecycleOwner) { tables ->
            adapter.submitList(tables)
        }

        viewModel.sections.observe(viewLifecycleOwner) { sections ->
            binding.chipGroupSections.removeAllViews()
            sections.forEach { section ->
                val chip = Chip(context)
                chip.text = section
                chip.isCheckable = true
                binding.chipGroupSections.addView(chip)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
