# Adote um Gato

Aplicativo Android que apresenta gatos disponíveis para adoção e permite acompanhar o processo de adoção de cada um.

## Objetivo

Facilitar a divulgação de gatos resgatados: a pessoa interessada busca na lista de animais, abre a ficha de um gato (história, características, peso e temperamento) e vê em que etapa do processo de adoção ele está. Também há uma tela explicando as etapas do processo.

## Pré-requisitos

- [Android Studio](https://developer.android.com/studio) em versão recente, com suporte ao Kotlin 2.2 e ao Gradle incluído no projeto (wrapper).
- SDK da plataforma 37. O Android Studio oferece a instalação ao abrir o projeto.
- JDK 17 ou superior (o Android Studio já traz um).
- Emulador ou celular com Android 13 (API 33) ou superior.
- Acesso à internet na primeira sincronização do Gradle, para baixar as dependências.

Este projeto **não precisa de chaves de API nem de senhas**. Os dados dos gatos ficam no arquivo `app/src/main/res/raw/gatos.json`.

## Como compilar e executar

1. Clone o repositório:
   ```
   git clone https://github.com/Thwanaa/AdoteGatos-v3-compose.git
   ```
2. Abra a pasta do projeto no Android Studio em **File > Open** (a pasta que contém `settings.gradle.kts`).
3. Aguarde a sincronização do Gradle. Se o Android Studio pedir para instalar o SDK 37, aceite.
4. Escolha um emulador ou celular com API 33 ou superior e clique em **Run ▶**.

Também é possível compilar pelo terminal, na raiz do projeto:
```
./gradlew assembleDebug
```
O APK gerado fica em `app/build/outputs/apk/debug/`.

## Telas

1. **Lista de gatos** (`TelaLista`): lista rolável (`LazyColumn`) com foto, nome, faixa etária e idade. Tem um campo de busca pelo nome e um botão para a tela "Como adotar".
2. **Ficha do gato** (`TelaFicha`): foto, etiquetas, história, etapa do processo de adoção (com botões para avançar e voltar), progresso e ficha de detalhes (sexo, porte, peso, data de resgate e temperamento).
3. **Como adotar** (`TelaComoAdotar`): explica as quatro etapas do processo de adoção.

Todas as telas são feitas em **Jetpack Compose**. Não há layouts XML.

## Arquitetura

```
app/src/main/java/com/tauana/adotegatos/
├── MainActivity.kt              única Activity; define o tema e chama a navegação
├── data/
│   ├── GatoAdocao.kt            modelo usado pela interface (regras de etapa e idade)
│   └── GatosRepository.kt       lê res/raw/gatos.json e desserializa com kotlinx.serialization
├── ui/
│   ├── GatosViewModel.kt        estado da interface (EstadoGatos) e ações do usuário
│   ├── navegacao/
│   │   ├── Rotas.kt             rotas da navegação (Lista, Ficha, ComoAdotar)
│   │   └── AppNavegacao.kt      NavDisplay com a pilha de telas e o ViewModel compartilhado
│   ├── telas/                   TelaLista, TelaFicha, TelaComoAdotar
│   ├── componentes/             peças reutilizáveis (cartão do gato, etiqueta, estados)
│   └── theme/                   cores, tipografia e tema escuro com destaque laranja
```

### Decisões técnicas

- **Uma Activity, várias telas.** A navegação usa **Navigation 3** (`NavDisplay` + `rememberNavBackStack`). Cada rota é um `NavKey` serializável, e a pilha de telas fica em um estado do Compose.
- **Estado no ViewModel.** `GatosViewModel` guarda um `StateFlow<EstadoGatos>`. A interface só lê esse estado e envia ações (buscar, tentar de novo, avançar ou voltar etapa). O ViewModel é criado no escopo da Activity, então as três telas compartilham o mesmo estado e ele sobrevive à rotação da tela.
- **Dados em JSON, lidos de forma assíncrona.** `GatosRepository` lê o arquivo `gatos.json` em `Dispatchers.IO` com coroutines e converte o texto em objetos com `kotlinx.serialization` (`GatoDto`). O DTO tem os nomes dos campos do JSON; o modelo `GatoAdocao` é o que a interface usa. A conversão converte o nome da foto (`"gato_mel"`) no id do drawable.
- **Valores opcionais.** `resgatadoEm` (`String?`), `pesoGramas` (`Int?`) e `foto` (`Int?`) podem ser nulos. A interface mostra "Não informado" ou a ilustração padrão quando faltam. Os campos de etapa são validados no modelo (`require`), e um JSON inválido vira o estado de erro.
- **Feedback para cada estado.** A lista mostra carregamento (`EstadoCarregando`), erro com botão "Tentar novamente" (`EstadoErro`), lista vazia (abrigo sem gatos ou busca sem resultado, `EstadoVazio`) e a lista. A ficha trata os mesmos estados e também "Gato não encontrado".
- **Latência simulada.** O repositório espera 600 ms antes de ler o arquivo, para que o estado de carregamento apareça. Essa espera simula uma API. Ao trocar o arquivo por uma chamada de rede, basta remover o `delay`.

## Dados sensíveis

- Nenhuma chave de API, senha ou token é usado neste projeto, então não há `secrets.properties` no repositório.
- Se um dia for preciso guardar uma credencial, ela deve ficar em `secrets.properties` (listado no `.gitignore`), fora do repositório e do histórico do Git. O arquivo deve ser entregue separadamente.
- O app não grava dados sensíveis em log nem no Logcat. As exceções de carregamento são tratadas no ViewModel e não são registradas.

## Bibliotecas externas

- **Jetpack Compose** (BOM, UI, Material 3, ui-graphics e tooling): toda a interface.
- **Navigation 3** (`navigation3-runtime` e `navigation3-ui`): navegação em uma única Activity.
- **Lifecycle e ViewModel** (`lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose` e `activity-compose`): estado da interface, `viewModelScope` e `viewModel()` no Compose.
- **kotlinx.serialization JSON** (com o plugin `kotlin-serialization`): leitura do JSON dos gatos.
- **Kotlin Coroutines** (incluída com o Lifecycle): leitura assíncrona dos dados.
- **AndroidX Activity KTX, AppCompat, Core KTX e Material Components**: base do app e tema XML da janela.
