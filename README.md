# Bloqueador de Ligações

App Android que recusa, **antes de tocar**, ligações de números que não estão na sua agenda.

## Download

📦 **[Baixar o APK (v1.0, 34 KB)](https://github.com/brenoml/BloqueadorDeLigacoes/releases/latest)** para Android 10 ou superior.

O APK é instalado manualmente: ele não está na Play Store.

## Passo a passo da instalação

> Telas ilustrativas. As telas do sistema (download, Arquivos e instalação) mudam um pouco de uma marca de celular para outra.
>
> Também em PDF, para ver como carrossel: [BloqueadorDeLigacoes-passo-a-passo.pdf](docs/passo-a-passo/BloqueadorDeLigacoes-passo-a-passo.pdf).

<table>
<tr>
<td><img src="docs/passo-a-passo/01.png" width="260" alt="Passo 1: baixe o APK na página de Releases"></td>
<td><img src="docs/passo-a-passo/02.png" width="260" alt="Passo 2: confirme o download"></td>
<td><img src="docs/passo-a-passo/03.png" width="260" alt="Passo 3: abra a pasta Download e toque no APK"></td>
</tr>
<tr>
<td><img src="docs/passo-a-passo/04.png" width="260" alt="Passo 4: permita instalar desta fonte"></td>
<td><img src="docs/passo-a-passo/05.png" width="260" alt="Passo 5: toque em Instalar"></td>
<td><img src="docs/passo-a-passo/06.png" width="260" alt="Passo 6: abra o app"></td>
</tr>
<tr>
<td><img src="docs/passo-a-passo/07.png" width="260" alt="Passo 7: permita o acesso aos contatos"></td>
<td><img src="docs/passo-a-passo/08.png" width="260" alt="Passo 8: confirme a permissão"></td>
<td><img src="docs/passo-a-passo/09.png" width="260" alt="Passo 9: defina como app de triagem"></td>
</tr>
<tr>
<td><img src="docs/passo-a-passo/10.png" width="260" alt="Passo 10: defina como padrão"></td>
<td><img src="docs/passo-a-passo/11.png" width="260" alt="Passo 11: bloqueio ativo, pode fechar o app"></td>
<td><img src="docs/passo-a-passo/12.png" width="260" alt="Passo 12: ligações bloqueadas no histórico"></td>
</tr>
</table>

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

Pelo terminal, com o JDK do Android Studio:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleRelease
```

Versões usadas: Android Gradle Plugin 9.5 (com Kotlin embutido), Gradle 9.9, compileSdk 37 e minSdk 29.

## Observações

- Só pode haver **um** app de triagem por vez. Se você usa outro (Truecaller, por exemplo), ele perde esse papel.
- No Samsung, Xiaomi e outros, o próprio discador pode ter um bloqueio de desconhecidos. Ele funciona junto com este app, mas não precisa ficar ligado.
- A pasta tem acentos, então o `gradle.properties` traz `android.overridePathCheck=true`. Se ainda assim algo der erro no Windows, copie o projeto para uma pasta sem acentos, como `C:\Projetos\BloqueadorDeLigacoes`.
