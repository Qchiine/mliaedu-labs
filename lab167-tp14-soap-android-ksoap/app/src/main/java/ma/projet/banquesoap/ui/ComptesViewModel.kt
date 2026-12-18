package ma.projet.banquesoap.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.banquesoap.beans.Releve
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.ws.Service
import ma.projet.banquesoap.ws.SoapServiceException

class ComptesViewModel(private val service: Service) : ViewModel() {

    private val _state = MutableStateFlow<ComptesUiState>(ComptesUiState.Loading)
    val state: StateFlow<ComptesUiState> = _state.asStateFlow()

    private val _message = MutableStateFlow<OperationResult?>(null)
    val message: StateFlow<OperationResult?> = _message.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.value = ComptesUiState.Loading
        viewModelScope.launch {
            _state.value = load()
        }
    }

    fun create(solde: Double, type: TypeCompte) {
        viewModelScope.launch {
            runOperation(
                onSuccess = { compte ->
                    _message.value = OperationResult.Created(compte.id ?: 0L)
                },
                operation = { service.createCompte(solde, type) }
            )
            _state.value = load()
        }
    }

    fun delete(compteId: Long) {
        viewModelScope.launch {
            val existed = withContext(Dispatchers.IO) { service.deleteCompte(compteId) }
            _message.value = OperationResult.Deleted(compteId, existed)
            _state.value = load()
        }
    }

    fun transfer(sourceId: Long, destinationId: Long, montant: Double, libelle: String) {
        viewModelScope.launch {
            runOperation(
                onSuccess = { virement ->
                    _message.value = OperationResult.Transferred(
                        virement.montant,
                        virement.soldeSourceApres
                    )
                },
                operation = { service.virer(sourceId, destinationId, montant, libelle) }
            )
            _state.value = load()
        }
    }

    fun loadStatement(compteId: Long, onLoaded: (Releve) -> Unit) {
        viewModelScope.launch {
            try {
                val releve = withContext(Dispatchers.IO) { service.releve(compteId) }
                onLoaded(releve)
            } catch (error: SoapServiceException) {
                _message.value = OperationResult.Failed(error.message.orEmpty())
            }
        }
    }

    private suspend fun <T> runOperation(onSuccess: (T) -> Unit, operation: suspend () -> T) {
        try {
            val result = withContext(Dispatchers.IO) { operation() }
            onSuccess(result)
        } catch (error: SoapServiceException) {
            _message.value = OperationResult.Failed(error.message.orEmpty())
        }
    }

    private suspend fun load(): ComptesUiState = withContext(Dispatchers.IO) {
        try {
            val comptes = service.getComptes()
            if (comptes.isEmpty()) ComptesUiState.Empty else ComptesUiState.Content(comptes)
        } catch (error: SoapServiceException) {
            ComptesUiState.Failed(error.message.orEmpty())
        }
    }
}
