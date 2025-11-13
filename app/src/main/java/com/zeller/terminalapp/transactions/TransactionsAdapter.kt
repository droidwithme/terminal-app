package com.zeller.terminalapp.transactions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.zeller.terminalapp.R
import com.zeller.terminalapp.databinding.ItemTransactionBinding
import com.zeller.terminalapp.domain.models.TransactionDomainModel
import java.math.BigDecimal

class TransactionsAdapter : ListAdapter<TransactionDomainModel, TransactionsAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = getItem(position)
        holder.bind(transaction)
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(transaction: TransactionDomainModel) {
            binding.descriptionTextView.text = transaction.description
            val formattedAmount = formatAmount(transaction.amount, transaction.isDeposit)
            binding.amountTextView.text = formattedAmount

            // Set the correct icon based on the transaction type
            val iconRes = if (transaction.isDeposit) {
                R.drawable.ic_incoming_transaction
            } else {
                R.drawable.ic_outgoing_transaction
            }
            binding.iconImageView.setImageResource(iconRes)
        }

        private fun formatAmount(amount: BigDecimal, isDeposit: Boolean): String {
            val prefix = if (isDeposit) "+" else "-"
            return "$prefix$${amount.toPlainString()}"
        }
    }
}

class TransactionDiffCallback : DiffUtil.ItemCallback<TransactionDomainModel>() {
    override fun areItemsTheSame(oldItem: TransactionDomainModel, newItem: TransactionDomainModel): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: TransactionDomainModel, newItem: TransactionDomainModel): Boolean {
        return oldItem == newItem
    }
}
