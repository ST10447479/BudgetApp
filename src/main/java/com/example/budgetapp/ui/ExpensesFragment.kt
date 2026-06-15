package com.example.budgetapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.budgetapp.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.appcompat.app.AlertDialog
import android.widget.EditText
import android.widget.LinearLayout

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ExpensesFragment : Fragment() {
    private val viewModel: BudgetViewModel by viewModels()
    private lateinit var adapter: ExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_expenses, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = ExpenseAdapter()
        val recyclerView = view.findViewById<RecyclerView>(R.id.expenses_recycler_view)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            viewModel.allExpenses.collectLatest { expenses ->
                adapter.submitList(expenses)
            }
        }

        view.findViewById<FloatingActionButton>(R.id.add_expense_fab).setOnClickListener {
            showAddExpenseDialog()
        }
    }

    private fun showAddExpenseDialog() {
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Add Expense")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 20)

        val titleInput = EditText(context)
        titleInput.hint = "Title"
        layout.addView(titleInput)

        val amountInput = EditText(context)
        amountInput.hint = "Amount"
        amountInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(amountInput)

        builder.setView(layout)

        builder.setPositiveButton("Add") { _, _ ->
            val title = titleInput.text.toString()
            val amount = amountInput.text.toString().toDoubleOrNull() ?: 0.0
            if (title.isNotEmpty()) {
                viewModel.addExpense(title, amount, "General")
            }
        }
        builder.setNegativeButton("Cancel", null)

        builder.show()
    }
}
