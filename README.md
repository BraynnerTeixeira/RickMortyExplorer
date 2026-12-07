# Rick & Morty Explorer

Aplicativo Android nativo para o desafio técnico mobile Rick & Morty Explorer.

## Requisitos

- Android Studio com suporte ao Android Gradle Plugin 9.5.3
- JDK 17
- Android SDK 37.1
- Dispositivo ou emulador com Android 7.0 (API 24) ou superior
- Conexão com a internet para baixar o Gradle e as dependências na primeira execução

## Como executar

Abra o projeto no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app` em um dispositivo ou emulador.

Para compilar pelo terminal:

```shell
./gradlew :app:assembleDebug
```

No Windows, use `gradlew.bat :app:assembleDebug`. O APK gerado estará em `app/build/outputs/apk/debug/`.

## Organização

O projeto usa Kotlin e Jetpack Compose em um único módulo `app`.

## Bibliotecas

- Koin para injeção de dependências.
- Retrofit para comunicação com a API, com Gson para conversão de JSON.
