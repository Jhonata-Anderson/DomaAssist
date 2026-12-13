# Doma Assist — App Wear OS com saídas de áudio

Trabalho Prático da disciplina **DGT2819 – Interação com sensores de smartphones e wearables**
Curso: Tecnólogo em Desenvolvimento Full Stack — Estácio
Aluno: **Jhonata Anderson**

## Sobre o projeto

A empresa fictícia **Doma** precisa de um aplicativo para relógios **Wear OS** que ajude os
funcionários com necessidades especiais (principalmente pessoas com deficiência visual) na
comunicação interna. O **Doma Assist** usa o áudio do relógio para:

- **Ler em voz alta** mensagens, notificações, lembretes e instruções de treinamento (Text-to-Speech pt-BR);
- **Responder a comandos de voz** ("ler mensagens", "próxima", "alerta", "batimentos", "ajuda"…);
- **Emitir alertas de segurança** (evacuação, tempestade, informação crítica) com notificação de
  alta prioridade, vibração e leitura imediata, que interrompe qualquer outra fala;
- **Detectar as saídas de áudio** disponíveis (alto-falante integrado e fone Bluetooth A2DP);
- **Perceber em tempo real** quando um fone Bluetooth é conectado ou desconectado;
- **Levar o usuário às configurações de Bluetooth** quando não há saída de áudio, em vez de só mostrar um erro;
- Ler o **sensor de frequência cardíaca** (permissão `BODY_SENSORS`) e dizer o resultado em voz alta.

## Como o roteiro foi atendido

| Item do roteiro | Onde está no código |
|---|---|
| Microatividade 2 – projeto Wear OS, API mínima 30 | `app/build.gradle.kts` (`minSdk = 30`), `uses-feature android.hardware.type.watch` |
| Microatividade 3 – `MainActivity` com `ListView` e `Button` | `MainActivity.kt`, `res/layout/activity_main.xml`, `res/layout/rodape_acoes.xml` |
| Microatividade 3 – permissões `BODY_SENSORS` e `WAKE_LOCK` | `AndroidManifest.xml` |
| Microatividade 3 – `intent-filter` MAIN / LAUNCHER | `AndroidManifest.xml` |
| Microatividade 3 – dependências no `build.gradle` | `app/build.gradle.kts` |
| TP 2 – `TYPE_BUILTIN_SPEAKER`, `TYPE_BLUETOOTH_A2DP`, `getDevices()` | `audio/AudioHelper.kt` → `audioOutputAvailable()` |
| TP 3 – detecção dinâmica com `registerAudioDeviceCallback` | `audio/AudioHelper.kt` → `registrarMonitoramento()` |
| TP 4 – `ACTION_BLUETOOTH_SETTINGS` | `audio/AudioHelper.kt` → `abrirConfiguracoesBluetooth()` |
| TP 5 – reprodução de áudio | `audio/Falador.kt` (TextToSpeech) |
| TP 6 – alto-falante: alertas, instruções de voz, feedback | `alertas/NotificadorDeAlertas.kt`, `comandos/InterpretadorDeComandos.kt` |

## Estrutura

```
app/src/main/java/com/example/domaassist/
├── MainActivity.kt                 # Tela principal (ListView + botões) e execução dos comandos
├── MensagemAdapter.kt              # Adapter da ListView
├── audio/AudioHelper.kt            # Saídas de áudio, callback e Bluetooth
├── audio/Falador.kt                # Leitura em voz alta (TTS pt-BR)
├── comandos/InterpretadorDeComandos.kt  # Frase falada → comando
├── alertas/NotificadorDeAlertas.kt # Notificações de alta prioridade + vibração
├── sensores/LeitorDeBatimentos.kt  # Sensor de frequência cardíaca
└── dados/                          # Modelo e mensagens da empresa Doma
```

## Como executar

1. Abra a pasta do projeto no **Android Studio** (File › Open).
2. Aguarde o *Gradle Sync* baixar as dependências.
3. Em **Tools › Device Manager**, crie um dispositivo **Wear OS Small Round** com imagem **API 30 ou superior**.
4. Selecione o emulador e clique em **Run ▶**.

O botão **Comando de voz** abre o reconhecedor de fala do relógio (no emulador, dá para digitar o
comando pelo ícone de teclado). Se o aparelho não tiver reconhecedor, o app mostra a lista de
comandos para tocar. Para rolar a lista no relógio, use a coroa giratória (ou a roda do mouse no emulador).

O APK de depuração pronto para instalar está em [`entrega/DomaAssist-debug.apk`](entrega/DomaAssist-debug.apk).

## Capturas

| Tela principal | Alerta de segurança | Comandos |
|---|---|---|
| ![](docs/capturas/01_app_tela_principal.png) | ![](docs/capturas/05_alerta.png) | ![](docs/capturas/04_comandos.png) |

## Tecnologias

Kotlin · Android SDK 34 · Wear OS (API 30+) · AndroidX Activity/Core/Wear · TextToSpeech ·
RecognizerIntent · AudioManager · SensorManager · NotificationCompat

A documentação completa está em [`docs/Documentacao_DomaAssist.pdf`](docs/Documentacao_DomaAssist.pdf).
