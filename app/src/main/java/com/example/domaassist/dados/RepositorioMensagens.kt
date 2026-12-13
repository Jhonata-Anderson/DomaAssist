package com.example.domaassist.dados

/**
 * Fonte de dados da comunicação interna da empresa "Doma".
 * Nesta versão os dados são locais; numa versão de produção viriam de um servidor.
 */
object RepositorioMensagens {

    val itens: MutableList<Mensagem> = mutableListOf(
        Mensagem(
            TipoMensagem.MENSAGEM, "Ana (RH)",
            "Bom dia! A reunião de equipe foi remarcada para as 14 horas na sala 3.", "08:12"
        ),
        Mensagem(
            TipoMensagem.NOTIFICACAO, "Comunicado geral",
            "O refeitório funcionará das 11 às 14 horas nesta sexta-feira.", "08:40"
        ),
        Mensagem(
            TipoMensagem.LEMBRETE, "Pausa programada",
            "Lembrete: faça sua pausa de 10 minutos e beba água.", "10:00"
        ),
        Mensagem(
            TipoMensagem.INSTRUCAO, "Treinamento: rota de fuga",
            "Ao ouvir o alarme, siga pelo corredor à direita até a escada B e desça até o térreo.", "10:30"
        ),
        Mensagem(
            TipoMensagem.MENSAGEM, "Carlos (Supervisor)",
            "Por favor, confirme o recebimento do novo crachá na recepção.", "11:05"
        ),
        Mensagem(
            TipoMensagem.LEMBRETE, "Consulta",
            "Lembrete: atendimento com a equipe de acessibilidade às 16 horas.", "13:30"
        )
    )

    /** Alertas de segurança que podem ser disparados (emergência, tempestade, notícia crítica). */
    val alertasDeSeguranca = listOf(
        Mensagem(
            TipoMensagem.ALERTA, "Emergência: evacuação",
            "Atenção! Alarme de incêndio no bloco A. Saia pela escada B e vá ao ponto de encontro no estacionamento.",
            "agora"
        ),
        Mensagem(
            TipoMensagem.ALERTA, "Alerta de tempestade",
            "A Defesa Civil prevê tempestade forte a partir das 17 horas. Evite áreas abertas e saia mais cedo se possível.",
            "agora"
        ),
        Mensagem(
            TipoMensagem.ALERTA, "Informação crítica",
            "O elevador 2 está em manutenção. Use o elevador 1 ou a rampa de acesso.",
            "agora"
        )
    )

    fun porTipo(tipo: TipoMensagem) = itens.filter { it.tipo == tipo }
}
