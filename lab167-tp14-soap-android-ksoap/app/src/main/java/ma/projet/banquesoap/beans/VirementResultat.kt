package ma.projet.banquesoap.beans

data class VirementResultat(
    val compteSourceId: Long,
    val compteDestinationId: Long,
    val montant: Double,
    val soldeSourceApres: Double,
    val soldeDestinationApres: Double
)
