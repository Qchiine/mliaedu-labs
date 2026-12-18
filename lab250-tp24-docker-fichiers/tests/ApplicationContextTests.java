package com.example.appareil;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.appareil.cotroller.AppareilController;
import com.example.appareil.cotroller.CategorieController;
import com.example.appareil.entity.Appareil;
import com.example.appareil.entity.Categorie;
import com.example.appareil.repository.AppareilRepository;
import com.example.appareil.repository.CategorieRepository;

/**
 * Verifie le demarrage complet du contexte et la persistance, sur une base en
 * memoire : le test reste executable sans MySQL ni Docker.
 */
@SpringBootTest
@ActiveProfiles("test")
class ApplicationContextTests {

    @Autowired
    private AppareilController appareilController;

    @Autowired
    private CategorieController categorieController;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private AppareilRepository appareilRepository;

    @Test
    void lesDeuxControleursSontCharges() {
        assertThat(appareilController).isNotNull();
        assertThat(categorieController).isNotNull();
    }

    @Test
    void uneCategorieEtUnAppareilSontPersistes() {
        Categorie categorie = categorieRepository.save(new Categorie(null, "Salon", null));
        Appareil appareil = appareilRepository.save(
                        new Appareil(0L, "Lampe salon", "Lampe connectee", true, null, categorie));

        assertThat(appareil.getId()).isPositive();
        assertThat(appareilRepository.findById(appareil.getId())).isPresent();
        assertThat(appareilRepository.findById(appareil.getId()).orElseThrow()
                .getCategorie().getId()).isEqualTo(categorie.getId());
    }
}