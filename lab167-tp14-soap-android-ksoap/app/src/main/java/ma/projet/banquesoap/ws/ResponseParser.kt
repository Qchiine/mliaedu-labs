package ma.projet.banquesoap.ws

import ma.projet.banquesoap.beans.Compte
import ma.projet.banquesoap.beans.Mouvement
import ma.projet.banquesoap.beans.Releve
import ma.projet.banquesoap.beans.SensMouvement
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.beans.VirementResultat
import ma.projet.banquesoap.util.SoapValues
import org.ksoap2.serialization.SoapObject

object ResponseParser {

    fun comptes(response: SoapObject): List<Compte> {
        val container = SoapObjects.child(response, "comptes") ?: return emptyList()
        return SoapObjects.children(container, "compte").map { compte(it) }
    }

    fun compte(source: SoapObject): Compte = Compte(
        id = SoapValues.id(SoapObjects.text(source, "id")),
        solde = SoapValues.amount(SoapObjects.text(source, "solde")),
        dateCreation = SoapValues.parseDate(SoapObjects.text(source, "dateCreation")),
        type = typeOf(SoapObjects.text(source, "type"))
    )

    fun virement(response: SoapObject): VirementResultat {
        val source = SoapObjects.child(response, "virement")
            ?: throw SoapServiceException("virer", "Virement sans resultat renvoye")
        return VirementResultat(
            compteSourceId = SoapValues.id(SoapObjects.text(source, "compteSourceId")) ?: 0L,
            compteDestinationId = SoapValues.id(SoapObjects.text(source, "compteDestinationId")) ?: 0L,
            montant = SoapValues.amount(SoapObjects.text(source, "montant")),
            soldeSourceApres = SoapValues.amount(SoapObjects.text(source, "soldeSourceApres")),
            soldeDestinationApres = SoapValues.amount(SoapObjects.text(source, "soldeDestinationApres"))
        )
    }

    fun releve(response: SoapObject, compteId: Long): Releve {
        val source = SoapObjects.child(response, "releve")
            ?: throw SoapServiceException("releve", "Releve absent pour le compte $compteId")
        return Releve(
            compteId = SoapValues.id(SoapObjects.text(source, "compteId")) ?: compteId,
            solde = SoapValues.amount(SoapObjects.text(source, "solde")),
            genereLe = SoapValues.parseDateTime(SoapObjects.text(source, "genereLe")),
            mouvements = SoapObjects.children(source, "mouvement").map { mouvement(it) }
        )
    }

    fun supprime(response: SoapObject): Boolean =
        SoapObjects.text(response, "supprime").toBoolean()

    private fun mouvement(source: SoapObject): Mouvement = Mouvement(
        id = SoapValues.id(SoapObjects.text(source, "id")) ?: 0L,
        sens = senseOf(SoapObjects.text(source, "sens")),
        montant = SoapValues.amount(SoapObjects.text(source, "montant")),
        soldeApres = SoapValues.amount(SoapObjects.text(source, "soldeApres")),
        dateOperation = SoapValues.parseDateTime(SoapObjects.text(source, "dateOperation")),
        libelle = SoapObjects.text(source, "libelle").orEmpty()
    )

    private fun typeOf(value: String?): TypeCompte =
        TypeCompte.entries.firstOrNull { it.name == value } ?: TypeCompte.COURANT

    private fun senseOf(value: String?): SensMouvement =
        SensMouvement.entries.firstOrNull { it.name == value } ?: SensMouvement.DEBIT
}
