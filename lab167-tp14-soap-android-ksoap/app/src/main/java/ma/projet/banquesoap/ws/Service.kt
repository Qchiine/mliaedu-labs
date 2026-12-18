package ma.projet.banquesoap.ws

import ma.projet.banquesoap.beans.Compte
import ma.projet.banquesoap.beans.Releve
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.beans.VirementResultat
import ma.projet.banquesoap.util.SoapValues

class Service(private val gateway: SoapGateway) {

    fun getComptes(): List<Compte> =
        ResponseParser.comptes(gateway.call("getComptes"))

    fun getCompte(id: Long): Compte {
        val response = gateway.call("getCompteById") { addProperty("id", id) }
        val compte = SoapObjects.child(response, "compte")
            ?: throw SoapServiceException("getCompteById", "Reponse sans compte pour l'identifiant $id")
        return ResponseParser.compte(compte)
    }

    fun createCompte(solde: Double, type: TypeCompte): Compte {
        val response = gateway.call("createCompte") {
            addProperty("solde", SoapValues.amountForRequest(solde))
            addProperty("type", type.name)
        }
        val compte = SoapObjects.child(response, "compte")
            ?: throw SoapServiceException("createCompte", "Creation sans compte renvoye")
        return ResponseParser.compte(compte)
    }

    fun deleteCompte(id: Long): Boolean =
        ResponseParser.supprime(gateway.call("deleteCompte") { addProperty("id", id) })

    fun virer(sourceId: Long, destinationId: Long, montant: Double, libelle: String): VirementResultat {
        val response = gateway.call("virer") {
            addProperty("sourceId", sourceId)
            addProperty("destinationId", destinationId)
            addProperty("montant", SoapValues.amountForRequest(montant))
            addProperty("libelle", libelle)
        }
        return ResponseParser.virement(response)
    }

    fun releve(compteId: Long): Releve =
        ResponseParser.releve(gateway.call("releve") { addProperty("compteId", compteId) }, compteId)
}