package ma.projet.banquesoap.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SoapValues {

    private val DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"
    private val DATE_PATTERN = "yyyy-MM-dd"

    fun amount(value: String?): Double = value?.trim()?.toDoubleOrNull() ?: 0.0

    fun id(value: String?): Long? = value?.trim()?.toLongOrNull()

    /**
     * Service et client n'echangent pas le meme format : le service renvoie un
     * instant ISO 8601 en UTC, la saisie utilisateur reste une date locale.
     */
    fun parseDateTime(value: String?): Date {
        val raw = value?.trim().orEmpty()
        if (raw.isEmpty()) {
            return Date(0)
        }
        val normalized = raw.substringBefore('.').removeSuffix("Z")
        return parse(normalized, listOf(DATE_TIME_PATTERN, DATE_PATTERN)) ?: Date(0)
    }

    fun parseDate(value: String?): Date {
        val raw = value?.trim().orEmpty()
        if (raw.isEmpty()) {
            return Date(0)
        }
        return parse(raw.substringBefore('T'), listOf(DATE_PATTERN)) ?: Date(0)
    }

    fun formatAmount(value: Double): String = String.format(Locale.FRANCE, "%,.2f", value)

    fun formatDate(value: Date): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(value)

    fun formatDateTime(value: Date): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(value)

    fun amountForRequest(value: Double): String =
        String.format(Locale.US, "%.2f", value)

    private fun parse(raw: String, patterns: List<String>): Date? {
        for (pattern in patterns) {
            val format = SimpleDateFormat(pattern, Locale.US)
            format.isLenient = false
            format.timeZone = TimeZone.getTimeZone("UTC")
            val parsed = runCatching { format.parse(raw) }.getOrNull()
            if (parsed != null) {
                return parsed
            }
        }
        return null
    }
}
