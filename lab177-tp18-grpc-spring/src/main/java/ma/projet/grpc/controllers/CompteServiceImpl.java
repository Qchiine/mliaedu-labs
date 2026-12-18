package ma.projet.grpc.controllers;

import java.util.List;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.entities.Compte;
import ma.projet.grpc.entities.Mouvement;
import ma.projet.grpc.entities.TypeCompte;
import ma.projet.grpc.exception.GrpcBusinessException;
import ma.projet.grpc.services.CompteService;
import ma.projet.grpc.services.StatistiquesSoldes;
import ma.projet.grpc.services.VirementResultat;
import ma.projet.grpc.stubs.CompteServiceGrpc;
import ma.projet.grpc.stubs.DeleteCompteRequest;
import ma.projet.grpc.stubs.DeleteCompteResponse;
import ma.projet.grpc.stubs.GetAllComptesRequest;
import ma.projet.grpc.stubs.GetAllComptesResponse;
import ma.projet.grpc.stubs.GetCompteByIdRequest;
import ma.projet.grpc.stubs.GetCompteByIdResponse;
import ma.projet.grpc.stubs.GetTotalSoldeRequest;
import ma.projet.grpc.stubs.GetTotalSoldeResponse;
import ma.projet.grpc.stubs.ReleveRequest;
import ma.projet.grpc.stubs.ReleveResponse;
import ma.projet.grpc.stubs.SaveCompteRequest;
import ma.projet.grpc.stubs.SaveCompteResponse;
import ma.projet.grpc.stubs.SoldeStats;
import ma.projet.grpc.stubs.VirementRequest;
import ma.projet.grpc.stubs.VirementResponse;
import net.devh.boot.grpc.server.service.GrpcService;

/**
 * Implementation du service gRPC declare dans CompteService.proto.
 *
 * Le controleur ne porte aucune regle metier : il traduit les messages
 * Protobuf en appels de la couche service et convertit les exceptions en
 * statuts gRPC exploitables par le client.
 */
@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {

    private final CompteService compteService;

    public CompteServiceImpl(CompteService compteService) {
        this.compteService = compteService;
    }

    @Override
    public void allComptes(GetAllComptesRequest request,
                           StreamObserver<GetAllComptesResponse> responseObserver) {
        executer(responseObserver, () -> {
            List<Compte> comptes = compteService.findAllComptes();
            GetAllComptesResponse.Builder response = GetAllComptesResponse.newBuilder();
            comptes.stream().map(CompteServiceImpl::toProto).forEach(response::addComptes);
            return response.build();
        });
    }

    @Override
    public void compteById(GetCompteByIdRequest request,
                           StreamObserver<GetCompteByIdResponse> responseObserver) {
        executer(responseObserver, () -> GetCompteByIdResponse.newBuilder()
                .setCompte(toProto(compteService.findCompteById(request.getId())))
                .build());
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request,
                           StreamObserver<GetTotalSoldeResponse> responseObserver) {
        executer(responseObserver, () -> {
            StatistiquesSoldes stats = compteService.statistiquesSoldes();
            return GetTotalSoldeResponse.newBuilder()
                    .setStats(SoldeStats.newBuilder()
                            .setCount(stats.count())
                            .setSum(stats.sum())
                            .setAverage(stats.average())
                            .build())
                    .build();
        });
    }

    @Override
    public void saveCompte(SaveCompteRequest request,
                           StreamObserver<SaveCompteResponse> responseObserver) {
        executer(responseObserver, () -> {
            var demande = request.getCompte();
            Compte compte = new Compte();
            if (!demande.getId().isBlank()) {
                compte.setId(demande.getId());
            }
            compte.setSolde(demande.getSolde());
            compte.setDateCreation(CompteService.parseDate(demande.getDateCreation()));
            compte.setType(demande.getType() == ma.projet.grpc.stubs.TypeCompte.EPARGNE
                    ? TypeCompte.EPARGNE
                    : TypeCompte.COURANT);

            return SaveCompteResponse.newBuilder()
                    .setCompte(toProto(compteService.saveCompte(compte)))
                    .build();
        });
    }

    @Override
    public void deleteCompte(DeleteCompteRequest request,
                             StreamObserver<DeleteCompteResponse> responseObserver) {
        executer(responseObserver, () -> DeleteCompteResponse.newBuilder()
                .setSupprime(compteService.deleteCompte(request.getId()))
                .build());
    }

    @Override
    public void virement(VirementRequest request,
                         StreamObserver<VirementResponse> responseObserver) {
        executer(responseObserver, () -> {
            VirementResultat resultat = compteService.virement(
                    request.getSourceId(),
                    request.getDestinationId(),
                    request.getMontant(),
                    request.getLibelle());
            return VirementResponse.newBuilder()
                    .setSource(toProto(resultat.source(), resultat.soldeSourceApres()))
                    .setDestination(toProto(resultat.destination(), resultat.soldeDestinationApres()))
                    .setMontant(resultat.montant())
                    .build();
        });
    }

    @Override
    public void releve(ReleveRequest request,
                       StreamObserver<ReleveResponse> responseObserver) {
        executer(responseObserver, () -> {
            Compte compte = compteService.findCompteById(request.getId());
            List<Mouvement> mouvements = compteService.mouvements(compte.getId());

            ReleveResponse.Builder response = ReleveResponse.newBuilder()
                    .setCompteId(compte.getId())
                    .setSolde(compteService.soldeCalcule(compte))
                    .setNombreMouvements(mouvements.size());
            mouvements.stream().map(CompteServiceImpl::toProto).forEach(response::addMouvements);
            return response.build();
        });
    }

    /**
     * Un appel gRPC se termine soit par onNext puis onCompleted, soit par
     * onError. Ce helper garantit une seule terminaison.
     */
    private <T> void executer(StreamObserver<T> observer, SupplierWithBusiness<T> action) {
        try {
            observer.onNext(action.get());
            observer.onCompleted();
        } catch (GrpcBusinessException error) {
            observer.onError(error.toStatusRuntimeException());
        } catch (RuntimeException error) {
            observer.onError(interne(error));
        }
    }

    private static StatusRuntimeException interne(RuntimeException error) {
        String description = error.getMessage() == null
                ? error.getClass().getSimpleName()
                : error.getMessage();
        return Status.INTERNAL.withDescription(description).asRuntimeException();
    }

    private static ma.projet.grpc.stubs.Compte toProto(Compte compte) {
        return toProto(compte, compte.getSolde());
    }

    /**
     * La surcharge permet d afficher un solde calcule (apres virement) tout en
     * reutilisant les autres champs du compte.
     */
    private static ma.projet.grpc.stubs.Compte toProto(Compte compte, float solde) {
        return ma.projet.grpc.stubs.Compte.newBuilder()
                .setId(compte.getId())
                .setSolde(solde)
                .setDateCreation(compte.getDateCreation() == null ? "" : compte.getDateCreation().toString())
                .setType(compte.getType() == TypeCompte.EPARGNE
                        ? ma.projet.grpc.stubs.TypeCompte.EPARGNE
                        : ma.projet.grpc.stubs.TypeCompte.COURANT)
                .build();
    }

    private static ma.projet.grpc.stubs.Mouvement toProto(Mouvement mouvement) {
        return ma.projet.grpc.stubs.Mouvement.newBuilder()
                .setSens(mouvement.getSens() == Mouvement.Sens.CREDIT ? "CREDIT" : "DEBIT")
                .setMontant(mouvement.getMontant())
                .setSoldeApres(mouvement.getSoldeApres())
                .setDateOperation(mouvement.getDateOperation() == null
                        ? ""
                        : mouvement.getDateOperation().toString())
                .setLibelle(mouvement.getLibelle() == null ? "" : mouvement.getLibelle())
                .build();
    }

    @FunctionalInterface
    private interface SupplierWithBusiness<T> {
        T get();
    }
}