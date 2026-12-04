package com.example.data.ai

import com.example.model.CruiseMode
import com.example.model.VehicleSubsystemId
import com.example.model.VehicleTelemetry
import kotlinx.coroutines.delay

data class KittAiReply(
    val replyText: String,
    val isDemoMode: Boolean,
    val requestedMode: CruiseMode? = null,
    val toggleSubsystem: VehicleSubsystemId? = null,
    val activateTurboBoost: Boolean = false
)

/**
 * Single AI boundary for K.I.T.T. cockpit interactions.
 * Currently backed by [PlaceholderKittAiRepository] because Firebase AI Logic setup was declined.
 * When Firebase AI Logic is enabled, swap this implementation for a Firebase.ai (`gemini-4-hydrogen`) repository.
 */
interface AiRepository {
    suspend fun askKitt(
        prompt: String,
        currentMode: CruiseMode,
        telemetry: VehicleTelemetry,
        activeSubsystems: Set<VehicleSubsystemId>
    ): KittAiReply
}

class PlaceholderKittAiRepository : AiRepository {

    override suspend fun askKitt(
        prompt: String,
        currentMode: CruiseMode,
        telemetry: VehicleTelemetry,
        activeSubsystems: Set<VehicleSubsystemId>
    ): KittAiReply {
        // Brief realistic processing cadence for scanner & voice box feedback
        delay(420L)

        val normalized = prompt.trim().lowercase()

        return when {
            "pursuit" in normalized || "persegui" in normalized || "rápido" in normalized || "rapido" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Modo Pursuit ativado, motorista. Pressão de turbina em máxima eficiência e radar de longo alcance sincronizado.",
                    isDemoMode = true,
                    requestedMode = CruiseMode.PURSUIT,
                    toggleSubsystem = VehicleSubsystemId.P4_SUPER_PURSUIT
                )
            }

            "auto" in normalized || "autônomo" in normalized || "autonomo" in normalized || "piloto" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Auto Cruise engajado. Assumindo controle de direção autônoma, leitura de faixas e vigilância S2 em 360 graus.",
                    isDemoMode = true,
                    requestedMode = CruiseMode.AUTO_CRUISE,
                    toggleSubsystem = VehicleSubsystemId.S2
                )
            }

            "normal" in normalized || "manual" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Retornando ao modo Normal Cruise. Controle manual devolvido ao volante com telemetria padrão ativa.",
                    isDemoMode = true,
                    requestedMode = CruiseMode.NORMAL_CRUISE
                )
            }

            "turbo" in normalized || "boost" in normalized || "salto" in normalized || "p1" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Turbo Boost P1 acionado! Descarga de propulsão auxiliar liberada — segure firme no volante.",
                    isDemoMode = true,
                    activateTurboBoost = true,
                    toggleSubsystem = VehicleSubsystemId.P1_TURBO_BOOST
                )
            }

            "ski" in normalized || "duas rodas" in normalized || "p2" in normalized -> {
                val turningOn = VehicleSubsystemId.P2_SKI_MODE !in activeSubsystems
                val msg = if (turningOn) {
                    "[Exemplo Demo] Ski Mode ativado. Estabilizadores hidráulicos equilibrando o chassi em duas rodas."
                } else {
                    "[Exemplo Demo] Ski Mode desativado. Retornando todas as quatro rodas ao asfalto."
                }
                KittAiReply(
                    replyText = msg,
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.P2_SKI_MODE
                )
            }

            "jam" in normalized || "interfer" in normalized || "p3" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Micro-Jam P3 alternado. Contramedidas eletrônicas prontas para neutralizar sinais hostis.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.P3_MICRO_JAM
                )
            }

            "radar" in normalized || "scanner" in normalized || "varrer" in normalized || "s1" in normalized || "s2" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Varredura de radar Doppler e scanner frontal concluída. ${telemetry.radarBlips.size} veículos detectados nas faixas adjacentes sem risco de colisão.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.RADAR
                )
            }

            "óleo" in normalized || "oleo" in normalized || "oil" in normalized || "egt" in normalized || "motor" in normalized || "diagn" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Diagnóstico da turbina: óleo a ${telemetry.oilTempC} graus Celsius, pressão de ${telemetry.oilPressPsi} PSI e exaustão EGT em ${telemetry.egtTempC} graus. Todos os parâmetros nominais.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.OIL
                )
            }

            "ar" in normalized || "air" in normalized || "clima" in normalized || "temperat" in normalized || "acc" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Sistema pneumático em ${telemetry.airPsi} PSI e cabine climatizada a ${telemetry.cabinTempC} graus Celsius com blindagem molecular selada.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.AIR
                )
            }

            "combust" in normalized || "bateria" in normalized || "fuel" in normalized || "autonomia" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Célula de combustível e energia auxiliar em ${telemetry.batteryPercent} por cento. Autonomia estimada superior a 680 quilômetros.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.FUEL
                )
            }

            "sat" in normalized || "comunic" in normalized || "devon" in normalized || "base" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Link via satélite SAT COMM sincronizado com a Fundação Knight. Canal criptografado em espera.",
                    isDemoMode = true,
                    toggleSubsystem = VehicleSubsystemId.SAT_COMM
                )
            }

            "quem" in normalized || "olá" in normalized || "ola" in normalized || "oi" in normalized || "kitt" in normalized -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Olá, Michael. Eu sou K.I.T.T., o microprocessador da Knight Industries Two Thousand operando em modo demonstrativo offline. Como posso auxiliar na condução?",
                    isDemoMode = true
                )
            }

            else -> {
                KittAiReply(
                    replyText = "[Exemplo Demo] Entendido: \"$prompt\". Operando em modo ${currentMode.displayTitle} a ${telemetry.speedKmh} km/h. Para respostas generativas completas com Gemini, ative o Firebase AI Logic.",
                    isDemoMode = true
                )
            }
        }
    }
}
