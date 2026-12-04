package com.example

import com.example.data.ai.PlaceholderKittAiRepository
import com.example.model.CruiseMode
import com.example.model.VehicleSubsystemId
import com.example.model.VehicleTelemetry
import com.example.model.VoiceActionModule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KittAiRepositoryTest {

    private val repository = PlaceholderKittAiRepository()

    @Test
    fun pursuitCommandTriggersPursuitModeAndDemoFlag() = runTest {
        val reply = repository.askKitt(
            prompt = "Ativar modo Pursuit agora",
            currentMode = CruiseMode.NORMAL_CRUISE,
            telemetry = VehicleTelemetry(),
            activeSubsystems = emptySet()
        )
        assertTrue(reply.isDemoMode)
        assertEquals(CruiseMode.PURSUIT, reply.requestedMode)
        assertEquals(VehicleSubsystemId.P4_SUPER_PURSUIT, reply.toggleSubsystem)
    }

    @Test
    fun turboBoostCommandTriggersP1Boost() = runTest {
        val reply = repository.askKitt(
            prompt = "Acionar Turbo Boost!",
            currentMode = CruiseMode.AUTO_CRUISE,
            telemetry = VehicleTelemetry(),
            activeSubsystems = emptySet()
        )
        assertTrue(reply.isDemoMode)
        assertTrue(reply.activateTurboBoost)
        assertEquals(VehicleSubsystemId.P1_TURBO_BOOST, reply.toggleSubsystem)
    }

    @Test
    fun autoCruiseCommandEngagesAutopilotAndS2() = runTest {
        val reply = repository.askKitt(
            prompt = "Ligar piloto automático",
            currentMode = CruiseMode.NORMAL_CRUISE,
            telemetry = VehicleTelemetry(),
            activeSubsystems = emptySet()
        )
        assertEquals(CruiseMode.AUTO_CRUISE, reply.requestedMode)
        assertEquals(VehicleSubsystemId.S2, reply.toggleSubsystem)
    }

    @Test
    fun voiceActionModuleMatchesAllSixModuleNamesAndAccents() {
        assertEquals(VoiceActionModule.SEGURANCA, VoiceActionModule.findMatch("Módulo Segurança"))
        assertEquals(VoiceActionModule.SEGURANCA, VoiceActionModule.findMatch("ativar seguranca"))
        assertEquals(VoiceActionModule.LIMPEZA, VoiceActionModule.findMatch("Módulo Limpeza"))
        assertEquals(VoiceActionModule.CHUVA, VoiceActionModule.findMatch("Acionar módulo chuva"))
        assertEquals(VoiceActionModule.POSTO, VoiceActionModule.findMatch("Módulo Posto"))
        assertEquals(VoiceActionModule.POLICIAL, VoiceActionModule.findMatch("Módulo Policial"))
        assertEquals(VoiceActionModule.POLICIAL, VoiceActionModule.findMatch("falar com a polícia"))
        assertEquals(VoiceActionModule.PEDEBREQUE, VoiceActionModule.findMatch("Módulo Pédebreque"))
        assertEquals(VoiceActionModule.PEDEBREQUE, VoiceActionModule.findMatch("esse pé de breque na frente"))
    }

    @Test
    fun voiceActionModuleMatchesButtonNumbersAndIgnoresUnrelatedCommands() {
        assertEquals(VoiceActionModule.SEGURANCA, VoiceActionModule.findMatch("botão 01"))
        assertEquals(VoiceActionModule.LIMPEZA, VoiceActionModule.findMatch("botão 2"))
        assertEquals(VoiceActionModule.CHUVA, VoiceActionModule.findMatch("módulo 03"))
        assertEquals(VoiceActionModule.POSTO, VoiceActionModule.findMatch("módulo 4"))
        assertEquals(VoiceActionModule.POLICIAL, VoiceActionModule.findMatch("botão 05"))
        assertEquals(VoiceActionModule.PEDEBREQUE, VoiceActionModule.findMatch("botão 6"))
        assertNull(VoiceActionModule.findMatch("Qual a velocidade atual?"))
        assertNull(VoiceActionModule.findMatch("   "))
    }
}
