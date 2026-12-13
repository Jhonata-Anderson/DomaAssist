package com.example.domaassist.comandos

import java.text.Normalizer

/** Ações que o usuário pode pedir por voz. */
enum class Comando(val exemplo: String, val descricao: String) {
    LER_TUDO("ler mensagens", "Lê todas as mensagens"),
    LER_NOTIFICACOES("notificações", "Lê as notificações"),
    LER_LEMBRETES("lembretes", "Lê os lembretes"),
    LER_INSTRUCOES("instruções", "Lê as instruções de treinamento"),
    PROXIMA("próxima", "Lê o próximo item"),
    REPETIR("repetir", "Repete a última fala"),
    ALERTA("alerta", "Dispara um alerta de segurança"),
    STATUS_AUDIO("status do áudio", "Diz quais saídas de áudio existem"),
    BLUETOOTH("conectar fone", "Abre o Bluetooth"),
    BATIMENTOS("batimentos", "Lê o sensor de frequência cardíaca"),
    HORA("que horas são", "Diz a hora atual"),
    PARAR("parar", "Interrompe a leitura"),
    AJUDA("ajuda", "Lista os comandos"),
    DESCONHECIDO("", "")
}

/**
 * Converte a frase reconhecida pelo microfone em um [Comando].
 * Ignora acentos e maiúsculas, e aceita sinônimos comuns.
 */
object InterpretadorDeComandos {

    private val regras: List<Pair<Comando, List<String>>> = listOf(
        Comando.PARAR to listOf("parar", "pare", "silencio", "chega", "cala"),
        Comando.AJUDA to listOf("ajuda", "comando", "o que voce faz"),
        Comando.ALERTA to listOf("alert", "emergenc", "perigo", "seguranca", "tempestade"),
        Comando.BATIMENTOS to listOf("batimento", "coracao", "frequencia cardiaca", "pulso"),
        Comando.STATUS_AUDIO to listOf("status", "saida de audio", "audio", "alto-falante", "alto falante"),
        Comando.BLUETOOTH to listOf("bluetooth", "fone", "conectar"),
        Comando.LER_NOTIFICACOES to listOf("notificac", "avisos", "comunicado"),
        Comando.LER_LEMBRETES to listOf("lembrete", "agenda"),
        Comando.LER_INSTRUCOES to listOf("instruc", "treinamento", "dica"),
        Comando.PROXIMA to listOf("proxim", "seguinte", "avancar"),
        Comando.REPETIR to listOf("repet", "de novo", "outra vez"),
        Comando.HORA to listOf("hora", "horas"),
        Comando.LER_TUDO to listOf("ler", "leia", "mensage", "recados", "tudo")
    )

    fun interpretar(frase: String?): Comando {
        if (frase.isNullOrBlank()) return Comando.DESCONHECIDO
        val texto = normalizar(frase)
        for ((comando, gatilhos) in regras) {
            if (gatilhos.any { texto.contains(it) }) return comando
        }
        return Comando.DESCONHECIDO
    }

    fun normalizar(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .trim()

    fun comandosDisponiveis(): List<Comando> = Comando.values().filter { it != Comando.DESCONHECIDO }
}
