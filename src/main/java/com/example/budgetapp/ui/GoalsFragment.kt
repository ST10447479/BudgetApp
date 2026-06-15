package com.example.budgetapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.budgetapp.R
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.appcompat.app.AlertDialog
import android.widget.EditText
import android.widget.LinearLayout
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GoalsFragment : Fragment() {
    private val viewModel: BudgetViewModel by viewModels()
    private lateinit var adapter: GoalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_goals, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = GoalAdapter()
        val recyclerView = view.findViewById<RecyclerView>(R.id.goals_recycler_view)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            viewModel.allGoals.collectLatest { goals ->
                adapter.submitList(goals)
            }
        }

        view.findViewById<FloatingActionButton>(R.id.add_goal_fab).setOnClickListener {
            showAddGoalDialog()
        }
    }

    private fun showAddGoalDialog() {
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Add Saving Goal")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 20)

        val titleInput = EditText(context)
        titleInput.hint = "Goal Name (e.g. New Car)"
        layout.addView(titleInput)

        val amountInput = EditText(context)
        amountInput.hint = "Target Amount"
        amountInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(amountInput)

        builder.setView(layout)

        builder.setPositiveButton("Add") { _, _ ->
            val title = titleInput.text.toString()
            val amount = amountInput.text.toString().toDoubleOrNull() ?: 0.0
            if (title.isNotEmpty()) {
                viewModel.addGoal(title, amount)
            }
        }
        builder.setNegativeButton("Cancel", null)

        builder.show()
    }
}
