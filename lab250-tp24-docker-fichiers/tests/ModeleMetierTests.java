package com.example.appareil;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.example.appareil.entity.Appareil;
import com.example.appareil.entity.Categorie;

/**
 * Tests de la couche modele, sans contexte Spring : ils ne dependent donc
 * pas de MySQL et restent executables hors conteneur.
 */
class ModeleMetierTests {

    @Test
    void unAppareilPorteSesChampsMetier() {
        Categorie salon = new Categorie(1L, "Salon", null);

        Appareil lampe = new Appareil(1L, "Lampe salon", "Lampe connectee", true, null, salon);

        assertThat(lampe.getLabel()).isEqualTo("Lampe salon");
        assertThat(lampe.getDescription()).isEqualTo("Lampe connectee");
        assertThat(lampe.isState()).isTrue();
        assertThat(lampe.getCategorie().getLabel()).isEqualTo("Salon");
    }

    @Test
    void uneCategoriePorteSonLibelle() {
        Categorie cuisine = new Categorie(2L, "Cuisine", null);

        assertThat(cuisine.getLabel()).isEqualTo("Cuisine");
        assertThat(cuisine.getId()).isEqualTo(2L);
    }
}