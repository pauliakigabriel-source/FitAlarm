# Fit Alarm — Android MVP

Aplicativo Android experimental em Kotlin + Jetpack Compose. Permite agendar um alarme, abrir um desafio de agachamentos e usar a câmera frontal com ML Kit Pose Detection para estimar repetições.

## Limitações
Este é um MVP de teste, não um despertador de produção. A notificação não mantém áudio contínuo, não restaura alarmes após reinicialização e não impede que o usuário encerre o app. A contagem por visão computacional é heurística e precisa de testes em aparelhos e condições variadas.

## APK de teste
O GitHub Actions compila automaticamente um APK debug. Abra a aba Actions, selecione Build Fit Alarm APK e baixe o artefato FitAlarm-debug-apk após a execução terminar.


Build pipeline: GitHub Actions workflow `.github/workflows/build-apk.yml`.

Workflow ajustado para instalar o Android SDK diretamente no runner.
