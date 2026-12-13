package com.example.domaassist.dados

/** Tipos de conteúdo que o assistente da Doma entrega ao funcionário. */
enum class TipoMensagem(val icone: String, val rotulo: String) {
    MENSAGEM("💬", "Mensagem"),
    NOTIFICACAO("🔔", "Notificação"),
    LEMBRETE("⏰", "Lembrete"),
    INSTRUCAO("📘", "Instrução"),
    ALERTA("⚠️", "Alerta")
}

data class Mensagem(
    val tipo: TipoMensagem,
    val titulo: String,
    val texto: String,
    val hora: String
) {
    /** Texto que será lido em voz alta. */
    fun paraFala(): String = "${tipo.rotulo}. $titulo. $texto"
}
