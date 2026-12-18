package ma.projet.banquesoap.beans

data class Mouvement(
    val id: Long,
    val sens: SensMouvement,
    val montant: Double,
    val soldeApres: Double,
    val dateOperation: java.util.Date,
    val libelle: String
)

enum class SensMouvement {
    DEBIT,
    CREDIT
}
