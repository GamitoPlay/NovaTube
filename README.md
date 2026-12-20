# NovaTube

YouTube alternativo com visual escuro inspirado no Claude, leve e feito para aparelhos antigos. **Projeto experimental feito com IA e de código aberto.**

🌐 **Versão web:** https://gamitoplay.github.io/NovaTube/
📱 **App Android (APK):** baixe em [Releases](../../releases)

> ⚠️ Projeto experimental. Use por sua conta e risco. Se algo der errado, abra uma [Issue](../../issues) contando o modelo do aparelho e a versão do Android.

## Testado em

| Aparelho | Versão do app | Resultado |
|---|---|---|
| Making Life Simple IQM960 | APK v1 e v2 | ✅ Funcionou |

Se você testar em outro aparelho, conte na aba Issues. Isso ajuda a saber onde funciona.

## O que tem

- Tema **escuro por padrão**, com botão **Tema** para alternar para o claro
- Busca de **vídeos e canais**; ao tocar num canal, aparecem os vídeos dele
- Vídeos em alta na tela inicial
- Player oficial do YouTube com controles próprios: play/pausa, barra de tempo, volume e tela cheia
- **Sem o recurso de segurar a tela para acelerar 2x**: uma camada transparente captura o toque, e a velocidade é mantida em 1x
- Mensagem clara quando um vídeo não pode tocar, com o botão **Abrir no YouTube**
- Feito sem frameworks, em JavaScript simples, para rodar em navegadores e aparelhos antigos

## O que NÃO tem

- Não tem aba de Shorts (vídeos curtos aparecem como vídeos comuns)
- Não baixa vídeos e não bloqueia anúncios
- Não existe versão para iPhone

## Duas versões

| | 📱 App Android (APK) | 🌐 Versão web |
|---|---|---|
| Como usar | Instalar o `NovaTube.apk` | Abrir o endereço acima |
| Android | 4.4 ou mais novo (32 e 64 bits) | Qualquer navegador atual |
| Busca, vídeos em alta e canais | ✅ | ✅ |
| Tema escuro / claro | ✅ | ✅ |
| Login Google (Inscrições, Curtidos, Playlists) | ❌ desativado | ✅ opcional |
| Precisa de internet | Sim | Sim |
| Tamanho | ~22 KB | 1 arquivo |

## Chave de API do YouTube (obrigatória, grátis)

Cada pessoa usa a sua própria chave, com cota própria.

1. Acesse [console.cloud.google.com](https://console.cloud.google.com/) e crie um projeto.
2. Ative a **YouTube Data API v3** (APIs e serviços > Biblioteca).
3. Em **Credenciais > Criar credenciais > Chave de API**, copie a chave.
4. No NovaTube, toque em **Config**, cole a chave e salve. Ela fica salva só no seu aparelho.

> Nunca publique sua chave em arquivos do repositório.

## Instalar o app (APK)

1. Em [Releases](../../releases), baixe o `NovaTube.apk` no celular.
2. Toque no arquivo e, se o Android pedir, permita instalar de **fontes desconhecidas**.
3. O Android ou o Play Protect pode mostrar um aviso. É normal: o app não é da Play Store.
4. Abra o app, toque em **Config** e cole sua chave de API.

**Observações**

- O **login Google fica desativado** no APK, porque o Google bloqueia login dentro de WebView. As abas Inscrições, Curtidos e Playlists ficam ocultas.
- O APK é assinado com uma **chave fixa e pública** (`app/debug.keystore`), então as próximas versões instalam por cima. Se você tem a v1 instalada, **desinstale uma vez** antes de instalar a v2.
- Em Android muito antigo (4.4), o WebView do sistema pode ser velho demais para o player do YouTube. Se puder, atualize o *Android System WebView* na Play Store.
- Botão voltar: fecha o player, depois a configuração, depois o app.

## Usar a versão web

Abra https://gamitoplay.github.io/NovaTube/, toque em **Config** e cole sua chave de API.

- Abrindo o arquivo direto do computador (`file:///`), a busca funciona, mas o YouTube **bloqueia os vídeos** (erro 150/153). Use o endereço https acima, ou hospede o arquivo em https.
- **Login Google (opcional):** crie um *ID do cliente OAuth* (tipo *Aplicativo da Web*) no Google Cloud e coloque `https://gamitoplay.github.io` em *Origens JavaScript autorizadas*, sem barra no final. Na tela de consentimento, adicione seu e-mail como usuário de teste. Cole o ID em **Config**. O login só **lê** sua biblioteca, sem alterar nada na conta.
- 🔒 **Recomendação:** use uma **conta Google secundária, sem nada importante**, já que o projeto é experimental.

## Se um vídeo não tocar

| Erro | O que significa |
|---|---|
| 101 / 150 | O dono do vídeo bloqueou a incorporação (comum em clipes de música). Use **Abrir no YouTube**. |
| 153 | A página não está em https, ou foi aberta como arquivo do computador. |
| 100 | Vídeo privado, removido ou não encontrado. |

## Estrutura do repositório

| Caminho | O que é |
|---|---|
| `index.html` | A página do NovaTube (usada pelo GitHub Pages) |
| `app/` | Projeto Android (WebView). A página fica em `app/src/main/assets/index.html` |
| `.github/workflows/build.yml` | Compila o APK automaticamente e publica em Releases |
| `gradlew`, `gradle/` | Gradle Wrapper para compilar |

## Compilar o APK

**Pelo GitHub (sem instalar nada):** a cada commit, a aba **Actions** executa o "Build APK". Quando ficar verde, o APK aparece em **Releases** como `NovaTube.apk`.

**No computador:** com Java 17 e o Android SDK, rode `./gradlew assembleDebug` (no Windows, `gradlew.bat assembleDebug`). O arquivo sai em `app/build/outputs/apk/debug/app-debug.apk`.

> Ao atualizar a página, altere o `index.html` da raiz **e** o `app/src/main/assets/index.html`, para o site e o app ficarem iguais.

## Privacidade

O NovaTube não tem servidor próprio. A chave de API e o login ficam só no seu aparelho. Os vídeos vêm do player oficial do YouTube e estão sujeitos aos [Termos de Serviço do YouTube](https://www.youtube.com/t/terms).

## Licença

Veja o arquivo `LICENSE` do repositório.

## Créditos

Criado por **Gamito**, com ajuda do **Claude** (Anthropic). Código aberto: veja, use e melhore.
