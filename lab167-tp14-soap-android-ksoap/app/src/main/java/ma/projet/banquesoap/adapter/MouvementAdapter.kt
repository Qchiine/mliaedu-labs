package ma.projet.banquesoap.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ma.projet.banquesoap.R
import ma.projet.banquesoap.beans.Mouvement
import ma.projet.banquesoap.beans.SensMouvement
import ma.projet.banquesoap.databinding.ItemMouvementBinding
import ma.projet.banquesoap.util.SoapValues

class MouvementAdapter : RecyclerView.Adapter<MouvementAdapter.MouvementViewHolder>() {

    private val mouvements = mutableListOf<Mouvement>()

    fun submit(items: List<Mouvement>) {
        mouvements.clear()
        mouvements.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MouvementViewHolder {
        val binding = ItemMouvementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MouvementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MouvementViewHolder, position: Int) {
        holder.bind(mouvements[position])
    }

    override fun getItemCount(): Int = mouvements.size

    class MouvementViewHolder(
        private val binding: ItemMouvementBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(mouvement: Mouvement) {
            val context = binding.root.context
            val debit = mouvement.sens == SensMouvement.DEBIT
            binding.textSens.text = context.getString(
                if (debit) R.string.sens_debit else R.string.sens_credit
            )
            binding.textSens.setBackgroundResource(
                if (debit) R.drawable.bg_tag_debit else R.drawable.bg_tag_courant
            )
            binding.textSens.setTextColor(
                ContextCompat.getColor(context, if (debit) R.color.danger else R.color.accent_dark)
            )
            binding.textLibelle.text = mouvement.libelle
            binding.textDateOperation.text = SoapValues.formatDateTime(mouvement.dateOperation)
            binding.textMontant.text = context.getString(
                R.string.movement_amount,
                if (debit) "-" else "+",
                SoapValues.formatAmount(mouvement.montant)
            )
            binding.textMontant.setTextColor(
                ContextCompat.getColor(context, if (debit) R.color.danger else R.color.success)
            )
        }
    }
}
