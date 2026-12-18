package ma.projet.banquesoap

import ma.projet.banquesoap.util.SoapValues
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date

class SoapValuesTest {

    @Test
    fun parseDateTime_accepteUnInstantAvecMillisecondesEtZulu() {
        val date = SoapValues.parseDateTime("2026-11-19T22:25:01.190Z")

        assertEquals("19/11/2026 22:25", SoapValues.formatDateTime(date))
    }

    @Test
    fun parseDate_ignoreLaPartieHeure() {
        val date = SoapValues.parseDate("2026-11-19T00:00:00Z")

        assertEquals("19/11/2026", SoapValues.formatDate(date))
    }

    @Test
    fun formatAmount_utiliseDeuxDecimales() {
        val formatted = SoapValues.formatAmount(4500.0)
            .replace('\u00A0', ' ')
            .replace('\u202F', ' ')

        assertEquals("4 500,00", formatted)
    }

    @Test
    fun amountForRequest_resteIndependantDeLaLocale() {
        assertEquals("1450.75", SoapValues.amountForRequest(1450.75))
    }

    @Test
    fun amount_retourneZeroSurUneValeurAbsente() {
        assertEquals(0.0, SoapValues.amount(null), 0.0)
        assertEquals(0.0, SoapValues.amount("invalide"), 0.0)
    }

    @Test
    fun parseDateTime_retourneEpochSurUneValeurVide() {
        assertEquals(Date(0), SoapValues.parseDateTime(null))
    }
}
