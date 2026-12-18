package ma.projet.banquesoap.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ma.projet.banquesoap.ws.Service

class ComptesViewModelFactory(private val service: Service) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ComptesViewModel::class.java)) {
            return ComptesViewModel(service) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
