<p align="center">
  <img src="capturas/00-logo.png" alt="Logotipo do RABBIT: coelho espiando de uma toca, com uma cenoura e uma folha de couve no lugar das orelhas" width="160">
</p>

<h1 align="center">RABBIT</h1>
<p align="center"><b>Siga a dica. Fuja da toca.</b></p>

<p align="center">
  <a href="LINK_DO_VIDEO">▶️ Assista ao vídeo de demonstração</a>
</p>


## Descrição do projeto
O **RABBIT** é um aplicativo Android nativo, desenvolvido em Kotlin como projeto final da disciplina de **Desenvolvimento Mobile (2026/2)** da **Universidade Federal do Espírito Santo (UFES)**. Inspirado no clássico jogo de tabuleiro *Codenames*, o app digitaliza partidas presenciais de dedução e mantém o funcionamento natural do jogo: duas equipes, cada uma com um mestre das dicas, disputam para encontrar primeiro todas as suas palavras, sem esbarrar na carta do assassino, ou melhor, da toca ;)

<!-- 📸 CAPTURA 01 (visão geral): imagem lado a lado com 3 telas do jogo (Dicas, Tabuleiro e Resultado). -->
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

<!-- 📸 CAPTURA 02 (funcionalidades): grade 2x2 com Gabarito, Carta ampliada, Resultado com gráfico e Histórico. -->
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

<!-- 📸 CAPTURA 03: tela Início (PT-BR, tema claro). -->
![Tela inicial](capturas/03-inicio.png)

**2. Criar as equipes**

Informe o nome de cada equipe e do seu mestre, escolha uma senha dos mestres e o idioma das palavras. Toque em **Sortear palavras e começar**.

<!-- 📸 CAPTURA 04: tela Criar equipes preenchida. Opcional: uma segunda captura com erros de validação. -->
![Criar equipes](capturas/04-criar-equipes.png)

**3. Dica do mestre**

A equipe que começa é sorteada. O mestre da equipe da vez escreve uma dica e escolhe de 1 a 9 palpites. Se quiser, ele consulta o **gabarito**, digitando a senha. Depois toca em **Passar para a equipe**.

<table>
  <tr>
    <!-- 📸 CAPTURAS 05, 06 e 07: Dica do mestre (laranja), tela da senha e Gabarito aberto. -->
    <td><img src="capturas/05-dica.png" alt="Dica do mestre" width="220"></td>
    <td><img src="capturas/06-senha.png" alt="Senha do gabarito" width="220"></td>
    <td><img src="capturas/07-gabarito.png" alt="Gabarito dos mestres" width="220"></td>
  </tr>
</table>

**4. Adivinhar**

A equipe toca nas cartas do tabuleiro. Cada carta revelada aparece ampliada na cor do seu papel: laranja ou verde para as equipes, bege para neutra e preta para o assassino. Toque em qualquer lugar para fechar.

<table>
  <tr>
    <!-- 📸 CAPTURAS 08 e 09: tabuleiro em andamento e uma carta ampliada. -->
    <td><img src="capturas/08-tabuleiro.png" alt="Tabuleiro" width="220"></td>
    <td><img src="capturas/09-carta-ampliada.png" alt="Carta ampliada" width="220"></td>
  </tr>
</table>

**5. Passar a vez**

A vez passa sozinha quando a equipe revela uma carta neutra ou do adversário ou usa todos os palpites. Ela também pode encerrar a vez quando quiser, no botão **Encerrar vez**. Em seguida, o mestre da outra equipe dá a nova dica (volta ao passo 3).

**6. Fim da partida e resultado**

A partida termina quando uma equipe encontra todas as suas palavras ou quando alguém acha a toca, ou seja, revela o assassino. A tela de resultado mostra a equipe vencedora, as cartas encontradas por cada uma e o gráfico de acertos por rodada. De lá é possível abrir o histórico, começar uma nova partida e **exportar o PDF** com o resumo do tabuleiro, que pode ser compartilhado.

<table>
  <tr>
    <!-- 📸 CAPTURAS 10 e 11: tela Resultado (de preferência com gráfico de pelo menos 3 rodadas) e a primeira página do PDF exportado. -->
    <td><img src="capturas/10-resultado.png" alt="Resultado da partida" width="220"></td>
    <td><img src="capturas/11-pdf.png" alt="PDF exportado" width="220"></td>
  </tr>
</table>

**7. Histórico**

As partidas finalizadas ficam salvas. Busque pelo nome das equipes ou filtre pela equipe vencedora.

<!-- 📸 CAPTURA 12: Histórico com a busca ou o filtro em uso. -->
![Histórico de partidas](capturas/12-historico.png)

**8. Tema e idioma**

Em Configurações, alterne entre o tema claro e o escuro e entre português e inglês.

<table>
  <tr>
    <!-- 📸 CAPTURAS 13 e 14: Configurações no tema claro e no escuro (a mesma tela, um idioma em cada). -->
    <td><img src="capturas/13-config-claro.png" alt="Configurações no tema claro" width="220"></td>
    <td><img src="capturas/14-config-escuro.png" alt="Configurações no tema escuro" width="220"></td>
  </tr>
</table>

**9. Widget**

Adicione o widget do RABBIT à tela inicial para iniciar uma nova partida.

<!-- 📸 CAPTURA 15: o widget na tela inicial do aparelho. -->
<img src="capturas/15-widget.png" alt="Widget na tela inicial" width="220">


## Mapa de Implementação
As tabela abaixo mapeiam cada requisito do **Núcleo Obrigatório** e os itens selecionados do **Cardápio de Funcionalidades**.

> **Nota:** Gere os permalinks no GitHub (atalho `Y` na página do arquivo) somente após o congelamento do código no último commit de entrega.

### 1. Núcleo Obrigatório
> OBS.: Para reduzir a poluiçào visual gerada pelo tamanho excessivo dos pacotes, eles foram encurtados. Os pacotes pacotes que começam com `res`, eles podem ser encontrados em `app/src/main`. Quanto aos demais (`view`, `data`, `utils`), eles podem ser encontrados em  `app/src/java/com/mobile/rabbit`.

| Id | Categoria | Funcionalidade | Arquivo | Permalink |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Estrutura e navegação | Ao menos duas activitys com fluxos distintos | `view/ui/PreparacaoActivity.kt`<br>`view/ui/PartidaActivity.kt` | --- |
| 2 | Estrutura e navegação | Ao menos seis telas diferentes | `view/ui/fragments/InicioFragment.kt`<br>`view/ui/fragments/CriarEquipesFragment.kt`<br>`view/ui/fragments/DicasFragment.kt`<br>`view/ui/fragments/JogoFragment.kt`<br>`view/ui/fragments/GabaritoFragment.kt`<br>`view/ui/fragments/ResultadoFragment.kt`<br>`view/ui/fragments/HistoricoFragment.kt`<br>`view/ui/fragments/ConfigFragment.kt` | --- |
| 3 | Estrutura e navegação | Utilizar fragments, Navigation e Grafo de Navegação | `res/navigation/nav_preparacao.xml`<br>`res/navigation/nav_partida.xml`<br>`view/ui/PreparacaoActivity.kt` | --- |
| 4 | Estrutura e navegação | Passagem de dados entre telas (bundle, safe args, view model) | `view/ui/NavegacaoExt.kt`<br>`view/viewModel/JogoViewModel.kt` | --- |
| 5 | Estrutura e navegação | Ao menos uma recyclerView | `view/ui/fragments/HistoricoFragment.kt`<br>`view/adapter/HistoricoAdapter.kt` | --- |
| 6 | Arquitetura | Utilizar MVVM, com ViewModel e LiveData | `view/viewModel/JogoViewModel.kt`<br>`view/viewModel/HistoricoViewModel.kt` | --- |
| 7 | Arquitetura | Padrão Repository | `data/repository/PalavraRepository.kt`<br>`data/repository/PartidaRepository.kt` | --- |
| 8 | Arquitetura | Singleton | `data/local/database/AppDatabase.kt`<br>`data/repository/client/ClientRabbitFirestore.kt` | --- |
| 9 | Dados | Usar Room e fonte externa (Firebase) | `data/local/database/AppDatabase.kt`<br>`data/remote/PalavrasRemoteSource.kt`<br>`data/repository/service/PalavraService.kt` | --- |
| 10 | Interface e experiência | Tratar estados da interface (carregando, erro (e.g. no connection), lista vazia) | `utils/Resource.kt`<br>`data/repository/PalavraRepository.kt` | --- |
| 11 | Interface e experiência | Validar entradas com formulários com mensagens de erros | `view/ui/fragments/CriarEquipesFragment.kt`<br>`view/ui/fragments/DicasFragment.kt` | --- |
| 12 | Outros | Usar strings.xml e colors.xml | `res/values/strings.xml`<br>`res/values/colors.xml` | --- |
| 13 | Outros | Seguir padrões de nomeclatura do kotlin | `data/repository/PartidaRepository.kt`<br>`view/viewModel/JogoViewModel.kt` | --- |
| 14 | Outros | Usar duas línguas | `res/values/strings.xml`<br>`res/values-en/strings.xml` | --- |

### 2. Cardápio de Funcionalidades (Total: 7 pontos)
| Id | Funcionalidade | Arquivo | Permalink | Pontos |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Widget na tela inicial| --- | --- | 2 |
| 2 | Compartilhamento via Intent implícito (share sheet, abrir mapa, discar, etc.) | --- | --- | 1 |
| 3 | Gráficos com dados do app | --- | --- | 1 |
| 4 | Exportação de dados (PDF ou CSV) | --- | --- | 1 |
| 5 | Tema claro e escuro  | --- | --- | 1 |
| 6 | Busca e filtros em uma RecyclerView | DUVIDA SE MANTEM | DUVIDA SE MANTEM | 1 |

