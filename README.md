-- adicionar referencia de video
-- adicionar fotos do projeto

# RABBIT
## Descrição do projeto
O **RABBIT** é um aplicativo Android nativo desenvolvido em Kotlin como projeto final da disciplina de **Desenvolvimento Mobile (2026/2)** da **Universidade Federal do Espírito Santo (UFES)**. Inspirado no clássico jogo de tabuleiro *Codenames*, o app digitaliza partidas presenciais de dedução, mantendo o modo natural de funcionamento do jogo, com duas equipes e dois mestres competindo para a vitória!

## Propósito
Facilitar e dinamizar partidas presenciais de jogos de adivinhação em grupo, eliminando a necessidade de transportar cartas físicas, tabuleiros de gabarito ou ampulhetas.

## Público-alvo
Todos os tipos de grupos, com ao menos quatro pessoas, são bem-vindos e aptos a jogar, desde amigos, famílias e até pessoas com ou sem experiência em jogos de tabuleiro. O único requisito é se divertir!

## Funcionalidades
* **Partidas em Duas Equipes:** Cadastro personalizado dos nomes dos times e dos mestres de pista;
* **Tabuleiro Dinâmico de 25 Palavras:** 25 palavras sorteadas aleatóriamente dentre mais de 450 palavras por idioma.
* **Gabarito Protegido por Senha:** Visualização restrita do mapa de cores (Equipe 1, Equipe 2, Neutro e Assassino) bloqueada por senha para impedir que os jogadores vejam as respostas durante a partida.
* **Controle de Rodadas, Dicas e Retomada:** Registro da dicas utilizadas pelo mestre, limite de palpites por turno, contagem automática de acertos e retomada automática caso o aplicativo seja fechado no meio do jogo.
* **Resultados, Gráfico e Exportação em PDF:** Exibição da equipe vencedora ao final da partida com gráfico de acertos por rodada, além de geração e compartilhamento do resumo do tabuleiro em PDF.
* **Histórico com Busca e Filtros:** Listagem das partidas finalizadas com filtro por equipe vencedora e busca pelo nome das equipes participantes.
* **Widget na Tela Inicial:** Acompanhamento rápido do resultado da última partida diretamente na tela inicial do smartphone.
* **Internacionalização e Temas:** Suporte completo aos idiomas **Português (PT-BR)** e **Inglês (EN)** e alternância persistente entre **Tema Claro e Escuro**.

## Como Usar
TO DO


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

