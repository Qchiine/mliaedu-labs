package com.example.client.exceptions;

/**
 * Client absent du referentiel.
 *
 * Le controleur la traduit en 404 : un identifiant inconnu n est pas une
 * erreur serveur, c est une ressource manquante.
 */
public class ClientIntrouvableException extends RuntimeException {

    public ClientIntrouvableException(Long identifiant) {
        super("Client non trouve avec l'ID : " + identifiant);
    }
}