package ma.projet.grpc;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import ma.projet.grpc.controllers.CompteServiceImpl;
import ma.projet.grpc.stubs.CompteRequest;
import ma.projet.grpc.stubs.DeleteCompteRequest;
import ma.projet.grpc.stubs.GetAllComptesRequest;
import ma.projet.grpc.stubs.GetCompteByIdRequest;
import ma.projet.grpc.stubs.GetTotalSoldeRequest;
import ma.projet.grpc.stubs.ReleveRequest;
import ma.projet.grpc.stubs.SaveCompteRequest;
import ma.projet.grpc.stubs.TypeCompte;
import ma.projet.grpc.stubs.VirementRequest;
import ma.projet.grpc.repositories.CompteRepository;
import ma.projet.grpc.repositories.MouvementRepository;

/**
 * Tests via l implementation du service : ils exercent la conversion Protobuf,
 * la couche metier et les statuts gRPC sans ouvrir de port reseau.
 */
@SpringBootTest(properties = "grpc.server.port=-1")
@ActiveProfiles("test")
class CompteGrpcServiceTests {

    @Autowired
    private CompteServiceImpl service;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private MouvementRepository mouvementRepository;

    @BeforeEach
    void vider() {
        mouvementRepository.deleteAll();
        compteRepository.deleteAll();
    }

    private String creer(float solde, TypeCompte type, String date) {
        var reponse = new Recorder<ma.projet.grpc.stubs.SaveCompteResponse>();
        service.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(solde)
                        .setDateCreation(date)
                        .setType(type))
                .build(), reponse);
        return reponse.valeur().getCompte().getId();
    }

    @Test
    void saveCompte_genereUnIdentifiantEtPersiste() {
        String id = creer(1500f, TypeCompte.COURANT, "2024-11-18");

        assertThat(id).isNotBlank();
        assertThat(compteRepository.findById(id)).isPresent();
        assertThat(compteRepository.findById(id).orElseThrow().getSolde()).isEqualTo(1500f);
    }

    @Test
    void allComptes_retourneLesComptesEnregistres() {
        creer(1500f, TypeCompte.COURANT, "2024-11-18");
        creer(3000f, TypeCompte.EPARGNE, "2024-11-17");

        var reponse = new Recorder<ma.projet.grpc.stubs.GetAllComptesResponse>();
        service.allComptes(GetAllComptesRequest.getDefaultInstance(), reponse);

        assertThat(reponse.valeur().getComptesList()).hasSize(2);
        assertThat(reponse.valeur().getComptesList())
                .extracting(c -> c.getType())
                .containsExactlyInAnyOrder(TypeCompte.COURANT, TypeCompte.EPARGNE);
    }

    @Test
    void compteById_retourneLeCompteAttendu() {
        String id = creer(2000f, TypeCompte.EPARGNE, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.GetCompteByIdResponse>();
        service.compteById(GetCompteByIdRequest.newBuilder().setId(id).build(), reponse);

        assertThat(reponse.valeur().getCompte().getSolde()).isEqualTo(2000f);
        assertThat(reponse.valeur().getCompte().getType()).isEqualTo(TypeCompte.EPARGNE);
    }

    @Test
    void compteById_renvoieNotFoundSiAbsent() {
        var reponse = new Recorder<ma.projet.grpc.stubs.GetCompteByIdResponse>();

        service.compteById(GetCompteByIdRequest.newBuilder().setId("absent").build(), reponse);

        assertThat(reponse.erreur()).isInstanceOf(StatusRuntimeException.class);
        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.NOT_FOUND);
    }

    @Test
    void totalSolde_calculeNombreSommeEtMoyenne() {
        creer(1000f, TypeCompte.COURANT, "2024-11-18");
        creer(3000f, TypeCompte.EPARGNE, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.GetTotalSoldeResponse>();
        service.totalSolde(GetTotalSoldeRequest.getDefaultInstance(), reponse);

        assertThat(reponse.valeur().getStats().getCount()).isEqualTo(2);
        assertThat(reponse.valeur().getStats().getSum()).isEqualTo(4000f);
        assertThat(reponse.valeur().getStats().getAverage()).isEqualTo(2000f);
    }

    @Test
    void virement_debiteEtCrediteLesDeuxComptes() {
        String source = creer(1000f, TypeCompte.COURANT, "2024-11-18");
        String destination = creer(200f, TypeCompte.EPARGNE, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.VirementResponse>();
        service.virement(VirementRequest.newBuilder()
                .setSourceId(source)
                .setDestinationId(destination)
                .setMontant(300f)
                .setLibelle("Loyer")
                .build(), reponse);

        assertThat(reponse.valeur().getSource().getSolde()).isEqualTo(700f);
        assertThat(reponse.valeur().getDestination().getSolde()).isEqualTo(500f);
        assertThat(mouvementRepository.count()).isEqualTo(2);
    }

    @Test
    void virement_refuseUnSoldeInsuffisantSansRienEcrire() {
        String source = creer(100f, TypeCompte.COURANT, "2024-11-18");
        String destination = creer(200f, TypeCompte.EPARGNE, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.VirementResponse>();
        service.virement(VirementRequest.newBuilder()
                .setSourceId(source)
                .setDestinationId(destination)
                .setMontant(5000f)
                .build(), reponse);

        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.FAILED_PRECONDITION);
        assertThat(mouvementRepository.count()).isZero();
    }

    @Test
    void virement_refuseLesComptesIdentiques() {
        String id = creer(1000f, TypeCompte.COURANT, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.VirementResponse>();
        service.virement(VirementRequest.newBuilder()
                .setSourceId(id)
                .setDestinationId(id)
                .setMontant(100f)
                .build(), reponse);

        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.INVALID_ARGUMENT);
    }

    @Test
    void releve_rendLeSoldeEtLesMouvements() {
        String source = creer(1000f, TypeCompte.COURANT, "2024-11-18");
        String destination = creer(200f, TypeCompte.EPARGNE, "2024-11-18");
        var virement = new Recorder<ma.projet.grpc.stubs.VirementResponse>();
        service.virement(VirementRequest.newBuilder()
                .setSourceId(source)
                .setDestinationId(destination)
                .setMontant(400f)
                .setLibelle("Epargne")
                .build(), virement);

        var reponse = new Recorder<ma.projet.grpc.stubs.ReleveResponse>();
        service.releve(ReleveRequest.newBuilder().setId(source).build(), reponse);

        assertThat(reponse.valeur().getSolde()).isEqualTo(600f);
        assertThat(reponse.valeur().getNombreMouvements()).isEqualTo(1);
        assertThat(reponse.valeur().getMouvements(0).getSens()).isEqualTo("DEBIT");
        assertThat(reponse.valeur().getMouvements(0).getLibelle()).startsWith("Epargne");
    }

    @Test
    void deleteCompte_refuseSiDesMouvementsExistent() {
        String source = creer(1000f, TypeCompte.COURANT, "2024-11-18");
        String destination = creer(200f, TypeCompte.EPARGNE, "2024-11-18");
        var virement = new Recorder<ma.projet.grpc.stubs.VirementResponse>();
        service.virement(VirementRequest.newBuilder()
                .setSourceId(source).setDestinationId(destination).setMontant(100f).build(), virement);

        var reponse = new Recorder<ma.projet.grpc.stubs.DeleteCompteResponse>();
        service.deleteCompte(DeleteCompteRequest.newBuilder().setId(source).build(), reponse);

        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.FAILED_PRECONDITION);
        assertThat(compteRepository.existsById(source)).isTrue();
    }

    @Test
    void deleteCompte_supprimeUnCompteSansMouvement() {
        String id = creer(1000f, TypeCompte.COURANT, "2024-11-18");

        var reponse = new Recorder<ma.projet.grpc.stubs.DeleteCompteResponse>();
        service.deleteCompte(DeleteCompteRequest.newBuilder().setId(id).build(), reponse);

        assertThat(reponse.valeur().getSupprime()).isTrue();
        assertThat(compteRepository.existsById(id)).isFalse();
    }

    @Test
    void saveCompte_refuseUnSoldeNegatif() {
        var reponse = new Recorder<ma.projet.grpc.stubs.SaveCompteResponse>();
        service.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(-50f)
                        .setDateCreation("2024-11-18")
                        .setType(TypeCompte.COURANT))
                .build(), reponse);

        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.INVALID_ARGUMENT);
        assertThat(compteRepository.count()).isZero();
    }

    @Test
    void saveCompte_refuseUneDateInvalide() {
        var reponse = new Recorder<ma.projet.grpc.stubs.SaveCompteResponse>();
        service.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(100f)
                        .setDateCreation("18/11/2024")
                        .setType(TypeCompte.COURANT))
                .build(), reponse);

        assertThat(((StatusRuntimeException) reponse.erreur()).getStatus().getCode())
                .isEqualTo(Status.Code.INVALID_ARGUMENT);
    }
}