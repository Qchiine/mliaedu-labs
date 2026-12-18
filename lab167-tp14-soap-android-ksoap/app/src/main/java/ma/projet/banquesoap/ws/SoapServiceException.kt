package ma.projet.banquesoap.ws

/**
 * Erreur metier ou technique remontee par le service SOAP.
 * Le message porte le faultstring renvoye par le serveur pour rester exploitable
 * dans l'interface, sans exposer la trace technique.
 */
class SoapServiceException(
    val operation: String,
    message: String,
    val isFault: Boolean = false,
    cause: Throwable? = null
) : Exception(message, cause)
