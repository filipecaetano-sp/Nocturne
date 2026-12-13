# Nocturne 1.1 — relógio Android
Widget nativo 4×2, relógio 24h, data por extenso, fundo sem contorno e translúcido, olhos e estrelas com pulsação lenta. Ajuste opacidade, brilho e animação no aplicativo; as preferências são locais e valem para todos os widgets. Sem anúncios, internet, permissões ou serviço persistente. O launcher controla a animação e pode pausá-la. Não toca música.

## Build
JDK 17, SDK 35, Gradle 8.9, Python 3, Pillow e fontes DejaVu. `gradle :app:assembleDebug :app:lintDebug`. O GitHub Actions compila, verifica a assinatura e disponibiliza Nocturne-1.1.apk no artefato Nocturne-APK.

## Instalar
Instale o APK e abra Nocturne, ou use o seletor Widgets. Builds debug de ambientes diferentes podem usar certificados diferentes; se o Android rejeitar a atualização, desinstale a versão antiga e adicione o widget novamente. Para atualizações permanentes, configure uma chave de assinatura privada estável fora do repositório público. Não publique chaves privadas no GitHub.
