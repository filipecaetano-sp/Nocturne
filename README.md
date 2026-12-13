# Nocturne — relógio Android
Widget nativo 4×2, digital 24h, data no idioma do aparelho, atmosfera escura e alternância de brilho a cada 6,5 s (fade de 2,2 s). Sem permissões, internet, anúncios ou serviço persistente. O TextClock usa o relógio do dispositivo. ViewFlipper é hospedado pelo launcher, que pode pausar ou limitar animações. Não toca música.

## Compilar
JDK 17, SDK Android 35, Gradle 8.9, Python 3 com Pillow e fontes DejaVu. Execute `gradle :app:assembleDebug :app:lintDebug`. APK em `app/build/outputs/apk/debug/app-debug.apk`. O workflow GitHub Actions gera os recursos gráficos, faz build e lint e disponibiliza um artefato APK.

## Instalar
Instale o APK compilado; abra Nocturne e toque em Adicionar à tela inicial ou use o menu Widgets do HyperOS. A compatibilidade no aparelho real ainda não foi testada.
