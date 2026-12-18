package ma.projet.banquesoap.ws

import org.ksoap2.SoapEnvelope
import org.ksoap2.SoapFault
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE

/**
 * Execution d'un appel SOAP 1.1.
 *
 * Le service publie ses parametres en elementFormDefault=unqualified : ils
 * doivent rester des elements locaux, sans prefixe de namespace, sinon la
 * deserialisation JAXB echoue. addProperty(nom, valeur) produit ce format, alors
 * qu'un PropertyInfo portant le namespace du service le casse.
 *
 * ksoap2 n'embarque pas de marshal pour double : les montants partent en texte,
 * ce que la conversion XSD accepte.
 */
class SoapGateway(
    private val endpoint: String,
    private val namespace: String,
    private val timeoutMillis: Int = DEFAULT_TIMEOUT_MILLIS
) {

    fun call(operation: String, build: SoapObject.() -> Unit = {}): SoapObject {
        val request = SoapObject(namespace, operation).apply(build)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val transport = HttpTransportSE(endpoint, timeoutMillis)
        try {
            transport.call(SOAP_ACTION, envelope)
        } catch (error: Exception) {
            throw SoapServiceException(operation, transportErrorMessage(operation, error), cause = error)
        }
        return when (val body = envelope.bodyIn) {
            is SoapObject -> body
            is SoapFault -> throw SoapServiceException(operation, body.faultstring, isFault = true)
            else -> throw SoapServiceException(operation, "Reponse SOAP inattendue : ${body?.javaClass?.name}")
        }
    }

    private fun transportErrorMessage(operation: String, error: Exception): String {
        val detail = error.message?.takeIf { it.isNotBlank() } ?: error.javaClass.simpleName
        return "Appel $operation impossible : $detail"
    }

    companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 15000
        private const val SOAP_ACTION = "\"\""
    }
}
