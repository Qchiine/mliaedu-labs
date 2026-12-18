package ma.projet.grpc.services;

import ma.projet.grpc.entities.Compte;

/**
 * Resultat d'un virement : les soldes sont ceux constates apres l operation,
 * pas les soldes stockes avant mouvement.
 */
public record VirementResultat(Compte source, Compte destination, float montant,
                               float soldeSourceApres, float soldeDestinationApres) {
}