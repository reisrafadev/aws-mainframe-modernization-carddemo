# Processamento em Lote de Cálculo de Juros e Validação de Transações de Cartão de Crédito

## História de Usuário
Como um analista de operações de cartão de crédito, eu quero processar em lote o cálculo de juros por categoria de transação e validar transações diárias com verificação de cartão e conta, para que os juros sejam corretamente acumulados nas contas e apenas transações válidas sejam lançadas no sistema.


## Critérios de Aceitação

1. DADO que o programa inicia com todos os arquivos de entrada disponíveis (TCATBAL-FILE, XREF-FILE, DISCGRP-FILE, ACCOUNT-FILE, DALYTRAN-FILE) QUANDO o programa executa a abertura de arquivos ENTÃO todos os cinco arquivos devem ser abertos com sucesso (status '00') e APPL-RESULT deve ser definido como 0 (APPL-AOK)

2. DADO que o programa lê registros sequencialmente do arquivo TCATBAL-FILE QUANDO cada registro é lido com sucesso ENTÃO o contador WS-RECORD-COUNT deve ser incrementado e o registro deve ser armazenado em TRAN-CAT-BAL-RECORD para processamento posterior

3. DADO que há mudança de ID de conta detectada na leitura sequencial (TRANCAT-ACCT-ID NOT= WS-LAST-ACCT-NUM) QUANDO a mudança é detectada ENTÃO a conta anterior deve ser atualizada com juros acumulados antes de processar a nova conta

4. DADO que um ID de conta é identificado QUANDO a recuperação de dados da conta é executada ENTÃO o registro ACCOUNT-RECORD deve ser lido do arquivo ACCOUNT-FILE com acesso aleatório contendo 289 bytes de dados incluindo ACCT-CURR-BAL, ACCT-CURR-CYC-CREDIT e ACCT-CURR-CYC-DEBIT

5. DADO que um ID de conta é identificado QUANDO a recuperação de referência cruzada é executada ENTÃO o registro CARD-XREF-RECORD deve ser lido do arquivo XREF-FILE contendo XREF-CARD-NUM (16 caracteres), XREF-CUST-NUM (9 dígitos) e XREF-ACCT-ID (11 dígitos)

6. DADO que uma categoria de transação é processada QUANDO a taxa de juros é recuperada do arquivo DISCGRP-FILE ENTÃO o campo DIS-INT-RATE deve ser obtido usando chave composta (ID do Grupo, Código de Tipo, Código de Categoria); se não encontrado, deve tentar taxa padrão com grupo 'DEFAULT'; se também não encontrado, DIS-INT-RATE deve ser definido como 0

7. DADO que TRAN-CAT-BAL e DIS-INT-RATE são conhecidos QUANDO o cálculo de juros mensal é executado ENTÃO WS-MONTHLY-INT deve ser calculado usando a fórmula (TRAN-CAT-BAL * DIS-INT-RATE) / 1200 com precisão de 2 casas decimais (PIC S9(09)V99)

8. DADO que o cálculo de juros resulta em WS-MONTHLY-INT > 0 QUANDO o juros é acumulado ENTÃO WS-MONTHLY-INT deve ser adicionado a WS-TOTAL-INT para acumulação por conta

9. DADO que WS-MONTHLY-INT é calculado com sucesso QUANDO um registro de transação de juros é gerado ENTÃO o registro deve conter: ID da Transação (PARM-DATE + WS-TRANID-SUFFIX incrementado), Tipo '01', Categoria '05', Fonte 'System', Descrição 'Int. for a/c ' + ACCT-ID, Valor WS-MONTHLY-INT, Cartão XREF-CARD-NUM, Timestamp Original e Processamento em formato DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000)

10. DADO que WS-TRANID-SUFFIX é utilizado QUANDO cada transação de juros é gerada ENTÃO WS-TRANID-SUFFIX deve ser incrementado para garantir unicidade de ID de transação

11. DADO que um registro de transação de juros é criado QUANDO o registro é escrito no arquivo TRANSACT-FILE ENTÃO o status deve ser '00' (sucesso) e o registro deve ser persistido sequencialmente

12. DADO que há mudança de ID de conta ou fim de arquivo QUANDO a atualização de saldo da conta é executada ENTÃO ACCT-CURR-BAL deve ser incrementado por WS-TOTAL-INT, ACCT-CURR-CYC-CREDIT deve ser resetado para 0, ACCT-CURR-CYC-DEBIT deve ser resetado para 0, e a operação REWRITE deve ser executada com status '00'

13. DADO que é a primeira conta processada QUANDO a atualização de saldo é executada ENTÃO a primeira conta não deve ser atualizada na primeira mudança (WS-FIRST-TIME = 'Y')

14. DADO que o timestamp do sistema é obtido via FUNCTION CURRENT-DATE QUANDO a formatação para padrão DB2 é executada ENTÃO o timestamp deve ser convertido de EEEE-MM-DD-UU.MM.SS.HH0000 para YYYY-MM-DD-HH.MM.SS.MIL0000 com separadores corretos (hífens e pontos)

15. DADO que o programa lê registros do arquivo DALYTRAN-FILE QUANDO cada registro é lido com sucesso ENTÃO o contador WS-TRANSACTION-COUNT deve ser incrementado e o registro deve conter FD-TRAN-ID (16 caracteres) e FD-CUST-DATA (334 caracteres)

16. DADO que uma transação diária é lida QUANDO a validação de referência cruzada é executada ENTÃO o número de cartão (DALYTRAN-CARD-NUM) deve ser buscado no arquivo XREF-FILE; se encontrado (NOT INVALID KEY), XREF-CARD-NUM, XREF-ACCT-ID e XREF-CUST-ID devem ser extraídos; se não encontrado (INVALID KEY), WS-XREF-READ-STATUS deve ser definido como 4 e a transação deve ser rejeitada com código 100 e descrição 'INVALID CARD NUMBER FOUND'

17. DADO que a validação de referência cruzada foi bem-sucedida QUANDO a leitura de dados de conta é executada ENTÃO o ID da conta (XREF-ACCT-ID) deve ser buscado no arquivo ACCOUNT-FILE; se encontrado (NOT INVALID KEY), o registro ACCOUNT-RECORD deve ser lido com 300 caracteres (11 de ID + 289 de dados); se não encontrado (INVALID KEY), WS-ACCT-READ-STATUS deve ser definido como 4 e a transação deve ser rejeitada com código 101 e descrição 'ACCOUNT RECORD NOT FOUND'

18. DADO que os dados de conta são recuperados QUANDO a validação de limite de crédito é executada ENTÃO WS-TEMP-BAL deve ser calculado como (ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT); se WS-TEMP-BAL > ACCT-CREDIT-LIMIT, a transação deve ser rejeitada com código 102 e descrição 'OVERLIMIT TRANSACTION'

19. DADO que a data de expiração do cartão é conhecida QUANDO a validação de expiração é executada ENTÃO a data da transação (primeiros 10 caracteres de DALYTRAN-ORIG-TS) deve ser comparada com ACCT-EXPIRAION-DATE; se a transação for posterior à expiração, deve ser rejeitada com código 103 e descrição 'TRANSACTION RECEIVED AFTER ACCT EXPIRATION'

20. DADO que todas as validações foram bem-sucedidas QUANDO a transação é lançada ENTÃO WS-VALIDATION-FAIL-REASON deve permanecer 0 e a transação deve prosseguir para lançamento no arquivo TRANSACT-FILE

21. DADO que uma transação é validada com sucesso QUANDO a atualização de saldos por categoria é executada ENTÃO o arquivo TCATBAL-FILE deve ser consultado com chave composta (FD-TRANCAT-ACCT-ID, FD-TRANCAT-TYPE-CD, FD-TRANCAT-CD); se o registro não existir (INVALID KEY), um novo registro deve ser criado com TRAN-CAT-BAL = DALYTRAN-AMT; se existir, TRAN-CAT-BAL deve ser incrementado por DALYTRAN-AMT

22. DADO que o saldo por categoria foi atualizado QUANDO a atualização de saldo da conta é executada ENTÃO ACCT-CURR-BAL deve ser incrementado por DALYTRAN-AMT; se DALYTRAN-AMT >= 0, ACCT-CURR-CYC-CREDIT deve ser incrementado; se DALYTRAN-AMT < 0, ACCT-CURR-CYC-DEBIT deve ser incrementado

23. DADO que a atualização de saldo da conta é executada QUANDO a operação REWRITE é realizada ENTÃO o status deve ser '00'; se ocorrer INVALID KEY, a transação deve ser rejeitada com código 109 e descrição 'ACCOUNT RECORD NOT FOUND'

24. DADO que uma transação falha em qualquer validação QUANDO o registro de rejeição é criado ENTÃO o arquivo DALYREJS-FILE deve receber um registro contendo: dados originais da transação (350 caracteres) + trailer de validação (80 caracteres com código de falha e descrição)

25. DADO que uma transação é rejeitada QUANDO o registro é escrito no arquivo DALYREJS-FILE ENTÃO o contador WS-REJECT-COUNT deve ser incrementado e o status de escrita deve ser '00'

26. DADO que o processamento de transações é concluído QUANDO o programa finaliza ENTÃO todos os arquivos devem ser fechados com sucesso (status '00'), mensagens de início e fim devem ser exibidas, e se WS-REJECT-COUNT > 0, o código de retorno deve ser 4

27. DADO que ocorre um erro de I/O em qualquer operação de arquivo QUANDO o tratamento de erro é executado ENTÃO APPL-RESULT deve ser definido como 12, uma mensagem de erro deve ser exibida, o status do arquivo deve ser convertido para formato legível (IO-STATUS-04), e o programa deve executar ABEND com código 999

28. DADO que o status de arquivo é '10' (EOF) em leitura sequencial QUANDO o tratamento de EOF é executado ENTÃO END-OF-FILE ou END-OF-DAILY-TRANS-FILE deve ser definido como 'Y' e o loop de processamento deve ser encerrado

29. DADO que uma transação de juros é gerada com PARM-DATE = '2025042901' e WS-TRANID-SUFFIX = 000001 QUANDO o ID da transação é construído ENTÃO TRAN-ID deve ser '2025042901000001'

30. DADO que TRAN-CAT-BAL = 100000 (R$ 1.000,00) e DIS-INT-RATE = 1800 (18% ao ano) QUANDO o cálculo de juros é executado ENTÃO WS-MONTHLY-INT deve ser (100000 * 1800) / 1200 = 150000 (R$ 1.500,00 de juros mensais)

31. DADO que ACCT-CURR-BAL = 500000 (R$ 5.000,00) e WS-TOTAL-INT = 150000 (R$ 1.500,00) QUANDO a atualização de saldo é executada ENTÃO o novo ACCT-CURR-BAL deve ser 650000 (R$ 6.500,00)

32. DADO que ACCT-CURR-CYC-CREDIT = 5000, ACCT-CURR-CYC-DEBIT = 2000, DALYTRAN-AMT = 3500 e ACCT-CREDIT-LIMIT = 6000 QUANDO a validação de limite é executada ENTÃO WS-TEMP-BAL = 6500 e a transação deve ser rejeitada pois 6500 > 6000

33. DADO que ACCT-CURR-BAL = 1000,00, ACCT-CURR-CYC-CREDIT = 5000,00, ACCT-CURR-CYC-DEBIT = 2000,00 e DALYTRAN-AMT = 250,00 QUANDO a atualização de saldos é executada ENTÃO ACCT-CURR-BAL = 1250,00, ACCT-CURR-CYC-CREDIT = 5250,00 e ACCT-CURR-CYC-DEBIT = 2000,00

34. DADO que DALYTRAN-AMT = -100,00 QUANDO a atualização de saldos é executada ENTÃO ACCT-CURR-CYC-DEBIT deve ser incrementado (não ACCT-CURR-CYC-CREDIT)

35. DADO que CURRENT-DATE retorna '2025-04-29-14.35.42.12' QUANDO a formatação de timestamp é executada ENTÃO DB2-FORMAT-TS deve ser '2025-04-29-14.35.42.12.0000'
 
 


## Cenários de Teste

1. Verificar que todos os cinco arquivos (TCATBAL-FILE, XREF-FILE, DISCGRP-FILE, ACCOUNT-FILE, TRANSACT-FILE) são abertos com sucesso no início do programa e APPL-RESULT é definido como 0

2. Confirmar que quando um arquivo não pode ser aberto, uma mensagem de erro descritiva é exibida, o status é convertido para formato legível e o programa executa ABEND com código 999

3. Validar que o programa lê sequencialmente todos os registros do arquivo TCATBAL-FILE até encontrar status '10' (EOF) e WS-RECORD-COUNT reflete o número total de registros lidos

4. Verificar que quando há mudança de ID de conta (TRANCAT-ACCT-ID NOT= WS-LAST-ACCT-NUM), a conta anterior é atualizada com juros acumulados antes de processar a nova conta

5. Confirmar que quando a primeira conta é processada, WS-FIRST-TIME = 'Y' impede a atualização incorreta

6. Validar que a recuperação de dados da conta retorna ACCOUNT-RECORD com 289 bytes de dados quando o status é '00'

7. Verificar que quando a conta não é encontrada (status '23'), uma mensagem de erro é exibida mas o processamento continua

8. Confirmar que a recuperação de referência cruzada retorna XREF-CARD-NUM, XREF-CUST-NUM e XREF-ACCT-ID quando encontrado

9. Validar que a taxa de juros é recuperada do arquivo DISCGRP-FILE usando chave composta (Grupo, Tipo, Categoria)

10. Verificar que quando a taxa específica não é encontrada, o programa tenta recuperar a taxa padrão com grupo 'DEFAULT'

11. Confirmar que quando nenhuma taxa é encontrada, DIS-INT-RATE é definido como 0 e nenhum juros é calculado

12. Validar que o cálculo de juros mensal usa a fórmula correta: (TRAN-CAT-BAL * DIS-INT-RATE) / 1200

13. Verificar que WS-MONTHLY-INT é armazenado com precisão de 2 casas decimais (PIC S9(09)V99)

14. Confirmar que WS-MONTHLY-INT é acumulado em WS-TOTAL-INT para cada categoria da mesma conta

15. Validar que quando há mudança de conta, WS-TOTAL-INT é adicionado a ACCT-CURR-BAL e WS-TOTAL-INT é resetado para 0

16. Verificar que cada registro de transação de juros gerado contém todos os campos obrigatórios: TRAN-ID, TRAN-TYPE-CD ('01'), TRAN-CAT-CD ('05'), TRAN-SOURCE ('System'), TRAN-DESC, TRAN-AMT, TRAN-CARD-NUM, TRAN-ORIG-TS, TRAN-PROC-TS

17. Confirmar que WS-TRANID-SUFFIX é incrementado a cada transação de juros para garantir unicidade

18. Validar que o timestamp é formatado corretamente em padrão DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000)

19. Verificar que registros de transação de juros são escritos sequencialmente no arquivo TRANSACT-FILE com status '00'

20. Confirmar que a operação REWRITE atualiza ACCT-CURR-BAL, reseta ACCT-CURR-CYC-CREDIT e ACCT-CURR-CYC-DEBIT para 0

21. Validar que o programa lê sequencialmente todos os registros do arquivo DALYTRAN-FILE até encontrar status '10' (EOF)

22. Verificar que WS-TRANSACTION-COUNT é incrementado para cada transação lida com sucesso

23. Confirmar que quando uma transação diária é lida, FD-TRAN-ID (16 caracteres) e FD-CUST-DATA (334 caracteres) são extraídos corretamente

24. Validar que a validação de referência cruzada busca o número de cartão no arquivo XREF-FILE com acesso aleatório

25. Verificar que quando o cartão é encontrado, XREF-CARD-NUM, XREF-ACCT-ID e XREF-CUST-ID são extraídos

26. Confirmar que quando o cartão não é encontrado (INVALID KEY), WS-XREF-READ-STATUS é definido como 4 e a transação é rejeitada com código 100

27. Validar que a leitura de dados de conta busca o ID da conta no arquivo ACCOUNT-FILE com acesso aleatório

28. Verificar que quando a conta é encontrada, ACCOUNT-RECORD com 300 caracteres é lido

29. Confirmar que quando a conta não é encontrada (INVALID KEY), WS-ACCT-READ-STATUS é definido como 4 e a transação é rejeitada com código 101

30. Validar que a validação de limite de crédito calcula WS-TEMP-BAL = ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT

31. Verificar que quando WS-TEMP-BAL > ACCT-CREDIT-LIMIT, a transação é rejeitada com código 102

32. Confirmar que a validação de expiração compara a data da transação (primeiros 10 caracteres de DALYTRAN-ORIG-TS) com ACCT-EXPIRAION-DATE

33. Validar que quando a transação é posterior à expiração, é rejeitada com código 103

34. Verificar que quando todas as validações são bem-sucedidas, WS-VALIDATION-FAIL-REASON permanece 0

35. Confirmar que a atualização de saldos por categoria tenta ler o registro com chave composta (ACCT-ID, TIPO, CATEGORIA)

36. Validar que quando o registro não existe (INVALID KEY), um novo registro é criado com TRAN-CAT-BAL = DALYTRAN-AMT

37. Verificar que quando o registro existe, TRAN-CAT-BAL é incrementado por DALYTRAN-AMT

38. Confirmar que a atualização de saldo da conta incrementa ACCT-CURR-BAL por DALYTRAN-AMT

39. Validar que quando DALYTRAN-AMT >= 0, ACCT-CURR-CYC-CREDIT é incrementado

40. Verificar que quando DALYTRAN-AMT < 0, ACCT-CURR-CYC-DEBIT é incrementado

41. Confirmar que a operação REWRITE tem status '00' após atualização de saldo

42. Validar que quando ocorre INVALID KEY durante REWRITE, a transação é rejeitada com código 109

43. Verificar que cada transação rejeitada gera um registro no arquivo DALYREJS-FILE com 430 caracteres (350 + 80)

44. Confirmar que o registro de rejeição contém código de falha (4 dígitos) e descrição (76 caracteres)

45. Validar que WS-REJECT-COUNT é incrementado para cada rejeição

46. Verificar que quando ocorre erro ao escrever no arquivo DALYREJS-FILE, mensagem de erro é exibida e programa aborta

47. Confirmar que todos os arquivos são fechados com sucesso ao final do programa

48. Validar que mensagens de início e fim de execução são exibidas

49. Verificar que quando WS-REJECT-COUNT > 0, o código de retorno é 4

50. Confirmar que quando ocorre erro de I/O, APPL-RESULT é definido como 12

51. Validar que mensagem de erro é exibida com status de arquivo convertido para formato legível

52. Verificar que programa executa ABEND com código 999 em caso de erro crítico

53. Confirmar que status '23' (registro não encontrado) é tratado como erro não-fatal em operações de leitura aleatória

54. Validar que status '00' (sucesso) é tratado como operação bem-sucedida

55. Verificar que status '10' (EOF) em leitura sequencial define END-OF-FILE ou END-OF-DAILY-TRANS-FILE como 'Y'

56. Confirmar que qualquer outro status de arquivo resulta em ABEND

57. Validar que o programa mantém loop PERFORM UNTIL enquanto END-OF-DAILY-TRANS-FILE NOT = 'Y'

58. Verificar que cada etapa de processamento é encapsulada em rotina PERFORM separada para modularidade

59. Confirmar que o programa retorna ao programa chamador via GOBACK após conclusão

60. Validar que exemplo de cálculo: TRAN-CAT-BAL = 100000, DIS-INT-RATE = 1800 resulta em WS-MONTHLY-INT = 150000

61. Verificar que exemplo de atualização: ACCT-CURR-BAL = 500000, WS-TOTAL-INT = 150000 resulta em novo ACCT-CURR-BAL = 650000

62. Confirmar que exemplo de limite: ACCT-CURR-CYC-CREDIT = 5000, ACCT-CURR-CYC-DEBIT = 2000, DALYTRAN-AMT = 3500, ACCT-CREDIT-LIMIT = 6000 resulta em rejeição

63. Validar que exemplo de saldos: ACCT-CURR-BAL = 1000, ACCT-CURR-CYC-CREDIT = 5000, ACCT-CURR-CYC-DEBIT = 2000, DALYTRAN-AMT = 250 resulta em ACCT-CURR-BAL = 1250, ACCT-CURR-CYC-CREDIT = 5250

64. Verificar que exemplo de débito: DALYTRAN-AMT = -100 incrementa ACCT-CURR-CYC-DEBIT em vez de ACCT-CURR-CYC-CREDIT

65. Confirmar que exemplo de timestamp: CURRENT-DATE = '2025-04-29-14.35.42.12' resulta em DB2-FORMAT-TS = '2025-04-29-14.35.42.12.0000'

66. Validar que exemplo de ID de transação: PARM-DATE = '2025042901', WS-TRANID-SUFFIX = 000001 resulta em TRAN-ID = '2025042901000001'

67. Verificar que programa processa múltiplas contas sequencialmente com detecção correta de mudança de conta

68. Confirmar que programa processa múltiplas categorias de transação por conta com acumulação correta de juros

69. Validar que programa processa múltiplas transações diárias com validações independentes para cada transação

70. Verificar que programa trata corretamente cenário onde nenhuma transação é rejeitada (WS-REJECT-COUNT = 0, código de retorno 0)

71. Confirmar que programa trata corretamente cenário onde todas as transações são rejeitadas (WS-REJECT-COUNT > 0, código de retorno 4)

72. Validar que programa trata corretamente cenário onde arquivo TCATBAL-FILE está vazio (nenhum registro processado)

73. Verificar que programa trata corretamente cenário onde arquivo DALYTRAN-FILE está vazio (nenhuma transação processada)

74. Confirmar que programa trata corretamente cenário onde taxa de juros é 0 (nenhum juros calculado)

75. Validar que programa trata corretamente cenário onde saldo de categoria é 0 (juros = 0)

76. Verificar que programa trata corretamente cenário onde múltiplas contas têm mesma categoria de transação

77. Confirmar que programa trata corretamente cenário onde transação tem valor negativo (débito)

78. Validar que programa trata corretamente cenário onde transação tem valor zero

79. Verificar que programa trata corretamente cenário onde cartão está expirado

80. Confirmar que programa trata corretamente cenário onde transação excede limite de crédito

81. Validar que programa trata corretamente cenário onde conta foi deletada entre validação e atualização
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Operações<br/>de Cartão de Crédito"] -->|Inicia Processamento| B["Gerenciador de Arquivos"]
    
    B -->|Abre Arquivos| C["Arquivos de Entrada"]
    C -->|TCATBAL-FILE| D["Processador de Juros<br/>por Categoria"]
    C -->|XREF-FILE| E["Validador de<br/>Referência Cruzada"]
    C -->|DISCGRP-FILE| D
    C -->|ACCOUNT-FILE| F["Gerenciador de<br/>Saldos de Conta"]
    C -->|DALYTRAN-FILE| G["Validador de<br/>Transações Diárias"]
    
    D -->|Calcula Juros Mensais| H["Motor de Cálculo<br/>de Juros"]
    H -->|Acumula por Conta| I["Acumulador de<br/>Juros Totais"]
    I -->|Gera Transação| J["Gerador de Registros<br/>de Juros"]
    
    G -->|Lê Transação| K["Validador de<br/>Cartão"]
    E -->|Valida Cartão| K
    K -->|Cartão Válido| L["Validador de<br/>Conta"]
    F -->|Fornece Dados| L
    L -->|Conta Válida| M["Validador de<br/>Limite de Crédito"]
    M -->|Limite OK| N["Validador de<br/>Expiração"]
    N -->|Não Expirado| O["Transação Válida"]
    
    K -->|Cartão Inválido| P["Gerador de<br/>Rejeições"]
    L -->|Conta Inválida| P
    M -->|Limite Excedido| P
    N -->|Expirado| P
    
    O -->|Atualiza| Q["Atualizador de<br/>Saldos por Categoria"]
    Q -->|Atualiza| F
    F -->|Atualiza| R["Atualizador de<br/>Saldos de Conta"]
    
    J -->|Escreve| S["Arquivo de<br/>Transações"]
    P -->|Escreve| T["Arquivo de<br/>Rejeições"]
    R -->|Persiste| F
    
    S -->|Resultado| U["Relatório de<br/>Processamento"]
    T -->|Resultado| U
    U -->|Exibe| A
    
    B -->|Fecha Arquivos| V["Finalizador de<br/>Programa"]
    V -->|Retorna Código| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style D fill:#e8f5e9
    style E fill:#fce4ec
    style F fill:#e0f2f1
    style G fill:#fff9c4
    style H fill:#e8f5e9
    style I fill:#e8f5e9
    style J fill:#f1f8e9
    style K fill:#fce4ec
    style L fill:#fce4ec
    style M fill:#fce4ec
    style N fill:#fce4ec
    style O fill:#c8e6c9
    style P fill:#ffccbc
    style Q fill:#e0f2f1
    style R fill:#e0f2f1
    style S fill:#f3e5f5
    style T fill:#f3e5f5
    style U fill:#ffe0b2
    style V fill:#fff3e0
```
 


## Subtarefas

### Leitura Sequencial de Saldos por Categoria de Transação

Esta subtarefa é responsável por ler sequencialmente registros do arquivo de saldos por categoria de transação (TCATBAL-FILE). O programa abre o arquivo em modo INPUT com acesso SEQUENTIAL e lê cada registro contendo a chave composta por: ID da Conta (11 dígitos), Código de Tipo de Transação (2 caracteres) e Código de Categoria de Transação (4 dígitos). A leitura continua até o final do arquivo (status '10'). Cada registro lido é armazenado em TRAN-CAT-BAL-RECORD e processado para cálculo de juros. O tratamento de erros verifica se o status do arquivo é '00' (sucesso) ou '10' (fim de arquivo). Qualquer outro status resulta em erro fatal com ABEND. O programa mantém um contador de registros processados (WS-RECORD-COUNT) que é incrementado a cada leitura bem-sucedida. A detecção de mudança de conta (TRANCAT-ACCT-ID NOT= WS-LAST-ACCT-NUM) dispara a atualização da conta anterior antes de processar a nova conta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Recuperação de Dados da Conta

Esta subtarefa recupera os dados completos da conta do arquivo mestre de contas (ACCOUNT-FILE) usando acesso aleatório (RANDOM). A chave de busca é o ID da Conta (FD-ACCT-ID, 11 dígitos). O programa lê o registro ACCOUNT-RECORD que contém 289 bytes de dados da conta, incluindo saldo atual (ACCT-CURR-BAL), créditos do ciclo atual (ACCT-CURR-CYC-CREDIT) e débitos do ciclo atual (ACCT-CURR-CYC-DEBIT). Se a conta não for encontrada (status '23'), o programa exibe mensagem de erro mas continua o processamento. O status '00' indica sucesso. Qualquer outro status (exceto '23') resulta em ABEND. Os dados recuperados são usados posteriormente para atualizar o saldo com os juros calculados. Esta operação é executada uma única vez por conta, quando há mudança de ID de conta detectada na leitura sequencial.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Recuperação de Dados de Referência Cruzada Cartão-Conta

Esta subtarefa recupera o registro de referência cruzada (CARD-XREF-RECORD) do arquivo XREF-FILE usando a chave alternativa ID da Conta (FD-XREF-ACCT-ID). O arquivo é aberto em modo INPUT com acesso RANDOM. O registro contém: número do cartão (FD-XREF-CARD-NUM, 16 caracteres), número do cliente (FD-XREF-CUST-NUM, 9 dígitos) e ID da conta (FD-XREF-ACCT-ID, 11 dígitos). O número do cartão recuperado é posteriormente utilizado para preencher o campo TRAN-CARD-NUM nos registros de transação de juros gerados. Se o registro não for encontrado (status '23'), o programa exibe mensagem de erro mas continua. Status '00' indica sucesso. Qualquer outro status resulta em ABEND. Esta operação é executada uma única vez por conta, quando há mudança de ID de conta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Recuperação de Taxa de Juros por Grupo de Divulgação

Esta subtarefa recupera a taxa de juros aplicável do arquivo de grupos de divulgação (DISCGRP-FILE) usando acesso RANDOM com chave composta por: ID do Grupo de Conta (10 caracteres), Código de Tipo de Transação (2 caracteres) e Código de Categoria de Transação (4 dígitos). O registro recuperado (DIS-GROUP-RECORD) contém o campo DIS-INT-RATE com a taxa de juros. Se o registro não for encontrado (status '23'), o programa tenta recuperar a taxa padrão usando o grupo 'DEFAULT'. A taxa padrão é buscada com os mesmos códigos de tipo e categoria de transação, mas com grupo 'DEFAULT'. Se a taxa padrão também não for encontrada, o programa continua sem aplicar juros (DIS-INT-RATE = 0). Status '00' indica sucesso. Qualquer outro status (exceto '23') resulta em ABEND. A taxa de juros recuperada é usada no cálculo do juros mensal. Exemplo: se DIS-INT-RATE = 1800 (representando 18% ao ano), este valor é usado na fórmula de cálculo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Cálculo de Juros Mensais por Categoria de Transação

Esta subtarefa calcula o juros mensal para cada categoria de transação usando a fórmula: WS-MONTHLY-INT = (TRAN-CAT-BAL * DIS-INT-RATE) / 1200. Os componentes são: TRAN-CAT-BAL (saldo da categoria de transação em centavos), DIS-INT-RATE (taxa de juros anual em centésimos de ponto percentual). A divisão por 1200 converte a taxa anual para mensal (12 meses) e de centésimos de ponto percentual para decimal. Exemplo: se TRAN-CAT-BAL = 100000 (R$ 1.000,00) e DIS-INT-RATE = 1800 (18% ao ano), então WS-MONTHLY-INT = (100000 * 1800) / 1200 = 150000 (R$ 1.500,00 de juros mensais). O resultado é armazenado em WS-MONTHLY-INT com precisão de 2 casas decimais (PIC S9(09)V99). O cálculo só é executado se DIS-INT-RATE NOT = 0. O juros mensal calculado é acumulado em WS-TOTAL-INT para cada categoria de transação da mesma conta. Quando há mudança de conta, o WS-TOTAL-INT acumulado é adicionado ao saldo atual da conta (ACCT-CURR-BAL) e WS-TOTAL-INT é resetado para 0.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Geração de Registro de Transação de Juros

Esta subtarefa cria e escreve um registro de transação de juros no arquivo de transações (TRANSACT-FILE) para cada categoria de transação com juros calculado. O registro contém: ID da Transação (concatenação de PARM-DATE + WS-TRANID-SUFFIX incrementado), Código de Tipo de Transação ('01'), Código de Categoria de Transação ('05'), Fonte da Transação ('System'), Descrição ('Int. for a/c ' + ACCT-ID), Valor do Juros (WS-MONTHLY-INT), ID do Comerciante (0), Nome do Comerciante (espaços), Cidade do Comerciante (espaços), CEP do Comerciante (espaços), Número do Cartão (XREF-CARD-NUM recuperado), Timestamp Original (DB2-FORMAT-TS) e Timestamp de Processamento (DB2-FORMAT-TS). O WS-TRANID-SUFFIX é incrementado a cada transação para garantir unicidade. O timestamp é formatado em padrão DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000). O registro é escrito sequencialmente no arquivo de transações. Status '00' indica sucesso. Qualquer outro status resulta em ABEND. Exemplo: se PARM-DATE = '2025042901' e WS-TRANID-SUFFIX = 000001, TRAN-ID = '2025042901000001'.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Atualização de Saldo da Conta com Juros Acumulados

Esta subtarefa atualiza o registro da conta no arquivo mestre (ACCOUNT-FILE) após o processamento de todas as categorias de transação da conta. A operação REWRITE modifica o registro existente com os seguintes ajustes: (1) ACCT-CURR-BAL é incrementado pelo total de juros acumulados (WS-TOTAL-INT), representando o crédito de juros na conta; (2) ACCT-CURR-CYC-CREDIT é resetado para 0; (3) ACCT-CURR-CYC-DEBIT é resetado para 0. A atualização ocorre quando há mudança de ID de conta (detectada na leitura sequencial) ou ao final do arquivo. A primeira conta não é atualizada na primeira mudança (WS-FIRST-TIME = 'Y'). Status '00' indica sucesso. Qualquer outro status resulta em ABEND. Exemplo: se ACCT-CURR-BAL = 500000 (R$ 5.000,00) e WS-TOTAL-INT = 150000 (R$ 1.500,00 de juros acumulados), o novo ACCT-CURR-BAL = 650000 (R$ 6.500,00). Esta operação garante que os juros calculados sejam persistidos no banco de dados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Gerenciamento de Abertura e Fechamento de Arquivos

Esta subtarefa gerencia o ciclo de vida dos cinco arquivos utilizados pelo programa: (1) TCATBAL-FILE (saldos por categoria) - aberto em INPUT/SEQUENTIAL; (2) XREF-FILE (referência cruzada) - aberto em INPUT/RANDOM; (3) DISCGRP-FILE (grupos de divulgação) - aberto em INPUT/RANDOM; (4) ACCOUNT-FILE (contas) - aberto em I-O (leitura e escrita); (5) TRANSACT-FILE (transações) - aberto em OUTPUT. Cada arquivo é aberto no início do programa (seções 0000-0400) e fechado ao final (seções 9000-9400). Para cada operação de abertura/fechamento, o status do arquivo é verificado. Status '00' indica sucesso (APPL-RESULT = 0). Qualquer outro status resulta em APPL-RESULT = 12 (erro). Se houver erro na abertura, o programa exibe mensagem descritiva, converte o status para formato legível e executa ABEND. Se houver erro no fechamento, o mesmo tratamento é aplicado. O programa não continua se algum arquivo não puder ser aberto. Esta abordagem garante que todos os recursos sejam adequadamente inicializados e liberados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Tratamento de Erros e Conversão de Status de Arquivo

Esta subtarefa implementa o tratamento centralizado de erros de I/O e conversão de status de arquivo para formato legível. O programa utiliza a variável APPL-RESULT para indicar o resultado de operações: 0 = sucesso (APPL-AOK), 12 = erro de I/O, 16 = fim de arquivo (APPL-EOF). Cada operação de arquivo verifica o status e define APPL-RESULT apropriadamente. Se APPL-AOK, a execução continua. Se APPL-EOF em leitura sequencial, END-OF-FILE é setado para 'Y' e o loop termina. Se erro (APPL-RESULT = 12), o programa exibe mensagem de erro, converte o status de arquivo para formato numérico (IO-STATUS-04) e executa ABEND via CEE3ABD com código 999. A conversão de status trata dois casos: (1) se o status não é numérico ou começa com '9', extrai o primeiro dígito e converte o segundo para número binário; (2) caso contrário, formata como '00XX' onde XX é o status de dois dígitos. Exemplo: status '23' é exibido como '0023'. Esta abordagem padronizada facilita diagnóstico de problemas em produção.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Formatação de Timestamp em Padrão DB2

Esta subtarefa converte o timestamp do sistema COBOL para o formato padrão DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000). O programa obtém a data/hora atual via FUNCTION CURRENT-DATE, que retorna 26 caracteres no formato EEEE-MM-DD-UU.MM.SS.HH0000 (onde EEEE = ano, MM = mês, DD = dia, UU = hora, MM = minuto, SS = segundo, HH = centésimos, 0000 = reservado). Os componentes são extraídos para variáveis intermediárias (COB-YYYY, COB-MM, COB-DD, COB-HH, COB-MIN, COB-SS, COB-MIL). Estes são então reorganizados no formato DB2-FORMAT-TS com separadores: hífens entre ano-mês-dia e pontos entre hora-minuto-segundo-milissegundos. Exemplo: se CURRENT-DATE retorna '20250429 11 01 28 00 0000', o resultado é '2025-04-29-11.01.28.000000'. O timestamp formatado é armazenado em DB2-FORMAT-TS e utilizado para preencher TRAN-ORIG-TS e TRAN-PROC-TS nos registros de transação de juros gerados. Esta formatação garante compatibilidade com sistemas DB2 e auditoria temporal precisa das transações.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT04C" class="badge">CBACT04C</a>
</div>
 

### Leitura Sequencial de Arquivo de Transações Diárias

Esta subtarefa é responsável pela leitura sequencial de registros do arquivo de transações diárias (DALYTRAN-FILE). O programa abre o arquivo em modo INPUT com acesso sequencial e lê cada registro até encontrar o final do arquivo (EOF). Cada registro contém um ID de transação de 16 caracteres (FD-TRAN-ID) e dados adicionais de 334 caracteres (FD-CUST-DATA). A validação de status de arquivo utiliza códigos COBOL padrão: '00' indica sucesso, '10' indica fim de arquivo (EOF), e qualquer outro código indica erro crítico. Quando o status é '10', a flag END-OF-DAILY-TRANS-FILE é definida como 'Y' para encerrar o loop de processamento. Em caso de erro (status diferente de '00' e '10'), o programa exibe mensagem de erro, converte o status do arquivo para formato legível e executa abend do programa com código 999. O programa continua processando registros até que todos os registros do arquivo sejam consumidos ou um erro crítico ocorra.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Validação de Cartão através de Referência Cruzada

Esta subtarefa valida se um número de cartão extraído da transação diária existe no arquivo de referência cruzada (XREF-FILE). O número de cartão de 16 caracteres (DALYTRAN-CARD-NUM) é movido para a chave de busca (XREF-CARD-NUM) e uma leitura aleatória é executada no arquivo indexado. Se a chave for encontrada (NOT INVALID KEY), o programa extrai três informações críticas do registro: (1) XREF-CARD-NUM - número do cartão validado (16 caracteres), (2) XREF-ACCT-ID - ID da conta associada ao cartão (11 dígitos), (3) XREF-CUST-ID - ID do cliente proprietário do cartão (9 dígitos). Se a chave não for encontrada (INVALID KEY), o status WS-XREF-READ-STATUS é definido como 4, indicando falha na validação, e a transação é pulada com mensagem de erro exibindo o número do cartão e o ID da transação. O programa exibe mensagens de diagnóstico em ambos os casos (sucesso e falha) para auditoria. Esta validação é essencial para garantir que apenas transações com cartões válidos e registrados sejam processadas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Leitura de Dados de Conta Associada

Após validar o cartão através da referência cruzada, esta subtarefa recupera os dados completos da conta associada ao cartão. O ID da conta (XREF-ACCT-ID) obtido da validação anterior é movido para a chave de busca (ACCT-ID) e uma leitura aleatória é executada no arquivo de contas (ACCOUNT-FILE). O arquivo de contas é indexado com chave FD-ACCT-ID (11 dígitos numéricos). Se a chave for encontrada (NOT INVALID KEY), o registro completo é lido em ACCOUNT-RECORD contendo 11 dígitos de ID de conta mais 289 caracteres de dados adicionais (totalizando 300 caracteres). Se a chave não for encontrada (INVALID KEY), o status WS-ACCT-READ-STATUS é definido como 4, indicando que a conta não existe no sistema, e uma mensagem de erro é exibida com o ID da conta que não foi encontrado. Esta validação garante que a conta associada ao cartão existe e está ativa no sistema antes de qualquer processamento adicional. A dependência desta subtarefa é a validação bem-sucedida da referência cruzada (WS-XREF-READ-STATUS = 0).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Orquestração do Processamento de Transações

Esta subtarefa coordena o fluxo geral de processamento de transações diárias. O programa executa a seguinte sequência: (1) Exibe mensagem de início de execução, (2) Abre todos os seis arquivos de dados, (3) Entra em um loop PERFORM UNTIL que continua enquanto END-OF-DAILY-TRANS-FILE não for 'Y', (4) Dentro do loop: lê o próximo registro de transação, exibe o registro lido, inicializa WS-XREF-READ-STATUS para 0, move o número de cartão para a chave de busca, executa validação de referência cruzada, se bem-sucedida (WS-XREF-READ-STATUS = 0), inicializa WS-ACCT-READ-STATUS para 0, move o ID da conta para a chave de busca, executa leitura de conta, se falhar exibe mensagem de erro, se a validação de referência cruzada falhar exibe mensagem com número de cartão e ID de transação, (5) Após processar todos os registros, fecha todos os seis arquivos, (6) Exibe mensagem de fim de execução, (7) Executa GOBACK para retornar ao programa chamador. O programa utiliza flags booleanas (END-OF-DAILY-TRANS-FILE com valores 'Y' ou 'N') e códigos de resultado (APPL-RESULT com valores 0 para sucesso, 16 para EOF, 12 para erro) para controlar o fluxo. Cada etapa de processamento é encapsulada em uma rotina PERFORM separada para modularidade e manutenibilidade.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Leitura e Processamento de Arquivo de Transações Diárias

Esta subtarefa é responsável pela leitura sequencial de registros do arquivo de transações diárias (DALYTRAN-FILE). O programa abre o arquivo em modo INPUT com acesso sequencial e lê cada registro até encontrar o final do arquivo (EOF). Cada registro contém um identificador de transação de 16 caracteres (FD-TRAN-ID) e dados do cliente de 334 caracteres (FD-CUST-DATA). O processamento continua em loop até que o status de arquivo seja '10' (EOF). Validações de status de arquivo são realizadas após cada operação de leitura, com tratamento de erros para status diferente de '00' (sucesso) ou '10' (EOF). Se ocorrer um erro de I/O diferente de EOF, o programa exibe mensagem de erro e aborta a execução. O contador WS-TRANSACTION-COUNT é incrementado para cada transação lida com sucesso, permitindo rastreamento do volume processado.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Validação de Transações com Verificação de Cartão e Conta

Esta subtarefa implementa validações em duas etapas para garantir a integridade das transações antes do lançamento. Primeira etapa (1500-A-LOOKUP-XREF): Valida se o número do cartão (DALYTRAN-CARD-NUM) existe no arquivo de referência cruzada (XREF-FILE). Se o cartão não for encontrado (INVALID KEY), a transação é rejeitada com código de falha 100 e descrição 'INVALID CARD NUMBER FOUND'. Segunda etapa (1500-B-LOOKUP-ACCT): Após validação do cartão, valida se a conta associada existe no arquivo de contas (ACCOUNT-FILE) usando o ID da conta obtido do registro de referência cruzada (XREF-ACCT-ID). Se a conta não existir, a transação é rejeitada com código 101 e descrição 'ACCOUNT RECORD NOT FOUND'. Adicionalmente, realiza validação de limite de crédito: calcula o saldo temporário usando a fórmula WS-TEMP-BAL = ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT. Se o saldo temporário exceder o limite de crédito (ACCT-CREDIT-LIMIT < WS-TEMP-BAL), a transação é rejeitada com código 102 e descrição 'OVERLIMIT TRANSACTION'. Exemplo: Se ACCT-CURR-CYC-CREDIT = 5000, ACCT-CURR-CYC-DEBIT = 2000, DALYTRAN-AMT = 3500, então WS-TEMP-BAL = 5000 - 2000 + 3500 = 6500. Se ACCT-CREDIT-LIMIT = 6000, a transação será rejeitada pois 6500 > 6000. Também valida a data de expiração do cartão (ACCT-EXPIRAION-DATE) comparando com a data da transação (DALYTRAN-ORIG-TS, primeiros 10 caracteres). Se a transação for recebida após a expiração, é rejeitada com código 103 e descrição 'TRANSACTION RECEIVED AFTER ACCT EXPIRATION'. Se todas as validações forem bem-sucedidas, WS-VALIDATION-FAIL-REASON permanece 0 e a transação segue para lançamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Lançamento de Transação no Arquivo de Transações

Esta subtarefa realiza o lançamento da transação validada no arquivo de transações (TRANSACT-FILE), que é um arquivo indexado com acesso aleatório. O programa copia todos os dados da transação diária para a estrutura de registro de transação: ID da transação (TRAN-ID), código de tipo (TRAN-TYPE-CD), código de categoria (TRAN-CAT-CD), origem (TRAN-SOURCE), descrição (TRAN-DESC), valor (TRAN-AMT), ID do comerciante (TRAN-MERCHANT-ID), nome do comerciante (TRAN-MERCHANT-NAME), cidade do comerciante (TRAN-MERCHANT-CITY), CEP do comerciante (TRAN-MERCHANT-ZIP), número do cartão (TRAN-CARD-NUM) e timestamp original (TRAN-ORIG-TS). Gera um timestamp de processamento no formato DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000) usando a função CURRENT-DATE do COBOL e o armazena em TRAN-PROC-TS. O registro é escrito no arquivo com status esperado '00'. Se o status for diferente, o programa exibe erro e aborta. Esta operação é precedida pela atualização dos arquivos de saldo por categoria e conta para manter consistência dos dados.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Atualização de Saldos por Categoria de Transação

Esta subtarefa atualiza ou cria registros no arquivo de saldos por categoria de transação (TCATBAL-FILE), que é um arquivo indexado com chave composta por: ID da conta (FD-TRANCAT-ACCT-ID, 11 dígitos numéricos), código de tipo de transação (FD-TRANCAT-TYPE-CD, 2 caracteres) e código de categoria (FD-TRANCAT-CD, 4 dígitos numéricos). A subtarefa primeiro tenta ler o registro existente usando essa chave composta. Se o registro não existir (INVALID KEY com status '23'), cria um novo registro inicializado com zeros, atribui os valores de chave e adiciona o valor da transação (DALYTRAN-AMT) ao campo TRAN-CAT-BAL, depois escreve o novo registro no arquivo. Se o registro existir (status '00'), lê o registro atual e adiciona o valor da transação ao saldo existente usando a operação ADD DALYTRAN-AMT TO TRAN-CAT-BAL, depois reescreve o registro atualizado. Exemplo: Para uma transação de R$ 150,00 em categoria 1001 de tipo 'DB' para conta 12345678901, se não existir registro anterior, cria novo com TRAN-CAT-BAL = 150,00. Se existir registro com TRAN-CAT-BAL = 500,00, atualiza para 650,00. Tratamento de erros verifica status '00' ou '23' como sucesso; qualquer outro status causa exibição de erro e abortamento do programa.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Atualização de Saldos da Conta

Esta subtarefa atualiza os saldos da conta no arquivo de contas (ACCOUNT-FILE) para refletir a transação lançada. O programa realiza duas operações de cálculo: (1) Adiciona o valor da transação ao saldo atual da conta: ADD DALYTRAN-AMT TO ACCT-CURR-BAL. (2) Classifica o valor como crédito ou débito: se DALYTRAN-AMT >= 0 (transação positiva/crédito), adiciona ao saldo de crédito do ciclo atual (ADD DALYTRAN-AMT TO ACCT-CURR-CYC-CREDIT); se DALYTRAN-AMT < 0 (transação negativa/débito), adiciona ao saldo de débito do ciclo atual (ADD DALYTRAN-AMT TO ACCT-CURR-CYC-DEBIT). Exemplo: Se ACCT-CURR-BAL = 1000,00, ACCT-CURR-CYC-CREDIT = 5000,00, ACCT-CURR-CYC-DEBIT = 2000,00 e DALYTRAN-AMT = 250,00, após processamento: ACCT-CURR-BAL = 1250,00, ACCT-CURR-CYC-CREDIT = 5250,00, ACCT-CURR-CYC-DEBIT = 2000,00. Se DALYTRAN-AMT = -100,00: ACCT-CURR-BAL = 900,00, ACCT-CURR-CYC-CREDIT = 5000,00, ACCT-CURR-CYC-DEBIT = 2100,00. O registro é reescrito no arquivo usando REWRITE. Se ocorrer INVALID KEY durante rewrite, a transação é marcada com código de falha 109 e descrição 'ACCOUNT RECORD NOT FOUND', indicando que a conta foi deletada entre a leitura de validação e a atualização.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Registro de Transações Rejeitadas

Esta subtarefa registra transações que falharam na validação no arquivo de rejeições diárias (DALYREJS-FILE), um arquivo sequencial de saída. Para cada transação rejeitada, o programa cria um registro de rejeição contendo: (1) Os dados originais da transação (REJECT-TRAN-DATA, 350 caracteres) copiados de DALYTRAN-RECORD. (2) Um trailer de validação (VALIDATION-TRAILER, 80 caracteres) contendo o código de falha (WS-VALIDATION-FAIL-REASON, 4 dígitos numéricos) e descrição da falha (WS-VALIDATION-FAIL-REASON-DESC, 76 caracteres). O registro completo tem 430 caracteres (350 + 80). O programa escreve o registro no arquivo com status esperado '00'. Se o status for diferente, exibe mensagem de erro 'ERROR WRITING TO REJECTS FILE' e aborta o programa. O contador WS-REJECT-COUNT é incrementado para cada rejeição registrada. Códigos de falha possíveis incluem: 100 (cartão inválido), 101 (conta não encontrada), 102 (transação acima do limite), 103 (cartão expirado), 109 (erro ao atualizar conta). Ao final do processamento, se WS-REJECT-COUNT > 0, o programa retorna código de retorno 4 indicando que houve rejeições.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Geração de Timestamp de Processamento em Formato DB2

Esta subtarefa gera timestamp de processamento no formato padrão DB2 (YYYY-MM-DD-HH.MM.SS.MIL0000) para cada transação lançada. O programa utiliza função COBOL CURRENT-DATE que retorna 26 caracteres no formato EEEE-MM-DD-UU.MM.SS.HH0000 (onde EEEE = ano, MM = mês, DD = dia, UU = hora, MM = minuto, SS = segundo, HH = centésimos de segundo, 0000 = zeros). A subtarefa extrai cada componente: COB-YYYY (4 caracteres de ano), COB-MM (2 caracteres de mês), COB-DD (2 caracteres de dia), COB-HH (2 caracteres de hora), COB-MIN (2 caracteres de minuto), COB-SS (2 caracteres de segundo), COB-MIL (2 caracteres de milissegundos). Reconstrói no formato DB2 com separadores: hífens entre ano-mês-dia (YYYY-MM-DD) e pontos entre hora-minuto-segundo-milissegundos (HH.MM.SS.MIL). Adiciona '0000' como sufixo. Exemplo: Se CURRENT-DATE retorna '2025-04-29-14.35.42.12', o resultado será '2025-04-29-14.35.42.12.0000'. O timestamp é armazenado em DB2-FORMAT-TS (26 caracteres) e copiado para TRAN-PROC-TS no registro de transação. Isso garante que cada transação lançada tenha timestamp preciso de quando foi processada pelo programa em lote.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 
 
 