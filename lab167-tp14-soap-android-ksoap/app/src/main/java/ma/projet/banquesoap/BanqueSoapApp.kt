package ma.projet.banquesoap

import android.app.Application
import ma.projet.banquesoap.ws.Service
import ma.projet.banquesoap.ws.SoapGateway

class BanqueSoapApp : Application() {

    val service: Service by lazy {
        Service(SoapGateway(BuildConfig.SOAP_ENDPOINT, BuildConfig.SOAP_NAMESPACE))
    }
}
