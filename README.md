<p align="center">
  <img src="capturas/00-logo.png" alt="Logotipo do RABBIT: coelho espiando de uma toca, com uma cenoura e uma folha de couve no lugar das orelhas" width="160">
</p>

<h1 align="center">RABBIT</h1>
<p align="center"><b>Siga a dica. Fuja da toca.</b></p>

<p align="center">
  <a href="https://www.youtube.com/watch?v=aM31KFdax4Q&feature=youtu.be">▶️ Assista ao vídeo de demonstração</a>
</p>


## Descrição do projeto
O **RABBIT** é um aplicativo Android nativo, desenvolvido em Kotlin como projeto final da disciplina de **Desenvolvimento Mobile (2026/2)** da **Universidade Federal do Espírito Santo (UFES)**. Inspirado no clássico jogo de tabuleiro *Codenames*, o app digitaliza partidas presenciais de dedução e mantém o funcionamento natural do jogo: duas equipes, cada uma com um mestre das dicas, disputam para encontrar primeiro todas as suas palavras, sem esbarrar na carta do assassino, ou melhor, da toca ;)

<p align="center">
  <img src="capturas/01-visao-geral.png" alt="Telas de Dicas, Tabuleiro e Resultado do RABBIT" width="720">
</p>

### O nome e a identidade
* O desafio do jogo leva os jogadores para uma **toca de coelho**, e é daí que vem o nome.
* As letras **R**, **A** e **B** do nome são as iniciais dos membros da equipe.
* As equipes são representadas por **uma cenoura (laranja)** e **uma folha de couve (verde)**.

## Propósito
Facilitar e dinamizar partidas presenciais de jogos de adivinhação em grupo, eliminando a necessidade de transportar cartas físicas e tabuleiros de gabarito. O aplicativo sorteia o tabuleiro, guarda o gabarito atrás de uma senha, conta os acertos e declara o vencedor, deixando o grupo livre para se divertir.

## Público-alvo
Grupos de ao menos quatro pessoas (dois mestres e dois times), de amigos a famílias, com ou sem experiência em jogos de tabuleiro. O único requisito é se divertir!

## Funcionalidades
* **Partidas em duas equipes:** cadastro dos nomes dos times, dos mestres das dicas e de uma senha dos mestres, com validação dos campos.
* **Palavras em dois idiomas:** o grupo escolhe o idioma das palavras, que são lidas do **Firebase (Firestore)**. Mais de 450 palavras por idioma.
* **Tabuleiro dinâmico de 25 palavras:** sorteado a cada partida, com 9 cartas para a equipe que começa, 8 para a outra, 7 neutras e 1 assassina.
* **Gabarito protegido por senha:** o mapa de cores só aparece para quem digita a senha dos mestres, guardada apenas em hash, para impedir que os jogadores vejam as respostas durante a partida.
* **Dicas e palpites:** o mestre escreve a dica e escolhe de 1 a 9 palpites, limitados ao número de cartas que a equipe ainda precisa encontrar.
* **Cartas reveladas em destaque:** ao revelar uma carta, ela aparece ampliada na cor do seu papel, e um toque em qualquer lugar a fecha.
* **Controle automático de vez:** a vez passa sozinha ao revelar carta neutra ou do adversário ou ao esgotar os palpites, e também pode ser encerrada pelo botão **Encerrar vez**.
* **Placar ao vivo:** cartas encontradas por cada equipe durante toda a partida.
* **Fim de partida e resultado:** a partida termina ao encontrar todas as palavras de uma equipe ou ao revelar o assassino, e o resultado traz o vencedor e um gráfico de acertos por rodada.
* **Exportação em PDF:** resumo do tabuleiro e do resultado para compartilhar.
* **Histórico com busca e filtros:** listagem das partidas finalizadas, com busca pelo nome das equipes e filtro por equipe vencedora.
* **Widget na tela inicial:** convite, em forma de widget, para iniciar um novo jogo.
* **Internacionalização e temas:** suporte completo aos idiomas **Português (PT-BR)** e **Inglês (EN)** e alternância persistente entre **Tema Claro e Escuro**.

<p align="center">
  <img src="capturas/02-funcionalidades.png" alt="Gabarito, carta ampliada, resultado com gráfico e histórico" width="720">
</p>

## Como usar

### Como executar o projeto
1. Clone o repositório:
   ```bash
   git clone https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit.git
   ```
2. Abra a pasta no **Android Studio** e espere a sincronização do Gradle terminar.
3. Rode o app em um emulador ou em um aparelho.
4. É preciso estar conectado à internet ao iniciar uma partida, para baixar as palavras, caso contrário, o jogo não poderá ser iniciado.

### Como jogar
Para jogar, use **um aparelho** que passa entre os jogadores, com pelo menos quatro pessoas divididas em duas equipes (laranja e verde). Cada equipe tem um **mestre**, que conhece o gabarito e dá as dicas, e os demais jogadores, que adivinham.

> **Regras em resumo:** o tabuleiro tem 25 palavras. A equipe que começa precisa encontrar 9 e a outra, 8. O mestre dá uma dica e um número de palpites. A equipe revela as cartas que acha que são dela: as certas dão acerto, e a vez passa ao errar. Revelar o **assassino** (a toca) faz a equipe perder na hora. Vence quem encontrar todas as suas palavras primeiro.

**1. Abrir o app e começar uma partida**

Na tela inicial, toque para criar uma partida.

<p align="center">
    <img src="capturas/03-inicio.png" alt="Widget na tela inicial" width="130">
</p>

**2. Criar as equipes**

Informe o nome de cada equipe e do seu mestre, escolha uma senha dos mestres e o idioma das palavras. Toque em **Sortear palavras e começar**.

<p align="center">
    <img src="capturas/04-criar-equipes.png" alt="Widget na tela inicial" width="130">
</p>

**3. Dica do mestre**

A equipe que começa é sorteada. O mestre da equipe da vez escreve uma dica e escolhe de 1 a 9 palpites. Se quiser, ele consulta o **gabarito**, digitando a senha. Depois toca em **Passar para a equipe**.

<div align="center">
    <table>
    <tr>
        <td><img src="capturas/05-dica.png" alt="Dica do mestre" width="130"></td>
        <td><img src="capturas/06-senha.png" alt="Senha do gabarito" width="130"></td>
        <td><img src="capturas/07-gabarito.png" alt="Gabarito dos mestres" width="130"></td>
    </tr>
    </table>
</div>

**4. Adivinhar**

A equipe toca nas cartas do tabuleiro. Cada carta revelada aparece ampliada na cor do seu papel: laranja ou verde para as equipes, bege para neutra e preta para o assassino. Toque em qualquer lugar para fechar.

<div align="center">
    <table>
    <tr>
        <td><img src="capturas/08-tabuleiro.png" alt="Tabuleiro" width="130"></td>
        <td><img src="capturas/09-carta-ampliada.png" alt="Carta ampliada" width="130"></td>
    </tr>
    </table>
</div>

**5. Passar a vez**

A vez passa sozinha quando a equipe revela uma carta neutra ou do adversário ou usa todos os palpites. Ela também pode encerrar a vez quando quiser, no botão **Encerrar vez**. Em seguida, o mestre da outra equipe dá a nova dica (volta ao passo 3).

**6. Fim da partida e resultado**

A partida termina quando uma equipe encontra todas as suas palavras ou quando alguém acha a toca, ou seja, revela o assassino. A tela de resultado mostra a equipe vencedora, as cartas encontradas por cada uma e o gráfico de acertos por rodada. De lá é possível abrir o histórico, começar uma nova partida e **exportar o PDF** com o resumo do tabuleiro, que pode ser compartilhado.

<div align="center">
<table>
  <tr>
    <td><img src="capturas/10-resultado.jpeg" alt="Resultado da partida" width="130"></td>
    <td><img src="capturas/11-pdf.png" alt="PDF exportado" width="130"></td>
  </tr>
</table>
</div>

**7. Histórico**

As partidas finalizadas ficam salvas. Busque pelo nome das equipes ou filtre pela equipe vencedora.

<p align="center">
    <img src="capturas/12-historico.png" alt="Widget na tela inicial" width="130">
</p>

**8. Tema e idioma**

Em Configurações, alterne entre o tema claro e o escuro e entre português e inglês.

<div align="center">
<table>
  <tr>
    <td><img src="capturas/13-config-claro.png" alt="Configurações no tema claro" width="130"></td>
    <td><img src="capturas/14-config-escuro.png" alt="Configurações no tema escuro" width="130"></td>
  </tr>
</table>
</div>

**9. Widget**

Adicione o widget do RABBIT à tela inicial para iniciar uma nova partida.

<p align="center">
    <img src="capturas/15-widget.png" alt="Widget na tela inicial" width="130">
</p>


## Mapa de Implementação
As tabelas abaixo mapeiam cada requisito do **Núcleo Obrigatório** e os itens selecionados do **Cardápio de Funcionalidades**.

> **Sobre os caminhos:** os pacotes `view`, `data`, `utils`, `export` e `widget` ficam em `app/src/main/java/com/mobile/rabbit/`. Os que começam com `res` ficam em `app/src/main/`.

### 1. Núcleo Obrigatório

| Id | Categoria | Requisito | Arquivo | Permalink |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Estrutura e navegação | Ao menos duas Activities com fluxos distintos | `view/ui/PreparacaoActivity.kt`<br>`view/ui/PartidaActivity.kt` | [PreparacaoActivity](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PreparacaoActivity.kt)<br>[PartidaActivity](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PartidaActivity.kt) |
| 2 | Estrutura e navegação | Ao menos seis telas diferentes | `view/ui/SplashFragment.kt`<br>`view/ui/fragments/InicioFragment.kt`<br>`view/ui/fragments/ConfigFragment.kt`<br>`view/ui/fragments/ComoJogarFragment.kt`<br>`view/ui/fragments/HistoricoFragment.kt`<br>`view/ui/fragments/CriarEquipesFragment.kt`<br>`view/ui/fragments/DicasFragment.kt`<br>`view/ui/fragments/JogoFragment.kt`<br>`view/ui/fragments/GabaritoSenhaFragment.kt`<br>`view/ui/fragments/GabaritoFragment.kt`<br>`view/ui/fragments/ResultadoFragment.kt` | [SplashFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/SplashFragment.kt)<br>[InicioFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/InicioFragment.kt)<br>[ConfigFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ConfigFragment.kt)<br>[ComoJogarFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ComoJogarFragment.kt)<br>[HistoricoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/HistoricoFragment.kt)<br>[CriarEquipesFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/CriarEquipesFragment.kt)<br>[DicasFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/DicasFragment.kt)<br>[JogoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/JogoFragment.kt)<br>[GabaritoSenhaFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/GabaritoSenhaFragment.kt)<br>[GabaritoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/GabaritoFragment.kt)<br>[ResultadoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ResultadoFragment.kt) |
| 3 | Estrutura e navegação | Fragments, Navigation e um grafo por fluxo | `res/navigation/nav_preparacao.xml`<br>`res/navigation/nav_partida.xml`<br>`view/ui/NavegacaoExt.kt` | [nav_preparacao](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/navigation/nav_preparacao.xml)<br>[nav_partida](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/navigation/nav_partida.xml)<br>[NavegacaoExt](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/NavegacaoExt.kt) |
| 4 | Estrutura e navegação | Passagem de dados entre telas (ViewModel compartilhado e extras de Intent) | `view/viewmodel/JogoViewModel.kt`<br>`view/viewmodel/HistoricoViewModel.kt`<br>`view/ui/PartidaActivity.kt`<br>`view/ui/PreparacaoActivity.kt` | [JogoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/JogoViewModel.kt)<br>[HistoricoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/HistoricoViewModel.kt)<br>[PartidaActivity](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PartidaActivity.kt)<br>[PreparacaoActivity](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PreparacaoActivity.kt) 
| 5 | Estrutura e navegação | Ao menos uma RecyclerView | `view/ui/fragments/HistoricoFragment.kt`<br>`view/adapter/HistoricoAdapter.kt`<br>`res/layout/item_partida.xml` | [HistoricoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/HistoricoFragment.kt)<br>[HistoricoAdapter](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/adapter/HistoricoAdapter.kt)<br>[item_partida](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/layout/item_partida.xml) |
| 6 | Arquitetura | MVVM com ViewModel e LiveData | `view/viewmodel/JogoViewModel.kt`<br>`view/viewmodel/HistoricoViewModel.kt` | [JogoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/JogoViewModel.kt)<br>[HistoricoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/HistoricoViewModel.kt) |
| 7 | Arquitetura | Padrão Repository | `data/repository/room/PartidaRepository.kt` | [PartidaRepository](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/repository/room/PartidaRepository.kt) |
| 8 | Arquitetura | Singleton | `data/local/database/AppDatabase.kt` | [AppDatabase](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/local/database/AppDatabase.kt) |
| 9 | Dados | Room e fonte remota (Firebase/Firestore) | `data/local/database/AppDatabase.kt`<br>`data/local/dao/`<br>`data/remote/PalavrasRemoteSource.kt` | [AppDatabase](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/local/database/AppDatabase.kt)<br>[dao/](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/tree/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/local/dao)<br>[PalavrasRemoteSource](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/remote/PalavrasRemoteSource.kt) |
| 10 | Interface e experiência | Estados de carregando, erro e lista vazia | `utils/Resource.kt`<br>`view/ui/fragments/HistoricoFragment.kt`<br>`view/ui/fragments/CriarEquipesFragment.kt` | [Resource](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/utils/Resource.kt)<br>[HistoricoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/HistoricoFragment.kt)<br>[CriarEquipesFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/CriarEquipesFragment.kt) |
| 11 | Interface e experiência | Validação de entradas com mensagens de erro | `view/ui/fragments/CriarEquipesFragment.kt` (`formularioValido`)<br>`view/ui/fragments/DicasFragment.kt`<br>`view/ui/fragments/GabaritoSenhaFragment.kt` | [CriarEquipesFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/CriarEquipesFragment.kt)<br>[DicasFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/DicasFragment.kt)<br>[GabaritoSenhaFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/GabaritoSenhaFragment.kt) |
| 12 | Outros | Uso de `strings.xml` e `colors.xml` | `res/values/strings.xml`<br>`res/values/colors.xml`<br>`res/values-night/colors.xml` | [strings.xml](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values/strings.xml)<br>[colors.xml](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values/colors.xml)<br>[colors.xml (night)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values-night/colors.xml) |
| 13 | Outros | Padrões de nomenclatura (Kotlin e XML) | `view/viewmodel/JogoViewModel.kt`<br>`data/repository/room/PartidaRepository.kt`<br>`res/layout/fragment_historico.xml` | [JogoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/JogoViewModel.kt)<br>[PartidaRepository](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/repository/room/PartidaRepository.kt)<br>[fragment_historico](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/layout/fragment_historico.xml) |
| 14 | Outros | Duas línguas (português e inglês) | `res/values/strings.xml` (pt-BR)<br>`res/values-en/strings.xml` (en)<br>`view/ui/fragments/ConfigFragment.kt` | [strings.xml (pt)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values/strings.xml)<br>[strings.xml (en)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values-en/strings.xml)<br>[ConfigFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ConfigFragment.kt) |

### 2. Cardápio de Funcionalidades (Total: 7 pontos)

| Id | Funcionalidade | Arquivo | Permalink | Pontos |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Widget na tela inicial | `widget/RabbitWidgetProvider.kt`<br>`res/layout/widget_rabbit.xml`<br>`res/xml/widget_rabbit_info.xml`<br>`AndroidManifest.xml` | [RabbitWidgetProvider](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/widget/RabbitWidgetProvider.kt)<br>[widget_rabbit](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/layout/widget_rabbit.xml)<br>[widget_rabbit_info](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/xml/widget_rabbit_info.xml)<br>[AndroidManifest](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/AndroidManifest.xml) | 2 |
| 2 | Compartilhamento via Intent implícito (share sheet) | `view/ui/PdfAcoes.kt` (`compartilharPdf`)<br>`export/ArquivoPdf.kt`<br>`res/xml/file_paths.xml` | [PdfAcoes](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PdfAcoes.kt)<br>[ArquivoPdf](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/export/ArquivoPdf.kt)<br>[file_paths](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/xml/file_paths.xml) | 1 |
| 3 | Gráficos com dados do app | `view/ui/components/GraficoRodadas.kt`<br>`view/ui/fragments/ResultadoFragment.kt` | [GraficoRodadas](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/components/GraficoRodadas.kt)<br>[ResultadoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ResultadoFragment.kt) | 1 |
| 4 | Exportação de dados (PDF) | `export/PdfExporter.kt`<br>`export/DadosPdf.kt`<br>`view/ui/PdfAcoes.kt` (`gravarPdf`) | [PdfExporter](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/export/PdfExporter.kt)<br>[DadosPdf](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/export/DadosPdf.kt)<br>[PdfAcoes](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/PdfAcoes.kt) | 1 |
| 5 | Tema claro e escuro | `view/ui/fragments/ConfigFragment.kt`<br>`utils/Preferencias.kt`<br>`RabbitApplication.kt`<br>`res/values/colors.xml` (dia)<br>`res/values/themes.xml` (dia)<br>`res/values-night/colors.xml` (noite)<br>`res/values-night/themes.xml` (noite) | [ConfigFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/ConfigFragment.kt)<br>[Preferencias](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/utils/Preferencias.kt)<br>[RabbitApplication](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/RabbitApplication.kt)<br>[colors.xml (day)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values/colors.xml)<br>[themes.xml (day)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values/themes.xml)<br>[colors.xml (night)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values-night/colors.xml)<br>[themes.xml (night)](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/res/values-night/themes.xml) | 1 |
| 6 | Busca e filtros em uma RecyclerView | `view/ui/fragments/HistoricoFragment.kt`<br>`view/viewmodel/HistoricoViewModel.kt`<br>`data/local/dao/PartidaDAO.kt` | [HistoricoFragment](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/ui/fragments/HistoricoFragment.kt)<br>[HistoricoViewModel](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/view/viewmodel/HistoricoViewModel.kt)<br>[PartidaDAO](https://github.com/mobile-dev-ufes/2026-2-proj-final-rabbit/blob/e640d22cb42a2cde4cdc8743d4f5018d7f9c867e/app/src/main/java/com/mobile/rabbit/data/local/dao/PartidaDAO.kt) | 1 |
| 7 | **TOTAL** | --- | --- | **7** |
