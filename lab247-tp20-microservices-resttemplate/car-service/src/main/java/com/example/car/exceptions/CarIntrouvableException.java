package com.example.car.exceptions;

public class CarIntrouvableException extends RuntimeException {

    public CarIntrouvableException(Long identifiant) {
        super("Voiture non trouvee avec l'ID : " + identifiant);
    }
}