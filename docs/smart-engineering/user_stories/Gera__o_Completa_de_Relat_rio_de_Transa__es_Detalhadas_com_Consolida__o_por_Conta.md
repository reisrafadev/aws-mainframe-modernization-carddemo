# Geração Completa de Relatório de Transações Detalhadas com Consolidação por Conta

## História de Usuário
Como um analista de processamento de transações, eu quero gerar um relatório detalhado de transações de cartão de crédito filtradas por intervalo de datas, consolidadas por conta e página, com totalizações hierárquicas, para que eu possa analisar o volume e valor de transações processadas em um período específico e identificar padrões de uso por cliente.


## Critérios de Aceitação

1. DADO que o arquivo de parâmetros de data (DATE-PARMS-FILE) contém datas válidas em formato YYYYMMDD QUANDO o programa inicia o processamento ENTÃO as datas são lidas com sucesso e exibidas no console para confirmação, ou uma mensagem de erro 'ERROR READING DATEPARM FILE' é exibida e o programa aborta se o status do arquivo não for '00' ou '10'

2. DADO que o arquivo de transações (TRANSACT-FILE) está disponível em formato VSAM/KSDS QUANDO o programa executa leitura sequencial ENTÃO cada registro é lido contendo FD-TRANS-DATA (304 bytes), FD-TRAN-PROC-TS (26 caracteres), e o programa continua até EOF ou erro crítico, exibindo 'ERROR READING TRANSACTION FILE' se status diferente de '00' ou '10'

3. DADO que transações foram lidas do arquivo QUANDO o programa aplica filtro de intervalo de datas ENTÃO apenas transações com TRAN-PROC-TS (1:10) >= WS-START-DATE AND <= WS-END-DATE são processadas, e transações fora do intervalo são descartadas sem gerar erros

4. DADO que uma transação filtrada contém TRAN-CARD-NUM QUANDO o programa executa consulta aleatória no arquivo XREF-FILE ENTÃO o programa recupera FD-XREF-DATA contendo XREF-ACCT-ID, ou exibe 'INVALID CARD NUMBER' seguido do número do cartão, define IO-STATUS como 23 e aborta se a chave não for encontrada

5. DADO que uma transação contém TRAN-TYPE-CD QUANDO o programa executa consulta aleatória no arquivo TRANTYPE-FILE ENTÃO o programa recupera FD-TRAN-DATA contendo TRAN-TYPE-DESC, ou exibe 'INVALID TRANSACTION TYPE' seguido do código, define IO-STATUS como 23 e aborta se a chave não for encontrada

6. DADO que uma transação contém TRAN-TYPE-CD e TRAN-CAT-CD QUANDO o programa executa consulta aleatória no arquivo TRANCATG-FILE com chave composta ENTÃO o programa recupera FD-TRAN-CAT-DATA contendo TRAN-CAT-TYPE-DESC, ou exibe 'INVALID TRAN CATG KEY' seguida da chave, define IO-STATUS como 23 e aborta se a chave composta não for encontrada

7. DADO que WS-CURR-CARD-NUM armazena o número do cartão anterior QUANDO o programa compara com TRAN-CARD-NUM da transação atual ENTÃO se forem diferentes e WS-FIRST-TIME = 'N', o programa executa 1120-WRITE-ACCOUNT-TOTALS para escrever totais da conta anterior, depois atualiza WS-CURR-CARD-NUM com o novo valor

8. DADO que uma transação é processada QUANDO o programa acumula valores em WS-PAGE-TOTAL ENTÃO ADD TRAN-AMT TO WS-PAGE-TOTAL é executado, e quando FUNCTION MOD(WS-LINE-COUNTER, WS-PAGE-SIZE) = 0, o programa escreve totais de página, reseta WS-PAGE-TOTAL para 0 e inicia nova página

9. DADO que uma transação é processada QUANDO o programa acumula valores em WS-ACCOUNT-TOTAL ENTÃO ADD TRAN-AMT TO WS-ACCOUNT-TOTAL é executado, e quando mudança de cartão é detectada, o programa escreve WS-ACCOUNT-TOTAL via 1120-WRITE-ACCOUNT-TOTALS, reseta para 0 e adiciona ao WS-GRAND-TOTAL

10. DADO que cada página é finalizada QUANDO o programa acumula totais gerais ENTÃO ADD WS-PAGE-TOTAL TO WS-GRAND-TOTAL é executado, e ao final do processamento, WS-GRAND-TOTAL é escrito via 1110-WRITE-GRAND-TOTALS representando o valor consolidado de todas as transações

11. DADO que o processamento inicia QUANDO o programa formata e escreve cabeçalhos do relatório ENTÃO sequencialmente escreve REPORT-NAME-HEADER, WS-BLANK-LINE, TRANSACTION-HEADER-1, TRANSACTION-HEADER-2, incrementando WS-LINE-COUNTER em 1 para cada linha, e repete quando nova página é iniciada

12. DADO que uma transação foi validada e consultada QUANDO o programa formata linha de detalhe ENTÃO TRANSACTION-DETAIL-REPORT é populado com TRAN-REPORT-TRANS-ID, TRAN-REPORT-ACCOUNT-ID, TRAN-REPORT-TYPE-CD, TRAN-REPORT-TYPE-DESC, TRAN-REPORT-CAT-CD, TRAN-REPORT-CAT-DESC, TRAN-REPORT-SOURCE, TRAN-REPORT-AMT, movido para FD-REPTFILE-REC (133 caracteres) e escrito no arquivo de relatório

13. DADO que WS-PAGE-TOTAL foi acumulado QUANDO o programa escreve totais de página ENTÃO WS-PAGE-TOTAL é movido para REPT-PAGE-TOTAL, REPORT-PAGE-TOTALS é escrito, WS-PAGE-TOTAL é adicionado a WS-GRAND-TOTAL, resetado para 0, e linha em branco é escrita para separação visual

14. DADO que mudança de cartão foi detectada QUANDO o programa escreve totais de conta ENTÃO WS-ACCOUNT-TOTAL é movido para REPT-ACCOUNT-TOTAL, REPORT-ACCOUNT-TOTALS é escrito, WS-ACCOUNT-TOTAL é resetado para 0, e linha em branco é escrita para separação visual

15. DADO que o processamento foi finalizado QUANDO o programa escreve totais gerais ENTÃO WS-GRAND-TOTAL é movido para REPT-GRAND-TOTAL, REPORT-GRAND-TOTALS é escrito contendo a soma de todas as transações no intervalo de datas especificado

16. DADO que o programa inicia QUANDO todos os arquivos são abertos ENTÃO sequencialmente abre TRANSACT-FILE (INPUT), REPORT-FILE (OUTPUT), XREF-FILE (INPUT), TRANTYPE-FILE (INPUT), TRANCATG-FILE (INPUT), DATE-PARMS-FILE (INPUT), com status '00' resultando em APPL-RESULT = 0, ou mensagem de erro específica exibida e programa abortado se status diferente de '00'

17. DADO que o processamento foi concluído QUANDO todos os arquivos são fechados ENTÃO sequencialmente fecha TRANSACT-FILE, REPORT-FILE, XREF-FILE, TRANTYPE-FILE, TRANCATG-FILE, DATE-PARMS-FILE, com status '00' resultando em APPL-RESULT = 0, ou mensagem de erro específica exibida se status diferente de '00'

18. DADO que o programa processa múltiplas páginas QUANDO WS-LINE-COUNTER atinge múltiplo de WS-PAGE-SIZE (padrão 20 linhas) ENTÃO cabeçalhos são reescritos para a nova página, totais da página anterior são escritos, e WS-PAGE-TOTAL é resetado para iniciar acumulação da nova página

19. DADO que transações de múltiplas contas são processadas QUANDO cada conta é finalizada ENTÃO totais da conta são escritos, WS-ACCOUNT-TOTAL é resetado, e o programa continua processando a próxima conta sem interrupção

20. DADO que o intervalo de datas é especificado QUANDO o programa filtra transações ENTÃO apenas transações com data de processamento dentro do intervalo [WS-START-DATE, WS-END-DATE] são incluídas no relatório, reduzindo volume de dados processados e garantindo relevância dos dados

21. DADO que todas as consultas de referência cruzada foram bem-sucedidas QUANDO o programa formata linha de detalhe ENTÃO todos os campos de saída contêm dados válidos (ID da transação, ID da conta, código e descrição de tipo, código e descrição de categoria, origem, valor), e a linha é escrita no arquivo de relatório

22. DADO que o programa inicia com WS-FIRST-TIME = 'Y' QUANDO a primeira transação é processada ENTÃO nenhum total anterior é escrito, WS-FIRST-TIME é definido como 'N', e WS-CURR-CARD-NUM é inicializado com SPACES

23. DADO que o programa processa transações QUANDO END-OF-FILE é detectado (status '10' do arquivo) ENTÃO o loop de processamento é encerrado, totais finais são escritos, e o programa executa rotina de fechamento de arquivos

24. DADO que valores de transação são acumulados QUANDO WS-PAGE-TOTAL ou WS-ACCOUNT-TOTAL atingem limite de overflow ENTÃO o programa continua acumulando sem truncamento, mantendo precisão de até 2 casas decimais (formato S9(09)V99)

25. DADO que múltiplas transações do mesmo cartão são processadas QUANDO o programa detecta mudança de cartão ENTÃO todos os totais da conta anterior são consolidados, escritos no relatório, e o programa inicia novo contexto de conta sem perder dados
 
 


## Cenários de Teste

1. Verificar que o programa lê arquivo de parâmetros de data com sucesso quando arquivo contém datas válidas em formato YYYYMMDD separadas por delimitador

2. Confirmar que o programa aborta com mensagem 'ERROR READING DATEPARM FILE' quando status do arquivo de parâmetros é diferente de '00' e '10'

3. Validar que o programa lê sequencialmente arquivo TRANSACT-FILE em formato VSAM/KSDS e continua até EOF ou erro crítico

4. Verificar que o programa exibe 'ERROR READING TRANSACTION FILE' e aborta quando status de leitura é diferente de '00' e '10'

5. Confirmar que transações com data de processamento fora do intervalo [WS-START-DATE, WS-END-DATE] são descartadas sem gerar erros

6. Validar que transações com data de processamento dentro do intervalo especificado são incluídas no relatório

7. Verificar que o programa executa consulta aleatória no XREF-FILE e recupera XREF-ACCT-ID para cada TRAN-CARD-NUM

8. Confirmar que o programa exibe 'INVALID CARD NUMBER' e aborta quando número do cartão não é encontrado no XREF-FILE

9. Validar que o programa executa consulta aleatória no TRANTYPE-FILE e recupera TRAN-TYPE-DESC para cada TRAN-TYPE-CD

10. Verificar que o programa exibe 'INVALID TRANSACTION TYPE' e aborta quando código de tipo não é encontrado no TRANTYPE-FILE

11. Confirmar que o programa executa consulta aleatória no TRANCATG-FILE com chave composta (TRAN-TYPE-CD + TRAN-CAT-CD) e recupera TRAN-CAT-TYPE-DESC

12. Validar que o programa exibe 'INVALID TRAN CATG KEY' e aborta quando chave composta não é encontrada no TRANCATG-FILE

13. Verificar que o programa detecta mudança de cartão comparando WS-CURR-CARD-NUM com TRAN-CARD-NUM

14. Confirmar que o programa escreve totais de conta anterior quando mudança de cartão é detectada e WS-FIRST-TIME = 'N'

15. Validar que WS-CURR-CARD-NUM é atualizado com novo número de cartão após escrita de totais

16. Verificar que WS-PAGE-TOTAL acumula corretamente valores de transações (ADD TRAN-AMT TO WS-PAGE-TOTAL)

17. Confirmar que o programa detecta quando página está cheia (FUNCTION MOD(WS-LINE-COUNTER, WS-PAGE-SIZE) = 0)

18. Validar que totais de página são escritos quando página está cheia

19. Verificar que WS-PAGE-TOTAL é resetado para 0 após escrita de totais de página

20. Confirmar que WS-ACCOUNT-TOTAL acumula corretamente valores de transações (ADD TRAN-AMT TO WS-ACCOUNT-TOTAL)

21. Validar que WS-ACCOUNT-TOTAL é resetado para 0 após escrita de totais de conta

22. Verificar que WS-GRAND-TOTAL acumula corretamente totais de página (ADD WS-PAGE-TOTAL TO WS-GRAND-TOTAL)

23. Confirmar que WS-GRAND-TOTAL é escrito ao final do processamento representando soma de todas as transações

24. Validar que cabeçalhos do relatório são escritos na primeira execução (WS-FIRST-TIME = 'Y')

25. Verificar que cabeçalhos do relatório são reescritos quando nova página é iniciada

26. Confirmar que linha de detalhe de transação contém todos os campos obrigatórios (ID, conta, tipo, descrição, categoria, descrição de categoria, origem, valor)

27. Validar que linha de detalhe é formatada com 133 caracteres e escrita no arquivo de relatório

28. Verificar que totais de página são formatados corretamente com valor acumulado

29. Confirmar que totais de conta são formatados corretamente com valor acumulado

30. Validar que totais gerais são formatados corretamente com soma de todas as transações

31. Verificar que todos os arquivos são abertos com sucesso no início do programa

32. Confirmar que mensagem de erro específica é exibida se falha na abertura de qualquer arquivo

33. Validar que todos os arquivos são fechados com sucesso ao final do programa

34. Verificar que mensagem de erro específica é exibida se falha no fechamento de qualquer arquivo

35. Confirmar que WS-LINE-COUNTER é incrementado em 1 para cada linha escrita (cabeçalho, detalhe, total)

36. Validar que WS-LINE-COUNTER é utilizado para detectar quando página está cheia

37. Verificar que programa processa corretamente intervalo de datas com exemplo: WS-START-DATE = '2025-01-01', WS-END-DATE = '2025-01-31' inclui apenas transações de janeiro de 2025

38. Confirmar que programa processa corretamente múltiplas contas com consolidação de totais por conta

39. Validar que programa processa corretamente múltiplas páginas com consolidação de totais por página

40. Verificar que programa processa corretamente transações com valores em centavos (exemplo: R$ 150,50 = 15050)

41. Confirmar que programa processa corretamente transações com valores negativos (débitos)

42. Validar que programa processa corretamente transações com valores zero

43. Verificar que programa processa corretamente arquivo vazio (nenhuma transação no intervalo de datas)

44. Confirmar que programa processa corretamente arquivo com uma única transação

45. Validar que programa processa corretamente arquivo com múltiplas transações de um único cartão

46. Verificar que programa processa corretamente arquivo com múltiplas transações de múltiplos cartões

47. Confirmar que programa processa corretamente arquivo com transações em ordem aleatória (não ordenadas por cartão)

48. Validar que programa processa corretamente arquivo com transações duplicadas (mesmo ID de transação)

49. Verificar que programa processa corretamente arquivo com transações com datas fora do intervalo especificado

50. Confirmar que programa processa corretamente arquivo com transações com tipos de transação inválidos

51. Validar que programa processa corretamente arquivo com transações com categorias de transação inválidas

52. Verificar que programa processa corretamente arquivo com transações com números de cartão inválidos

53. Confirmar que relatório final contém cabeçalhos, detalhes de transações, totais de página, totais de conta e totais gerais

54. Validar que relatório final está formatado corretamente com 133 caracteres por linha

55. Verificar que relatório final contém datas de início e fim no cabeçalho

56. Confirmar que relatório final contém totalizações hierárquicas (página, conta, geral)

57. Validar que programa mantém precisão de cálculos com até 2 casas decimais

58. Verificar que programa não trunca valores durante acumulação

59. Confirmar que programa processa corretamente intervalo de datas que abrange múltiplos meses

60. Validar que programa processa corretamente intervalo de datas que abrange um único dia

61. Verificar que programa processa corretamente intervalo de datas que abrange um ano inteiro

62. Confirmar que programa exibe mensagens de erro específicas para cada tipo de falha

63. Validar que programa aborta com código de retorno apropriado em caso de erro crítico

64. Verificar que programa continua processamento em caso de erro não-crítico (transação rejeitada)

65. Confirmar que programa libera recursos adequadamente ao abortar

66. Validar que programa não deixa arquivos abertos ao abortar
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Processamento"] -->|Inicia Processamento| B["Sistema de Geração de Relatório"]
    
    B -->|Lê Parâmetros| C["Arquivo de Parâmetros de Data<br/>DATE-PARMS-FILE"]
    C -->|Valida Datas| D["Validador de Datas<br/>WS-START-DATE / WS-END-DATE"]
    
    D -->|Datas Válidas| E["Motor de Processamento<br/>de Transações"]
    D -->|Erro| Z1["Aborta com Erro<br/>ERROR READING DATEPARM FILE"]
    
    E -->|Lê Sequencialmente| F["Arquivo de Transações<br/>TRANSACT-FILE<br/>VSAM/KSDS"]
    F -->|Erro| Z2["Aborta com Erro<br/>ERROR READING TRANSACTION FILE"]
    
    E -->|Filtra por Intervalo| G["Filtro de Datas<br/>TRAN-PROC-TS"]
    G -->|Dentro do Intervalo| H["Processador de Validação<br/>e Enriquecimento"]
    G -->|Fora do Intervalo| G
    
    H -->|Consulta Cartão| I["Arquivo de Referência Cruzada<br/>XREF-FILE"]
    I -->|Encontrado| H
    I -->|Não Encontrado| Z3["Aborta com Erro<br/>INVALID CARD NUMBER"]
    
    H -->|Consulta Tipo| J["Arquivo de Tipos<br/>TRANTYPE-FILE"]
    J -->|Encontrado| H
    J -->|Não Encontrado| Z4["Aborta com Erro<br/>INVALID TRANSACTION TYPE"]
    
    H -->|Consulta Categoria| K["Arquivo de Categorias<br/>TRANCATG-FILE"]
    K -->|Encontrado| H
    K -->|Não Encontrado| Z5["Aborta com Erro<br/>INVALID TRAN CATG KEY"]
    
    H -->|Transação Validada| L["Acumulador de Totais<br/>Hierárquico"]
    
    L -->|Acumula| M["Total de Página<br/>WS-PAGE-TOTAL"]
    L -->|Acumula| N["Total de Conta<br/>WS-ACCOUNT-TOTAL"]
    L -->|Acumula| O["Total Geral<br/>WS-GRAND-TOTAL"]
    
    M -->|Página Cheia| P["Formatador de Relatório"]
    N -->|Mudança de Cartão| P
    O -->|Fim de Processamento| P
    
    P -->|Escreve Cabeçalhos| Q["Arquivo de Relatório<br/>REPORT-FILE"]
    P -->|Escreve Detalhes| Q
    P -->|Escreve Totais Página| Q
    P -->|Escreve Totais Conta| Q
    P -->|Escreve Totais Gerais| Q
    
    F -->|EOF Detectado| R["Finalizador de Processamento"]
    R -->|Escreve Totais Finais| Q
    R -->|Fecha Arquivos| S["Gerenciador de Recursos"]
    
    S -->|Sucesso| T["Relatório Consolidado<br/>com Totalizações Hierárquicas"]
    S -->|Erro| Z6["Aborta com Erro<br/>Fechamento de Arquivo"]
    
    T -->|Entrega| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style E fill:#fff3e0
    style L fill:#f3e5f5
    style P fill:#f3e5f5
    style Q fill:#e8f5e9
    style T fill:#e8f5e9
    style Z1 fill:#ffebee
    style Z2 fill:#ffebee
    style Z3 fill:#ffebee
    style Z4 fill:#ffebee
    style Z5 fill:#ffebee
    style Z6 fill:#ffebee
```
 


## Subtarefas

### Leitura e Validação de Parâmetros de Data

Esta subtarefa é responsável por ler o arquivo de parâmetros de data (DATE-PARMS-FILE) que contém as datas de início e fim para filtrar as transações a serem incluídas no relatório. O programa lê um registro contendo WS-START-DATE (data inicial em formato YYYYMMDD) e WS-END-DATE (data final em formato YYYYMMDD), separadas por um delimitador. A validação verifica se o status do arquivo é '00' (sucesso), '10' (fim de arquivo) ou outro código de erro. Em caso de sucesso, as datas são exibidas no console para confirmação. Se ocorrer erro na leitura (status diferente de '00' e '10'), o programa exibe a mensagem 'ERROR READING DATEPARM FILE' e aborta a execução. O tratamento de fim de arquivo (status '10') define END-OF-FILE como 'Y', encerrando o processamento. Dependências: arquivo DATE-PARMS-FILE deve estar disponível e acessível; o programa depende das datas para filtrar transações no intervalo especificado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Leitura Sequencial de Transações

Esta subtarefa implementa a leitura sequencial do arquivo de transações (TRANSACT-FILE) em formato VSAM/KSDS. Cada registro lido contém FD-TRANS-DATA (304 bytes de dados de transação), FD-TRAN-PROC-TS (timestamp de processamento com 26 caracteres) e preenchimento. O programa avalia o status do arquivo: '00' indica sucesso (APPL-RESULT = 0), '10' indica fim de arquivo (APPL-RESULT = 16), e outros códigos indicam erro (APPL-RESULT = 12). Quando fim de arquivo é detectado, END-OF-FILE é definido como 'Y' e o loop de processamento é encerrado. Em caso de erro, o programa exibe 'ERROR READING TRANSACTION FILE', converte o status do arquivo para IO-STATUS e aborta. A leitura continua até que todas as transações sejam processadas ou um erro crítico ocorra. Dependências: arquivo TRANSACT-FILE deve estar aberto e acessível; o programa depende da estrutura correta dos registros de transação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Filtragem de Transações por Intervalo de Data

Esta subtarefa filtra as transações lidas com base no intervalo de datas especificado nos parâmetros. Para cada transação lida, o programa extrai TRAN-PROC-TS (1:10), que representa a data de processamento em formato YYYYMMDD, e compara com WS-START-DATE e WS-END-DATE. A lógica de filtro é: IF TRAN-PROC-TS (1:10) >= WS-START-DATE AND TRAN-PROC-TS (1:10) <= WS-END-DATE, a transação é processada; caso contrário, é ignorada. Por exemplo, se WS-START-DATE = '2025-01-01' e WS-END-DATE = '2025-01-31', apenas transações com datas entre 01/01/2025 e 31/01/2025 são incluídas no relatório. Transações fora deste intervalo são descartadas sem gerar erros. Esta filtragem reduz o volume de dados processados e garante que apenas transações relevantes sejam incluídas no relatório. Dependências: WS-START-DATE e WS-END-DATE devem ser definidos corretamente pela leitura de parâmetros; TRAN-PROC-TS deve estar em formato de data válido.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Consulta de Referência Cruzada de Cartão

Esta subtarefa realiza uma consulta aleatória (RANDOM ACCESS) no arquivo de referência cruzada de cartões (XREF-FILE) para obter informações da conta associada ao cartão. O programa move TRAN-CARD-NUM (número do cartão de 16 dígitos) para FD-XREF-CARD-NUM, que é a chave de acesso do arquivo indexado. A leitura retorna FD-CARDXREF-REC contendo FD-XREF-CARD-NUM (chave) e FD-XREF-DATA (34 bytes de dados da referência cruzada, incluindo XREF-ACCT-ID - ID da conta). Se a chave não for encontrada (INVALID KEY), o programa exibe 'INVALID CARD NUMBER' seguido do número do cartão, define IO-STATUS como 23 e aborta. Esta consulta é essencial para mapear cada transação ao seu número de conta correspondente. Exemplo: cartão '4532123456789012' é consultado e retorna ID da conta '00012345'. Dependências: arquivo XREF-FILE deve estar aberto e indexado corretamente; TRAN-CARD-NUM deve ser um número de cartão válido existente no arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Consulta de Tipo de Transação

Esta subtarefa realiza uma consulta aleatória no arquivo de tipos de transação (TRANTYPE-FILE) para obter a descrição do tipo de transação. O programa move TRAN-TYPE-CD (código de tipo de transação com 2 dígitos, ex: '01', '02') para FD-TRAN-TYPE, que é a chave de acesso do arquivo indexado. A leitura retorna FD-TRANTYPE-REC contendo FD-TRAN-TYPE (chave) e FD-TRAN-DATA (58 bytes incluindo TRAN-TYPE-DESC - descrição do tipo). Se a chave não for encontrada (INVALID KEY), o programa exibe 'INVALID TRANSACTION TYPE' seguido do código, define IO-STATUS como 23 e aborta. Exemplo: código '01' retorna descrição 'COMPRA' ou 'PURCHASE'. Esta consulta enriquece o relatório com descrições legíveis dos tipos de transação. Dependências: arquivo TRANTYPE-FILE deve estar aberto e indexado corretamente; TRAN-TYPE-CD deve ser um código válido existente no arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Consulta de Categoria de Transação

Esta subtarefa realiza uma consulta aleatória no arquivo de categorias de transação (TRANCATG-FILE) para obter a descrição da categoria. O programa constrói uma chave composta FD-TRAN-CAT-KEY contendo FD-TRAN-TYPE-CD (código de tipo com 2 dígitos) e FD-TRAN-CAT-CD (código de categoria com 4 dígitos numéricos). Exemplo de chave: '01' + '0001' = '010001'. A leitura retorna FD-TRAN-CAT-RECORD contendo a chave e FD-TRAN-CAT-DATA (54 bytes incluindo TRAN-CAT-TYPE-DESC - descrição da categoria). Se a chave composta não for encontrada (INVALID KEY), o programa exibe 'INVALID TRAN CATG KEY' seguida da chave, define IO-STATUS como 23 e aborta. Exemplo: chave '010001' retorna descrição 'COMPRA EM LOJA' ou 'RETAIL PURCHASE'. Esta consulta fornece categorização detalhada das transações para análise. Dependências: arquivo TRANCATG-FILE deve estar aberto e indexado corretamente com chave composta; TRAN-TYPE-CD e TRAN-CAT-CD devem ser válidos e existentes no arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Detecção de Mudança de Cartão

Esta subtarefa detecta quando o número do cartão muda entre transações consecutivas para gerar totalizações por conta. O programa compara WS-CURR-CARD-NUM (número do cartão atual armazenado) com TRAN-CARD-NUM (número do cartão da transação lida). Se forem diferentes (WS-CURR-CARD-NUM NOT= TRAN-CARD-NUM), indica que uma nova conta está sendo processada. Quando uma mudança é detectada e WS-FIRST-TIME = 'N' (não é a primeira transação), o programa executa 1120-WRITE-ACCOUNT-TOTALS para escrever os totais da conta anterior. Em seguida, WS-CURR-CARD-NUM é atualizado com o novo TRAN-CARD-NUM. Na primeira execução (WS-FIRST-TIME = 'Y'), nenhum total anterior é escrito. Exemplo: ao processar transações do cartão '4532111111111111', quando encontra transação do cartão '4532222222222222', detecta a mudança e escreve os totais do primeiro cartão. Esta lógica agrupa transações por cartão/conta no relatório. Dependências: WS-CURR-CARD-NUM deve ser inicializado com SPACES; TRAN-CARD-NUM deve estar disponível em cada registro de transação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Acumulação de Totais por Página

Esta subtarefa acumula os valores das transações em WS-PAGE-TOTAL para gerar totalizações por página. Para cada transação processada, o programa executa: ADD TRAN-AMT TO WS-PAGE-TOTAL. TRAN-AMT é um valor numérico com sinal (S9(09)V99) representando o valor da transação em centavos. Exemplo: transação de R$ 150,50 é armazenada como 15050 (150.50 em formato numérico). Se três transações de R$ 100,00, R$ 50,00 e R$ 75,50 são processadas, WS-PAGE-TOTAL acumula: 10000 + 5000 + 7550 = 22550 (R$ 225,50). O programa verifica se WS-LINE-COUNTER atingiu WS-PAGE-SIZE (20 linhas por página) usando FUNCTION MOD(WS-LINE-COUNTER, WS-PAGE-SIZE) = 0. Quando uma página está cheia, o programa escreve os totais da página, reseta WS-PAGE-TOTAL para 0, e inicia uma nova página. Dependências: TRAN-AMT deve estar em formato numérico válido; WS-PAGE-SIZE deve ser configurado corretamente (padrão 20 linhas).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Acumulação de Totais por Conta

Esta subtarefa acumula os valores das transações em WS-ACCOUNT-TOTAL para gerar totalizações por conta/cartão. Para cada transação processada, o programa executa: ADD TRAN-AMT TO WS-ACCOUNT-TOTAL. WS-ACCOUNT-TOTAL é um valor numérico com sinal (S9(09)V99) que acumula todas as transações de um cartão específico. Exemplo: se um cartão tem 5 transações de R$ 100,00 cada, WS-ACCOUNT-TOTAL acumula 10000 + 10000 + 10000 + 10000 + 10000 = 50000 (R$ 500,00). Quando uma mudança de cartão é detectada (WS-CURR-CARD-NUM NOT= TRAN-CARD-NUM), o programa escreve WS-ACCOUNT-TOTAL no relatório via 1120-WRITE-ACCOUNT-TOTALS e reseta WS-ACCOUNT-TOTAL para 0. O total da conta é também adicionado ao WS-GRAND-TOTAL. Exemplo: conta 1 com total R$ 500,00 + conta 2 com total R$ 750,00 = WS-GRAND-TOTAL R$ 1.250,00. Dependências: TRAN-AMT deve estar em formato numérico válido; detecção de mudança de cartão deve funcionar corretamente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Acumulação de Totais Gerais

Esta subtarefa acumula os totais de todas as páginas em WS-GRAND-TOTAL para gerar o total geral do relatório. Quando cada página é finalizada, o programa executa: ADD WS-PAGE-TOTAL TO WS-GRAND-TOTAL. WS-GRAND-TOTAL é um valor numérico com sinal (S9(09)V99) que acumula todos os totais de página. Exemplo: página 1 com total R$ 225,50 (22550), página 2 com total R$ 300,00 (30000), página 3 com total R$ 150,00 (15000) resulta em WS-GRAND-TOTAL = 22550 + 30000 + 15000 = 67550 (R$ 675,50). O WS-GRAND-TOTAL é escrito no final do relatório via 1110-WRITE-GRAND-TOTALS. Este total representa o valor consolidado de todas as transações no intervalo de datas especificado. Dependências: WS-PAGE-TOTAL deve ser acumulado corretamente; cada página deve ser finalizada antes de adicionar ao total geral.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Formatação e Escrita de Cabeçalhos do Relatório

Esta subtarefa formata e escreve os cabeçalhos do relatório no arquivo de saída. O programa executa 1120-WRITE-HEADERS que escreve sequencialmente: (1) REPORT-NAME-HEADER (cabeçalho com nome do relatório), (2) WS-BLANK-LINE (linha em branco para espaçamento), (3) TRANSACTION-HEADER-1 (primeira linha de cabeçalho com títulos das colunas), (4) TRANSACTION-HEADER-2 (segunda linha de cabeçalho com separadores). Cada linha escrita incrementa WS-LINE-COUNTER em 1. Os cabeçalhos são escritos na primeira execução (WS-FIRST-TIME = 'Y') e sempre que uma nova página é iniciada (quando WS-LINE-COUNTER atinge múltiplo de WS-PAGE-SIZE). As datas de início e fim são movidas para REPT-START-DATE e REPT-END-DATE nos cabeçalhos. Exemplo de cabeçalho: 'TRANSACTION DETAIL REPORT - From 2025-01-01 to 2025-01-31' seguido de linha em branco e colunas como 'TRANS ID | ACCOUNT ID | TYPE | DESCRIPTION | AMOUNT'. Dependências: REPORT-NAME-HEADER, TRANSACTION-HEADER-1, TRANSACTION-HEADER-2 devem estar definidos; WS-START-DATE e WS-END-DATE devem estar disponíveis.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Formatação e Escrita de Linhas de Detalhe de Transação

Esta subtarefa formata e escreve as linhas de detalhe de cada transação no relatório. O programa inicializa TRANSACTION-DETAIL-REPORT e popula seus campos com dados da transação: TRAN-REPORT-TRANS-ID (ID da transação de TRAN-ID), TRAN-REPORT-ACCOUNT-ID (ID da conta de XREF-ACCT-ID obtido da consulta de referência cruzada), TRAN-REPORT-TYPE-CD (código de tipo de TRAN-TYPE-CD), TRAN-REPORT-TYPE-DESC (descrição de tipo de TRAN-TYPE-DESC obtida da consulta de tipo), TRAN-REPORT-CAT-CD (código de categoria de TRAN-CAT-CD), TRAN-REPORT-CAT-DESC (descrição de categoria de TRAN-CAT-TYPE-DESC obtida da consulta de categoria), TRAN-REPORT-SOURCE (origem da transação de TRAN-SOURCE), TRAN-REPORT-AMT (valor da transação de TRAN-AMT). Exemplo de linha: 'TRN000001 | 00012345 | 01 | COMPRA | 0001 | COMPRA EM LOJA | ATM | 150.50'. A linha é movida para FD-REPTFILE-REC (133 caracteres) e escrita no arquivo de relatório. WS-LINE-COUNTER é incrementado em 1. Dependências: todos os dados de transação e consultas devem estar disponíveis; TRANSACTION-DETAIL-REPORT deve estar definido com formato correto.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Escrita de Totais de Página

Esta subtarefa escreve os totais de página no relatório quando uma página está cheia. O programa move WS-PAGE-TOTAL para REPT-PAGE-TOTAL, move REPORT-PAGE-TOTALS para FD-REPTFILE-REC e escreve o registro. Exemplo: se WS-PAGE-TOTAL = 22550 (R$ 225,50), a linha escrita é 'PAGE TOTAL: 225.50'. Em seguida, WS-PAGE-TOTAL é adicionado a WS-GRAND-TOTAL (ADD WS-PAGE-TOTAL TO WS-GRAND-TOTAL), WS-PAGE-TOTAL é resetado para 0, e WS-LINE-COUNTER é incrementado. Uma linha em branco (TRANSACTION-HEADER-2) é escrita para separação visual, e WS-LINE-COUNTER é incrementado novamente. Dependências: WS-PAGE-TOTAL deve estar acumulado corretamente; REPORT-PAGE-TOTALS deve estar definido com formato correto; WS-GRAND-TOTAL deve estar disponível para acumulação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Escrita de Totais de Conta

Esta subtarefa escreve os totais de conta no relatório quando uma mudança de cartão é detectada. O programa move WS-ACCOUNT-TOTAL para REPT-ACCOUNT-TOTAL, move REPORT-ACCOUNT-TOTALS para FD-REPTFILE-REC e escreve o registro. Exemplo: se WS-ACCOUNT-TOTAL = 50000 (R$ 500,00), a linha escrita é 'ACCOUNT TOTAL: 500.00'. WS-ACCOUNT-TOTAL é resetado para 0, e WS-LINE-COUNTER é incrementado. Uma linha em branco (TRANSACTION-HEADER-2) é escrita para separação visual, e WS-LINE-COUNTER é incrementado novamente. Esta escrita ocorre quando WS-CURR-CARD-NUM NOT= TRAN-CARD-NUM e WS-FIRST-TIME = 'N'. Dependências: WS-ACCOUNT-TOTAL deve estar acumulado corretamente; detecção de mudança de cartão deve funcionar; REPORT-ACCOUNT-TOTALS deve estar definido com formato correto.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Escrita de Totais Gerais

Esta subtarefa escreve o total geral do relatório ao final do processamento. O programa move WS-GRAND-TOTAL para REPT-GRAND-TOTAL, move REPORT-GRAND-TOTALS para FD-REPTFILE-REC e escreve o registro. Exemplo: se WS-GRAND-TOTAL = 67550 (R$ 675,50), a linha escrita é 'GRAND TOTAL: 675.50'. Esta escrita ocorre após o loop principal de processamento ser encerrado (END-OF-FILE = 'Y'). O total geral representa a soma de todas as transações no intervalo de datas especificado. Dependências: WS-GRAND-TOTAL deve estar acumulado corretamente com todos os totais de página; REPORT-GRAND-TOTALS deve estar definido com formato correto.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Abertura de Arquivos de Entrada e Saída

Esta subtarefa abre todos os arquivos necessários para o processamento do relatório. O programa executa sequencialmente: (1) 0000-TRANFILE-OPEN (abre TRANSACT-FILE em modo INPUT), (2) 0100-REPTFILE-OPEN (abre REPORT-FILE em modo OUTPUT), (3) 0200-CARDXREF-OPEN (abre XREF-FILE em modo INPUT), (4) 0300-TRANTYPE-OPEN (abre TRANTYPE-FILE em modo INPUT), (5) 0400-TRANCATG-OPEN (abre TRANCATG-FILE em modo INPUT), (6) 0500-DATEPARM-OPEN (abre DATE-PARMS-FILE em modo INPUT). Cada abertura verifica o status do arquivo: se status = '00', APPL-RESULT = 0 (sucesso); caso contrário, APPL-RESULT = 12 (erro). Se erro ocorrer, o programa exibe mensagem de erro específica (ex: 'ERROR OPENING TRANFILE'), converte o status para IO-STATUS e aborta via 9999-ABEND-PROGRAM. Dependências: todos os arquivos devem estar disponíveis no sistema de arquivos; os nomes de arquivo devem estar corretamente mapeados no JCL ou configuração do sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Fechamento de Arquivos

Esta subtarefa fecha todos os arquivos abertos após o processamento ser concluído. O programa executa sequencialmente: (1) 9000-TRANFILE-CLOSE (fecha TRANSACT-FILE), (2) 9100-REPTFILE-CLOSE (fecha REPORT-FILE), (3) 9200-CARDXREF-CLOSE (fecha XREF-FILE), (4) 9300-TRANTYPE-CLOSE (fecha TRANTYPE-FILE), (5) 9400-TRANCATG-CLOSE (fecha TRANCATG-FILE), (6) 9500-DATEPARM-CLOSE (fecha DATE-PARMS-FILE). Cada fechamento verifica o status do arquivo: se status = '00', APPL-RESULT = 0 (sucesso); caso contrário, APPL-RESULT = 12 (erro). Se erro ocorrer durante fechamento, o programa exibe mensagem de erro específica (ex: 'ERROR CLOSING REPORT FILE'), converte o status para IO-STATUS e aborta. O fechamento adequado garante que todos os buffers sejam liberados e os recursos do sistema sejam liberados corretamente. Dependências: todos os arquivos devem ter sido abertos com sucesso antes do fechamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 

### Exibição de Resumo de Autorizações Pendentes

Esta subtarefa é responsável por apresentar uma visualização resumida de todas as autorizações de transações pendentes associadas a uma conta de cartão de crédito específica. O programa COPAUS0C funciona como a tela principal (summary view) que lista até 5 autorizações por página, permitindo navegação entre páginas. A funcionalidade implementa paginação com armazenamento de chaves de autorização anteriores (CDEMO-CPVS-PAUKEY-PREV-PG) para permitir retorno às páginas anteriores. Cada linha exibe: ID da transação (TRNID), data da autorização (PDATE), hora da autorização (PTIME), tipo de autorização (PTYPE), status de aprovação (PAPRV - 'A' para aprovado, 'D' para recusado), status de correspondência (PSTAT) e valor aprovado (PAMT). O programa valida que o ID da conta (ACCTID) seja numérico e não vazio antes de processar. Caso contrário, exibe mensagem de erro 'Acct Id must be Numeric' ou 'Please enter Acct Id'. A navegação é controlada por teclas de função: PF7 para página anterior (reduz CDEMO-CPVS-PAGE-NUM em 1), PF8 para próxima página (incrementa CDEMO-CPVS-PAGE-NUM em 1), PF3 para retornar ao menu principal. O programa mantém um flag CDEMO-CPVS-NEXT-PAGE-FLG para indicar se existem mais páginas disponíveis. Quando NEXT-PAGE-YES, o usuário pode avançar; quando NEXT-PAGE-NO, exibe mensagem 'You are already at the bottom of the page'. Similarmente, ao tentar voltar além da primeira página, exibe 'You are already at the top of the page'. O programa integra-se com o banco de dados IMS através do PSB 'PSBPAUTB' para recuperar dados de autorização, e com CICS para gerenciar a interface BMS (Basic Mapping Support) utilizando o mapa 'COPAU0A' do mapset 'COPAU00'. Dependências incluem: acesso aos segmentos IMS PAUTSUM0 (resumo de autorização) e PAUTDTL1 (detalhes de autorização), leitura de arquivos CICS (ACCTDAT, CUSTDAT, CARDDAT, CXACAIX, CCXREF) para recuperar informações de conta, cliente e cartão. Tratamento de erros inclui códigos de retorno IMS como 'GE' (segmento não encontrado), 'GB' (fim do banco de dados), 'BA' (banco de dados indisponível), com mensagens de erro formatadas incluindo código de resposta e razão.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Recuperação de Resumo de Autorizações

Esta subtarefa recupera o segmento de resumo de autorizações pendentes (PAUTSUM0) do banco de dados IMS para uma conta específica. O processo inicia com SCHEDULE-PSB que agenda o PSB 'PSBPAUTB' para acesso ao banco de dados IMS. Se o PSB já estiver agendado (código de retorno 'TC' - PSB-SCHEDULED-MORE-THAN-ONCE), o programa executa TERM para encerrar a sessão anterior e reagenda o PSB. Após agendamento bem-sucedido (STATUS-OK), o flag IMS-PSB-SCHD é definido como 'Y'. A operação DLI GU (Get Unique) recupera o segmento PAUTSUM0 usando a chave ACCNTID (ID da conta) do segmento PENDING-AUTH-SUMMARY. O segmento contém: PA-APPROVED-AUTH-CNT (contagem de autorizações aprovadas), PA-DECLINED-AUTH-CNT (contagem de autorizações recusadas), PA-CREDIT-BALANCE (saldo de crédito disponível em formato numérico com 2 decimais), PA-CASH-BALANCE (saldo de crédito em dinheiro em formato numérico com 2 decimais), PA-APPROVED-AUTH-AMT (valor total de autorizações aprovadas), PA-DECLINED-AUTH-AMT (valor total de autorizações recusadas). Estes valores são formatados para exibição: contagens usam máscara 9(03), saldos de crédito usam máscara -zzzzzzz9.99, saldos de dinheiro usam máscara -zzzz9.99. Códigos de retorno IMS: STATUS-OK (espaços ou 'FW') indica sucesso com flag FOUND-PAUT-SMRY-SEG definido como 'Y'; SEGMENT-NOT-FOUND ('GE') ou END-OF-DB ('GB') indicam que nenhum resumo existe para a conta com flag NFOUND-PAUT-SMRY-SEG definido como 'Y'; outros códigos indicam erro de sistema com mensagem 'System error while reading AUTH Summary: Code: [IMS-RETURN-CODE]'. Dependências: PSB PSBPAUTB com PCB número 1 (PAUT-PCB-NUM), segmento IMS PAUTSUM0, operação DLI com sintaxe específica de mainframe.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Recuperação Paginada de Detalhes de Autorizações

Esta subtarefa implementa a recuperação sequencial de detalhes de autorizações individuais do banco de dados IMS com suporte a paginação. O programa recupera até 5 autorizações por página usando a operação DLI GNP (Get Next within Parent) que navega através dos segmentos filhos PAUTDTL1 sob o segmento pai PAUTSUM0. A função PROCESS-PAGE-FORWARD controla o loop de paginação: inicializa WS-IDX para 1, itera até WS-IDX > 5 ou até EOF (AUTHS-EOF) ou erro (ERR-FLG-ON). Para cada iteração, chama GET-AUTHORIZATIONS que executa DLI GNP para recuperar o próximo segmento de detalhe. Se bem-sucedido (STATUS-OK), define AUTHS-NOT-EOF e incrementa WS-IDX; se segmento não encontrado (SEGMENT-NOT-FOUND) ou fim do banco de dados (END-OF-DB), define AUTHS-EOF. Após recuperar cada autorização, POPULATE-AUTH-LIST formata os dados para exibição na linha correspondente (1-5). Os dados formatados incluem: PA-TRANSACTION-ID (ID da transação), PA-AUTH-ORIG-DATE (data no formato YYMMDD convertida para MM/DD/YY), PA-AUTH-ORIG-TIME (hora no formato HHMMSS convertida para HH:MM:SS), PA-AUTH-TYPE (tipo de autorização), PA-AUTH-RESP-CODE (código de resposta: '00' = aprovado 'A', outro = recusado 'D'), PA-MATCH-STATUS (status de correspondência), PA-APPROVED-AMT (valor aprovado formatado com máscara -zzzzzzz9.99). A função REPOSITION-AUTHORIZATIONS permite retomar a leitura a partir de uma chave específica (WS-AUTH-KEY-SAVE) usando DLI GNP com cláusula WHERE (PAUT9CTS = PA-AUTHORIZATION-KEY), essencial para implementar navegação para trás. Após recuperar 5 registros, o programa executa um GET-AUTHORIZATIONS adicional para verificar se existem mais páginas (NEXT-PAGE-YES se houver, NEXT-PAGE-NO se não houver). Tratamento de erro: códigos IMS diferentes de STATUS-OK geram mensagem 'System error while reading AUTH Details: Code: [IMS-RETURN-CODE]' ou 'System error while repos. AUTH Details: Code: [IMS-RETURN-CODE]'. Dependências: PSB PSBPAUTB, segmento IMS PAUTDTL1, operações DLI GNP com e sem cláusula WHERE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Inicialização e Limpeza de Dados de Autorização

Esta subtarefa gerencia a inicialização e limpeza de campos de exibição de autorização na tela BMS. A função INITIALIZE-AUTH-DATA limpa todos os 5 campos de linha de autorização antes de popular novos dados. Para cada linha (WS-IDX de 1 a 5), executa: (1) define o atributo de seleção (SEL000xA) para DFHBMPRO (protected, não editável), (2) limpa os campos de dados: TRNID0xI (ID da transação), PDATE0xI (data), PTIME0xI (hora), PTYPE0xI (tipo), PAPRV0xI (status de aprovação), PSTAT0xI (status de correspondência), PAMT00xI (valor). Todos os campos são definidos como SPACES. A função GATHER-DETAILS inicializa o contexto de paginação: define CDEMO-CPVS-PAGE-NUM para 0, limpa CDEMO-CPVS-PAUKEY-LAST para LOW-VALUES, e chama INITIALIZE-AUTH-DATA. Se WS-ACCT-ID não for LOW-VALUES, chama GATHER-ACCOUNT-DETAILS para recuperar dados de conta/cliente e GET-AUTH-SUMMARY para recuperar o resumo de autorizações. Se o resumo for encontrado (FOUND-PAUT-SMRY-SEG), chama PROCESS-PAGE-FORWARD para iniciar a recuperação paginada. A função POPULATE-HEADER-INFO atualiza informações de cabeçalho da tela: data atual (CURDATEO no formato MM/DD/YY), hora atual (CURTIMEO no formato HH:MM:SS), títulos (TITLE01O, TITLE02O), nome da transação (TRNNAMEO = 'CPVS'), nome do programa (PGMNAMEO = 'COPAUS0C'). Dependências: funções GATHER-ACCOUNT-DETAILS, GET-AUTH-SUMMARY, PROCESS-PAGE-FORWARD, acesso a variáveis de data/hora do sistema (FUNCTION CURRENT-DATE), mapa BMS COPAU0A.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Processamento de Entrada do Usuário e Navegação

Esta subtarefa gerencia a interação do usuário com a tela de resumo de autorizações, processando entrada de teclado e navegação. A função MAIN-PARA controla o fluxo principal: se EIBCALEN = 0 (primeira entrada), inicializa CARDDEMO-COMMAREA, define CDEMO-PGM-REENTER como TRUE, limpa a tela (MOVE LOW-VALUES TO COPAU0AO), e envia a tela inicial. Se EIBCALEN > 0 (entrada subsequente), move DFHCOMMAREA para CARDDEMO-COMMAREA e verifica CDEMO-PGM-REENTER. Se TRUE (primeira vez nesta sessão), valida CDEMO-ACCT-ID (deve ser numérico), move para WS-ACCT-ID e ACCTIDO, chama GATHER-DETAILS, e envia a tela. Se FALSE (retorno de submenu), recebe entrada da tela via RECEIVE-PAULST-SCREEN e processa baseado em EIBAID (tecla pressionada). PROCESS-ENTER-KEY valida entrada: se ACCTIDI vazio/LOW-VALUES, exibe erro 'Please enter Acct Id...'; se não numérico, exibe erro 'Acct Id must be Numeric...'; se válido, move para WS-ACCT-ID e CDEMO-ACCT-ID, processa seleção de linha (SEL0001I a SEL0005I) com valor 'S' ou 's' para indicar seleção, move a chave de autorização correspondente (CDEMO-CPVS-AUTH-KEYS) para CDEMO-CPVS-PAU-SELECTED, e executa XCTL para programa COPAUS1C (detalhes de autorização) passando CARDDEMO-COMMAREA. Se seleção inválida, exibe 'Invalid selection. Valid value is S'. PROCESS-PF7-KEY implementa navegação para página anterior: se CDEMO-CPVS-PAGE-NUM > 1, decrementa página, recupera chave anterior de CDEMO-CPVS-PAUKEY-PREV-PG, chama GET-AUTH-SUMMARY e PROCESS-PAGE-FORWARD; caso contrário, exibe 'You are already at the top of the page...'. PROCESS-PF8-KEY implementa navegação para próxima página: se CDEMO-CPVS-PAUKEY-LAST não vazio, move para WS-AUTH-KEY-SAVE, chama GET-AUTH-SUMMARY e REPOSITION-AUTHORIZATIONS, depois PROCESS-PAGE-FORWARD se NEXT-PAGE-YES; caso contrário, exibe 'You are already at the bottom of the page...'. Tecla PF3 retorna ao menu principal via RETURN-TO-PREV-SCREEN que executa XCTL para programa COMEN01C. Teclas inválidas exibem 'Invalid key pressed'. Dependências: CICS RECEIVE/SEND MAP, CICS XCTL, variáveis EIBAID e EIBCALEN, funções GATHER-DETAILS, PROCESS-PAGE-FORWARD, GET-AUTH-SUMMARY.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Visualização Detalhada de Autorização

Subtarefa responsável por exibir informações completas de uma autorização de transação selecionada. O programa recupera dados da autorização pendente do banco de dados IMS e apresenta todos os detalhes em uma tela formatada (COPAU1A). Inclui validação de entrada do usuário verificando se o ID da conta é numérico e se uma autorização foi selecionada. Implementa tratamento de erros para casos onde a conta ou autorização não existem no banco de dados, retornando códigos de status IMS como 'GE' (segmento não encontrado) ou 'GB' (fim do banco de dados). A subtarefa também gerencia o contexto de navegação entre telas, permitindo que o usuário retorne à tela de resumo de autorizações (COPAUS0C) através da tecla PF3. Dependências incluem acesso ao banco de dados IMS através do PSB 'PSBPAUTB' e integração com o programa de resumo de autorizações.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Formatação e Exibição de Dados de Autorização

Subtarefa que formata e exibe os dados de autorização recuperados do banco de dados em campos específicos da tela. Realiza conversões de formato de data de YYMMDD para MM/DD/YY (exemplo: data '230515' é convertida para '05/15/23'), conversão de hora de HHMMSS para HH:MM:SS (exemplo: hora '143025' é convertida para '14:30:25'), e formatação de valores monetários com máscara de sinal e casas decimais (exemplo: valor 15000 é exibido como '-zzzzzzz9.99'). Implementa busca em tabela de códigos de declínio (WS-DECLINE-REASON-TABLE) com 10 entradas mapeando códigos de resposta para descrições legíveis (ex: '0000' = 'APPROVED', '4100' = 'INSUFFICNT FUND', '5100' = 'CARD FRAUD'). Aplica codificação de cores baseada no status de aprovação: verde (DFHGREEN) para aprovações (código '00') e vermelho (DFHRED) para declínios. Popula campos adicionais como número do cartão, data de expiração (formato MM/YY), código de processamento, modo de entrada POS, categoria de comerciante, ID da transação, status de correspondência, informações do comerciante (nome, ID, cidade, estado, CEP) e status de fraude. Trata casos extremos onde o código de declínio não é encontrado na tabela, exibindo '9999-ERROR'.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Navegação Sequencial entre Autorizações

Subtarefa acionada pela tecla PF8 que permite ao usuário navegar para a próxima autorização na sequência do banco de dados IMS. Recupera a autorização atualmente selecionada, executa comando DLI GNP (Get Next in Parent) para obter o próximo registro de detalhe de autorização (PAUTDTL1) sem critério WHERE, avançando sequencialmente através dos registros. Implementa tratamento de condições de fim de dados: quando nenhum próximo registro existe (STATUS-OK não retornado), define flag AUTHS-EOF como verdadeira e exibe mensagem 'Already at the last Authorization...'. Define flag SEND-ERASE-NO para evitar limpeza de tela desnecessária. Se um próximo registro é encontrado com sucesso, atualiza a chave de autorização selecionada (CDEMO-CPVD-PAU-SELECTED) com a nova chave (PA-AUTHORIZATION-KEY) e repopula os detalhes da tela. Gerencia o ciclo de vida do PSB IMS: após leitura bem-sucedida, executa TAKE-SYNCPOINT para liberar recursos. Implementa tratamento de erros para códigos de status IMS anormais, exibindo mensagens de erro do sistema. Dependências incluem acesso ao banco de dados IMS e gerenciamento de transações CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Leitura de Registro de Autorização do Banco de Dados IMS

Subtarefa que recupera dados de autorização do banco de dados IMS usando dois comandos DLI sequenciais. Primeiro, executa DLI GU (Get Unique) para localizar o segmento raiz PAUTSUM0 (PENDING-AUTH-SUMMARY) usando critério WHERE com ACCNTID igual ao WS-ACCT-ID fornecido. Se encontrado com sucesso (STATUS-OK), executa segundo comando DLI GNP (Get Next in Parent) para recuperar o segmento filho PAUTDTL1 (PENDING-AUTH-DETAILS) usando critério WHERE com PAUT9CTS (chave de autorização) igual ao WS-AUTH-KEY fornecido. Implementa tratamento abrangente de códigos de status IMS: 'GE' (SEGMENT-NOT-FOUND) e 'GB' (END-OF-DB) definem AUTHS-EOF como verdadeira indicando que o registro não existe; outros códigos de erro definem flag de erro e constroem mensagem de erro contendo o código de status retornado. Valida entrada verificando se WS-ACCT-ID é numérico e WS-AUTH-KEY não está vazio ou contém LOW-VALUES. Dependências incluem agendamento prévio do PSB através de SCHEDULE-PSB, acesso ao banco de dados IMS e estruturas de dados PENDING-AUTH-SUMMARY e PENDING-AUTH-DETAILS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Leitura Sequencial de Próximo Registro de Autorização

Subtarefa que recupera o próximo registro de autorização na sequência do banco de dados IMS sem usar critério WHERE. Executa comando DLI GNP (Get Next in Parent) para obter o próximo segmento PAUTDTL1 (PENDING-AUTH-DETAILS) na hierarquia do banco de dados. Implementa tratamento de códigos de status IMS: 'GE' (SEGMENT-NOT-FOUND) e 'GB' (END-OF-DB) definem AUTHS-EOF como verdadeira indicando fim da sequência; outros códigos de erro definem flag de erro e constroem mensagem de erro. Diferencia-se da leitura inicial por não usar critério WHERE, permitindo navegação sequencial através de todos os registros de autorização. Dependências incluem contexto de leitura anterior estabelecido por READ-AUTH-RECORD, acesso ao banco de dados IMS e gerenciamento de estado de navegação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Recebimento e Processamento de Entrada do Usuário

Subtarefa que recebe dados da tela BMS (Basic Mapping Support) e processa comandos do usuário. Executa EXEC CICS RECEIVE para ler dados inseridos pelo usuário na tela COPAU1A do mapset COPAU01, armazenando dados em COPAU1AI. Implementa tratamento de diferentes teclas de função: DFHENTER (Enter) processa entrada normal chamando PROCESS-ENTER-KEY; DFHPF3 (PF3) retorna à tela anterior (COPAUS0C) através de RETURN-TO-PREV-SCREEN; DFHPF5 (PF5) marca autorização como fraude chamando MARK-AUTH-FRAUD; DFHPF8 (PF8) navega para próxima autorização chamando PROCESS-PF8-KEY; outras teclas exibem mensagem de erro 'INVALID KEY'. Implementa lógica de inicialização: se EIBCALEN = 0 (primeira entrada), inicializa CARDDEMO-COMMAREA e retorna ao programa anterior; se CDEMO-PGM-REENTER não está definido, processa entrada inicial; caso contrário, recebe entrada do usuário e processa comando. Implementa validação de entrada verificando se ID da conta é numérico e se autorização foi selecionada. Dependências incluem integração com CICS BMS, estrutura de dados CARDDEMO-COMMAREA e programas relacionados COPAUS0C e COPAUS2C.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Construção e Envio de Tela de Visualização de Autorização

Subtarefa responsável por construir e enviar a tela BMS COPAU1A para o usuário. Popula cabeçalho da tela com informações do sistema através de POPULATE-HEADER-INFO, incluindo títulos (CCDA-TITLE01, CCDA-TITLE02), nome da transação (WS-CICS-TRANID = 'CPVD'), nome do programa (WS-PGM-AUTH-DTL = 'COPAUS1C'), data atual (CURDATEO no formato MM/DD/YY) e hora atual (CURTIMEO no formato HH:MM:SS). Popula campo de mensagem de erro (ERRMSGO) com WS-MESSAGE contendo qualquer mensagem de erro ou status. Define cursor inicial para campo CARDNUML com valor -1. Implementa dois modos de envio: se SEND-ERASE-YES está verdadeiro, executa EXEC CICS SEND com opção ERASE para limpar tela antes de enviar; se SEND-ERASE-NO está verdadeiro, envia sem limpar tela anterior. Ambos os modos usam opção CURSOR para posicionar cursor no campo especificado. Implementa tratamento de erro com NOHANDLE para operações RECEIVE. Dependências incluem integração com CICS BMS, mapset COPAU01 e estruturas de dados COPAU1AO/COPAU1AI.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Inicialização e Navegação entre Programas

Subtarefa que gerencia transição entre programas e contexto de navegação. Implementa lógica de retorno à tela anterior através de RETURN-TO-PREV-SCREEN: define CDEMO-FROM-TRANID com transação atual (WS-CICS-TRANID = 'CPVD'), define CDEMO-FROM-PROGRAM com programa atual (WS-PGM-AUTH-DTL = 'COPAUS1C'), zera CDEMO-PGM-CONTEXT, define flag CDEMO-PGM-ENTER como verdadeira, e executa EXEC CICS XCTL para transferir controle para programa anterior (CDEMO-TO-PROGRAM) passando CARDDEMO-COMMAREA. Implementa lógica de inicialização: se EIBCALEN = 0 (primeira chamada), inicializa CARDDEMO-COMMAREA, define programa de destino como COPAUS0C (resumo de autorizações), e executa RETURN-TO-PREV-SCREEN. Implementa lógica de reentrada: se CDEMO-PGM-REENTER não está definido, define flag como verdadeira e processa entrada inicial; caso contrário, recebe entrada do usuário. Implementa tratamento de contexto de programa rastreando programa anterior, transação anterior e flags de reentrada. Dependências incluem integração com CICS XCTL, estrutura de dados CARDDEMO-COMMAREA e programas relacionados COPAUS0C e COPAUS2C.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Registro de Transações Fraudulentas em Banco de Dados

Esta subtarefa é responsável por registrar transações identificadas como fraudulentas na tabela AUTHFRDS do banco de dados DB2. O componente recebe um registro de autorização completo contendo informações da transação e insere ou atualiza este registro com a marcação de fraude.

Regras de Negócio Implementadas:
- Quando uma transação é marcada como fraude (WS-FRD-ACTION = 'F'), todos os detalhes da autorização original são preservados no banco de dados
- A data do relatório de fraude é automaticamente definida como a data atual do sistema (CURRENT DATE)
- Cada registro de fraude é identificado unicamente pela combinação de número de cartão (CARD-NUM) e timestamp da autorização (AUTH-TS)
- Se uma transação já existe no banco de dados (erro SQL -803 de violação de chave primária), o sistema executa uma atualização em vez de uma inserção

Cálculos e Transformações de Dados:
- Conversão de timestamp: O tempo de autorização é convertido de um formato comprimido (PA-AUTH-TIME-9C) para um formato legível usando a fórmula: WS-AUTH-TIME = 999999999 - PA-AUTH-TIME-9C. Por exemplo, se PA-AUTH-TIME-9C = 123456789, então WS-AUTH-TIME = 876543210, que é então decomposto em horas (87), minutos (65), segundos (43), e milissegundos (210)
- Formatação de data: A data de autorização é extraída de PA-AUTH-ORIG-DATE (formato MMDDYY) e reformatada para YY-MM-DD HH24.MI.SSNNNNNN para compatibilidade com o banco de dados
- O timestamp final é construído no formato: 'YY-MM-DD HH24.MI.SSNNNNNN' (exemplo: '24-03-15 14.32.45000000')

Campos Inseridos/Atualizados:
- Informações do Cartão: CARD-NUM, CARD-EXPIRY-DATE
- Detalhes da Autorização: AUTH-TS, AUTH-TYPE, AUTH-ID-CODE, AUTH-RESP-CODE, AUTH-RESP-REASON
- Informações da Transação: TRANSACTION-AMT, APPROVED-AMT, PROCESSING-CODE, MESSAGE-TYPE, MESSAGE-SOURCE, TRANSACTION-ID, MATCH-STATUS
- Dados do Comerciante: MERCHANT-ID, MERCHANT-NAME, MERCHANT-CITY, MERCHANT-STATE, MERCHANT-ZIP, MERCHANT-CATAGORY-CODE
- Informações Operacionais: ACQR-COUNTRY-CODE, POS-ENTRY-MODE, AUTH-FRAUD (marcador de fraude), FRAUD-RPT-DATE (data do relatório), ACCT-ID (ID da conta), CUST-ID (ID do cliente)

Validação de Entrada:
- O programa recebe via DFHCOMMAREA: WS-ACCT-ID (11 dígitos numéricos), WS-CUST-ID (9 dígitos numéricos), e um registro completo de autorização (CIPAUDTY)
- Todos os campos de entrada são copiados para variáveis de trabalho antes da inserção no banco de dados
- O comprimento do nome do comerciante é calculado dinamicamente: LENGTH OF PA-MERCHANT-NAME

Tratamento de Erros:
- SQLCODE = 0: Inserção bem-sucedida. Status definido como WS-FRD-UPDT-SUCCESS com mensagem 'ADD SUCCESS'
- SQLCODE = -803: Violação de chave primária (registro já existe). O programa executa a subtarefa FRAUD-UPDATE para atualizar o registro existente
- Outros SQLCODE: Erro de sistema. Status definido como WS-FRD-UPDT-FAILED. A mensagem de erro é construída concatenando o código SQL e o estado SQL (SQLSTATE) no formato: ' SYSTEM ERROR DB2: CODE:[SQLCODE], STATE: [SQLSTATE]'
- Exemplo de erro: Se SQLCODE = -911 e SQLSTATE = 40001, a mensagem será ' SYSTEM ERROR DB2: CODE:000911, STATE: 000040001'

Dependências:
- Integração com CICS (Customer Information Control System) para obtenção de timestamp absoluto via ASKTIME e formatação de data via FORMATTIME
- Integração com DB2 para operações SQL (INSERT e UPDATE)
- Dependência do arquivo CIPAUDTY que define a estrutura do registro de autorização
- Dependência do arquivo AUTHFRDS que define a estrutura da tabela de fraudes
- Dependência do arquivo SQLCA para tratamento de erros SQL
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS2C" class="badge">COPAUS2C</a>
</div>
 

### Atualização de Registros de Fraude Existentes

Esta subtarefa é acionada quando uma tentativa de inserção de um novo registro de fraude falha com erro SQL -803 (violação de chave primária), indicando que o registro já existe no banco de dados. O programa então atualiza o registro existente com novas informações de fraude.

Regras de Negócio Implementadas:
- A atualização é executada apenas quando um registro com a mesma combinação de CARD-NUM e AUTH-TS já existe
- Apenas dois campos são atualizados: AUTH-FRAUD (status de fraude) e FRAUD-RPT-DATE (data do relatório)
- A data do relatório é sempre definida como a data atual do sistema (CURRENT DATE)
- A atualização preserva todos os outros dados originais da transação

Critérios de Correspondência:
- A atualização usa uma cláusula WHERE que combina dois campos: CARD-NUM (número do cartão) e AUTH-TS (timestamp da autorização formatado como 'YY-MM-DD HH24.MI.SSNNNNNN')
- Exemplo: UPDATE CARDDEMO.AUTHFRDS SET AUTH-FRAUD = 'F', FRAUD-RPT-DATE = CURRENT DATE WHERE CARD-NUM = '4532123456789012' AND AUTH-TS = '24-03-15 14.32.45000000'

Tratamento de Erros:
- SQLCODE = 0: Atualização bem-sucedida. Status definido como WS-FRD-UPDT-SUCCESS com mensagem 'UPDT SUCCESS'
- Outros SQLCODE: Erro de sistema durante a atualização. Status definido como WS-FRD-UPDT-FAILED. A mensagem de erro é construída no formato: ' UPDT ERROR DB2: CODE:[SQLCODE], STATE: [SQLSTATE]'
- Exemplo de erro: Se SQLCODE = -904 e SQLSTATE = 57011, a mensagem será ' UPDT ERROR DB2: CODE:000904, STATE: 000057011'

Dependências:
- Dependência da subtarefa anterior (Registro de Transações Fraudulentas) que detecta o erro -803
- Integração com DB2 para operação UPDATE
- Integração com CICS para obtenção da data atual via CURRENT DATE
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS2C" class="badge">COPAUS2C</a>
</div>
 

### Obtenção e Formatação de Timestamp do Sistema

Esta subtarefa é responsável por obter o timestamp atual do sistema e formatá-lo para uso no registro de fraude. O programa utiliza serviços CICS para obter o tempo absoluto do sistema e convertê-lo para um formato legível.

Processo de Obtenção de Timestamp:
- O programa executa EXEC CICS ASKTIME NOHANDLE para obter o tempo absoluto do sistema em WS-ABS-TIME (formato COMP-3 de 15 dígitos)
- Em seguida, executa EXEC CICS FORMATTIME para converter o tempo absoluto em formato de data legível (MMDDYY) armazenado em WS-CUR-DATE
- A data formatada é então movida para PA-FRAUD-RPT-DATE para uso no registro de fraude

Formatação de Data e Hora:
- Data de autorização original: Extraída de PA-AUTH-ORIG-DATE (formato MMDDYY) e decomposta em:
  * WS-AUTH-YY: Primeiros 2 caracteres (ano)
  * WS-AUTH-MM: Caracteres 3-4 (mês)
  * WS-AUTH-DD: Caracteres 5-6 (dia)
- Tempo de autorização: Convertido de PA-AUTH-TIME-9C usando a fórmula WS-AUTH-TIME = 999999999 - PA-AUTH-TIME-9C
  * Exemplo: Se PA-AUTH-TIME-9C = 123456789, então WS-AUTH-TIME = 876543210
  * Este valor é então decomposto em:
    - WS-AUTH-HH: Primeiros 2 dígitos (horas) = 87
    - WS-AUTH-MI: Dígitos 3-4 (minutos) = 65
    - WS-AUTH-SS: Dígitos 5-6 (segundos) = 43
    - WS-AUTH-SSS: Dígitos 7-9 (milissegundos) = 210
- Timestamp final formatado: WS-AUTH-TS no formato 'YY-MM-DD HH24.MI.SSNNNNNN' (exemplo: '24-03-15 14.32.45000000')

Validação de Timestamp:
- O programa não valida explicitamente o timestamp obtido do sistema, confiando na precisão do CICS ASKTIME
- O programa assume que PA-AUTH-TIME-9C é sempre um valor numérico válido entre 0 e 999999999

Tratamento de Erros:
- Os comandos CICS ASKTIME e FORMATTIME usam NOHANDLE, o que significa que erros não causam exceções
- Se houver falha na obtenção do timestamp, o programa continuará com valores padrão (SPACES ou ZERO)

Dependências:
- Integração com CICS para ASKTIME (obtenção de tempo absoluto)
- Integração com CICS para FORMATTIME (formatação de data)
- Dependência do arquivo CIPAUDTY que fornece PA-AUTH-ORIG-DATE e PA-AUTH-TIME-9C
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS2C" class="badge">COPAUS2C</a>
</div>
 

### Inicialização e Controle de Fluxo de Tela de Relatório de Transações

Responsável pela inicialização do programa CORPT00C e controle do fluxo de interação com o usuário através da tela de relatório de transações. O programa verifica se é a primeira entrada (EIBCALEN = 0) e, se for, retorna para a tela anterior (COSGN00C). Se não for a primeira entrada, define a flag de reentrada do programa (CDEMO-PGM-REENTER) como verdadeira e envia a tela inicial. Em reentradas subsequentes, o programa recebe os dados da tela e processa a tecla pressionada pelo usuário. Regras de negócio: (1) Se EIBCALEN = 0, retorna para programa anterior; (2) Na primeira entrada, inicializa CORPT0AO com LOW-VALUES e posiciona cursor no campo MONTHLY; (3) Em reentradas, processa as teclas ENTER (executa PROCESS-ENTER-KEY), PF3 (retorna para COMEN01C), ou outras (exibe mensagem de erro). Tratamento de erros: mensagens de erro são armazenadas em WS-MESSAGE e exibidas na tela. Dependências: programa COSGN00C (tela de login), programa COMEN01C (menu principal), estrutura CARDDEMO-COMMAREA para comunicação entre programas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Processamento de Seleção de Tipo de Relatório e Validação de Datas

Processa a entrada do usuário quando a tecla ENTER é pressionada, validando qual tipo de relatório foi selecionado (Mensal, Anual ou Personalizado) e validando os parâmetros de data fornecidos. Para relatório Mensal: extrai a data atual usando FUNCTION CURRENT-DATE, define data inicial como primeiro dia do mês atual (YYYY-MM-01) e data final como último dia do mês atual (YYYY-MM-31 ou YYYY-MM-30 conforme aplicável). Exemplo: se data atual é 2024-03-15, data inicial = 2024-03-01 e data final = 2024-03-31. Para relatório Anual: define data inicial como 01/01 do ano atual (YYYY-01-01) e data final como 31/12 do ano atual (YYYY-12-31). Exemplo: se ano atual é 2024, data inicial = 2024-01-01 e data final = 2024-12-31. Para relatório Personalizado: valida cada campo de data (mês, dia, ano) para data inicial e final. Validações implementadas: (1) Campos de mês devem ser numéricos e estar entre 01-12; (2) Campos de dia devem ser numéricos e estar entre 01-31; (3) Campos de ano devem ser numéricos; (4) Campos não podem estar vazios ou conter LOW-VALUES; (5) Datas são validadas usando função CSUTLDTC que verifica se a data é válida no calendário gregoriano (rejeita datas inválidas como 2024-02-30). Tratamento de erros: se qualquer validação falhar, a flag WS-ERR-FLG é definida como 'Y', uma mensagem de erro específica é armazenada em WS-MESSAGE (ex: 'Start Date - Month can NOT be empty...', 'Start Date - Not a valid Month...', 'Start Date - Not a valid date...'), o campo com erro é destacado (MOVE -1 para o campo LENGTH), e a tela é reenviada. Dependências: função CSUTLDTC para validação de datas, estrutura CORPT0AI para entrada de dados, estrutura CORPT0AO para saída de dados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Submissão de Trabalho em Lote para Fila de Impressão

Responsável por submeter um trabalho JCL (Job Control Language) para a fila de impressão (INTRDR - Internal Reader) após o usuário confirmar a geração do relatório. O programa constrói um registro JCL completo contendo: (1) Cabeçalho do trabalho: //TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0, NOTIFY=&SYSUID; (2) Definição de biblioteca: //JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC'); (3) Passo de execução: //STEP10 EXEC PROC=TRANREPT; (4) Parâmetros de data em formato YYYY-MM-DD: PARM-START-DATE e PARM-END-DATE são inseridos nos dados de entrada do trabalho. Antes da submissão, o programa valida se o campo CONFIRM foi preenchido com 'Y' ou 'y' (confirmação positiva). Se CONFIRM estiver vazio ou LOW-VALUES, exibe mensagem 'Please confirm to print the [tipo de relatório] report...'. Se CONFIRM contiver 'N' ou 'n', cancela a operação e reinicializa os campos. Se CONFIRM contiver outro valor, exibe mensagem de erro '"[valor]" is not a valid value to confirm...'. Após validação bem-sucedida, o programa itera através do array JOB-LINES (até 1000 linhas) e escreve cada linha na fila de transações (TDQ) 'JOBS' usando EXEC CICS WRITEQ TD. A iteração para quando encontra '/*EOF', SPACES ou LOW-VALUES. Tratamento de erros: se WRITEQ TD retornar código de resposta diferente de DFHRESP(NORMAL), a flag WS-ERR-FLG é definida como 'Y' e mensagem 'Unable to Write TDQ (JOBS)...' é exibida. Após submissão bem-sucedida, mensagem de sucesso é exibida: '[tipo de relatório] report submitted for printing ...'. Dependências: fila de transações CICS 'JOBS', estrutura JOB-DATA contendo template JCL, função WRITEQ TD do CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Construção Dinâmica de Parâmetros de Data para Trabalho em Lote

Responsável por construir e formatar os parâmetros de data que serão passados ao trabalho em lote de impressão de relatórios. O programa utiliza dois conjuntos de variáveis para armazenar as datas: (1) PARM-START-DATE-1 e PARM-END-DATE-1: inseridas no bloco SYMNAMES do JCL (formato: PARM-START-DATE,C'YYYY-MM-DD' e PARM-END-DATE,C'YYYY-MM-DD'); (2) PARM-START-DATE-2 e PARM-END-DATE-2: inseridas no bloco DATEPARM do JCL (formato: YYYY-MM-DD YYYY-MM-DD). As datas são construídas a partir de componentes individuais (ano, mês, dia) usando estruturas WS-START-DATE e WS-END-DATE, cada uma contendo 10 caracteres no formato YYYY-MM-DD (ex: WS-START-DATE-YYYY='2024', WS-START-DATE-MM='03', WS-START-DATE-DD='01' resulta em WS-START-DATE='2024-03-01'). Para relatório Mensal: calcula automaticamente o último dia do mês usando FUNCTION DATE-OF-INTEGER e FUNCTION INTEGER-OF-DATE. Exemplo: se mês atual é março (03), o programa adiciona 1 ao mês (04), depois subtrai 1 dia da data resultante para obter o último dia de março (31). Para relatório Anual: data inicial é sempre YYYY-01-01 e data final é sempre YYYY-12-31. Para relatório Personalizado: utiliza os valores fornecidos pelo usuário após validação. Tratamento de erros: se a construção de data falhar (ex: data inválida após validação), a flag WS-ERR-FLG é definida como 'Y' e a tela é reenviada sem submeter o trabalho. Dependências: funções COBOL FUNCTION CURRENT-DATE, FUNCTION DATE-OF-INTEGER, FUNCTION INTEGER-OF-DATE, estruturas WS-START-DATE e WS-END-DATE, estruturas PARM-START-DATE-1/2 e PARM-END-DATE-1/2.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Renderização e Atualização de Tela de Relatório de Transações

Responsável por enviar a tela de relatório de transações (mapa CORPT0A do mapset CORPT00) para o terminal do usuário, incluindo a população de informações de cabeçalho e mensagens de status. O programa utiliza EXEC CICS SEND para transmitir a tela, com opção de ERASE (limpa a tela antes de enviar) ou sem ERASE (sobrescreve apenas os campos modificados). A tela contém os seguintes elementos: (1) Títulos: TITLE01O e TITLE02O preenchidos com CCDA-TITLE01 e CCDA-TITLE02; (2) Identificação: TRNNAMEO preenchido com WS-TRANID ('CR00'), PGMNAMEO preenchido com WS-PGMNAME ('CORPT00C'); (3) Data e hora atuais: CURDATEO preenchido com data no formato MM/DD/YY (ex: 03/15/24), CURTIMEO preenchido com hora no formato HH:MM:SS (ex: 14:30:45); (4) Mensagens: ERRMSGO preenchido com WS-MESSAGE (mensagens de erro, confirmação ou sucesso); (5) Campos de entrada: MONTHLYI, YEARLYI, CUSTOMI (seleção de tipo de relatório), SDTMMI, SDTDDI, SDTYYYYI (data inicial), EDTMMI, EDTDDI, EDTYYYYI (data final), CONFIRMI (confirmação). Tratamento de erros: se SEND falhar, o programa retorna para CICS sem tratamento específico (erro é registrado em log do CICS). Dependências: mapset CORPT00 (definição de tela), estrutura CORPT0AO (área de saída), estrutura CORPT0AI (área de entrada), função POPULATE-HEADER-INFO para preenchimento de cabeçalho.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Recebimento e Parsing de Dados de Entrada da Tela

Responsável por receber os dados digitados pelo usuário na tela de relatório de transações usando EXEC CICS RECEIVE. O programa utiliza o mapa CORPT0A do mapset CORPT00 para receber os dados na estrutura CORPT0AI. Os campos recebidos incluem: (1) Seleção de tipo de relatório: MONTHLYI (relatório mensal), YEARLYI (relatório anual), CUSTOMI (relatório personalizado); (2) Parâmetros de data para relatório personalizado: SDTMMI (mês inicial), SDTDDI (dia inicial), SDTYYYYI (ano inicial), EDTMMI (mês final), EDTDDI (dia final), EDTYYYYI (ano final); (3) Confirmação: CONFIRMI (campo de confirmação Y/N). Os dados são recebidos como strings (PIC X) e podem conter espaços, LOW-VALUES ou valores numéricos. Tratamento de erros: se RECEIVE falhar, WS-RESP-CD conterá código de erro diferente de DFHRESP(NORMAL) e WS-REAS-CD conterá código de razão. O programa armazena esses códigos mas não implementa tratamento específico (erro é registrado em log do CICS). Dependências: mapset CORPT00, estrutura CORPT0AI, função CICS RECEIVE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Navegação entre Programas e Gerenciamento de Contexto de Aplicação

Responsável por gerenciar a navegação entre programas CICS e manter o contexto da aplicação através da área de comunicação (COMMAREA). O programa implementa dois tipos de navegação: (1) Retorno para programa anterior: utiliza EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) para transferir controle para o programa especificado em CDEMO-TO-PROGRAM. Se CDEMO-TO-PROGRAM estiver vazio ou LOW-VALUES, padrão é 'COSGN00C' (tela de login). Antes de retornar, o programa preenche: CDEMO-FROM-TRANID com WS-TRANID ('CR00'), CDEMO-FROM-PROGRAM com WS-PGMNAME ('CORPT00C'), CDEMO-PGM-CONTEXT com ZEROS. (2) Retorno para CICS: utiliza EXEC CICS RETURN TRANSID(WS-TRANID) para retornar ao CICS mantendo a transação ativa, permitindo que o usuário continue interagindo com a tela. A COMMAREA (CARDDEMO-COMMAREA) é passada em ambos os casos para manter o contexto da aplicação. Tratamento de erros: se XCTL ou RETURN falharem, o programa não implementa tratamento específico (erro é registrado em log do CICS). Dependências: estrutura CARDDEMO-COMMAREA, programas COSGN00C e COMEN01C, função CICS XCTL, função CICS RETURN.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Validação e Conversão de Dados Numéricos de Data

Responsável por converter e validar os componentes de data (mês, dia, ano) fornecidos pelo usuário em formato de entrada de tela para valores numéricos. O programa utiliza FUNCTION NUMVAL-C para converter strings que podem conter caracteres especiais em valores numéricos. Processo: (1) Para cada campo de mês (SDTMMI, EDTMMI): COMPUTE WS-NUM-99 = FUNCTION NUMVAL-C(campo), depois MOVE WS-NUM-99 TO campo. Exemplo: se SDTMMI contém '03', WS-NUM-99 recebe 3, depois SDTMMI é atualizado com '03'. (2) Para cada campo de dia (SDTDDI, EDTDDI): mesmo processo com WS-NUM-99. Exemplo: se SDTDDI contém '15', WS-NUM-99 recebe 15, depois SDTDDI é atualizado com '15'. (3) Para cada campo de ano (SDTYYYYI, EDTYYYYI): COMPUTE WS-NUM-9999 = FUNCTION NUMVAL-C(campo), depois MOVE WS-NUM-9999 TO campo. Exemplo: se SDTYYYYI contém '2024', WS-NUM-9999 recebe 2024, depois SDTYYYYI é atualizado com '2024'. Validações após conversão: (1) Mês deve ser numérico (IS NUMERIC) e estar entre 01-12 (> '12' é inválido); (2) Dia deve ser numérico e estar entre 01-31 (> '31' é inválido); (3) Ano deve ser numérico (sem limite superior verificado). Tratamento de erros: se conversão resultar em valor não-numérico ou fora do intervalo, mensagem de erro específica é exibida (ex: 'Start Date - Not a valid Month...', 'Start Date - Not a valid Day...', 'Start Date - Not a valid Year...'). Dependências: função COBOL FUNCTION NUMVAL-C, variáveis WS-NUM-99 e WS-NUM-9999.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Reinicialização de Campos de Entrada de Tela

Responsável por limpar e reinicializar todos os campos de entrada da tela de relatório de transações após uma operação bem-sucedida ou cancelada. O programa executa as seguintes ações: (1) Define MONTHLYL para -1 (posiciona cursor no campo MONTHLY); (2) Inicializa todos os campos de entrada com INITIALIZE: MONTHLYI, YEARLYI, CUSTOMI, SDTMMI, SDTDDI, SDTYYYYI, EDTMMI, EDTDDI, EDTYYYYI, CONFIRMI; (3) Limpa a mensagem WS-MESSAGE com SPACES. A inicialização define todos os campos para SPACES (para campos alfanuméricos) ou ZEROS (para campos numéricos). Tratamento de erros: nenhum tratamento específico implementado. Dependências: estrutura CORPT0AI, variável WS-MESSAGE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Preenchimento de Informações de Cabeçalho da Tela

Responsável por preencher os campos de cabeçalho da tela com informações do sistema e data/hora atuais. O programa executa as seguintes ações: (1) Obtém data e hora atuais usando FUNCTION CURRENT-DATE e armazena em WS-CURDATE-DATA (estrutura contendo ano, mês, dia, hora, minuto, segundo); (2) Preenche títulos: TITLE01O com CCDA-TITLE01, TITLE02O com CCDA-TITLE02; (3) Preenche identificação: TRNNAMEO com WS-TRANID ('CR00'), PGMNAMEO com WS-PGMNAME ('CORPT00C'); (4) Formata e preenche data: extrai mês (WS-CURDATE-MONTH) para WS-CURDATE-MM, dia (WS-CURDATE-DAY) para WS-CURDATE-DD, últimos 2 dígitos do ano (WS-CURDATE-YEAR(3:2)) para WS-CURDATE-YY, depois move WS-CURDATE-MM-DD-YY para CURDATEO (formato MM/DD/YY, ex: 03/15/24); (5) Formata e preenche hora: extrai horas (WS-CURTIME-HOURS) para WS-CURTIME-HH, minutos (WS-CURTIME-MINUTE) para WS-CURTIME-MM, segundos (WS-CURTIME-SECOND) para WS-CURTIME-SS, depois move WS-CURTIME-HH-MM-SS para CURTIMEO (formato HH:MM:SS, ex: 14:30:45). Tratamento de erros: nenhum tratamento específico implementado. Dependências: função COBOL FUNCTION CURRENT-DATE, estruturas COCOM01Y (contendo CCDA-TITLE01, CCDA-TITLE02), estrutura CORPT0AO.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CORPT00C" class="badge">CORPT00C</a>
</div>
 

### Listagem Paginada de Transações

Implementa a exibição de transações em formato paginado, permitindo que o usuário navegue através de um conjunto de transações armazenadas no arquivo TRANSACT. O sistema exibe 10 transações por página, com controle de navegação para frente (PF8) e para trás (PF7). A paginação mantém rastreamento do número da página atual (CDEMO-CT00-PAGE-NUM) e identifica se há próximas páginas disponíveis (NEXT-PAGE-FLG). O sistema inicia com página 0 e incrementa para 1 quando a primeira página de dados é carregada. Exemplo: Se existem 35 transações no arquivo, a página 1 exibe transações 1-10, página 2 exibe transações 11-20, página 3 exibe transações 21-30, e página 4 exibe transações 31-35. O sistema valida se o usuário está no topo (página 1) ou no final (última página) e exibe mensagens apropriadas ('You are already at the top of the page...' ou 'You have reached the bottom of the page...'). Dependências: arquivo TRANSACT, operações CICS STARTBR/READNEXT/READPREV/ENDBR para navegação sequencial de registros.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Busca de Transações por ID Numérico

Permite que o usuário inicie uma busca de transações fornecendo um ID de transação numérico (TRNIDINI). O sistema valida se o valor inserido é numérico antes de processar a busca. Se o campo estiver vazio ou contiver LOW-VALUES, a busca inicia do primeiro registro (LOW-VALUES). Se o campo contiver valores não-numéricos, o sistema exibe mensagem de erro 'Tran ID must be Numeric ...' e define o flag de erro (WS-ERR-FLG = 'Y'). O ID da transação é utilizado como chave para posicionar o cursor no arquivo TRANSACT através do comando CICS STARTBR. Regra de negócio: O ID deve ser estritamente numérico; caracteres alfabéticos ou especiais resultam em rejeição. Validação: TRNIDINI IS NUMERIC. Tratamento de erro: mensagem de erro exibida e cursor posicionado no campo de entrada (TRNIDINL = -1). Dependências: validação de entrada, operação STARTBR para posicionamento no arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Seleção e Detalhamento de Transação Individual

Implementa o mecanismo de seleção de uma transação individual da lista paginada para visualização de detalhes. O usuário marca uma transação com 'S' (ou 's' minúsculo) em um dos 10 campos de seleção (SEL0001I até SEL0010I) correspondentes às linhas exibidas. O sistema valida se o campo de seleção não está vazio e não contém LOW-VALUES, e se o ID da transação correspondente também não está vazio. Quando uma seleção válida é detectada, o sistema captura o ID da transação (TRNID01I até TRNID10I) e armazena em CDEMO-CT00-TRN-SELECTED. O programa então transfere o controle para COTRN01C (programa de detalhes da transação) através de XCTL, passando a área de comunicação (COMMAREA) com o contexto da transação selecionada. Regra de negócio: Apenas o caractere 'S' (maiúsculo ou minúsculo) é aceito como seleção válida; outros valores resultam em mensagem 'Invalid selection. Valid value is S'. Validação: CDEMO-CT00-TRN-SEL-FLG = 'S' OR 's'. Tratamento de erro: mensagem de erro exibida se seleção inválida. Dependências: programa COTRN01C para detalhes, COMMAREA para transferência de contexto, operação XCTL para transferência de controle.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Formatação e Exibição de Dados de Transação

Realiza a formatação e população dos dados de transação para exibição na tela. Para cada transação lida do arquivo TRANSACT, o sistema extrai e formata: (1) ID da transação (TRAN-ID) - campo de 16 caracteres; (2) Data da transação (TRAN-ORIG-TS) - convertida do timestamp para formato MM/DD/YY através de extração de componentes (ano, mês, dia); (3) Descrição da transação (TRAN-DESC) - texto descritivo; (4) Valor da transação (TRAN-AMT) - formatado como +99999999.99 (máximo 9 dígitos inteiros e 2 decimais, com sinal positivo). Exemplo de formatação: timestamp '2022-07-19 14:30:45' é convertido para '07/19/22'. O valor 1234.56 é exibido como '+1234.56', e 0.99 como '+0.99'. Os dados são mapeados para os campos de saída correspondentes (TRNID01I-TRNID10I, TDATE01I-TDATE10I, TDESC01I-TDESC10I, TAMT001I-TAMT010I) baseado no índice WS-IDX (1-10). Primeiro e último IDs de transação da página são armazenados em CDEMO-CT00-TRNID-FIRST e CDEMO-CT00-TRNID-LAST para suportar navegação. Dependências: estrutura TRAN-RECORD do arquivo TRANSACT, funções de manipulação de data/hora, mapeamento de campos de saída COTRN0AO.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Inicialização de Campos de Transação

Limpa e inicializa os campos de exibição de transação antes de popular com novos dados. Para cada posição de linha (1-10), o sistema define todos os campos relacionados (ID, data, descrição, valor) como SPACES. Isso garante que dados residuais de páginas anteriores não sejam exibidos. O procedimento INITIALIZE-TRAN-DATA é executado em loop para todas as 10 posições quando uma nova página é iniciada. Exemplo: Ao navegar para a página 2, todos os campos TRNID01I-TRNID10I, TDATE01I-TDATE10I, TDESC01I-TDESC10I, TAMT001I-TAMT010I são definidos como SPACES antes de popular com os dados da página 2. Isso previne a exibição de dados fantasma de páginas anteriores. Dependências: estrutura de mapeamento COTRN0AI/COTRN0AO.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Navegação para Página Anterior (PF7)

Implementa a funcionalidade de navegação para a página anterior quando o usuário pressiona a tecla PF7. O sistema verifica se o número da página atual (CDEMO-CT00-PAGE-NUM) é maior que 1. Se sim, executa PROCESS-PAGE-BACKWARD para carregar os 10 registros anteriores. Se o usuário já está na página 1 (topo), exibe mensagem 'You are already at the top of the page...' e não realiza navegação. O sistema utiliza READPREV para ler registros em ordem reversa. Lógica: Se CDEMO-CT00-PAGE-NUM > 1, decrementa a página em 1 e carrega dados. Caso contrário, exibe mensagem de aviso. O cursor é posicionado usando TRAN-ID armazenado em CDEMO-CT00-TRNID-FIRST (primeiro ID da página anterior). Dependências: operação CICS READPREV, controle de página, validação de limite inferior.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Navegação para Página Seguinte (PF8)

Implementa a funcionalidade de navegação para a página seguinte quando o usuário pressiona a tecla PF8. O sistema verifica o flag NEXT-PAGE-FLG (NEXT-PAGE-YES/NEXT-PAGE-NO) que foi definido durante a leitura da página anterior. Se NEXT-PAGE-YES está ativo, significa que há mais registros disponíveis, e o sistema executa PROCESS-PAGE-FORWARD para carregar os próximos 10 registros. Se NEXT-PAGE-NO está ativo, o usuário já está na última página, e a mensagem 'You are already at the bottom of the page...' é exibida. O flag NEXT-PAGE-FLG é determinado tentando ler um registro adicional após os 10 registros da página atual: se conseguir ler, há próxima página; se receber ENDFILE, não há. Lógica: Se NEXT-PAGE-YES, incrementa CDEMO-CT00-PAGE-NUM em 1 e carrega dados. Caso contrário, exibe mensagem de aviso. Dependências: flag NEXT-PAGE-FLG, operação CICS READNEXT, controle de página.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Leitura Sequencial Progressiva de Registros (READNEXT)

Executa leitura sequencial progressiva (para frente) de registros do arquivo TRANSACT usando o comando CICS READNEXT. O sistema mantém um cursor posicionado no arquivo através de STARTBR e lê registros consecutivos. Para cada página, o sistema lê até 10 registros (loop com WS-IDX de 1 a 10). Após ler os 10 registros da página, tenta ler um 11º registro para determinar se há próxima página (NEXT-PAGE-FLG). Tratamento de resposta: (1) DFHRESP(NORMAL) - registro lido com sucesso, continua processamento; (2) DFHRESP(ENDFILE) - fim do arquivo atingido, define TRANSACT-EOF = 'Y' e exibe 'You have reached the bottom of the page...'; (3) Outros códigos de resposta - erro na leitura, define WS-ERR-FLG = 'Y' e exibe 'Unable to lookup transaction...'. Validação: Verifica WS-RESP-CD e WS-REAS-CD para determinar sucesso ou tipo de erro. Dependências: CICS READNEXT, cursor posicionado por STARTBR, estrutura TRAN-RECORD.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Leitura Sequencial Regressiva de Registros (READPREV)

Executa leitura sequencial regressiva (para trás) de registros do arquivo TRANSACT usando o comando CICS READPREV. Utilizado para navegação para página anterior (PF7). O sistema mantém um cursor posicionado e lê registros em ordem reversa. Para navegação para trás, o sistema lê até 10 registros em ordem reversa (loop com WS-IDX de 10 para 1, decrementando). Após ler os 10 registros, tenta ler um 11º registro anterior para validar se há página anterior. Tratamento de resposta: (1) DFHRESP(NORMAL) - registro lido com sucesso, continua processamento; (2) DFHRESP(ENDFILE) - início do arquivo atingido, define TRANSACT-EOF = 'Y' e exibe 'You have reached the top of the page...'; (3) Outros códigos de resposta - erro na leitura, define WS-ERR-FLG = 'Y' e exibe 'Unable to lookup transaction...'. Validação: Verifica WS-RESP-CD e WS-REAS-CD. Dependências: CICS READPREV, cursor posicionado por STARTBR, estrutura TRAN-RECORD.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Posicionamento de Cursor no Arquivo (STARTBR)

Posiciona o cursor no arquivo TRANSACT para iniciar leitura sequencial. Utiliza o comando CICS STARTBR com a chave TRAN-ID. O sistema pode posicionar em três cenários: (1) Busca a partir de um ID específico fornecido pelo usuário (TRNIDINI); (2) Busca a partir do primeiro ID da página anterior (CDEMO-CT00-TRNID-FIRST) durante navegação para trás; (3) Busca a partir do último ID da página anterior (CDEMO-CT00-TRNID-LAST) durante navegação para frente. Se TRAN-ID = LOW-VALUES, posiciona no início do arquivo. Se TRAN-ID = HIGH-VALUES, posiciona no final do arquivo. Tratamento de resposta: (1) DFHRESP(NORMAL) - posicionamento bem-sucedido; (2) DFHRESP(NOTFND) - nenhum registro encontrado com a chave, define TRANSACT-EOF = 'Y' e exibe 'You are at the top of the page...'; (3) Outros códigos - erro, define WS-ERR-FLG = 'Y' e exibe 'Unable to lookup transaction...'. Validação: Verifica WS-RESP-CD e WS-REAS-CD. Dependências: CICS STARTBR, chave TRAN-ID (16 caracteres).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Encerramento de Navegação de Arquivo (ENDBR)

Encerra a navegação sequencial no arquivo TRANSACT após completar a leitura de uma página. Executa o comando CICS ENDBR para liberar o cursor e recursos associados. Deve ser chamado após STARTBR e operações de READNEXT/READPREV. O sistema chama ENDBR ao final de PROCESS-PAGE-FORWARD e PROCESS-PAGE-BACKWARD. Isso garante que o cursor não permaneça aberto, evitando contenção de recursos e permitindo que outros processos acessem o arquivo. Dependências: CICS ENDBR, cursor previamente aberto por STARTBR.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Tratamento de Entrada de Usuário e Validação de Teclas

Recebe e valida a entrada do usuário através do mapa COTRN0A. O sistema utiliza CICS RECEIVE para capturar dados do terminal. Valida as teclas de função pressionadas (EIBAID): (1) DFHENTER - processa seleção de transação ou busca; (2) DFHPF3 - retorna ao menu anterior (COMEN01C); (3) DFHPF7 - navega para página anterior; (4) DFHPF8 - navega para página seguinte; (5) Outras teclas - exibe erro 'Invalid key' e reposiciona cursor. Validação de campos: (1) TRNIDINI - deve ser numérico se preenchido; (2) SEL0001I-SEL0010I - deve conter 'S' ou 's' se preenchido; (3) Campos vazios ou LOW-VALUES são ignorados. Tratamento de erro: Se tecla inválida, define WS-ERR-FLG = 'Y', exibe mensagem CCDA-MSG-INVALID-KEY, e reposiciona cursor em TRNIDINI (TRNIDINL = -1). Dependências: CICS RECEIVE, mapa COTRN0A, validação de entrada.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Exibição de Tela de Lista de Transações

Envia a tela formatada de lista de transações para o terminal do usuário. Utiliza CICS SEND com mapa COTRN0A do mapset COTRN00. O sistema popula informações de cabeçalho (título, ID de transação, nome do programa, data/hora atual) e dados de transações (10 linhas com ID, data, descrição, valor). Dois modos de envio: (1) SEND-ERASE-YES (padrão) - envia com ERASE, limpando a tela anterior; (2) SEND-ERASE-NO - envia sem ERASE, mantendo conteúdo anterior (usado para mensagens de aviso). Campos de saída: TITLE01O, TITLE02O (títulos), TRNNAMEO (ID de transação CT00), PGMNAMEO (nome do programa COTRN00C), CURDATEO (data atual MM/DD/YY), CURTIMEO (hora atual HH:MM:SS), ERRMSGO (mensagem de erro/aviso), TRNID01O-TRNID10O, TDATE01O-TDATE10O, TDESC01O-TDESC10O, TAMT001O-TAMT010O (dados de transações), PAGENUMI (número da página). Dependências: CICS SEND, mapa COTRN0A, estrutura COTRN0AO.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### População de Informações de Cabeçalho da Tela

Popula as informações de cabeçalho da tela com dados estáticos e dinâmicos. Informações estáticas: (1) TITLE01O - título principal (CCDA-TITLE01); (2) TITLE02O - subtítulo (CCDA-TITLE02); (3) TRNNAMEO - ID de transação 'CT00'; (4) PGMNAMEO - nome do programa 'COTRN00C'. Informações dinâmicas: (1) CURDATEO - data atual obtida via FUNCTION CURRENT-DATE, formatada como MM/DD/YY; (2) CURTIMEO - hora atual obtida via FUNCTION CURRENT-DATE, formatada como HH:MM:SS. Exemplo: Se data/hora atual é 2022-07-19 14:30:45, CURDATEO = '07/19/22' e CURTIMEO = '14:30:45'. Extração de componentes: ano (posição 1-4), mês (posição 6-7), dia (posição 9-10), hora (posição 12-13), minuto (posição 15-16), segundo (posição 18-19). Dependências: FUNCTION CURRENT-DATE, estrutura COTRN0AO, constantes CCDA-TITLE01/CCDA-TITLE02.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Gerenciamento de Contexto de Programa e Transferência de Controle

Gerencia o contexto de execução do programa e transferência de controle para outros programas. Mantém informações de contexto na COMMAREA: (1) CDEMO-PGM-REENTER - flag indicando se é reentrada (primeira execução vs. retorno de tecla); (2) CDEMO-TO-PROGRAM - programa destino para transferência; (3) CDEMO-FROM-PROGRAM - programa de origem (COTRN00C); (4) CDEMO-FROM-TRANID - ID de transação de origem (CT00); (5) CDEMO-PGM-CONTEXT - contexto numérico (0 para lista de transações). Na primeira execução (EIBCALEN = 0), retorna ao programa anterior (COSGN00C). Em reentrada (CDEMO-PGM-REENTER = TRUE), processa entrada do usuário. Ao selecionar uma transação, transfere para COTRN01C (detalhes) via XCTL. Ao pressionar PF3, transfere para COMEN01C (menu) via XCTL. Ao retornar sem seleção, transfere para COSGN00C via XCTL. Dependências: COMMAREA, CICS XCTL, programas COTRN01C, COMEN01C, COSGN00C.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Retorno ao Programa Anterior

Implementa o retorno ao programa anterior quando o usuário pressiona PF3 ou quando não há COMMAREA na entrada. Se CDEMO-TO-PROGRAM está vazio ou contém SPACES/LOW-VALUES, define como 'COSGN00C' (programa de login/menu principal). Define CDEMO-FROM-TRANID = 'CT00' e CDEMO-FROM-PROGRAM = 'COTRN00C' para rastreamento. Define CDEMO-PGM-CONTEXT = 0. Executa CICS XCTL para transferir controle ao programa anterior, passando a COMMAREA. Dependências: CICS XCTL, COMMAREA, programa COSGN00C.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Processamento de Entrada Inicial (ENTER)

Processa a primeira entrada do usuário quando a tecla ENTER é pressionada. Realiza as seguintes ações: (1) Valida o ID de transação inserido (TRNIDINI) - deve ser numérico ou vazio; (2) Inicializa a página para 0; (3) Executa PROCESS-PAGE-FORWARD para carregar a primeira página de transações; (4) Se nenhum erro, limpa o campo de saída TRNIDINO. Se TRNIDINI contém caracteres não-numéricos, exibe erro 'Tran ID must be Numeric ...' e reposiciona cursor. Se TRNIDINI está vazio, inicia busca do primeiro registro (LOW-VALUES). Dependências: validação numérica, PROCESS-PAGE-FORWARD, inicialização de página.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN00C" class="badge">COTRN00C</a>
</div>
 

### Consulta de Detalhes de Transação Individual

Esta subtarefa implementa a funcionalidade de visualização de detalhes completos de uma transação específica a partir do arquivo TRANSACT. O programa recebe um ID de transação como entrada e recupera todos os dados associados a essa transação.

Regras de Negócio Implementadas:
- O ID da transação (TRAN-ID) é obrigatório e não pode estar vazio ou conter apenas espaços em branco
- A transação deve existir no arquivo TRANSACT para ser recuperada com sucesso
- Os dados da transação são apresentados em um formato estruturado na tela COTRN1A

Campos de Dados Recuperados:
- TRAN-ID: Identificador único da transação (até 16 caracteres)
- TRAN-CARD-NUM: Número do cartão de crédito associado
- TRAN-TYPE-CD: Código do tipo de transação
- TRAN-CAT-CD: Código da categoria da transação
- TRAN-SOURCE: Fonte/origem da transação
- TRAN-AMT: Valor da transação (formato numérico com até 8 dígitos inteiros e 2 decimais, exemplo: +99999999.99)
- TRAN-DESC: Descrição da transação
- TRAN-ORIG-TS: Timestamp de origem/criação da transação
- TRAN-PROC-TS: Timestamp de processamento da transação
- TRAN-MERCHANT-ID: Identificador do comerciante
- TRAN-MERCHANT-NAME: Nome do comerciante
- TRAN-MERCHANT-CITY: Cidade do comerciante
- TRAN-MERCHANT-ZIP: CEP/código postal do comerciante

Validação de Entrada:
- Se o campo TRNIDINI (ID da transação de entrada) estiver vazio ou contiver apenas LOW-VALUES, o programa exibe a mensagem de erro: 'Tran ID can NOT be empty...'
- O campo é marcado com cursor (-1) para indicar ao usuário que deve ser preenchido

Tratamento de Erros:
- DFHRESP(NORMAL): Transação encontrada com sucesso, dados são exibidos
- DFHRESP(NOTFND): Transação não encontrada no arquivo TRANSACT. Mensagem exibida: 'Transaction ID NOT found...'. O campo de entrada é marcado para correção
- DFHRESP(OTHER): Erro genérico na leitura do arquivo. Mensagem exibida: 'Unable to lookup Transaction...'. Código de resposta (WS-RESP-CD) e código de razão (WS-REAS-CD) são exibidos no console para diagnóstico

Dependências:
- Arquivo TRANSACT: Arquivo de dados CICS que armazena os registros de transações
- Mapa COTRN1A do mapset COTRN01: Interface de usuário para exibição dos dados
- Estrutura COCOM01Y: Contém informações de contexto da aplicação CardDemo
- Estrutura COTRN01: Define a estrutura do registro de transação
- Estrutura CVTRA05Y: Estrutura de dados de transação
- Estrutura CSMSG01Y: Mensagens do sistema

Fluxo de Processamento:
1. Usuário insere o ID da transação no campo TRNIDINI
2. Programa valida se o campo não está vazio
3. Se válido, executa comando CICS READ com UPDATE para recuperar o registro
4. Se encontrado, popula todos os campos de saída com os dados da transação
5. Se não encontrado ou erro, exibe mensagem de erro apropriada
6. Tela é enviada ao usuário com os dados ou mensagem de erro
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COTRN01C" class="badge">COTRN01C</a>
</div>
 

### Limpeza e Recriação de Arquivo de Transações VSAM

Este subtask é responsável pela preparação do ambiente de armazenamento de transações antes do processamento de relatórios. Executa a exclusão de estruturas VSAM existentes (AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS) e recria um novo cluster VSAM KSDS (Keyed Sequential Data Set) com especificações otimizadas. O cluster é configurado com: tamanho de chave de 32 bytes começando na posição 0, tamanho de registro fixo de 350 bytes, opções de compartilhamento (2,3) permitindo múltiplos leitores e um escritor, alocação de 1 cilindro inicial com 5 cilindros de extensão, e tamanho de CI (Control Interval) de 4096 bytes. O programa IDCAMS é utilizado para gerenciar essas operações. Em caso de falha na exclusão anterior, a condição MAXCC é resetada para 0 para permitir continuação do processo. Este subtask garante que o arquivo de transações esteja limpo e pronto para receber dados ordenados, evitando conflitos de dados duplicados ou corrompidos de execuções anteriores.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREASTMT" class="badge">CREASTMT</a>
</div>
 

### Ordenação e Reorganização de Dados de Transações

Este subtask realiza a ordenação e reorganização do arquivo de transações VSAM existente (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) em um arquivo sequencial intermediário (AWS.M2.CARDDEMO.TRXFL.SEQ). O programa SORT é utilizado com as seguintes especificações: ordena por dois campos-chave em ordem ascendente (A) - primeiro pela posição 263 com 16 caracteres (número do cartão), depois pela posição 1 com 16 caracteres (ID da transação). O registro de saída é reorganizado com OUTREC FIELDS para reposicionar os dados: posição 1-16 recebe o número do cartão (posição 263-278 da entrada), posição 17-278 recebe os dados da transação (posição 1-262 da entrada), e posição 279-328 recebe informações adicionais (posição 279-328 da entrada). O arquivo de saída é configurado com LRECL=350, BLKSIZE=3500, RECFM=FB (Fixed Block), alocado em 1 cilindro com 1 cilindro de extensão. Este subtask garante que as transações sejam agrupadas por cartão e ordenadas por ID de transação, facilitando a geração de extratos consolidados por cliente.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREASTMT" class="badge">CREASTMT</a>
</div>
 

### Reprodução de Dados Ordenados para Arquivo VSAM

Este subtask transfere os dados ordenados do arquivo sequencial intermediário (AWS.M2.CARDDEMO.TRXFL.SEQ) para o novo arquivo VSAM KSDS (AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS) utilizando o programa IDCAMS com o comando REPRO (Reproduce). Este processo copia registros mantendo a estrutura e ordem estabelecida na etapa anterior, populando o índice VSAM automaticamente baseado na chave primária (número do cartão + ID da transação). O comando REPRO garante integridade referencial e validação de chaves durante a cópia. Este subtask é executado condicionalmente apenas se a etapa anterior de ordenação foi bem-sucedida (COND=(0,NE) significa executar se o código de retorno anterior não for 0). A reprodução é essencial para transformar dados sequenciais em uma estrutura indexada que permite acesso rápido por cartão durante a geração de extratos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREASTMT" class="badge">CREASTMT</a>
</div>
 

### Limpeza de Arquivos de Relatórios Anteriores

Este subtask remove os arquivos de relatórios gerados em execuções anteriores do job para evitar conflitos e garantir que apenas os dados mais recentes sejam utilizados. Utiliza o programa IEFBR14 (utilidade de branch) para deletar dois arquivos: AWS.M2.CARDDEMO.STATEMNT.HTML (relatório em formato HTML com LRECL=80, BLKSIZE=3200) e AWS.M2.CARDDEMO.STATEMNT.PS (relatório em formato texto com LRECL=80, BLKSIZE=8000). Ambos os arquivos são alocados em 1 cilindro com 1 cilindro de extensão. A disposição (MOD,DELETE,DELETE) indica que os arquivos devem ser modificados, deletados após a execução, e deletados em caso de erro. Este subtask é executado condicionalmente (COND=(0,NE)) apenas se as etapas anteriores foram bem-sucedidas. A limpeza é crítica para evitar que dados obsoletos sejam incluídos nos novos relatórios e para liberar espaço em disco.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREASTMT" class="badge">CREASTMT</a>
</div>
 

### Geração de Extratos em Formato Texto e HTML

Este subtask executa o programa COBOL CBSTM03A que gera os extratos de cartão de crédito em dois formatos: texto (PS - Physical Sequential) e HTML. O programa lê dados de múltiplas fontes: arquivo VSAM de transações reorganizadas (AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS), arquivo de referência cruzada de cartões (AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS), arquivo de dados de contas (AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS), e arquivo de dados de clientes (AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS). O programa processa cada cartão presente no arquivo XREF, consolidando todas as transações associadas e gerando um extrato individual. O arquivo de saída em texto (STMTFILE) é configurado com LRECL=80, BLKSIZE=8000, RECFM=FB, alocado em 1 cilindro com 1 cilindro de extensão. O arquivo HTML (HTMLFILE) é configurado com LRECL=100, BLKSIZE=800, RECFM=FB, também alocado em 1 cilindro com 1 cilindro de extensão. O programa demonstra o uso de sub-rotinas COBOL para modularização de código. Este subtask é executado condicionalmente (COND=(0,NE)) apenas se todas as etapas anteriores foram bem-sucedidas. O programa acessa a biblioteca de carregamento (STEPLIB) para localizar módulos compilados. Este subtask é o núcleo da funcionalidade de geração de relatórios, consolidando dados de múltiplas fontes em extratos legíveis para clientes.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREASTMT" class="badge">CREASTMT</a>
</div>
 

### Rastreamento e Contabilização de Registros Processados

Esta subtarefa implementa o rastreamento detalhado de todos os registros processados durante a exportação de dados de autorização. O componente mantém múltiplos contadores para diferentes tipos de registros: (1) WS-NO-SUMRY-READ: contador de segmentos raiz (resumo de autorização) lidos do IMS, incrementado em +1 cada vez que um segmento PAUTSUM0 é recuperado com sucesso (status PCB = espaço em branco); (2) WS-NO-DTL-READ: contador de segmentos filhos (detalhes de autorização) lidos do IMS, incrementado em +1 cada vez que um segmento PAUTDTL1 é recuperado com sucesso; (3) WS-AUTH-SMRY-PROC-CNT: contador de autorizações resumidas processadas, incrementado em +1 para cada segmento raiz lido; (4) WS-NO-SUMRY-DELETED: contador de segmentos raiz deletados (variável reservada para futuro uso); (5) WS-NO-DTL-DELETED: contador de segmentos filhos deletados (variável reservada para futuro uso); (6) WS-TOT-REC-WRITTEN: contador total de registros escritos em arquivos de saída (variável reservada para futuro uso). Regras de negócio: (1) Cada segmento raiz lido incrementa simultaneamente WS-NO-SUMRY-READ e WS-AUTH-SMRY-PROC-CNT; (2) Cada segmento filho lido incrementa WS-NO-DTL-READ; (3) Os contadores são inicializados com valor 0 no início do programa; (4) Os contadores utilizam formato COMP (binary) para otimização de performance em ambiente mainframe; (5) Os contadores são definidos como PIC S9(8) permitindo valores de -99.999.999 a +99.999.999. Exemplo de cálculo: Se o programa processa 150 segmentos raiz com média de 3 segmentos filhos cada, o resultado seria WS-NO-SUMRY-READ = 150, WS-NO-DTL-READ = 450, WS-AUTH-SMRY-PROC-CNT = 150. Tratamento de erros: Os contadores continuam sendo incrementados mesmo em caso de erros de validação (como PA-ACCT-ID não numérico), permitindo auditoria completa do processamento. Dependências: Os contadores dependem da lógica de leitura de segmentos IMS nos procedimentos 2000-FIND-NEXT-AUTH-SUMMARY e 3000-FIND-NEXT-AUTH-DTL.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/DBUNLDGS" class="badge">DBUNLDGS</a>
</div>
 

### Geração de Relatório de Transações Rejeitadas

Este subtask cria um arquivo de rejeições (DALYREJS) contendo todos os registros de transações que falharam na validação ou processamento. O arquivo é criado com formato fixo de 430 bytes por registro e inclui: (1) Registro original da transação rejeitada; (2) Código de erro específico indicando o motivo da rejeição; (3) Timestamp de rejeição; (4) Mensagem descritiva do erro. Os códigos de erro incluem: '001' - Cartão não encontrado, '002' - Conta inativa, '003' - Valor inválido, '004' - Duplicata detectada, '005' - Categoria não encontrada, '006' - Erro de I/O no VSAM. O arquivo é catalogado com versão incremental (+1) permitindo rastreamento histórico de rejeições. As regras de negócio incluem: (1) Todas as rejeições devem ser registradas para auditoria; (2) Rejeições são agrupadas por tipo de erro; (3) Relatório deve estar disponível para análise dentro de 1 hora após conclusão do processamento. O tratamento de erros inclui: garantia de que nenhuma rejeição seja perdida mesmo em caso de falha do job, e sincronização com o arquivo mestre de transações. Dependências incluem acesso ao dataset DALYREJS e informações de todas as transações processadas.
 

#### Referências
<div class="badges">
  <a href="/BATCH/POSTTRAN" class="badge">POSTTRAN</a>
</div>
 

### Limpeza e Preparação de Arquivo de Relatório

Esta subtarefa é responsável pela limpeza e preparação do arquivo de saída de relatório antes do processamento. O componente executa a exclusão do arquivo de relatório existente (AWS.M2.CARDDEMO.TCATBALF.REPT) utilizando o programa IEFBR14 com disposição MOD (modificar) e DELETE (deletar). A tarefa aloca espaço em disco (SYSDA) com 1 cilindro primário e 1 cilindro secundário, com liberação automática de espaço não utilizado (RLSE). Isso garante que cada execução do job comece com um arquivo limpo, evitando duplicação de dados de relatórios anteriores. O tratamento de erro é implícito - se o arquivo não existir, a disposição MOD permite que o job continue sem falha. A tarefa é essencial para manter a integridade dos dados de relatório e preparar o ambiente para a próxima etapa de processamento.
 

#### Referências
<div class="badges">
  <a href="/BATCH/PRTCATBL" class="badge">PRTCATBL</a>
</div>
 

### Filtragem, Ordenação e Formatação de Dados de Saldo de Categoria

Esta subtarefa executa a filtragem, ordenação e formatação dos dados de saldo de categoria de transação para gerar o relatório final. Utiliza o programa SORT com as seguintes operações: (1) Leitura do arquivo de backup descarregado (AWS.M2.CARDDEMO.TCATBALF.BKUP(+1)); (2) Definição de campos simbólicos via SYMNAMES: TRANCAT-ACCT-ID (posições 1-11, formato numérico zoneado), TRANCAT-TYPE-CD (posições 12-13, formato caractere), TRANCAT-CD (posições 14-17, formato numérico zoneado), TRAN-CAT-BAL (posições 18-28, formato numérico zoneado); (3) Ordenação em ordem ascendente (A) por três chaves: ID da Conta, Código de Tipo de Transação e Código de Categoria; (4) Reformatação de saída (OUTREC) com campos separados por espaço (X), incluindo formatação de moeda para o saldo (EDIT=(TTTTTTTTT.TT)) convertendo o valor numérico para formato decimal com 2 casas decimais, exemplo: valor 123456789 é formatado como 1234567.89, com 9 espaços adicionais de preenchimento. O arquivo de saída possui LRECL=40 bytes, RECFM=FB (registro fixo), BLKSIZE=0 (tamanho automático), armazenado em 1 cilindro com liberação automática. A ordenação multi-chave permite análise hierárquica dos dados por conta, tipo e categoria. O tratamento de erro inclui logging automático via SYSOUT. A tarefa depende do sucesso da etapa anterior de descarregamento e produz o relatório final formatado para consumo por usuários finais.
 

#### Referências
<div class="badges">
  <a href="/BATCH/PRTCATBL" class="badge">PRTCATBL</a>
</div>
 
 
 