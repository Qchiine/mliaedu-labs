package ma.projet.grpc;

import java.util.ArrayList;
import java.util.List;

import io.grpc.stub.StreamObserver;

/**
 * Capture la reponse ou l erreur d un appel gRPC asynchrone.
 *
 * unaryCall termine soit par onNext puis onCompleted, soit par onError.
 */
class Recorder<T> implements StreamObserver<T> {

    private final List<T> valeurs = new ArrayList<>();
    private Throwable erreur;

    @Override
    public void onNext(T value) {
        valeurs.add(value);
    }

    @Override
    public void onError(Throwable error) {
        this.erreur = error;
    }

    @Override
    public void onCompleted() {
    }

    T valeur() {
        if (valeurs.isEmpty()) {
            throw new AssertionError("Aucune reponse recue, erreur=" + erreur);
        }
        return valeurs.get(0);
    }

    Throwable erreur() {
        return erreur;
    }
}