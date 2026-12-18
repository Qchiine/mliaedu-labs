package ma.projet.banquesoap.ui

import ma.projet.banquesoap.beans.Compte

sealed interface ComptesUiState {
    data object Loading : ComptesUiState
    data object Empty : ComptesUiState
    data class Content(val comptes: List<Compte>) : ComptesUiState
    data class Failed(val message: String) : ComptesUiState
}

sealed interface OperationResult {
    data class Created(val compteId: Long) : OperationResult
    data class Deleted(val compteId: Long, val existed: Boolean) : OperationResult
    data class Transferred(val montant: Double, val soldeSourceApres: Double) : OperationResult
    data class Failed(val message: String) : OperationResult
}
