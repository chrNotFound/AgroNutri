package cl.duoc.agronutri.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    const val URL_POR_DEFECTO = "http://10.0.2.2:8080/"

    private var urlActual = URL_POR_DEFECTO
    private var servicio: ApiService? = null

    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun normalizar(url: String): String {
        var texto = url.trim()
        if (texto.isEmpty()) {
            return URL_POR_DEFECTO
        }
        if (!texto.startsWith("http://") && !texto.startsWith("https://")) {
            texto = "http://$texto"
        }
        if (!texto.endsWith("/")) {
            texto += "/"
        }
        return texto
    }

    @Synchronized
    fun configurar(url: String) {
        val limpia = normalizar(url)
        if (limpia != urlActual) {
            urlActual = limpia
            servicio = null
        }
    }

    val api: ApiService
        @Synchronized get() {
            val actual = servicio
            if (actual != null) {
                return actual
            }
            val nuevo = Retrofit.Builder()
                .baseUrl(urlActual)
                .client(clienteHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
            servicio = nuevo
            return nuevo
        }
}