package ma.projet.banquesoap.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ma.projet.banquesoap.R
import ma.projet.banquesoap.beans.Compte
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.databinding.ItemCompteBinding
import ma.projet.banquesoap.util.SoapValues

class CompteAdapter(
    private val onStatement: (Compte) -> Unit,
    private val onTransfer: (Compte) -> Unit,
    private val onDelete: (Compte) -> Unit
) : ListAdapter<Compte, CompteAdapter.CompteViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val binding = ItemCompteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CompteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CompteViewHolder(
        private val binding: ItemCompteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(compte: Compte) {
            val context = binding.root.context
            binding.textId.text = context.getString(R.string.account_number, compte.id ?: 0L)
            binding.textSolde.text = context.getString(R.string.balance_value, SoapValues.formatAmount(compte.solde))
            binding.textDate.text = context.getString(R.string.created_on, SoapValues.formatDate(compte.dateCreation))
            binding.textType.text = when (compte.type) {
                TypeCompte.COURANT -> context.getString(R.string.type_courant)
                TypeCompte.EPARGNE -> context.getString(R.string.type_epargne)
            }.uppercase()
            binding.textType.setBackgroundResource(
                when (compte.type) {
                    TypeCompte.COURANT -> R.drawable.bg_tag_courant
                    TypeCompte.EPARGNE -> R.drawable.bg_tag_epargne
                }
            )
            binding.textType.setTextColor(
                binding.root.context.getColor(
                    when (compte.type) {
                        TypeCompte.COURANT -> R.color.accent_dark
                        TypeCompte.EPARGNE -> R.color.warning
                    }
                )
            )
            binding.btnStatement.setOnClickListener { onStatement(compte) }
            binding.btnTransfer.setOnClickListener { onTransfer(compte) }
            binding.btnDelete.setOnClickListener { onDelete(compte) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Compte>() {
            override fun areItemsTheSame(oldItem: Compte, newItem: Compte): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Compte, newItem: Compte): Boolean = oldItem == newItem
        }
    }
}
