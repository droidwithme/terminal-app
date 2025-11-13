package com.zeller.terminalapp.transactions

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.zeller.terminalapp.R
import com.zeller.terminalapp.databinding.ActivityTransactionsBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.math.RoundingMode
import java.text.NumberFormat

class TransactionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransactionsBinding
    private val viewModel: TransactionListViewModel by viewModel()
    private val transactionsAdapter = TransactionsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Remove extra padding from the root layout if the CardView has its own
        binding.root.setPadding(0, 0, 0, 0)

        setupRecyclerView()
        observeViewModel()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.title_transaction_history)
    }

    private fun setupRecyclerView() {
        binding.transactionsRecyclerView.adapter = transactionsAdapter
    }

    private fun observeViewModel() {
        viewModel.transactions.observe(this) { transactionList ->
            transactionsAdapter.submitList(transactionList.transactions)
        }

        viewModel.availableBalance.observe(this) { balance ->
            val formattedBalance = NumberFormat.getCurrencyInstance().format(balance)
            binding.balanceTextView.text = formattedBalance
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}


