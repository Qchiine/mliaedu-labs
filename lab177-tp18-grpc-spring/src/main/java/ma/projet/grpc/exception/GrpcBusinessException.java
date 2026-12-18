package ma.projet.grpc.exception;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;

/**
 * Exception metier portant un statut gRPC.
 *
 * gRPC ne transporte pas de code HTTP : le statut et la description sont la
 * seule information exploitable par le client, d ou cette classe dediee.
 */
public class GrpcBusinessException extends RuntimeException {

    private final Status status;

    public GrpcBusinessException(Status status, String message) {
        super(message);
        this.status = status;
    }

    public StatusRuntimeException toStatusRuntimeException() {
        return status.withDescription(getMessage()).asRuntimeException();
    }

    public static GrpcBusinessException notFound(String message) {
        return new GrpcBusinessException(Status.NOT_FOUND, message);
    }

    public static GrpcBusinessException invalidArgument(String message) {
        return new GrpcBusinessException(Status.INVALID_ARGUMENT, message);
    }

    public static GrpcBusinessException failedPrecondition(String message) {
        return new GrpcBusinessException(Status.FAILED_PRECONDITION, message);
    }
}