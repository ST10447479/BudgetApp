package com.example.budgetapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.budgetapp.R
import com.example.budgetapp.data.UserStats
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.widget.ProgressBar
import android.widget.TextView

class DashboardFragment : Fragment() {
    private val viewModel: BudgetViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val totalSpendingText = view.findViewById<TextView>(R.id.total_spending_text)
        val levelProgress = view.findViewById<ProgressBar>(R.id.level_progress)
        val levelText = view.findViewById<TextView>(R.id.level_text)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.totalExpenses.collectLatest { total ->
                    totalSpendingText.text = getString(R.string.total_spending_format, total ?: 0.0)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userStats.collectLatest { stats ->
                    val userStats = stats ?: UserStats()
                    levelText.text = getString(R.string.level_format, userStats.level)
                    levelProgress.progress = userStats.xp % 100
                }
            }
        }
    }
}
