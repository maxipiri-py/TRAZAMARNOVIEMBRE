package cl.aldemar.trazamar

import cl.aldemar.trazamar.data.remote.ApiService
import cl.aldemar.trazamar.data.remote.LoginRemotoRequest
import cl.aldemar.trazamar.data.remote.LoginRemotoResponse
import cl.aldemar.trazamar.data.remote.UsuarioRemoto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** Simula el backend Spring Boot con MockK para probar el contrato del login por rol. */
class ApiServiceMockTest {

    private val api = mockk<ApiService>()

    @Test
    fun `login correcto devuelve el token y el rol del usuario`() = runTest {
        coEvery { api.login(LoginRemotoRequest("SUP-01", "1234")) } returns
            LoginRemotoResponse("token-123", UsuarioRemoto(3, "SUP-01", "Supervisor Uno", "supervisor"))

        val respuesta = api.login(LoginRemotoRequest("SUP-01", "1234"))

        assertEquals("supervisor", respuesta.usuario.rol)
        assertEquals("token-123", respuesta.token)
        coVerify(exactly = 1) { api.login(any()) }
    }

    @Test(expected = HttpException::class)
    fun `login con clave incorrecta lanza error 401`() = runTest {
        coEvery { api.login(any()) } throws HttpException(Response.error<Any>(401, "".toResponseBody(null)))
        api.login(LoginRemotoRequest("OP-01", "mala"))
    }
}
