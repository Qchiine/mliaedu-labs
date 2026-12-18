package ma.projet.grpc.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mouvement")
@Getter
@Setter
@NoArgsConstructor
public class Mouvement {

    public enum Sens {
        DEBIT,
        CREDIT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "compte_id", nullable = false)
    private Compte compte;

    @Enumerated(EnumType.STRING)
    private Sens sens;

    private float montant;

    private float soldeApres;

    private LocalDate dateOperation;

    private String libelle;

    public Mouvement(Compte compte, Sens sens, float montant, float soldeApres,
                     LocalDate dateOperation, String libelle) {
        this.compte = compte;
        this.sens = sens;
        this.montant = montant;
        this.soldeApres = soldeApres;
        this.dateOperation = dateOperation;
        this.libelle = libelle;
    }
}