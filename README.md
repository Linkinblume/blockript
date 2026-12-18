# Blockript

Caderno simples trancado com senha, para Android e Windows.
Salva o texto criptografado dentro do próprio app, sem internet,
sem conta e sem servidor.

## Como funciona

1. No Android, o app pede primeiro a senha/PIN/digital do celular.
2. Você cria a senha do Blockript.
3. Escreve; o app salva trancado automaticamente.
4. Para ler de novo, só com a senha.

No Windows é igual, sem a senha do celular: o cofre trancado fica
em `AppData/Roaming/Blockript/cofre.txt`.

## Segurança

- AES-256-GCM com chave derivada da senha por PBKDF2-SHA256
  (600 mil repetições, sal aleatório de 16 bytes, IV de 12 bytes).
- Arquivo adulterado não abre (integridade do GCM).
- Android: zero permissões, sem internet, captura de tela bloqueada,
  backup automático desativado, confirmação da credencial do celular.
- Windows: servidor local só em 127.0.0.1 com endereço secreto
  aleatório; encerra ao fechar a aba.
- Bloqueio automático após 5 minutos sem uso.
- Sem a senha, o texto não é recuperável. Não existe recuperação.

## Estrutura

- `src/index.html` — interface e criptografia (núcleo compartilhado)
- `android/` — app Android (WebView + cofre interno + senha do celular)
- `windows/` — programa Windows em Go (cofre local + navegador)
- `assets/` — ícone
- `docs/` — guia de instalação e segurança
- `releases/` — binários da versão atual (APK/EXE)

## Versões

Veja `CHANGELOG.md`. Binários de cada versão ficam em Releases.

## Build

Android (sem Gradle): javac + d8 + aapt2 + zipalign + apksigner,
minSdk 26, targetSdk 34. A chave de assinatura NÃO fica neste
repositório; guarde-a em local seguro e privado.

Windows: `GOOS=windows GOARCH=amd64 CGO_ENABLED=0 go build
-trimpath -ldflags "-s -w -H windowsgui"`.
