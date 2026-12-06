package com.equipocuatro.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipocuatro.dogapp.model.UserRequest
import com.equipocuatro.dogapp.model.UserResponse
import com.equipocuatro.dogapp.repository.LoginRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var loginViewModel: LoginViewModel

    @Mock
    lateinit var loginRepository: LoginRepository

    private lateinit var mocks: AutoCloseable

    @Before
    fun setUp() {
        mocks = MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loginViewModel = LoginViewModel(loginRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        mocks.close()
    }

    @Test
    fun `camposLlenos es verdadero con email y password`() {
        // given
        val email = "medinawalter@gmail.com"
        val password = "123456"

        // when
        val resultado = loginViewModel.camposLlenos(email, password)

        // then
        assertTrue(resultado)
    }

    @Test
    fun `camposLlenos es falso si falta algun campo`() {
        // when / then
        assertFalse(loginViewModel.camposLlenos("", "123456"))
        assertFalse(loginViewModel.camposLlenos("medinawalter@gmail.com", ""))
        assertFalse(loginViewModel.camposLlenos("", ""))
    }

    @Test
    fun `loginUser exitoso deja isLogin en verdadero`() = runBlocking {
        // given
        `when`(loginRepository.loginUser("medinawalter@gmail.com", "123456")).thenReturn(true)

        // when
        loginViewModel.loginUser("medinawalter@gmail.com", "123456")

        // then
        verify(loginRepository).loginUser("medinawalter@gmail.com", "123456")
        assertEquals(true, loginViewModel.isLogin.value)
        assertEquals(false, loginViewModel.progressState.value)
    }

    @Test
    fun `loginUser fallido deja isLogin en falso`() = runBlocking {
        // given
        `when`(loginRepository.loginUser("medinawalter@gmail.com", "000000")).thenReturn(false)

        // when
        loginViewModel.loginUser("medinawalter@gmail.com", "000000")

        // then
        assertEquals(false, loginViewModel.isLogin.value)
        assertEquals(false, loginViewModel.progressState.value)
    }

    @Test
    fun `registerUser exitoso publica la respuesta del repositorio`() = runBlocking {
        // given
        val userRequest = UserRequest("nuevo@dogapp.com", "123456")
        val userResponse = UserResponse(email = "nuevo@dogapp.com", isRegister = true)
        `when`(loginRepository.registerUser(userRequest)).thenReturn(userResponse)

        // when
        loginViewModel.registerUser(userRequest)

        // then
        verify(loginRepository).registerUser(userRequest)
        assertEquals(userResponse, loginViewModel.isRegister.value)
        assertEquals(false, loginViewModel.progressState.value)
    }

    @Test
    fun `registerUser con correo ya registrado publica isRegister falso`() = runBlocking {
        // given
        val userRequest = UserRequest("medinawalter@gmail.com", "123456")
        `when`(loginRepository.registerUser(userRequest)).thenReturn(UserResponse(isRegister = false))

        // when
        loginViewModel.registerUser(userRequest)

        // then
        assertEquals(false, loginViewModel.isRegister.value?.isRegister)
    }

    @Test
    fun `resultadoMostrado limpia los resultados para que no se repitan`() = runBlocking {
        // given
        val userRequest = UserRequest("nuevo@dogapp.com", "123456")
        `when`(loginRepository.loginUser("medinawalter@gmail.com", "000000")).thenReturn(false)
        `when`(loginRepository.registerUser(userRequest)).thenReturn(UserResponse(isRegister = false))
        loginViewModel.loginUser("medinawalter@gmail.com", "000000")
        loginViewModel.registerUser(userRequest)

        // when
        loginViewModel.resultadoMostrado()

        // then
        assertNull(loginViewModel.isLogin.value)
        assertNull(loginViewModel.isRegister.value)
    }
}
