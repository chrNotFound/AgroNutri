package cl.duoc.agronutri

import android.content.Context
import cl.duoc.agronutri.data.AgroDao
import cl.duoc.agronutri.data.AgroRepository
import cl.duoc.agronutri.data.AnalisisEntity
import cl.duoc.agronutri.data.EstadoPrograma
import cl.duoc.agronutri.data.FotoFoliarEntity
import cl.duoc.agronutri.data.PlanEntity
import cl.duoc.agronutri.data.ProgramaEntity
import cl.duoc.agronutri.data.TipoMuestra
import cl.duoc.agronutri.data.remote.ApiClient
import cl.duoc.agronutri.data.remote.ApiService
import cl.duoc.agronutri.sync.SyncScheduler
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Response

class AgroRepositoryTest {

    @get:Rule
    val carpeta = TemporaryFolder()

    private val plan = PlanEntity(
        id = "p1", predio = "Santa Rosa", cuartel = "Cuartel 1",
        cultivo = "Palto", etapaFenologica = "Engorde"
    )
    private val analisis = AnalisisEntity(
        id = "a1", planId = "p1", tipo = TipoMuestra.SUELO,
        ph = 6.5, ce = 1.0, n = null, p = null, k = null, ca = null, mg = null
    )
    private val programa = ProgramaEntity(
        id = "pr1", planId = "p1", cultivo = "Palto", etapa = "Engorde",
        frecuencia = "Semanal", detalle = "detalle", alertas = "",
        estado = EstadoPrograma.PENDIENTE
    )

    private lateinit var dao: AgroDao
    private lateinit var context: Context
    private lateinit var api: ApiService
    private lateinit var repo: AgroRepository

    @Before
    fun preparar() {
        dao = mockk(relaxed = true)
        coEvery { dao.planesPendientes() } returns emptyList()
        coEvery { dao.analisisPendientes() } returns emptyList()
        coEvery { dao.programasPendientes() } returns emptyList()
        coEvery { dao.fotosPendientes() } returns emptyList()

        context = mockk()
        every { context.applicationContext } returns context

        mockkObject(SyncScheduler)
        every { SyncScheduler.sincronizarAhora(any()) } just Runs

        api = mockk()
        mockkObject(ApiClient)
        every { ApiClient.api } returns api

        repo = AgroRepository(dao, context)
    }

    @After
    fun limpiar() {
        unmockkAll()
    }

    private fun respuestaOk() = Response.success(Unit)

    private fun respuestaError(codigo: Int) =
        Response.error<Unit>(codigo, "error".toResponseBody("text/plain".toMediaType()))

    @Test
    fun guardarPlan_guarda_y_pide_sincronizar() = runTest {
        repo.guardarPlan(plan)

        coVerify(exactly = 1) { dao.guardarPlan(plan) }
        verify(exactly = 1) { SyncScheduler.sincronizarAhora(context) }
    }

    @Test
    fun guardarAnalisis_guarda_y_pide_sincronizar() = runTest {
        repo.guardarAnalisis(analisis)

        coVerify(exactly = 1) { dao.insertarAnalisis(analisis) }
        verify(exactly = 1) { SyncScheduler.sincronizarAhora(context) }
    }

    @Test
    fun verificarAnalisis_marca_y_pide_sincronizar() = runTest {
        repo.verificarAnalisis("a1")

        coVerify(exactly = 1) { dao.marcarVerificado("a1") }
        verify(exactly = 1) { SyncScheduler.sincronizarAhora(context) }
    }

    @Test
    fun guardarPrograma_guarda_y_pide_sincronizar() = runTest {
        repo.guardarPrograma(programa)

        coVerify(exactly = 1) { dao.guardarPrograma(programa) }
        verify(exactly = 1) { SyncScheduler.sincronizarAhora(context) }
    }

    @Test
    fun guardarFoto_guarda_y_pide_sincronizar() = runTest {
        val foto = FotoFoliarEntity(id = "f1", planId = "p1", ruta = "/no/importa.jpg")

        repo.guardarFoto(foto)

        coVerify(exactly = 1) { dao.insertarFoto(foto) }
        verify(exactly = 1) { SyncScheduler.sincronizarAhora(context) }
    }

    @Test
    fun borrarAnalisis_lo_borra_del_dao() = runTest {
        repo.borrarAnalisis("a1")

        coVerify(exactly = 1) { dao.borrarAnalisis("a1") }
    }

    @Test
    fun borrarFoto_borra_el_archivo_y_el_registro() = runTest {
        val archivo = carpeta.newFile("foto.jpg")
        val foto = FotoFoliarEntity(id = "f1", planId = "p1", ruta = archivo.absolutePath)

        repo.borrarFoto(foto)

        assertFalse(archivo.exists())
        coVerify(exactly = 1) { dao.borrarFoto("f1") }
    }

    @Test
    fun eliminarPlan_borra_las_fotos_del_disco_y_el_plan() = runTest {
        val archivo = carpeta.newFile("foto.jpg")
        coEvery { dao.fotosDe("p1") } returns
                listOf(FotoFoliarEntity(id = "f1", planId = "p1", ruta = archivo.absolutePath))

        repo.eliminarPlan("p1")

        assertFalse(archivo.exists())
        coVerify(exactly = 1) { dao.borrarPlan("p1") }
    }

    @Test
    fun sincronizar_sin_pendientes_devuelve_cero_y_no_llama_al_servidor() = runTest {
        val enviados = repo.sincronizar()

        assertEquals(0, enviados)
        coVerify(exactly = 0) { api.sincronizar(any()) }
    }

    @Test
    fun sincronizar_envia_los_datos_y_los_marca_como_sincronizados() = runTest {
        coEvery { dao.planesPendientes() } returns listOf(plan)
        coEvery { dao.analisisPendientes() } returns listOf(analisis)
        coEvery { dao.programasPendientes() } returns listOf(programa)
        coEvery { api.sincronizar(any()) } returns respuestaOk()

        val enviados = repo.sincronizar()

        assertEquals(3, enviados)
        coVerify(exactly = 1) { api.sincronizar(any()) }
        coVerify(exactly = 1) { dao.marcarPlanesSincronizados(listOf("p1")) }
        coVerify(exactly = 1) { dao.marcarAnalisisSincronizados(listOf("a1")) }
        coVerify(exactly = 1) { dao.marcarProgramasSincronizados(listOf("pr1")) }
    }

    @Test
    fun sincronizar_solo_marca_lo_que_envio() = runTest {
        coEvery { dao.planesPendientes() } returns listOf(plan)
        coEvery { api.sincronizar(any()) } returns respuestaOk()

        repo.sincronizar()

        coVerify(exactly = 1) { dao.marcarPlanesSincronizados(listOf("p1")) }
        coVerify(exactly = 0) { dao.marcarAnalisisSincronizados(any()) }
        coVerify(exactly = 0) { dao.marcarProgramasSincronizados(any()) }
    }

    @Test
    fun sincronizar_con_error_del_servidor_lanza_excepcion_y_no_marca_nada() = runTest {
        coEvery { dao.planesPendientes() } returns listOf(plan)
        coEvery { api.sincronizar(any()) } returns respuestaError(500)

        val error = runCatching { repo.sincronizar() }.exceptionOrNull()

        assertNotNull(error)
        assertTrue(error!!.message!!.contains("500"))
        coVerify(exactly = 0) { dao.marcarPlanesSincronizados(any()) }
    }

    @Test
    fun sincronizar_sube_la_foto_y_la_marca_como_sincronizada() = runTest {
        val archivo = carpeta.newFile("foto.jpg")
        archivo.writeBytes(byteArrayOf(1, 2, 3))
        coEvery { dao.fotosPendientes() } returns
                listOf(FotoFoliarEntity(id = "f1", planId = "p1", ruta = archivo.absolutePath, nota = "hoja"))
        coEvery { api.subirFoto(any(), any(), any(), any()) } returns respuestaOk()

        val enviados = repo.sincronizar()

        assertEquals(1, enviados)
        coVerify(exactly = 0) { api.sincronizar(any()) }
        coVerify(exactly = 1) { api.subirFoto(any(), any(), any(), any()) }
        coVerify(exactly = 1) { dao.marcarFotoSincronizada("f1") }
    }

    @Test
    fun sincronizar_con_foto_sin_archivo_no_la_sube_pero_la_marca() = runTest {
        coEvery { dao.fotosPendientes() } returns
                listOf(FotoFoliarEntity(id = "f1", planId = "p1", ruta = "/no/existe.jpg"))

        repo.sincronizar()

        coVerify(exactly = 0) { api.subirFoto(any(), any(), any(), any()) }
        coVerify(exactly = 1) { dao.marcarFotoSincronizada("f1") }
    }

    @Test
    fun sincronizar_con_error_al_subir_foto_lanza_excepcion_y_no_la_marca() = runTest {
        val archivo = carpeta.newFile("foto.jpg")
        archivo.writeBytes(byteArrayOf(1, 2, 3))
        coEvery { dao.fotosPendientes() } returns
                listOf(FotoFoliarEntity(id = "f1", planId = "p1", ruta = archivo.absolutePath))
        coEvery { api.subirFoto(any(), any(), any(), any()) } returns respuestaError(500)

        val error = runCatching { repo.sincronizar() }.exceptionOrNull()

        assertNotNull(error)
        coVerify(exactly = 0) { dao.marcarFotoSincronizada(any()) }
    }
}