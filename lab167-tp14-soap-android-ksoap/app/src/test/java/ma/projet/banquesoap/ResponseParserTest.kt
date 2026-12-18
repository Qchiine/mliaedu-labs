package ma.projet.banquesoap

import ma.projet.banquesoap.beans.SensMouvement
import ma.projet.banquesoap.beans.TypeCompte
import ma.projet.banquesoap.util.SoapValues
import ma.projet.banquesoap.ws.ResponseParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapPrimitive

class ResponseParserTest {

    private fun compteXml(id: String, solde: String, type: String) =
        SoapObject("", "compte").apply {
            addProperty("id", SoapPrimitive("", "id", id))
            addProperty("solde", SoapPrimitive("", "solde", solde))
            addProperty("dateCreation", SoapPrimitive("", "dateCreation", "2026-11-19T00:00:00Z"))
            addProperty("type", SoapPrimitive("", "type", type))
        }

    @Test
    fun comptes_litChaqueElementDeLaCollection() {
        val container = SoapObject("", "comptes").apply {
            addProperty("compte", compteXml("1", "4500.0", "EPARGNE"))
            addProperty("compte", compteXml("2", "1200.5", "COURANT"))
        }
        val response = SoapObject("", "getComptesResponse").apply { addProperty("comptes", container) }

        val comptes = ResponseParser.comptes(response)

        assertEquals(2, comptes.size)
        assertEquals(listOf(1L, 2L), comptes.map { it.id })
        assertEquals(TypeCompte.EPARGNE, comptes[0].type)
        assertEquals(1200.5, comptes[1].solde, 0.001)
    }

    @Test
    fun comptes_sansEnveloppe_retourneUneListeVide() {
        assertTrue(ResponseParser.comptes(SoapObject("", "getComptesResponse")).isEmpty())
    }

    @Test
    fun supprime_litLeBooleenRenvoye() {
        val vrai = SoapObject("", "deleteCompteResponse").apply {
            addProperty("supprime", SoapPrimitive("", "supprime", "true"))
        }
        val faux = SoapObject("", "deleteCompteResponse").apply {
            addProperty("supprime", SoapPrimitive("", "supprime", "false"))
        }

        assertTrue(ResponseParser.supprime(vrai))
        assertFalse(ResponseParser.supprime(faux))
    }

    @Test
    fun virement_litLesSoldesApresOperation() {
        val virement = SoapObject("", "virement").apply {
            addProperty("compteSourceId", SoapPrimitive("", "compteSourceId", "1"))
            addProperty("compteDestinationId", SoapPrimitive("", "compteDestinationId", "3"))
            addProperty("montant", SoapPrimitive("", "montant", "250.75"))
            addProperty("soldeSourceApres", SoapPrimitive("", "soldeSourceApres", "4099.25"))
            addProperty("soldeDestinationApres", SoapPrimitive("", "soldeDestinationApres", "1450.75"))
        }
        val response = SoapObject("", "virerResponse").apply { addProperty("virement", virement) }

        val resultat = ResponseParser.virement(response)

        assertEquals(250.75, resultat.montant, 0.001)
        assertEquals(4099.25, resultat.soldeSourceApres, 0.001)
        assertEquals(1450.75, resultat.soldeDestinationApres, 0.001)
    }

    @Test
    fun releve_litLesMouvementsRepetes() {
        val premier = SoapObject("", "mouvement").apply {
            addProperty("id", SoapPrimitive("", "id", "1"))
            addProperty("sens", SoapPrimitive("", "sens", "DEBIT"))
            addProperty("montant", SoapPrimitive("", "montant", "150.0"))
            addProperty("soldeApres", SoapPrimitive("", "soldeApres", "4350.0"))
            addProperty("dateOperation", SoapPrimitive("", "dateOperation", "2026-11-19T22:25:01.190Z"))
            addProperty("libelle", SoapPrimitive("", "libelle", "Loyer"))
        }
        val second = SoapObject("", "mouvement").apply {
            addProperty("id", SoapPrimitive("", "id", "2"))
            addProperty("sens", SoapPrimitive("", "sens", "CREDIT"))
            addProperty("montant", SoapPrimitive("", "montant", "40.0"))
            addProperty("soldeApres", SoapPrimitive("", "soldeApres", "4390.0"))
            addProperty("dateOperation", SoapPrimitive("", "dateOperation", "2026-11-19T23:00:00.000Z"))
            addProperty("libelle", SoapPrimitive("", "libelle", "Remboursement"))
        }
        val releve = SoapObject("", "releve").apply {
            addProperty("compteId", SoapPrimitive("", "compteId", "1"))
            addProperty("solde", SoapPrimitive("", "solde", "4390.0"))
            addProperty("nombreMouvements", SoapPrimitive("", "nombreMouvements", "2"))
            addProperty("genereLe", SoapPrimitive("", "genereLe", "2026-11-19T23:05:00.000Z"))
            addProperty("mouvement", premier)
            addProperty("mouvement", second)
        }
        val response = SoapObject("", "releveResponse").apply { addProperty("releve", releve) }

        val resultat = ResponseParser.releve(response, 1L)

        assertEquals(2, resultat.nombreMouvements)
        assertEquals(SensMouvement.DEBIT, resultat.mouvements[0].sens)
        assertEquals(SensMouvement.CREDIT, resultat.mouvements[1].sens)
        assertEquals("Remboursement", resultat.mouvements[1].libelle)
        assertEquals(4390.0, resultat.solde, 0.001)
        assertEquals("19/11/2026 23:05", SoapValues.formatDateTime(resultat.genereLe))
    }
}
