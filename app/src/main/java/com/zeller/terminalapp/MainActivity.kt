package com.zeller.terminalapp

import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.zeller.terminalapp.databinding.ActivityMainBinding
import com.zeller.terminalapp.transactions.TransactionsActivity
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.math.RoundingMode
import java.util.regex.Pattern

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mainViewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupClickListeners()
        setupInputFilters()
    }

    private fun setupObservers() {
        mainViewModel.balance.observe(this) { balance ->
            binding.balance.text = balance.setScale(2, RoundingMode.HALF_UP).toPlainString()
        }

        mainViewModel.uiState.observe(this) { state ->
            when (state) {
                is UiState.Success -> hideError()
                is UiState.Error -> showError(getString(state.messageResId))
            }
        }
    }

    private fun setupClickListeners() {
        binding.depositButton.setOnClickListener { 
            mainViewModel.deposit(binding.amountInput.text.toString())
        }

        binding.withdrawButton.setOnClickListener { 
            mainViewModel.withdraw(binding.amountInput.text.toString())
        }

        binding.viewTransactionsButton.setOnClickListener {
            startActivity(Intent(this, TransactionsActivity::class.java))
        }

        binding.amountInput.doAfterTextChanged { mainViewModel.clearUiState() }
    }

    private fun setupInputFilters() {
        binding.amountInput.filters = arrayOf(DecimalDigitsInputFilter(2))
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
    }

    private fun hideError() {
        binding.errorText.visibility = View.GONE
    }
}

class DecimalDigitsInputFilter(private val decimalDigits: Int) : InputFilter {
    private val pattern: Pattern = Pattern.compile("[0-9]+(\\.([0-9]{0," + decimalDigits + "}))?")

    override fun filter(source: CharSequence, start: Int, end: Int, dest: Spanned, dstart: Int, dend: Int): CharSequence? {
        val newText = dest.toString().substring(0, dstart) + source.toString() + dest.toString().substring(dend)
        return if (!pattern.matcher(newText).matches()) {
            ""
        } else null
    }
}