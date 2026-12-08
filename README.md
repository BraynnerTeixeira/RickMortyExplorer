# Rick & Morty Explorer

Aplicativo Android para explorar os personagens de Rick and Morty. Os dados são obtidos pela [Rick and Morty API](https://rickandmortyapi.com/documentation).

## Funcionalidades

- Listagem de personagens com nome e imagem.
- Busca por nome e filtro por status: todos, vivos, mortos ou desconhecidos.
- Paginação automática ao chegar ao fim da lista.
- Tela de detalhes com imagem, status, espécie, gênero, origem e última localização.
- Favoritos disponíveis na lista e nos detalhes, preservados após fechar o aplicativo.
- Exibição da última lista salva quando a primeira página não pode ser carregada por uma falha de conexão.

A interface apresenta estados de carregamento, lista vazia e erro. É possível tentar novamente após uma falha no carregamento inicial ou de uma página.

## Como executar

### Requisitos

- Android Studio com suporte ao Android Gradle Plugin 9.5.3.
- JDK 17.
- Android SDK 37.1.
- Dispositivo ou emulador com Android 7.0 (API 24) ou superior.
- Conexão com a internet para baixar o Gradle e as dependências na primeira execução.

Abra o projeto no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app` em um dispositivo ou emulador.

Para compilar pelo terminal:

```bash
./gradlew :app:assembleDebug
```

No Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

O APK de debug fica em `app/build/outputs/apk/debug/`.

## Testes

Para executar os testes unitários:

```bash
./gradlew :app:testDebugUnitTest
```

No Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Os testes cobrem os principais comportamentos dos ViewModels e do repositório de personagens, incluindo busca, filtro, paginação, erros, favoritos e recuperação do cache.

## Arquitetura

O projeto usa MVVM e uma separação de responsabilidades com Clean Architecture, dentro de um único módulo Android `app`:

```text
presentation → domain ← data
```

- **Presentation:** telas Compose, navegação, estados e ViewModels.
- **Domain:** modelos, contratos dos repositórios e casos de uso.
- **Data:** implementação dos repositórios, acesso à API e ao armazenamento local, respostas e mappers.
- **DI:** módulos do Koin que fornecem as dependências do aplicativo.

A tela envia ações ao ViewModel, que chama os casos de uso. Os casos de uso dependem dos contratos dos repositórios; as implementações acessam a API ou o armazenamento local.

Os mappers separam os formatos da API e do banco do modelo utilizado pela apresentação. Por exemplo, a origem recebida como objeto da API é convertida para o nome usado pelo aplicativo, enquanto a posição usada pelo Room para ordenar o cache permanece na camada de dados.

O projeto usa um único módulo Gradle porque o escopo do desafio não justificava a configuração adicional de múltiplos módulos.

## Estado e ciclo de vida

O `CharactersViewModel` expõe o estado da lista por `StateFlow`: carregamento, erro ou sucesso. O sucesso também informa se há próxima página, se ela está carregando, se ocorreu erro na paginação e se o conteúdo veio do cache. Uma lista vazia é apresentada como estado de sucesso sem resultados.

A busca espera 350 milissegundos após a última alteração antes de consultar a API. Alterar busca ou filtro reinicia a paginação e cancela a requisição anterior. O estado é observado no Compose com `collectAsStateWithLifecycle`.

Os ViewModels mantêm os dados durante mudanças de configuração, como a rotação, enquanto seus respectivos ciclos de vida permanecem ativos. O Navigation 3 usa uma pilha de navegação salvável. A tela de detalhes recebe os dados do personagem selecionado, sem uma segunda chamada à API.

## Dados locais

Os IDs dos favoritos são armazenados no Preferences DataStore e observados por `Flow`, mantendo a lista e os detalhes sincronizados.

O Room guarda a última consulta bem-sucedida e as páginas carregadas. Se a primeira página falhar por um erro de conexão e houver uma lista salva, ela pode ser exibida com um aviso. Na abertura inicial, são recuperados também o nome e o status da consulta salva. Ao mudar os filtros, o cache só é usado quando corresponde à consulta atual.

A paginação fica desativada enquanto os dados salvos estão sendo exibidos. Falhas ao carregar páginas posteriores mantêm a lista atual e permitem tentar novamente. O botão **Atualizar** tenta buscar os dados novamente.

O armazenamento local é um cache da última consulta.

## Limitações

- As imagens dependem do cache do Coil e podem não estar disponíveis sem conexão. Para garantir sua disponibilidade offline, seria necessário armazená-las localmente.
- O cache mantém apenas a última consulta. Sem uma lista salva anteriormente, o aplicativo precisa de conexão para carregar os personagens.

## Bibliotecas

- **Jetpack Compose e Material 3:** construção da interface.
- **Navigation 3:** navegação entre lista e detalhes.
- **Koin:** criação e fornecimento das dependências.
- **Retrofit e Gson:** chamadas REST e conversão das respostas JSON.
- **Room e KSP:** persistência da última lista e geração do código de acesso ao banco.
- **Preferences DataStore:** armazenamento dos IDs favoritos.
- **Coil:** carregamento das imagens.
- **Coroutines e Flow:** operações assíncronas e observação de estado.
- **JUnit e Coroutines Test:** testes unitários e controle das corrotinas nos testes.
- **Kotlin Serialization:** serialização dos destinos de navegação.
