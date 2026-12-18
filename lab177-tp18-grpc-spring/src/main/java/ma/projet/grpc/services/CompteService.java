package ma.projet.grpc.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.projet.grpc.entities.Compte;
import ma.projet.grpc.entities.Mouvement;
import ma.projet.grpc.entities.TypeCompte;
import ma.projet.grpc.exception.GrpcBusinessException;
import ma.projet.grpc.repositories.CompteRepository;
import ma.projet.grpc.repositories.MouvementRepository;

@Service
@Transactional
public class CompteService {

    private final CompteRepository compteRepository;
    private final MouvementRepository mouvementRepository;

    public CompteService(CompteRepository compteRepository, MouvementRepository mouvementRepository) {
        this.compteRepository = compteRepository;
        this.mouvementRepository = mouvementRepository;
    }

    @Transactional(readOnly = true)
    public List<Compte> findAllComptes() {
        return compteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Compte findCompteById(String id) {
        if (id == null || id.isBlank()) {
            throw GrpcBusinessException.invalidArgument("L'identifiant du compte est obligatoire.");
        }
        return compteRepository.findById(id)
                .orElseThrow(() -> GrpcBusinessException.notFound("Compte " + id + " introuvable."));
    }

    public Compte saveCompte(Compte compte) {
        if (compte.getSolde() < 0) {
            throw GrpcBusinessException.invalidArgument("Le solde ne peut pas etre negatif.");
        }
        if (compte.getType() == null) {
            throw GrpcBusinessException.invalidArgument("Le type de compte est obligatoire.");
        }
        if (compte.getDateCreation() == null) {
            compte.setDateCreation(LocalDate.now());
        }
        if (compte.getId() == null || compte.getId().isBlank()) {
            compte.setId(UUID.randomUUID().toString());
        }
        compte.setSolde((float) arrondir(compte.getSolde()));
        return compteRepository.save(compte);
    }

    public boolean deleteCompte(String id) {
        Compte compte = findCompteById(id);
        if (mouvementRepository.countByCompteId(compte.getId()) > 0) {
            throw GrpcBusinessException.failedPrecondition(
                    "Le compte " + id + " porte des mouvements : suppression refusee.");
        }
        compteRepository.delete(compte);
        return true;
    }

    @Transactional(readOnly = true)
    public StatistiquesSoldes statistiquesSoldes() {
        List<Compte> comptes = compteRepository.findAll();
        double somme = comptes.stream().mapToDouble(Compte::getSolde).sum();
        float total = (float) arrondir(somme);
        float moyenne = comptes.isEmpty() ? 0f : (float) arrondir(somme / comptes.size());
        return new StatistiquesSoldes(comptes.size(), total, moyenne);
    }

    @Transactional(readOnly = true)
    public List<Mouvement> mouvements(String compteId) {
        Compte compte = findCompteById(compteId);
        return mouvementRepository.findByCompteOrderByDateOperationAscIdAsc(compte);
    }

    /**
     * Virement atomique : le debit et le credit sont ecrits dans la meme
     * transaction, un refus laisse les soldes et l historique intacts.
     */
    public VirementResultat virement(String sourceId, String destinationId, double montant, String libelle) {
        if (sourceId == null || destinationId == null) {
            throw GrpcBusinessException.invalidArgument("Les deux comptes doivent etre renseignes.");
        }
        if (sourceId.equals(destinationId)) {
            throw GrpcBusinessException.invalidArgument("Les comptes source et destination doivent differer.");
        }
        if (!(montant > 0)) {
            throw GrpcBusinessException.invalidArgument("Le montant doit etre strictement positif.");
        }

        Compte source = findCompteById(sourceId);
        Compte destination = findCompteById(destinationId);
        float montantArrondi = (float) arrondir(montant);

        if (soldeCalcule(source) < montantArrondi) {
            throw GrpcBusinessException.failedPrecondition(
                    "Solde insuffisant sur le compte " + sourceId + ".");
        }

        String motif = (libelle == null || libelle.isBlank()) ? "Virement" : libelle.trim();
        LocalDate aujourdhui = LocalDate.now();

        float soldeSourceApres = (float) arrondir(soldeCalcule(source) - montantArrondi);
        float soldeDestinationApres = (float) arrondir(soldeCalcule(destination) + montantArrondi);

        mouvementRepository.save(new Mouvement(source, Mouvement.Sens.DEBIT, montantArrondi,
                soldeSourceApres, aujourdhui, motif + " vers compte " + destinationId));
        mouvementRepository.save(new Mouvement(destination, Mouvement.Sens.CREDIT, montantArrondi,
                soldeDestinationApres, aujourdhui, motif + " depuis compte " + sourceId));

                return new VirementResultat(source, destination, montantArrondi, soldeSourceApres, soldeDestinationApres);
    }

    @Transactional(readOnly = true)
    public float soldeCalcule(Compte compte) {
        double depots = 0;
        double retraits = 0;
        for (Mouvement mouvement : mouvementRepository.findByCompteOrderByDateOperationAscIdAsc(compte)) {
            if (mouvement.getSens() == Mouvement.Sens.CREDIT) {
                depots += mouvement.getMontant();
            } else {
                retraits += mouvement.getMontant();
            }
        }
        return (float) arrondir(compte.getSolde() + depots - retraits);
    }

    public static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException error) {
            throw GrpcBusinessException.invalidArgument(
                    "Format de date invalide : " + value + " (attendu yyyy-MM-dd).");
        }
    }

    public static TypeCompte parseType(String value) {
        if (value == null || value.isBlank()) {
            throw GrpcBusinessException.invalidArgument("Le type de compte est obligatoire.");
        }
        try {
            return TypeCompte.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException error) {
            throw GrpcBusinessException.invalidArgument("Type de compte inconnu : " + value);
        }
    }

    private double arrondir(double valeur) {
        return BigDecimal.valueOf(valeur).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}