package com.equipocuatro.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private val reloj = TestCoroutineScheduler()

    private lateinit var splashViewModel: SplashViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(reloj))
        splashViewModel = SplashViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `iniciarEspera no va al login antes de 5 segundos`() {
        // given
        splashViewModel.iniciarEspera()

        // when
        reloj.advanceTimeBy(4999)
        reloj.runCurrent()

        // then
        assertFalse(splashViewModel.irAlLogin.value!!)
    }

    @Test
    fun `iniciarEspera va al login a los 5 segundos`() {
        // given
        splashViewModel.iniciarEspera()

        // when
        reloj.advanceTimeBy(SplashViewModel.DURACION_SPLASH)
        reloj.runCurrent()

        // then
        assertTrue(splashViewModel.irAlLogin.value!!)
    }

    @Test
    fun `iniciarEspera llamado otra vez no reinicia los 5 segundos`() {
        // given
        splashViewModel.iniciarEspera()
        reloj.advanceTimeBy(3000)
        reloj.runCurrent()

        // when
        splashViewModel.iniciarEspera()
        reloj.advanceTimeBy(2000)
        reloj.runCurrent()

        // then
        assertTrue(splashViewModel.irAlLogin.value!!)
    }
}
