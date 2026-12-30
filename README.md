![Monolith TV](docs/banner.svg)

Uma tela inicial para Android TV com foco em minimalismo, leveza e navegação por controle remoto.

![Grade de apps](docs/grade.png)

| Navegação | Reordenação |
|---|---|
| ![Navegação pelos cards](docs/navegacao.gif) | ![Reordenando um card](docs/reordenar.gif) |

![Painel de configurações](docs/configuracoes.png)

## O que faz

- Grade com até **12 apps**, grande (4 colunas) ou compacta (6 colunas)
- Cards por **ícone** ou **banner**, com cores tiradas do próprio ícone
- **Reordenação**: segure OK em um card, mova com as setas e aperte OK
- **Entradas da TV** (HDMI, AV, TV aberta) em um painel
- Três fundos: preto OLED, cinza grafite e azul noturno
- Relógio, data e estado da rede
- Botão **Início** do controle abrindo o launcher

Interface em português (Brasil).

## Tecnologias

Kotlin, Compose for TV, Coroutines e DataStore.

## Como rodar

Requisitos: JDK 17 ou mais recente, Android SDK 36 e uma TV com Android 8.0 (API 26) ou mais recente.

```bash
./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

A versão de release é assinada com a chave de debug, para uso pessoal.

Testes:

```bash
./gradlew :app:testDebugUnitTest
```

## Botão Início

Para o botão Início abrir o Monolith, ative nas configurações de acessibilidade da TV o serviço **Botão Início abre o Monolith TV**.

O serviço intercepta a tecla Início e percebe quando a tela inicial do Google TV aparece. Ele não lê o conteúdo da tela. O launcher do Google continua ativado: desativá-lo pode deixar o botão Início sem resposta.

`adb shell am force-stop com.monolith.tv` também desliga o serviço. Se isso acontecer, ative de novo.

## Desempenho

Medições em uma TCL 40S5K (Android 14, 1 GB de RAM), feitas antes da reordenação e do painel de entradas:

| Métrica | Monolith TV | Launcher do Google |
|---|---|---|
| Abertura a frio | 0,8 a 0,9 s | 0,9 a 1,0 s |
| Memória (PSS) | 50 MB | 109 MB |
| Quadros atrasados | cerca de 10% | menos de 1% |

A abertura foi medida com o app pré-compilado (`adb shell cmd package compile -m speed -f com.monolith.tv`). O launcher do Google permanece na memória mesmo com o Monolith na frente.

Testado somente nesse modelo de TV.
