package ma.projet.banquesoap.beans

import java.util.Date

data class Releve(
    val compteId: Long,
    val solde: Double,
    val genereLe: Date,
    val mouvements: List<Mouvement>
) {
    val nombreMouvements: Int get() = mouvements.size
}