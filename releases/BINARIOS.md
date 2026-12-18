# Arquivos binários codificados (base64)

O conector usado para publicar não envia binários, então APK, EXE e ícones
estão aqui como `.b64`. Para restaurar, rode `python3 releases/restaurar_binarios.py`
na raiz do repositório, ou decodifique cada arquivo com base64.

| arquivo | bytes | sha256 |
|---|---:|---|
| `android/app/src/main/res/mipmap-hdpi/ic_launcher.png` | 5113 | `c7b4ab4b2e219e707e2624d10658d60b2bfcf5ffdec5f28e921c21c896c47065` |
| `android/app/src/main/res/mipmap-hdpi/ic_launcher_round.png` | 5113 | `c7b4ab4b2e219e707e2624d10658d60b2bfcf5ffdec5f28e921c21c896c47065` |
| `android/app/src/main/res/mipmap-mdpi/ic_launcher.png` | 3232 | `0d2e4d746bfe9b2c2830b71f9fb228721b509c4428cf7a103ee5bd40fa349d46` |
| `android/app/src/main/res/mipmap-mdpi/ic_launcher_round.png` | 3232 | `0d2e4d746bfe9b2c2830b71f9fb228721b509c4428cf7a103ee5bd40fa349d46` |
| `android/app/src/main/res/mipmap-xhdpi/ic_launcher.png` | 7233 | `456e5edae1e2078347054f5265a81f84d9c0b36f1ee3851039a5fe3cd6802fe3` |
| `android/app/src/main/res/mipmap-xhdpi/ic_launcher_round.png` | 7233 | `456e5edae1e2078347054f5265a81f84d9c0b36f1ee3851039a5fe3cd6802fe3` |
| `android/app/src/main/res/mipmap-xxhdpi/ic_launcher.png` | 11033 | `91a487ff672064001ccd902c0d1a4a86d533548241f5bca0ad83b26f4c78128e` |
| `android/app/src/main/res/mipmap-xxhdpi/ic_launcher_round.png` | 11033 | `91a487ff672064001ccd902c0d1a4a86d533548241f5bca0ad83b26f4c78128e` |
| `android/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` | 14879 | `ebca1afa68b1cec15a4542282c97a8501b25261da3af9520d31297e2ba655912` |
| `android/app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png` | 14879 | `ebca1afa68b1cec15a4542282c97a8501b25261da3af9520d31297e2ba655912` |
| `assets/icon-1024.png` | 47831 | `8d214aedc8b50249ecad8a8b4998135872ade0a3b3097dfb9b00d16ff4de94fa` |
| `assets/icon-512.png` | 39494 | `2113679c9c4dcc79056ea212caf7d713724ba524952356b332ef5fd65f4dd739` |
| `releases/Blockript.apk` | 116014 | `f618cc818103fe2411f1cde88367e98b2fde0ac89d1db5c0ca8a604bbda494cd` |
| `releases/Blockript.exe` | 5329408 | `61b45aa633d598e8054235381026dfca25323ca9b4c2e75e7c9337b6eccd3e4f` |
| `windows/blockript.ico` | 38022 | `6540176d9cd148c87dc7b152a94d00bb938bea25630c1c2f817fd46f311d93cc` |
