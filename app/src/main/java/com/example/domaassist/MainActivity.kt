package com.example.domaassist

import android.Manifest
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.domaassist.alertas.NotificadorDeAlertas
import com.example.domaassist.audio.AudioHelper
import com.example.domaassist.audio.Falador
import com.example.domaassist.comandos.Comando
import com.example.domaassist.comandos.InterpretadorDeComandos
import com.example.domaassist.dados.Mensagem
import com.example.domaassist.dados.RepositorioMensagens
import com.example.domaassist.dados.TipoMensagem
import com.example.domaassist.sensores.LeitorDeBatimentos
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tela principal do Doma Assist: uma ListView com as mensagens da empresa e
 * botões de ação (comando de voz, alerta de segurança e Bluetooth).
 */
class MainActivity : ComponentActivity() {

    private lateinit var audio: AudioHelper
    private lateinit var falador: Falador
    private lateinit var notificador: NotificadorDeAlertas
    private lateinit var batimentos: LeitorDeBatimentos

    private lateinit var lista: ListView
    private lateinit var adapter: MensagemAdapter
    private lateinit var txtStatus: TextView
    private lateinit var txtUltimoComando: TextView

    private var posicaoLeitura = -1
    private var indiceAlerta = 0
    private var idNotificacao = 100

    // --- Lançadores de permissões e do reconhecedor de voz ---

    private val pedirPermissoesIniciais =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    private val pedirPermissaoSensor =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
            if (concedida) lerBatimentos() else falar(getString(R.string.sem_permissao_sensor))
        }

    private val reconhecerVoz =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            val frase = resultado.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (frase != null) executarFrase(frase)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audio = AudioHelper(this)
        notificador = NotificadorDeAlertas(this)
        batimentos = LeitorDeBatimentos(this)
        falador = Falador(this) { pronto ->
            if (pronto) falar(getString(R.string.boas_vindas))
        }

        txtStatus = findViewById(R.id.txtStatus)
        lista = findViewById(R.id.listaMensagens)

        // Botões ficam no rodapé da lista, para rolarem junto na tela redonda
        val rodape = LayoutInflater.from(this).inflate(R.layout.rodape_acoes, lista, false)
        lista.addFooterView(rodape, null, false)
        txtUltimoComando = rodape.findViewById(R.id.txtUltimoComando)

        adapter = MensagemAdapter(this, RepositorioMensagens.itens)
        lista.adapter = adapter
        // Foco na lista para permitir rolagem pela coroa giratória (rotary input) do relógio
        lista.isFocusableInTouchMode = true
        lista.requestFocus()
        lista.setOnItemClickListener { _, _, pos, _ ->
            if (pos < adapter.count) lerItem(pos)
        }

        rodape.findViewById<Button>(R.id.btnVoz).setOnClickListener { ouvirComando() }
        rodape.findViewById<Button>(R.id.btnLerTudo).setOnClickListener { executar(Comando.LER_TUDO) }
        rodape.findViewById<Button>(R.id.btnAlerta).setOnClickListener { dispararAlerta() }
        rodape.findViewById<Button>(R.id.btnBluetooth).setOnClickListener { conectarFone() }
        rodape.findViewById<Button>(R.id.btnComandos).setOnClickListener { mostrarMenuDeComandos() }

        pedirPermissoesIniciais.launch(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.RECORD_AUDIO)
        )
        atualizarStatusAudio()
    }

    override fun onResume() {
        super.onResume()
        lista.requestFocus()
        atualizarStatusAudio()
        // Detecção dinâmica de fones Bluetooth
        audio.registrarMonitoramento { conectado ->
            atualizarStatusAudio()
            falar(getString(if (conectado) R.string.fone_conectado else R.string.fone_desconectado))
        }
    }

    override fun onPause() {
        super.onPause()
        audio.cancelarMonitoramento()
    }

    override fun onDestroy() {
        batimentos.cancelar()
        falador.encerrar()
        super.onDestroy()
    }

    // --- Saídas de áudio ---

    private fun atualizarStatusAudio() {
        val alto = if (audio.temAltoFalante()) "✔" else "✘"
        val bt = if (audio.temFoneBluetooth()) "✔" else "✘"
        txtStatus.text = getString(R.string.status_audio, alto, bt)
    }

    /**
     * Fala o texto se houver saída de áudio. Se não houver, mostra o texto na tela e
     * oferece abrir o Bluetooth, em vez de apenas exibir um erro.
     */
    private fun falar(texto: String, urgente: Boolean = false) {
        if (!audio.temSaidaDeAudio()) {
            Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
            oferecerBluetooth()
            return
        }
        if (!falador.falar(texto, urgente)) {
            Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
        }
    }

    private fun oferecerBluetooth() {
        AlertDialog.Builder(this)
            .setTitle(R.string.sem_saida_titulo)
            .setMessage(R.string.sem_saida_msg)
            .setPositiveButton(R.string.abrir_bluetooth) { _, _ -> conectarFone() }
            .setNegativeButton(R.string.agora_nao, null)
            .show()
    }

    private fun conectarFone() {
        try {
            audio.abrirConfiguracoesBluetooth()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.bluetooth_indisponivel, Toast.LENGTH_LONG).show()
        }
    }

    // --- Leitura de mensagens ---

    private fun lerItem(pos: Int) {
        posicaoLeitura = pos
        adapter.selecionado = pos
        adapter.notifyDataSetChanged()
        lista.smoothScrollToPosition(pos)
        falar(adapter.getItem(pos)!!.paraFala(), urgente = true)
    }

    private fun lerVarias(itens: List<Mensagem>, vazio: String) {
        if (itens.isEmpty()) return falar(vazio)
        falar(getString(R.string.voce_tem_n, itens.size), urgente = true)
        itens.forEach { falar(it.paraFala()) }
    }

    // --- Alertas de segurança ---

    private fun dispararAlerta() {
        val alerta = RepositorioMensagens.alertasDeSeguranca[indiceAlerta]
        indiceAlerta = (indiceAlerta + 1) % RepositorioMensagens.alertasDeSeguranca.size

        RepositorioMensagens.itens.add(0, alerta.copy(hora = horaAtual()))
        adapter.selecionado = 0
        adapter.notifyDataSetChanged()
        lista.setSelection(0)

        notificador.emitir(alerta, idNotificacao++)
        falar(alerta.paraFala(), urgente = true)
    }

    // --- Sensor de batimentos ---

    private fun lerBatimentos() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermissaoSensor.launch(Manifest.permission.BODY_SENSORS)
            return
        }
        if (!batimentos.disponivel()) return falar(getString(R.string.sem_sensor))
        falar(getString(R.string.medindo))
        batimentos.lerUmaVez { bpm ->
            falar(
                if (bpm != null) getString(R.string.resultado_bpm, bpm)
                else getString(R.string.sem_leitura)
            )
        }
    }

    // --- Comandos de voz ---

    private fun ouvirComando() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.diga_comando))
        }
        try {
            falador.parar()
            reconhecerVoz.launch(intent)
        } catch (_: ActivityNotFoundException) {
            // Emulador ou relógio sem reconhecedor de fala: mostra os comandos para tocar
            Toast.makeText(this, R.string.sem_reconhecedor, Toast.LENGTH_SHORT).show()
            mostrarMenuDeComandos()
        }
    }

    private fun mostrarMenuDeComandos() {
        val comandos = InterpretadorDeComandos.comandosDisponiveis()
        val rotulos = comandos.map { "“${it.exemplo}”" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.comandos_titulo)
            .setItems(rotulos) { _, i -> executarFrase(comandos[i].exemplo) }
            .show()
    }

    private fun executarFrase(frase: String) {
        val comando = InterpretadorDeComandos.interpretar(frase)
        txtUltimoComando.text = getString(R.string.ultimo_comando, frase)
        executar(comando)
    }

    private fun executar(comando: Comando) {
        when (comando) {
            Comando.LER_TUDO -> lerVarias(RepositorioMensagens.itens, getString(R.string.nada))
            Comando.LER_NOTIFICACOES ->
                lerVarias(RepositorioMensagens.porTipo(TipoMensagem.NOTIFICACAO), getString(R.string.nada))
            Comando.LER_LEMBRETES ->
                lerVarias(RepositorioMensagens.porTipo(TipoMensagem.LEMBRETE), getString(R.string.nada))
            Comando.LER_INSTRUCOES ->
                lerVarias(RepositorioMensagens.porTipo(TipoMensagem.INSTRUCAO), getString(R.string.nada))
            Comando.PROXIMA -> lerItem((posicaoLeitura + 1) % adapter.count)
            Comando.REPETIR -> if (!falador.repetir()) falar(getString(R.string.nada_para_repetir))
            Comando.ALERTA -> dispararAlerta()
            Comando.STATUS_AUDIO -> {
                atualizarStatusAudio()
                falar(getString(R.string.saidas_encontradas, audio.descreverSaidas().joinToString(", ")))
            }
            Comando.BLUETOOTH -> conectarFone()
            Comando.BATIMENTOS -> lerBatimentos()
            Comando.HORA -> falar(getString(R.string.agora_sao, horaAtual()))
            Comando.PARAR -> falador.parar()
            Comando.AJUDA -> falar(
                getString(R.string.ajuda_intro) + " " +
                    InterpretadorDeComandos.comandosDisponiveis().joinToString(", ") { it.exemplo }
            )
            Comando.DESCONHECIDO -> falar(getString(R.string.nao_entendi))
        }
    }

    private fun horaAtual(): String = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date())
}
