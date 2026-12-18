package ma.projet.banquesoap

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ma.projet.banquesoap.adapter.CompteAdapter
import ma.projet.banquesoap.adapter.MouvementAdapter
import ma.projet.banquesoap.beans.Compte
import ma.projet.banquesoap.beans.Releve
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.databinding.ActivityMainBinding
import ma.projet.banquesoap.databinding.DialogCompteBinding
import ma.projet.banquesoap.databinding.DialogReleveBinding
import ma.projet.banquesoap.databinding.DialogVirementBinding
import ma.projet.banquesoap.ui.ComptesUiState
import ma.projet.banquesoap.ui.ComptesViewModel
import ma.projet.banquesoap.ui.ComptesViewModelFactory
import ma.projet.banquesoap.ui.OperationResult
import ma.projet.banquesoap.util.SoapValues

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ComptesViewModel by viewModels {
        ComptesViewModelFactory((application as BanqueSoapApp).service)
    }

    private val adapter = CompteAdapter(
        onStatement = { compte -> openStatement(compte) },
        onTransfer = { compte -> openTransfer(compte) },
        onDelete = { compte -> confirmDelete(compte) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnAdd.setOnClickListener { openCreateDialog() }
        binding.btnRefresh.setOnClickListener { viewModel.refresh() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.message.collect(::showMessage)
            }
        }
    }

    private fun render(state: ComptesUiState) {
        binding.swipeRefresh.isRefreshing = false
        when (state) {
            is ComptesUiState.Loading -> {
                adapter.submitList(emptyList())
                showGroup(loading = true)
            }
            is ComptesUiState.Failed -> {
                adapter.submitList(emptyList())
                binding.textError.text = state.message
                showGroup(error = true)
            }
            is ComptesUiState.Empty -> {
                adapter.submitList(emptyList())
                showGroup(empty = true)
            }
            is ComptesUiState.Content -> {
                adapter.submitList(state.comptes)
                showGroup()
            }
        }
        binding.btnAdd.isEnabled = state is ComptesUiState.Content || state is ComptesUiState.Empty
    }

    private fun showGroup(loading: Boolean = false, empty: Boolean = false, error: Boolean = false) {
        binding.groupLoading.visibility = if (loading) View.VISIBLE else View.GONE
        binding.groupEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        binding.groupError.visibility = if (error) View.VISIBLE else View.GONE
    }

    private fun showMessage(result: OperationResult?) {
        if (result == null) {
            return
        }
        val text = when (result) {
            is OperationResult.Created -> getString(R.string.create_success, result.compteId)
            is OperationResult.Deleted -> if (result.existed) {
                getString(R.string.delete_success, result.compteId)
            } else {
                getString(R.string.delete_missing, result.compteId)
            }
            is OperationResult.Transferred -> getString(
                R.string.transfer_success,
                SoapValues.formatAmount(result.montant),
                SoapValues.formatAmount(result.soldeSourceApres)
            )
            is OperationResult.Failed -> result.message
        }
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun openCreateDialog() {
        val dialogBinding = DialogCompteBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.action_add)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_validate) { _, _ ->
                val solde = dialogBinding.etSolde.text?.toString()?.trim()?.toDoubleOrNull()
                if (solde == null || solde < 0) {
                    Toast.makeText(this, R.string.invalid_balance, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val type = if (dialogBinding.radioEpargne.isChecked) TypeCompte.EPARGNE else TypeCompte.COURANT
                viewModel.create(solde, type)
            }
            .show()
    }

    private fun openTransfer(compte: Compte) {
        val sourceId = compte.id ?: return
        val dialogBinding = DialogVirementBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.transfer_title, sourceId))
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_validate) { _, _ ->
                val destinationId = dialogBinding.etDestination.text?.toString()?.trim()?.toLongOrNull()
                val montant = dialogBinding.etMontant.text?.toString()?.trim()?.toDoubleOrNull()
                val libelle = dialogBinding.etLibelle.text?.toString()?.trim().orEmpty()
                when {
                    destinationId == null -> toast(R.string.invalid_account)
                    destinationId == sourceId -> toast(R.string.same_account)
                    montant == null || montant <= 0.0 -> toast(R.string.invalid_amount)
                    else -> viewModel.transfer(sourceId, destinationId, montant, libelle)
                }
            }
            .show()
    }

    private fun openStatement(compte: Compte) {
        val compteId = compte.id ?: return
        viewModel.loadStatement(compteId) { releve -> showStatement(releve) }
    }

    private fun showStatement(releve: Releve) {
        val dialogBinding = DialogReleveBinding.inflate(layoutInflater)
        dialogBinding.textReleveSolde.text =
            getString(R.string.balance_value, SoapValues.formatAmount(releve.solde))
        dialogBinding.textReleveMeta.text = getString(
            R.string.statement_summary,
            releve.nombreMouvements,
            SoapValues.formatDateTime(releve.genereLe)
        )

        val mouvementAdapter = MouvementAdapter()
        val list = androidx.recyclerview.widget.RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = mouvementAdapter
        }
        dialogBinding.groupMouvements.addView(
            list,
            android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        mouvementAdapter.submit(releve.mouvements)
        dialogBinding.textReleveVide.visibility =
            if (releve.mouvements.isEmpty()) View.VISIBLE else View.GONE

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.statement_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun confirmDelete(compte: Compte) {
        val compteId = compte.id ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, compteId))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.delete(compteId) }
            .show()
    }

    private fun toast(resId: Int) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show()
    }
}
