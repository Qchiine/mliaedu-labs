package ma.projet.grpc.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ma.projet.grpc.entities.Compte;
import ma.projet.grpc.entities.Mouvement;

public interface MouvementRepository extends JpaRepository<Mouvement, Long> {

    List<Mouvement> findByCompteOrderByDateOperationAscIdAsc(Compte compte);

    List<Mouvement> findByCompteIdOrderByDateOperationAscIdAsc(String compteId);

    int countByCompteId(String compteId);

    void deleteByCompteId(String compteId);
}