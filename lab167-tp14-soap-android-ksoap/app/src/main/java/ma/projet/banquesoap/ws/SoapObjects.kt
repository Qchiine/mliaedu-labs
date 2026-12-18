package ma.projet.banquesoap.ws

import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapPrimitive

/**
 * Lecture defensive des reponses ksoap2.
 *
 * Un element repete (compte, mouvement) est expose comme plusieurs proprietes de
 * meme nom : il faut parcourir les index, getProperty(name) ne rendant que le
 * premier element.
 */
internal object SoapObjects {

    fun child(source: SoapObject, name: String): SoapObject? = children(source, name).firstOrNull()

    fun children(source: SoapObject, name: String): List<SoapObject> =
        (0 until source.propertyCount)
            .filter { source.getPropertyInfo(it).name == name }
            .mapNotNull { source.getProperty(it) as? SoapObject }

    fun text(source: SoapObject, name: String): String? {
        val index = (0 until source.propertyCount)
            .firstOrNull { source.getPropertyInfo(it).name == name }
            ?: return null
        return when (val value = source.getProperty(index)) {
            null -> null
            is SoapPrimitive -> value.toString()
            else -> value.toString()
        }
    }
}