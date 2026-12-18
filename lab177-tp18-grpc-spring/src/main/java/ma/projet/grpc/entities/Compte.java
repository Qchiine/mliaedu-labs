package ma.projet.grpc.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Compte persiste en base.
 *
 * L identifiant est genere par l application (UUID) et non par la base : le
 * service gRPC doit renvoyer l identifiant au client dans la meme reponse que
 * la creation, ce qu une cle auto-incrementee ne permet pas avant le flush.
 */
@Entity
@Table(name = "compte")
@Getter
@Setter
@NoArgsConstructor
public class Compte {

    @Id
    @Column(length = 36)
    private String id;

    private float solde;

    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    private TypeCompte type;

    public Compte(String id, float solde, LocalDate dateCreation, TypeCompte type) {
        this.id = id;
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }
}