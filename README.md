# Bloqueador de Ligações

App Android que recusa, **antes de tocar**, ligações de números que não estão na sua agenda.

## Como funciona

- Usa a API oficial do Android para triagem de chamadas, o `CallScreeningService`, disponível no Android 10 ou superior.
- O Android chama o app **só quando chega uma ligação**, antes de o telefone tocar. O app olha a agenda (`ContactsContract.PhoneLookup`) e responde:
  - **Número na agenda:** a ligação toca normalmente.
  - **Número fora da agenda:** a ligação é recusada sem tocar e sem notificação, mas aparece no histórico de chamadas.
  - **Número oculto:** é bloqueado também, se a opção estiver ligada. Ela vem ligada.
- **Consumo:** nenhum serviço fica rodando, sem wakelock, sem serviço em primeiro plano e sem receiver. Fora das ligações o app usa 0% de CPU e nenhuma memória.
- **Sem bibliotecas externas:** o APK fica com poucas dezenas de KB.
- **Se der erro na hora (falta de permissão, falha na consulta), a ligação é liberada.** Assim você nunca perde uma ligação por causa de bug.

## Arquivos

| Arquivo | O que faz |
|---|---|
| `app/src/main/java/.../BloqueioService.kt` | Decide se bloqueia ou libera cada ligação |
| `app/src/main/java/.../MainActivity.kt` | Tela de permissões e liga/desliga |
| `app/src/main/java/.../Config.kt` | Preferências e contador de bloqueios |
| `app/src/main/AndroidManifest.xml` | Permissão de contatos e registro do serviço |

## Compilar e instalar

1. Instale o [Android Studio](https://developer.android.com/studio). Ele já traz o JDK, o SDK e o emulador.
2. Abra no Android Studio: **File → Open →** esta pasta. Espere o *Gradle Sync* terminar.
3. No celular, ative as **Opções do desenvolvedor** e a **Depuração USB**, e conecte o celular no PC.
4. Clique em **Run ▶**.
5. No app, conclua os dois passos:
   1. **Permitir acesso aos contatos.**
   2. **Definir como app de triagem.** O Android pergunta se o "Bloqueador de Ligações" pode ser o app de identificação de chamadas e spam: aceite.

Para gerar um APK e instalar sem cabo, use **Build → Build App Bundle(s) / APK(s) → Build APK(s)**. O arquivo sai em `app/build/outputs/apk/`.

## Observações

- Só pode haver **um** app de triagem por vez. Se você usa outro (Truecaller, por exemplo), ele perde esse papel.
- No Samsung, Xiaomi e outros, o próprio discador pode ter um bloqueio de desconhecidos. Ele funciona junto com este app, mas não precisa ficar ligado.
- A pasta tem acentos, então o `gradle.properties` traz `android.overridePathCheck=true`. Se ainda assim algo der erro no Windows, copie o projeto para uma pasta sem acentos, como `C:\Projetos\BloqueadorDeLigacoes`.
