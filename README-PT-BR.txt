POCKET KINDLE - FASE 1 (BASE INICIAL)

Este é um projeto inicial enxuto para Android antigo:
- minSdk 16 (Android 4.1)
- targetSdk 19
- Java 8 bytecode (sem recursos modernos obrigatórios no código)
- sem AndroidX, AppCompat ou bibliotecas externas
- banco SQLite local
- busca inicial por arquivos .epub em /sdcard/Books, /sdcard/Download e /sdcard

IMPORTANTE:
1. Este projeto é uma base inicial, não o leitor EPUB completo.
2. A leitura de metadados/capas e a abertura dos livros serão implementadas nas próximas etapas.
3. Acesso ao armazenamento depende das permissões e da configuração do aparelho.
4. O launcher do Android será oferecido como opção; não substitui a home até você escolhê-lo.
5. Android Gradle Plugin 8.6.1 requer JDK 17 e baixa componentes pela internet.

COMO ABRIR:
1. Extraia o ZIP.
2. No Android Studio, escolha Open e selecione a pasta PocketKindle.
3. Aguarde o Gradle sincronizar.
4. Se pedir JDK, selecione o JDK 17.
5. Não conecte o celular ainda.

Se o seu Android Studio não aceitar o plugin/Gradle, não altere versões aleatoriamente; informe a mensagem exata.
