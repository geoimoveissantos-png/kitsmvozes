package com.example.model

import androidx.annotation.RawRes
import com.example.R
import java.text.Normalizer

enum class CruiseMode(
    val displayTitle: String,
    val shortTitle: String,
    val targetSpeedKmh: Int,
    val description: String
) {
    NORMAL_CRUISE(
        displayTitle = "NORMAL CRUISE",
        shortTitle = "NORMAL",
        targetSpeedKmh = 68,
        description = "Controle manual assistido com telemetria padrão"
    ),
    AUTO_CRUISE(
        displayTitle = "AUTO CRUISE",
        shortTitle = "AUTO",
        targetSpeedKmh = 112,
        description = "Piloto automático Tesla-KITT com leitura de faixas"
    ),
    PURSUIT(
        displayTitle = "PURSUIT",
        shortTitle = "PURSUIT",
        targetSpeedKmh = 248,
        description = "Modo perseguição de alta potência e resposta máxima"
    )
}

enum class PodGlowColor {
    AMBER_YELLOW,
    CRIMSON_RED,
    ELECTRIC_CYAN
}

enum class PodGroup {
    UPPER_LEFT,
    UPPER_RIGHT,
    LOWER_LEFT,
    LOWER_RIGHT,
    DIAG_LEFT,
    DIAG_RIGHT
}

enum class VehicleSubsystemId(
    val codeLabel: String,
    val title: String,
    val defaultMetric: String,
    val group: PodGroup,
    val glowColor: PodGlowColor
) {
    AIR("AIR", "Pressão Pneumática", "36.4 PSI", PodGroup.UPPER_LEFT, PodGlowColor.AMBER_YELLOW),
    OIL("OIL", "Óleo da Turbina", "92 °C", PodGroup.UPPER_LEFT, PodGlowColor.AMBER_YELLOW),
    S1("S1", "Varredura Scanner", "ATIVO", PodGroup.UPPER_RIGHT, PodGlowColor.AMBER_YELLOW),
    S2("S2", "Vigilância 360°", "LOCK", PodGroup.UPPER_RIGHT, PodGlowColor.AMBER_YELLOW),

    P1_TURBO_BOOST("P1", "Turbo Boost", "PRONTO", PodGroup.LOWER_LEFT, PodGlowColor.CRIMSON_RED),
    P2_SKI_MODE("P2", "Ski Mode", "NIVELADO", PodGroup.LOWER_LEFT, PodGlowColor.CRIMSON_RED),
    P3_MICRO_JAM("P3", "Micro-Jam ECM", "STANDBY", PodGroup.LOWER_RIGHT, PodGlowColor.CRIMSON_RED),
    P4_SUPER_PURSUIT("P4", "Super Pursuit", "RETRÁTIL", PodGroup.LOWER_RIGHT, PodGlowColor.CRIMSON_RED),

    ALT("ALT", "Alternador / HV", "14.4 V", PodGroup.DIAG_LEFT, PodGlowColor.AMBER_YELLOW),
    OIL_PRESS("OIL PRESS", "Pressão Óleo", "64 PSI", PodGroup.DIAG_LEFT, PodGlowColor.AMBER_YELLOW),
    OIL_TEMP("OIL TEMP", "Temp. Óleo", "94 °C", PodGroup.DIAG_LEFT, PodGlowColor.CRIMSON_RED),
    EGT("EGT", "Exaustão Turbina", "540 °C", PodGroup.DIAG_LEFT, PodGlowColor.CRIMSON_RED),
    FUEL("FUEL", "Célula Hidrogênio", "94%", PodGroup.DIAG_LEFT, PodGlowColor.CRIMSON_RED),

    AUX("AUX", "Energia Auxiliar", "99%", PodGroup.DIAG_RIGHT, PodGlowColor.AMBER_YELLOW),
    SAT_COMM("SAT COMM", "Link Satélite", "ONLINE", PodGroup.DIAG_RIGHT, PodGlowColor.AMBER_YELLOW),
    ACC("ACC", "Climatização ACC", "21.5 °C", PodGroup.DIAG_RIGHT, PodGlowColor.CRIMSON_RED),
    RADAR("RADAR", "Radar Doppler", "VARRENDO", PodGroup.DIAG_RIGHT, PodGlowColor.CRIMSON_RED),
    MPI("MPI", "Injeção MPI", "ÓTIMA", PodGroup.DIAG_RIGHT, PodGlowColor.CRIMSON_RED)
}

enum class VoiceEngineType(
    val label: String,
    val badge: String,
    val description: String
) {
    ANDROID_NEURAL(
        label = "Voz Neural Local",
        badge = "OFFLINE ATIVO",
        description = "Síntese em tempo real via motor Android TTS com perfis K.I.T.T."
    ),
    FISH_AUDIO(
        label = "FishAudio Cloud",
        badge = "API FISHAUDIO",
        description = "Síntese neural de alta fidelidade via api.fish.audio/v1/tts"
    ),
    GEMINI_TTS(
        label = "Gemini AI Voice",
        badge = "REQUER FIREBASE",
        description = "Voz generativa gemini-3.1-flash-tts-preview via Firebase AI Logic"
    )
}

data class VoiceProfile(
    val id: String,
    val engine: VoiceEngineType,
    val displayName: String,
    val subtitle: String,
    val pitch: Float = 1.0f,
    val speechRate: Float = 1.0f,
    val fishReferenceId: String = "",
    val geminiVoiceName: String = ""
)

data class RadarBlip(
    val id: Int,
    val laneOffset: Float, // -1f (left lane), 0f (center), +1f (right lane)
    val distanceProgress: Float, // 0f (top horizon) to 1f (near car)
    val isThreat: Boolean = false
)

data class VehicleTelemetry(
    val speedKmh: Int = 68,
    val rpm: Int = 2400,
    val boostBar: Float = 0.25f,
    val batteryPercent: Int = 94,
    val cabinTempC: Float = 21.5f,
    val oilTempC: Int = 92,
    val oilPressPsi: Int = 64,
    val egtTempC: Int = 540,
    val airPsi: Float = 36.4f,
    val gear: String = "D",
    val turboBoostTimerSec: Int = 0,
    val skiModeTiltDeg: Float = 0f,
    val radarBlips: List<RadarBlip> = listOf(
        RadarBlip(id = 1, laneOffset = -0.95f, distanceProgress = 0.28f),
        RadarBlip(id = 2, laneOffset = 0.95f, distanceProgress = 0.56f, isThreat = false)
    )
)

data class ChatMessage(
    val id: Long,
    val isDriver: Boolean,
    val text: String,
    val isDemoPlaceholder: Boolean = false,
    val actionTag: String? = null
)

object DefaultVoiceCatalog {
    val profiles: List<VoiceProfile> = listOf(
        VoiceProfile(
            id = "fish_kitt_default",
            engine = VoiceEngineType.FISH_AUDIO,
            displayName = "FishAudio • K.I.T.T. Padrão",
            subtitle = "Modelo 901b47fa...b3f7 • API FishAudio",
            fishReferenceId = "901b47fa732440ada8237fabbe25b3f7"
        ),
        VoiceProfile(
            id = "fish_ptbr_narrator",
            engine = VoiceEngineType.FISH_AUDIO,
            displayName = "FishAudio • Copiloto PT-BR",
            subtitle = "Voz neural natural em português • API FishAudio",
            fishReferenceId = "b545c585f631496c91481529104e8934"
        ),
        VoiceProfile(
            id = "local_kitt_classic",
            engine = VoiceEngineType.ANDROID_NEURAL,
            displayName = "K.I.T.T. Clássico",
            subtitle = "Barítono calmo e preciso • Motor Local",
            pitch = 0.80f,
            speechRate = 0.97f
        ),
        VoiceProfile(
            id = "local_karr_proto",
            engine = VoiceEngineType.ANDROID_NEURAL,
            displayName = "K.A.R.R. Protótipo",
            subtitle = "Tom grave metálico • Motor Local",
            pitch = 0.66f,
            speechRate = 0.90f
        ),
        VoiceProfile(
            id = "local_tesla_copilot",
            engine = VoiceEngineType.ANDROID_NEURAL,
            displayName = "Tesla Neural Copilot",
            subtitle = "Voz clara moderna • Motor Local",
            pitch = 1.02f,
            speechRate = 1.05f
        ),
        VoiceProfile(
            id = "local_tactical_fast",
            engine = VoiceEngineType.ANDROID_NEURAL,
            displayName = "Briefing Tático Rápido",
            subtitle = "Cadência acelerada para Pursuit • Motor Local",
            pitch = 0.94f,
            speechRate = 1.18f
        ),
        VoiceProfile(
            id = "gemini_charon",
            engine = VoiceEngineType.GEMINI_TTS,
            displayName = "Gemini TTS • Charon (K.I.T.T.)",
            subtitle = "Requer Firebase AI Logic ativo",
            geminiVoiceName = "Charon"
        ),
        VoiceProfile(
            id = "gemini_aoede",
            engine = VoiceEngineType.GEMINI_TTS,
            displayName = "Gemini TTS • Aoede (Tesla)",
            subtitle = "Requer Firebase AI Logic ativo",
            geminiVoiceName = "Aoede"
        )
    )
}

enum class VoiceActionModule(
    val code: String,
    val title: String,
    val subtitle: String,
    @RawRes val audioResId: Int,
    val transcript: String,
    val keywords: List<String>
) {
    SEGURANCA(
        code = "01",
        title = "Módulo Segurança",
        subtitle = "Monitoramento satélite",
        audioResId = R.raw.modulomonitoramento1,
        transcript = "Este veículo é monitorado em tempo real via satélite e suas imagens já foram capturadas...",
        keywords = listOf("seguranca", "monitoramento", "monitorado", "modulo 1", "modulo 01", "botao 1", "botao 01")
    ),
    LIMPEZA(
        code = "02",
        title = "Módulo Limpeza",
        subtitle = "Ejetar passageiro",
        audioResId = R.raw.moduloejetar2,
        transcript = "Senhor Romildo, o senhor quer que eu ejete o passageiro inoportuno agora?",
        keywords = listOf("limpeza", "ejetar", "ejecao", "passageiro", "modulo 2", "modulo 02", "botao 2", "botao 02")
    ),
    CHUVA(
        code = "03",
        title = "Módulo Chuva",
        subtitle = "Aderência máxima",
        audioResId = R.raw.modulochuva5,
        transcript = "Senhor Romildo, a chuva está deixando a pista escorregadia. Vou acionar o módulo de aderência máxima.",
        keywords = listOf("chuva", "escorregadia", "aderencia", "modulo 3", "modulo 03", "botao 3", "botao 03")
    ),
    POSTO(
        code = "04",
        title = "Módulo Posto",
        subtitle = "Parada de serviço",
        audioResId = R.raw.moduloposto6,
        transcript = "Senhor Romildo, sugiro que o senhor pare no próximo posto de serviço para esticar as pernas e ir ao banheiro.",
        keywords = listOf("posto", "banheiro", "servico", "modulo 4", "modulo 04", "botao 4", "botao 04")
    ),
    POLICIAL(
        code = "05",
        title = "Módulo Policial",
        subtitle = "Abordagem e blitz",
        audioResId = R.raw.modulopolicial3,
        transcript = "Senhor policial, o Senhor Romildo é o melhor motorista que eu conheço. Nunca passou em nenhum semáforo vermelho.",
        keywords = listOf("policial", "policia", "blitz", "semaforo", "modulo 5", "modulo 05", "botao 5", "botao 05")
    ),
    PEDEBREQUE(
        code = "06",
        title = "Módulo Pédebreque",
        subtitle = "Alvo à frente",
        audioResId = R.raw.modulopedebreque4,
        transcript = "Senhor Romildo, esse pé de breque aí na frente está atrapalhando o nosso caminho. O senhor quer que eu elimine o alvo?",
        keywords = listOf("pedebreque", "pe de breque", "pe-de-breque", "alvo", "eliminar", "modulo 6", "modulo 06", "botao 6", "botao 06")
    );

    companion object {
        private fun normalize(text: String): String {
            val decomposed = Normalizer.normalize(text.lowercase().trim(), Normalizer.Form.NFD)
            return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        }

        fun findMatch(command: String): VoiceActionModule? {
            val normalized = normalize(command)
            if (normalized.isBlank()) return null
            return entries.firstOrNull { module ->
                module.keywords.any { kw -> kw in normalized }
            }
        }
    }
}
