package ma.projet.grpc.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import ma.projet.grpc.entities.Compte;

public interface CompteRepository extends JpaRepository<Compte, String> {
}