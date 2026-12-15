# Processamento em Lote de Limpeza de Autorizações Expiradas com Recuperação

## História de Usuário
Como um administrador de sistema de processamento de transações, eu quero executar um processamento em lote que identifique e remova autorizações pendentes expiradas do banco de dados IMS, mantendo integridade referencial e permitindo recuperação de falhas, para que o banco de dados permaneça otimizado e livre de dados órfãos.


## Critérios de Aceitação

1. DADO que o programa foi inicializado com parâmetros válidos QUANDO o processamento inicia ENTÃO o programa deve aceitar data atual via ACCEPT CURRENT-DATE FROM DATE (formato MMDDYY) e ACCEPT CURRENT-YYDDD FROM DAY (formato YYDDD)

2. DADO que parâmetros de entrada são fornecidos via SYSIN QUANDO o programa valida os parâmetros ENTÃO P-EXPIRY-DAYS deve ser numérico (padrão 5 se inválido), P-CHKP-FREQ deve ser válido e não-zero (padrão 5), P-CHKP-DIS-FREQ deve ser válido e não-zero (padrão 10), e P-DEBUG-FLAG deve ser 'Y' ou 'N' (padrão 'N')

3. DADO que o PSB PSBPAUTB está agendado e o PCB número 2 está disponível QUANDO o programa executa leitura de registros ENTÃO deve ler sequencialmente segmentos raiz PAUTSUM0 usando operação DLI GN (Get Next) até receber status 'GB' (Get Before)

4. DADO que um segmento raiz PAUTSUM0 foi lido com sucesso QUANDO o programa processa o registro ENTÃO deve incrementar WS-NO-SUMRY-READ, armazenar PA-ACCT-ID em WS-CURR-APP-ID, incrementar WS-AUTH-SMRY-PROC-CNT, e validar se PA-ACCT-ID é numérico

5. DADO que um segmento raiz foi lido QUANDO o programa lê detalhes associados ENTÃO deve usar operação DLI GNP (Get Next Parent) para recuperar segmentos filhos PAUTDTL1 até receber status 'GE' (Get End) ou 'GB' (Get Before)

6. DADO que um segmento filho PAUTDTL1 foi lido com sucesso QUANDO o programa processa o detalhe ENTÃO deve incrementar WS-NO-DTL-READ, ativar flag MORE-AUTHS, e extrair PA-AUTH-DATE-9C para cálculo de expiração

7. DADO que uma autorização foi lida QUANDO o programa calcula expiração ENTÃO deve converter PA-AUTH-DATE-9C usando fórmula WS-AUTH-DATE = 99999 - PA-AUTH-DATE-9C, calcular WS-DAY-DIFF = CURRENT-YYDDD - WS-AUTH-DATE, e comparar com WS-EXPIRY-DAYS

8. DADO que WS-DAY-DIFF >= WS-EXPIRY-DAYS QUANDO o programa qualifica autorização para deleção ENTÃO deve ativar flag QUALIFIED-FOR-DELETE e ajustar contadores de resumo: se PA-AUTH-RESP-CODE = '00' (aprovada) subtrair 1 de PA-APPROVED-AUTH-CNT e subtrair PA-APPROVED-AMT de PA-APPROVED-AUTH-AMT; caso contrário subtrair 1 de PA-DECLINED-AUTH-CNT e subtrair PA-TRANSACTION-AMT de PA-DECLINED-AUTH-AMT

9. DADO que WS-DAY-DIFF < WS-EXPIRY-DAYS QUANDO o programa avalia autorização ENTÃO deve ativar flag NOT-QUALIFIED-FOR-DELETE e manter contadores de resumo inalterados

10. DADO que flag QUALIFIED-FOR-DELETE está ativa QUANDO o programa executa deleção de detalhe ENTÃO deve usar operação DLI DLET para remover segmento PAUTDTL1, validar status DIBSTAT = '  ' (espaços), e incrementar WS-NO-DTL-DELETED

11. DADO que status DIBSTAT diferente de espaços é retornado em operação DLET QUANDO o programa trata erro ENTÃO deve exibir mensagem de erro com DIBSTAT e PA-ACCT-ID, e executar PERFORM 9999-ABEND com RETURN-CODE 16

12. DADO que todos os detalhes de um resumo foram processados QUANDO o programa verifica se resumo está vazio ENTÃO deve validar se PA-APPROVED-AUTH-CNT <= 0 E PA-DECLINED-AUTH-CNT <= 0

13. DADO que resumo está vazio (ambos contadores <= 0) QUANDO o programa executa deleção de resumo ENTÃO deve usar operação DLI DLET para remover segmento raiz PAUTSUM0, validar status DIBSTAT = '  ' (espaços), e incrementar WS-NO-SUMRY-DELETED

14. DADO que WS-AUTH-SMRY-PROC-CNT >= P-CHKP-FREQ QUANDO o programa executa checkpoint ENTÃO deve executar operação DLI CHKP com ID estruturado em WK-CHKPT-ID ('RMAD' + 4 dígitos de WK-CHKPT-ID-CTR), validar status DIBSTAT = '  ' (espaços), e incrementar WS-NO-CHKP

15. DADO que WS-NO-CHKP >= P-CHKP-DIS-FREQ QUANDO o programa exibe mensagem de checkpoint ENTÃO deve exibir mensagem de sucesso com contagem de autorizações lidas e WS-CURR-APP-ID, e resetar WS-NO-CHKP para 0

16. DADO que status DIBSTAT diferente de espaços é retornado em operação CHKP QUANDO o programa trata erro de checkpoint ENTÃO deve exibir mensagem de erro com DIBSTAT, contagem de registros e ID da aplicação, e executar abend com RETURN-CODE 16

17. DADO que qualquer status diferente de '  ' (espaços) ou 'GB' é retornado em operação GN QUANDO o programa trata erro de leitura de raiz ENTÃO deve exibir mensagem de erro com DIBSTAT, e executar PERFORM 9999-ABEND com RETURN-CODE 16

18. DADO que qualquer status diferente de '  ' (espaços), 'GE' ou 'GB' é retornado em operação GNP QUANDO o programa trata erro de leitura de detalhe ENTÃO deve exibir mensagem de erro com DIBSTAT, PA-ACCT-ID e WS-NO-DTL-READ, e executar abend com RETURN-CODE 16

19. DADO que processamento em lote foi concluído QUANDO o programa gera relatório final ENTÃO deve exibir WS-NO-SUMRY-READ (total de resumos lidos), WS-NO-SUMRY-DELETED (total de resumos deletados), WS-NO-DTL-READ (total de detalhes lidos), WS-NO-DTL-DELETED (total de detalhes deletados) com formatação de linhas de separação

20. DADO que relatório foi exibido QUANDO o programa finaliza ENTÃO deve executar checkpoint final, exibir relatório formatado, e executar GOBACK com RETURN-CODE 0 (sucesso)

21. DADO que arquivo DALYREJS (AWS.M2.CARDDEMO.DALYREJS) precisa ser criado QUANDO o programa executa inicialização ENTÃO deve definir Generation Data Group (GDG) com limite de 5 gerações anteriores, ativar modo SCRATCH para exclusão automática de gerações antigas, e registrar todas as operações em SYSPRINT

22. DADO que GDG DALYREJS já existe QUANDO o programa tenta criar ENTÃO deve falhar com mensagem de erro do IDCAMS e abortar o job com código de retorno não-zero

23. DADO que 6ª geração de DALYREJS é criada QUANDO o programa gerencia gerações ENTÃO deve marcar a geração mais antiga (G0001V00) para exclusão automática e manter apenas as 5 gerações mais recentes

24. DADO que programa extrai autorizações do IMS QUANDO utiliza chamadas DLI CBLTDLI ENTÃO deve recuperar segmentos raiz PAUTSUM0 e segmentos filhos PAUTDTL1 através de SSAs não qualificadas, mantendo contadores WS-NO-SUMRY-READ e WS-AUTH-SMRY-PROC-CNT para auditoria

25. DADO que programa processa hierarquia IMS QUANDO executa procedimentos 2000-FIND-NEXT-AUTH-SUMMARY e 3000-FIND-NEXT-AUTH-DTL ENTÃO deve ler sequencialmente segmentos raiz até WS-END-OF-ROOT-SEG = 'Y', para cada raiz ler segmentos filhos até WS-END-OF-CHILD-SEG = 'Y', validar PA-ACCT-ID numérico, e reinicializar PAUT-PCB-STATUS após cada ciclo

26. DADO que status PCB retorna 'GB' em procedimento 2000 QUANDO programa processa resultado ENTÃO deve setar WS-END-OF-ROOT-SEG para 'Y' e encerrar loop externo

27. DADO que status PCB retorna 'GE' em procedimento 3000 QUANDO programa processa resultado ENTÃO deve setar WS-END-OF-CHILD-SEG para 'Y' e encerrar loop de segmentos filhos

28. DADO que status PCB diferente de espaços, 'GB' (para raiz) ou 'GE' (para filho) é retornado QUANDO programa trata erro de processamento hierárquico ENTÃO deve exibir mensagem de erro com status e PAUT-KEYFB (área de feedback de chave), e executar abend com código 16
 
 


## Cenários de Teste

1. Verificar que programa inicializa corretamente quando parâmetros válidos são fornecidos: P-EXPIRY-DAYS=7, P-CHKP-FREQ=5, P-CHKP-DIS-FREQ=10, P-DEBUG-FLAG=Y

2. Confirmar que programa usa valores padrão quando parâmetros inválidos são fornecidos: P-EXPIRY-DAYS=ABC (padrão 5), P-CHKP-FREQ=0 (padrão 5), P-CHKP-DIS-FREQ=SPACES (padrão 10)

3. Validar que programa lê 1000 segmentos raiz PAUTSUM0 e incrementa WS-NO-SUMRY-READ corretamente até receber status 'GB'

4. Validar que programa lê 5000 segmentos filhos PAUTDTL1 para 1000 segmentos raiz e incrementa WS-NO-DTL-READ corretamente

5. Verificar que programa calcula corretamente expiração: CURRENT-YYDDD=24365, PA-AUTH-DATE-9C=39635 (WS-AUTH-DATE=60364), WS-DAY-DIFF=1 (não expirado com P-EXPIRY-DAYS=5)

6. Verificar que programa calcula corretamente expiração: CURRENT-YYDDD=24365, PA-AUTH-DATE-9C=39640 (WS-AUTH-DATE=60359), WS-DAY-DIFF=6 (expirado com P-EXPIRY-DAYS=5)

7. Confirmar que programa ajusta contadores de resumo quando autorização aprovada (PA-AUTH-RESP-CODE='00') é qualificada para deleção: PA-APPROVED-AUTH-CNT reduz 1, PA-APPROVED-AUTH-AMT reduz PA-APPROVED-AMT

8. Confirmar que programa ajusta contadores de resumo quando autorização recusada (PA-AUTH-RESP-CODE<>'00') é qualificada para deleção: PA-DECLINED-AUTH-CNT reduz 1, PA-DECLINED-AUTH-AMT reduz PA-TRANSACTION-AMT

9. Validar que programa deleta segmento PAUTDTL1 com sucesso quando QUALIFIED-FOR-DELETE='Y' e status DIBSTAT='  ' (espaços), incrementando WS-NO-DTL-DELETED

10. Validar que programa aborta com RETURN-CODE 16 quando operação DLET retorna status DIBSTAT diferente de espaços

11. Verificar que programa deleta segmento raiz PAUTSUM0 quando PA-APPROVED-AUTH-CNT<=0 E PA-DECLINED-AUTH-CNT<=0, incrementando WS-NO-SUMRY-DELETED

12. Verificar que programa não deleta segmento raiz quando PA-APPROVED-AUTH-CNT>0 OU PA-DECLINED-AUTH-CNT>0

13. Validar que programa executa checkpoint a cada 5 resumos processados (P-CHKP-FREQ=5) com ID estruturado 'RMAD' + contador

14. Validar que programa exibe mensagem de sucesso de checkpoint a cada 10 checkpoints (P-CHKP-DIS-FREQ=10) e reseta WS-NO-CHKP para 0

15. Validar que programa aborta com RETURN-CODE 16 quando operação CHKP retorna status DIBSTAT diferente de espaços

16. Verificar que programa aborta com RETURN-CODE 16 quando operação GN retorna status diferente de '  ' (espaços) ou 'GB'

17. Verificar que programa aborta com RETURN-CODE 16 quando operação GNP retorna status diferente de '  ' (espaços), 'GE' ou 'GB'

18. Validar que programa exibe relatório final com estatísticas corretas: WS-NO-SUMRY-READ=1000, WS-NO-SUMRY-DELETED=150, WS-NO-DTL-READ=5000, WS-NO-DTL-DELETED=4500

19. Validar que programa executa checkpoint final antes de exibir relatório e retorna RETURN-CODE 0 após conclusão

20. Verificar que GDG DALYREJS é criado com limite de 5 gerações e modo SCRATCH ativado

21. Verificar que GDG DALYREJS falha quando já existe e retorna erro do IDCAMS

22. Validar que geração mais antiga de DALYREJS é marcada para exclusão quando 6ª geração é criada

23. Validar que programa extrai segmentos raiz PAUTSUM0 e filhos PAUTDTL1 usando SSAs não qualificadas e mantém contadores de auditoria

24. Verificar que programa valida PA-ACCT-ID como numérico antes de processar cada segmento raiz

25. Verificar que programa reinicializa PAUT-PCB-STATUS após cada ciclo de processamento de segmento filho

26. Validar que programa encerra loop externo quando status PCB retorna 'GB' em procedimento 2000

27. Validar que programa encerra loop de filhos quando status PCB retorna 'GE' em procedimento 3000

28. Validar que programa aborta com código 16 quando status PCB retorna valor inválido em processamento hierárquico

29. Verificar que programa processa corretamente cenário com 0 autorizações expiradas (nenhuma deleção)

30. Verificar que programa processa corretamente cenário com 100% de autorizações expiradas (todas deletadas)

31. Verificar que programa processa corretamente cenário com resumos que possuem apenas autorizações aprovadas expiradas

32. Verificar que programa processa corretamente cenário com resumos que possuem apenas autorizações recusadas expiradas

33. Verificar que programa processa corretamente cenário com resumos que possuem mix de autorizações aprovadas e recusadas expiradas

34. Validar que programa mantém integridade referencial: não deleta resumo enquanto houver detalhes associados

35. Validar que programa recupera corretamente de falha após checkpoint: reinicia do último checkpoint bem-sucedido

36. Validar que programa trata corretamente PA-ACCT-ID não-numérico: pula registro e continua processamento

37. Verificar que programa exibe mensagens de erro com informações de diagnóstico completas (DIBSTAT, PA-ACCT-ID, contadores)
 
 


## Diagrama
```mermaid
flowchart TD
    A["Administrador de Sistema"] -->|Inicia Processamento| B["Módulo de Inicialização"]
    
    B -->|Valida Parâmetros| C["Validador de Parâmetros"]
    C -->|Define Valores Padrão| D["Configuração de Processamento"]
    D -->|Aceita Data/Dia Atual| E["Relógio do Sistema"]
    
    E --> F["Mecanismo de Leitura IMS"]
    
    F -->|Operação GN| G["Segmentos Raiz PAUTSUM0"]
    G -->|Lê Sequencialmente| H["Processador de Resumo"]
    
    H -->|Valida PA-ACCT-ID| I["Validador de Conta"]
    I -->|Operação GNP| J["Segmentos Filhos PAUTDTL1"]
    
    J -->|Lê Detalhes| K["Processador de Autorização"]
    K -->|Extrai PA-AUTH-DATE-9C| L["Calculador de Expiração"]
    
    L -->|Compara com P-EXPIRY-DAYS| M{"Autorização Expirada?"}
    
    M -->|Sim| N["Qualificador para Deleção"]
    M -->|Não| O["Mantém Registro"]
    
    N -->|Ajusta Contadores| P["Atualizador de Resumo"]
    P -->|Operação DLET| Q["Deletador de Detalhe"]
    Q -->|Valida Status| R{"Deleção Bem-sucedida?"}
    
    R -->|Sim| S["Incrementa Contador de Deletados"]
    R -->|Não| T["Tratador de Erro DLET"]
    T -->|RETURN-CODE 16| U["Abend com Erro"]
    
    O --> V{"Mais Detalhes?"}
    S --> V
    
    V -->|Sim| J
    V -->|Não| W{"Resumo Vazio?"}
    
    W -->|Sim| X["Deletador de Resumo"]
    W -->|Não| Y["Mantém Resumo"]
    
    X -->|Operação DLET| Z["Validador de Deleção Raiz"]
    Z -->|Incrementa Contador| AA["Contador de Resumos Deletados"]
    
    Y --> AB{"Checkpoint Necessário?"}
    AA --> AB
    
    AB -->|Sim| AC["Executor de Checkpoint"]
    AC -->|Operação CHKP| AD["Validador de Checkpoint"]
    AD -->|Incrementa Contador| AE["Contador de Checkpoints"]
    
    AE -->|Verifica Frequência| AF{"Exibir Mensagem?"}
    AF -->|Sim| AG["Exibidor de Mensagem Checkpoint"]
    AF -->|Não| AH{"Mais Resumos?"}
    
    AG --> AH
    AB -->|Não| AH
    
    AH -->|Sim| G
    AH -->|Não| AI["Gerador de Relatório Final"]
    
    AI -->|Exibe Estatísticas| AJ["Relatório de Processamento"]
    AJ -->|Checkpoint Final| AK["Executor de Checkpoint Final"]
    AK -->|RETURN-CODE 0| AL["Conclusão com Sucesso"]
    
    T --> AM["Tratador de Erro Geral"]
    AM -->|RETURN-CODE 16| U
    
    U -->|Falha| AN["Banco de Dados IMS"]
    AL -->|Sucesso| AN
    
    AN -->|Mantém Integridade| AO["Banco de Dados Otimizado"]
    
    style A fill:#e1f5ff
    style AN fill:#fff3e0
    style AO fill:#c8e6c9
    style U fill:#ffcdd2
    style AL fill:#c8e6c9
```
 


## Subtarefas

### Leitura de Registros de Autorização Pendente

Esta subtarefa é responsável pela leitura sequencial de registros de autorização pendente do banco de dados IMS. O programa utiliza a operação DLI (Data Language Interface) GN (Get Next) para recuperar segmentos raiz PAUTSUM0 (Pending Authorization Summary) da hierarquia de dados. A leitura continua até que o status 'GB' (Get Before) seja retornado, indicando o fim do banco de dados. Para cada registro lido com sucesso (status '  '), o contador WS-NO-SUMRY-READ é incrementado e o ID da conta (PA-ACCT-ID) é armazenado em WS-CURR-APP-ID para rastreamento. O programa valida o status de retorno DIBSTAT: aceita '  ' (sucesso) e 'GB' (fim do banco de dados) como condições normais. Qualquer outro status resulta em exibição de erro e encerramento do programa com RETURN-CODE 16. A subtarefa também incrementa o contador de processamento de resumo (WS-AUTH-SMRY-PROC-CNT) para controlar a frequência de checkpoints. Dependências: PSB PSBPAUTB deve estar agendado, PCB número 2 deve estar disponível para operações DLI, e o banco de dados IMS deve estar acessível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Leitura de Detalhes de Autorização Pendente

Esta subtarefa recupera os registros filhos de detalhes de autorização (segmento PAUTDTL1 - Pending Authorization Details) associados a cada resumo de autorização lido. Utiliza a operação DLI GNP (Get Next Parent) para navegar na hierarquia de dados IMS. O programa continua lendo detalhes até encontrar status 'GE' (Get End) ou 'GB' (Get Before), indicando que não há mais detalhes para o resumo atual. Para cada detalhe lido com sucesso (status '  '), o contador WS-NO-DTL-READ é incrementado e a flag MORE-AUTHS é ativada. Quando não há mais detalhes (status 'GE' ou 'GB'), a flag NO-MORE-AUTHS é ativada, encerrando o loop de processamento de detalhes. Qualquer outro status resulta em exibição de erro com informações de diagnóstico (DIBSTAT, PA-ACCT-ID, WS-NO-DTL-READ) e encerramento do programa. A subtarefa é executada em loop até que todos os detalhes de um resumo sejam processados. Dependências: um resumo de autorização deve ter sido lido anteriormente, PCB número 2 deve estar disponível, e a hierarquia IMS deve estar intacta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Verificação de Expiração de Autorizações

Esta subtarefa implementa a lógica de negócio central para determinar se uma autorização pendente deve ser deletada com base em sua idade. O programa calcula a data de autorização convertendo o valor comprimido PA-AUTH-DATE-9C usando a fórmula: WS-AUTH-DATE = 99999 - PA-AUTH-DATE-9C. Em seguida, calcula a diferença em dias entre a data atual (CURRENT-YYDDD, obtida via ACCEPT FROM DAY em formato YYDDD) e a data de autorização: WS-DAY-DIFF = CURRENT-YYDDD - WS-AUTH-DATE. Exemplo: se CURRENT-YYDDD = 24365 (dia 365 de 2024) e WS-AUTH-DATE = 24360 (5 dias atrás), então WS-DAY-DIFF = 5. Se WS-DAY-DIFF >= WS-EXPIRY-DAYS (parâmetro recebido, padrão 5 dias), a flag QUALIFIED-FOR-DELETE é ativada. Quando uma autorização é qualificada para deleção, o programa ajusta os contadores de resumo: se PA-AUTH-RESP-CODE = '00' (aprovada), subtrai 1 de PA-APPROVED-AUTH-CNT e subtrai PA-APPROVED-AMT de PA-APPROVED-AUTH-AMT; caso contrário (recusada), subtrai 1 de PA-DECLINED-AUTH-CNT e subtrai PA-TRANSACTION-AMT de PA-DECLINED-AUTH-AMT. Caso contrário, a flag NOT-QUALIFIED-FOR-DELETE é ativada. Regras de negócio: autorizações com idade >= WS-EXPIRY-DAYS são consideradas expiradas; o parâmetro P-EXPIRY-DAYS é validado para ser numérico (padrão 5 se não numérico); autorizações aprovadas e recusadas são rastreadas separadamente. Dependências: PA-AUTH-DATE-9C, PA-AUTH-RESP-CODE, PA-APPROVED-AUTH-CNT, PA-APPROVED-AMT, PA-DECLINED-AUTH-CNT, PA-TRANSACTION-AMT devem estar disponíveis no segmento de detalhe.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Deleção de Registros de Detalhe de Autorização Expirada

Esta subtarefa executa a deleção física de registros de detalhe de autorização que foram qualificados como expirados. Utiliza a operação DLI DLET (Delete) para remover o segmento PAUTDTL1 do banco de dados IMS. O programa valida o status de retorno DIBSTAT: se for '  ' (espaços), a deleção foi bem-sucedida e o contador WS-NO-DTL-DELETED é incrementado. Se o status for diferente de '  ', o programa exibe mensagens de erro incluindo DIBSTAT e PA-ACCT-ID, e executa PERFORM 9999-ABEND para encerrar com RETURN-CODE 16. A deleção é executada apenas quando a flag QUALIFIED-FOR-DELETE está ativa, garantindo que apenas autorizações expiradas sejam removidas. O programa mantém rastreamento de quantos registros foram deletados para fins de auditoria e relatório. Tratamento de erros: qualquer falha na deleção resulta em abend imediato, garantindo integridade dos dados. Dependências: o segmento PAUTDTL1 deve ter sido lido anteriormente via GNP, PCB número 2 deve estar disponível, e o banco de dados IMS deve estar em estado consistente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Deleção de Registros de Resumo de Autorização Vazios

Esta subtarefa remove registros de resumo de autorização que não possuem mais detalhes associados após a deleção de autorizações expiradas. A lógica verifica se PA-APPROVED-AUTH-CNT <= 0 E PA-DECLINED-AUTH-CNT <= 0, indicando que todos os detalhes foram deletados. Quando ambas as condições são verdadeiras, o programa executa a operação DLI DLET para remover o segmento raiz PAUTSUM0. O status de retorno DIBSTAT é validado: se for '  ' (espaços), a deleção foi bem-sucedida e o contador WS-NO-SUMRY-DELETED é incrementado. Se o status for diferente, o programa exibe mensagens de erro com DIBSTAT e PA-ACCT-ID, e executa abend com RETURN-CODE 16. Esta subtarefa implementa a regra de negócio de limpeza de dados órfãos: resumos sem detalhes associados são considerados desnecessários e devem ser removidos para manter a integridade e eficiência do banco de dados. Tratamento de erros: falhas na deleção resultam em abend imediato. Dependências: todos os detalhes do resumo devem ter sido processados, PA-APPROVED-AUTH-CNT e PA-DECLINED-AUTH-CNT devem estar disponíveis, PCB número 2 deve estar disponível.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Execução de Checkpoints de Recuperação

Esta subtarefa implementa o mecanismo de checkpoint para permitir recuperação de falhas durante o processamento em lote. O programa executa a operação DLI CHKP (Checkpoint) com um ID de checkpoint estruturado em WK-CHKPT-ID, composto por 'RMAD' (4 caracteres) seguido por um contador de 4 dígitos (WK-CHKPT-ID-CTR). O status de retorno DIBSTAT é validado: se for '  ' (espaços), o checkpoint foi bem-sucedido e o contador WS-NO-CHKP é incrementado. Se WS-NO-CHKP >= P-CHKP-DIS-FREQ (padrão 10), o programa exibe mensagem de sucesso com informações de rastreamento (contagem de autorizações lidas e ID da aplicação atual), e reseta WS-NO-CHKP para 0. Se o status for diferente de '  ', o programa exibe mensagem de erro com DIBSTAT, contagem de registros e ID da aplicação, e executa abend com RETURN-CODE 16. A frequência de checkpoints é controlada por P-CHKP-FREQ (padrão 5): a cada 5 resumos de autorização processados, um checkpoint é executado. A frequência de exibição é controlada por P-CHKP-DIS-FREQ (padrão 10): mensagens de sucesso são exibidas a cada 10 checkpoints. Dependências: PSB PSBPAUTB deve estar agendado, operações DLI anteriores devem ter sido bem-sucedidas, parâmetros P-CHKP-FREQ e P-CHKP-DIS-FREQ devem ser numéricos (padrão se inválidos).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Inicialização e Validação de Parâmetros

Esta subtarefa realiza a inicialização do programa e validação de parâmetros de entrada. O programa aceita a data atual via ACCEPT CURRENT-DATE FROM DATE (formato MMDDYY) e ACCEPT CURRENT-YYDDD FROM DAY (formato YYDDD). Aceita parâmetros de entrada via ACCEPT PRM-INFO FROM SYSIN com a seguinte estrutura: P-EXPIRY-DAYS (2 dígitos numéricos), separador, P-CHKP-FREQ (5 caracteres), separador, P-CHKP-DIS-FREQ (5 caracteres), separador, P-DEBUG-FLAG (1 caractere Y/N), separador. Validações implementadas: P-EXPIRY-DAYS é validado para ser numérico; se não for, é definido como 5 (padrão); P-CHKP-FREQ é validado para não ser SPACES, 0 ou LOW-VALUES; se for, é definido como 5 (padrão); P-CHKP-DIS-FREQ é validado para não ser SPACES, 0 ou LOW-VALUES; se for, é definido como 10 (padrão); P-DEBUG-FLAG é validado para ser 'Y'; se não for, é definido como 'N'. O programa exibe mensagens de inicialização incluindo PRM-INFO recebido e data atual (CURRENT-YYDDD). Todas as variáveis de trabalho são inicializadas com valores padrão (contadores em 0, flags em 'N'). Tratamento de erros: parâmetros inválidos são corrigidos com valores padrão em vez de causar abend, permitindo execução robusta. Dependências: entrada SYSIN deve estar disponível, relógio do sistema deve estar funcionando.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Relatório de Conclusão e Auditoria

Esta subtarefa gera um relatório de conclusão do processamento em lote com estatísticas de auditoria. Após o término do loop principal de processamento, o programa exibe um relatório formatado contendo: WS-NO-SUMRY-READ (total de resumos de autorização lidos), WS-NO-SUMRY-DELETED (total de resumos deletados), WS-NO-DTL-READ (total de detalhes de autorização lidos), WS-NO-DTL-DELETED (total de detalhes deletados). O relatório é formatado com linhas de separação ('*-------------------------------------*') para melhor legibilidade. Exemplo de saída: se WS-NO-SUMRY-READ = 1000, WS-NO-SUMRY-DELETED = 150, WS-NO-DTL-READ = 5000, WS-NO-DTL-DELETED = 4500, o relatório exibirá estes valores. Estas estatísticas permitem auditoria e validação do processamento: a taxa de deleção de detalhes (4500/5000 = 90%) indica quantas autorizações foram expiradas; a taxa de deleção de resumos (150/1000 = 15%) indica quantos resumos ficaram vazios após limpeza. O programa executa um checkpoint final antes de exibir o relatório para garantir que todos os dados sejam persistidos. Após exibir o relatório, o programa executa GOBACK com RETURN-CODE 0 (sucesso). Dependências: todos os contadores devem ter sido atualizados corretamente durante o processamento, checkpoint final deve ser bem-sucedido.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Definição de Grupo de Dados de Geração para Arquivo de Rejeições Diárias

Esta subtarefa implementa a configuração e inicialização de uma estrutura de dados VSAM (Virtual Storage Access Method) do mainframe para armazenar registros de rejeições de transações diárias. Especificamente, o componente DALYREJS executa as seguintes operações:

**Funcionalidade Principal:**
- Define um Generation Data Group (GDG) nomeado 'AWS.M2.CARDDEMO.DALYREJS' que funciona como um arquivo de histórico versionado para rejeições de transações
- Configura o limite de gerações mantidas em 5 versões anteriores, permitindo rastreamento histórico de até 5 ciclos de processamento diários
- Ativa o modo SCRATCH, que automaticamente marca gerações antigas para exclusão quando o limite é atingido, liberando espaço em disco

**Regras de Negócio Implementadas:**
- Cada execução do job cria uma nova geração do arquivo (versão incremental)
- O sistema mantém automaticamente um histórico de 5 gerações anteriores para auditoria e recuperação
- Quando a 6ª geração é criada, a geração mais antiga é marcada para exclusão automática
- O arquivo armazena transações rejeitadas durante o processamento diário, incluindo rejeições por autorização expirada, limite de crédito excedido, ou falhas de validação

**Validação e Restrições:**
- O nome do dataset deve seguir o padrão de nomenclatura AWS.M2.CARDDEMO.DALYREJS
- O limite de 5 gerações é fixo e não pode ser alterado sem modificação do job
- O arquivo só pode ser criado se não existir previamente (o job deleta versões antigas automaticamente)

**Tratamento de Erros:**
- Se o GDG já existir, o comando DEFINE falhará e o job será interrompido
- O IDCAMS (ferramenta de gerenciamento de catálogo) registra todos os erros em SYSPRINT
- Se houver erro de permissão ou espaço em disco insuficiente, o job será abortado com código de retorno não-zero

**Dependências:**
- Depende do utilitário IDCAMS do mainframe para executar operações de definição de catálogo
- Requer permissões de administrador para criar estruturas de dados no catálogo do sistema
- Deve ser executado antes de qualquer job que tente escrever rejeições de transações no arquivo DALYREJS
- Integra-se com o processamento em lote diário de transações que gera os registros de rejeição

**Exemplo de Uso:**
- Dia 1: Cria DALYREJS.G0001V00 com 150 registros de rejeição
- Dia 2: Cria DALYREJS.G0002V00 com 200 registros de rejeição
- Dia 6: Cria DALYREJS.G0006V00 e marca DALYREJS.G0001V00 para exclusão
- Resultado: Sistema mantém sempre as 5 gerações mais recentes para análise histórica
 

#### Referências
<div class="badges">
  <a href="/BATCH/DALYREJS" class="badge">DALYREJS</a>
</div>
 

### Extração de Autorizações Pendentes do Banco de Dados IMS

Esta subtarefa é responsável pela leitura sequencial de registros de autorização pendente do banco de dados IMS (Information Management System). O componente utiliza chamadas DLI (Data Language Interface) para recuperar segmentos raiz (PAUTSUM0 - Pending Authorization Summary) e segmentos filhos (PAUTDTL1 - Pending Authorization Details) da hierarquia de dados de autorização. O processo implementa as seguintes regras de negócio: (1) Inicializa a data atual do sistema em formato YYMMDD e o dia do ano em formato YYDDD para cálculos de expiração; (2) Utiliza a função CBLTDLI com operação GN (Get Next) para recuperar o próximo segmento raiz de autorização; (3) Para cada segmento raiz encontrado, incrementa o contador WS-NO-SUMRY-READ e WS-AUTH-SMRY-PROC-CNT; (4) Valida se o ID da conta (PA-ACCT-ID) é numérico antes de processar; (5) Utiliza a função GNP (Get Next Parent) para recuperar segmentos filhos associados ao segmento raiz. Tratamento de erros: O código verifica o status PCB (Process Control Block) retornado pela chamada IMS - se o status for espaço em branco, o registro foi lido com sucesso; se for 'GB' (Get Before), indica fim do banco de dados e encerra o loop de leitura; se for 'GE' (Get Error), indica que não há mais segmentos filhos para o segmento raiz atual; qualquer outro status diferente de espaço em branco ou 'GE'/'GB' resulta em exibição de mensagem de erro e encerramento do programa (ABEND) com código de retorno 16. Dependências: O componente depende do PSB (Program Specification Block) IMSUNLOD para acesso ao banco de dados IMS, dos PCBs (Program Control Blocks) PAUTBPCB para acesso aos dados de autorização, e das estruturas de dados CIPAUSMY e CIPAUDTY que definem o layout dos segmentos de autorização.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/DBUNLDGS" class="badge">DBUNLDGS</a>
</div>
 

### Extração de Autorizações Pendentes do Banco de Dados IMS

Esta subtarefa é responsável por ler registros de autorização pendente do banco de dados IMS (Information Management System) utilizando chamadas DLI (Data Language Interface) através da função CBLTDLI. O programa executa uma sequência de leitura hierárquica: primeiro lê o segmento raiz PAUTSUM0 (Pending Authorization Summary) e depois lê os segmentos filhos PAUTDTL1 (Pending Authorization Details) associados a cada registro raiz. A extração utiliza SSAs (Segment Search Arguments) não qualificadas para recuperar todos os registros sem filtros específicos. O programa mantém contadores de registros lidos (WS-NO-SUMRY-READ) e processados (WS-AUTH-SMRY-PROC-CNT) para auditoria. Tratamento de erros inclui: verificação do status PCB (Process Control Block) após cada chamada DLI, onde o status '  ' (espaços) indica sucesso, 'GB' indica fim do banco de dados, e 'GE' indica fim dos segmentos filhos. Se o status for diferente de espaços ou 'GB' para segmentos raiz, ou diferente de espaços ou 'GE' para segmentos filhos, o programa aborta com código de retorno 16. O programa também valida se o ID da conta (PA-ACCT-ID) é numérico antes de processar o registro. Dependências incluem: acesso ao banco de dados IMS através do PSB (Program Specification Block) PAUTBPCB, chamadas ao programa CBLTDLI para operações DLI, e cópias de estruturas de dados CIPAUSMY e CIPAUDTY que definem os layouts dos segmentos IMS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
</div>
 

### Processamento Hierárquico de Segmentos IMS com Validação

Esta subtarefa implementa a lógica de processamento hierárquico de segmentos IMS através dos procedimentos 2000-FIND-NEXT-AUTH-SUMMARY e 3000-FIND-NEXT-AUTH-DTL. O procedimento 2000 executa um loop que continua até WS-END-OF-ROOT-SEG ser igual a 'Y', lendo sequencialmente cada segmento raiz PAUTSUM0. Para cada segmento raiz lido com sucesso (status = espaços), incrementa contadores de leitura, move o registro para OPFIL1-REC, extrai a chave de conta (PA-ACCT-ID) para ROOT-SEG-KEY, valida se PA-ACCT-ID é numérico, e então chama o procedimento 3000 em um loop até WS-END-OF-CHILD-SEG ser 'Y' para processar todos os segmentos filhos associados. O procedimento 3000 lê sequencialmente segmentos filhos PAUTDTL1 usando a função GNP (Get Next Parent), incrementa contadores, move o registro para CHILD-SEG-REC, e escreve em OPFILE2. Quando o status retorna 'GE' (Segment Not Found), indica fim dos segmentos filhos e seta WS-END-OF-CHILD-SEG para 'Y'. Quando o status retorna 'GB' (End of Database) no procedimento 2000, seta WS-END-OF-ROOT-SEG para 'Y' para encerrar o loop externo. Validação de status: qualquer status diferente de espaços, 'GB' (para raiz) ou 'GE' (para filho) resulta em exibição de mensagem de erro com o status e a área de feedback de chave (PAUT-KEYFB), seguido de abend com código 16. O programa reinicializa PAUT-PCB-STATUS após cada ciclo de processamento de segmento filho. Dependências incluem: funções DLI FUNC-GN (Get Next) e FUNC-GNP (Get Next Parent), estrutura PCB PAUTBPCB que mantém estado da sessão IMS, segmentos IMS PAUTSUM0 e PAUTDTL1 com relacionamento hierárquico pai-filho.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/PAUDBUNL" class="badge">PAUDBUNL</a>
</div>
 
 
 