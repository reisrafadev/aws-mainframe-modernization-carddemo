# Gerenciamento Abrangente de Falhas e Recuperação de Erros em Sistema de Migração de Dados

## História de Usuário
Como um operador de sistema de migração de dados de clientes, eu quero que o sistema capture, registre e trate todos os erros de processamento de forma controlada e rastreável, para que falhas não causem perda de dados, corrupção de estado ou encerramento anormal do programa, e para que eu possa diagnosticar e recuperar de problemas de forma eficiente.


## Critérios de Aceitação

1. DADO que o programa está processando registros de clientes QUANDO uma operação de arquivo retorna status diferente de '00' (sucesso) ou '10' (EOF) ENTÃO o programa exibe mensagem de erro específica incluindo tipo de operação, arquivo afetado e código de status, e encerra de forma controlada via rotina 9999-ABEND-PROGRAM

2. DADO que ocorre um erro durante o processamento de importação QUANDO o erro é capturado ENTÃO o registro de erro é gravado no arquivo ERROUT (AWS.M2.CARDDEMO.IMPORT.ERRORS) com RECFM=FB, LRECL=132, incluindo timestamp, tipo de erro, identificador do registro, descrição detalhada, valor rejeitado e contexto de processamento

3. DADO que um registro possui tipo desconhecido (não em 'C', 'A', 'X', 'T', 'D') QUANDO o programa processa o registro ENTÃO incrementa WS-UNKNOWN-RECORD-TYPE-COUNT, cria registro de erro estruturado com 132 caracteres contendo timestamp, tipo desconhecido, sequência, mensagem 'Unknown record type encountered', e escreve em ERROR-OUTPUT

4. DADO que a fila de erro 'CARD.DEMO.ERROR' precisa ser aberta QUANDO o programa inicia ENTÃO executa MQOPEN com opções MQOO-OUTPUT, MQOO-PASS-ALL-CONTEXT, MQOO-FAIL-IF-QUIESCING, armazena handle em ERROR-QUEUE-HANDLE, ativa flag ERR-QUEUE-OPEN se MQ-CONDITION-CODE equals MQCC-OK, caso contrário exibe 'ERR MQOPEN ERR' e encerra

5. DADO que um erro ocorre durante o processamento QUANDO o programa precisa registrar o erro ENTÃO constrói mensagem em MQ-ERR-DISPLAY com MQ-ERROR-PARA (25 caracteres), MQ-APPL-RETURN-MESSAGE (25 caracteres), MQ-APPL-CONDITION-CODE (2 dígitos), MQ-APPL-REASON-CODE (5 dígitos), MQ-APPL-QUEUE-NAME (48 caracteres), copia para MQ-BUFFER e envia via MQPUT com MQPMO-SYNCPOINT

6. DADO que a transação está finalizando QUANDO todas as filas precisam ser fechadas ENTÃO verifica status de cada fila (REPLY-QUEUE-OPEN, RESP-QUEUE-OPEN, ERR-QUEUE-OPEN) e executa fechamento correspondente (5000-CLOSE-INPUT-QUEUE, 5100-CLOSE-OUTPUT-QUEUE, 5200-CLOSE-ERROR-QUEUE) usando MQCLOSE com MQCO-NONE, validando MQ-CONDITION-CODE equals MQCC-OK para cada

7. DADO que operações de fila de mensagens estão sendo executadas QUANDO cada operação é realizada ENTÃO executa EXEC CICS SYNCPOINT antes de processar nova requisição no loop principal (procedimento 4000-MAIN-PROCESS) para garantir atomicidade, confirmando PUT/GET bem-sucedidos ou revertendo em caso de falha

8. DADO que uma condição de abend não tratada ocorre QUANDO o programa está em execução ENTÃO executa EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) capturando ABEND-CULPRIT, ABEND-CODE, ABEND-REASON, e construindo mensagem de erro com detalhes da operação, arquivo/mapa afetado, código de resposta e razão

9. DADO que um programa CICS especificado não existe QUANDO o programa tenta executá-lo ENTÃO executa EXEC CICS HANDLE CONDITION PGMIDERR(PGMIDERR-ERR-PARA) redirecionando para seção de tratamento que limpa WS-MESSAGE, define cor verde, constrói mensagem 'This option is not installed...', move para ERRMSGO, executa SEND-MENU-SCREEN e retorna ao menu

10. DADO que uma operação SQL retorna SQLCODE < 0 ou SQLCODE = +100 para UPDATE/DELETE QUANDO o erro é detectado ENTÃO constrói mensagem de erro usando STRING com contexto específico 'Error accessing: [tabela]. SQLCODE: [código]', exibe via DISPLAY, define RETURN-CODE para 4, fecha arquivo TR-RECORD via 2001-CLOSE-STOP e encerra

11. DADO que dados de entrada precisam ser validados QUANDO o programa recebe entrada do usuário ENTÃO valida ID de conta (numérico, não vazio), seleções (valores 'S' ou 's'), teclas (DFHENTER, DFHPF3, DFHPF7, DFHPF8), e em caso de inválido define WS-ERR-FLG='Y', move mensagem para WS-MESSAGE, define cursor e reenvia tela

12. DADO que uma operação CICS READ ou RECEIVE é executada QUANDO a operação completa ENTÃO captura RESP e RESP2, valida DFHRESP(NORMAL) para sucesso, DFHRESP(NOTFND) para não encontrado com mensagem descritiva incluindo ID e arquivo, outros códigos indicam erro de sistema com WS-RESP-CD-DIS e WS-REAS-CD-DIS

13. DADO que uma operação DLI é executada QUANDO a operação completa ENTÃO valida DIBSTAT: espaços ou 'FW' = sucesso, 'GE' ou 'GB' = fim de dados, 'BA'/'FH'/'TE' = retry, outros = erro, construindo mensagens de erro com STRING para concatenar múltiplos campos

14. DADO que uma autorização precisa ser marcada como fraude QUANDO o usuário pressiona PF5 ENTÃO implementa lógica de alternância (se PA-FRAUD-CONFIRMED=verdadeiro remove marcação, senão marca), recupera registro completo do IMS, prepara dados de fraude, invoca COPAUS2C via EXEC CICS LINK, verifica EIBRESP e WS-FRD-UPDT-SUCCESS, executa TAKE-SYNCPOINT se sucesso ou ROLL-BACK se falha

15. DADO que operações de banco de dados IMS precisam ser realizadas QUANDO o programa inicia leitura ENTÃO executa DLI SCHD para agendar PSB 'PSBPAUTB', trata condição 'TC' (PSB já agendado) executando DLI TERM e reagendando, valida status '  ' ou 'FW', define IMS-PSB-SCHD=verdadeiro, e após operações executa TAKE-SYNCPOINT para liberar PSB

16. DADO que um registro de autorização foi modificado com novo status de fraude QUANDO a atualização precisa ser persistida ENTÃO executa DLI REPL para atualizar segmento PAUTDTL1 no IMS, valida STATUS-OK executando TAKE-SYNCPOINT e exibindo mensagem de sucesso, ou executa ROLL-BACK em caso de erro definindo flag de erro e construindo mensagem com código de status

17. DADO que múltiplas operações de banco de dados ocorrem em uma transação QUANDO operações bem-sucedidas são realizadas ENTÃO executa EXEC CICS SYNCPOINT para confirmar alterações, liberar locks e confirmar dados persistentemente, e em caso de falha executa EXEC CICS SYNCPOINT ROLLBACK para desfazer alterações não confirmadas

18. DADO que um novo banco de dados DB2 precisa ser criado QUANDO a inicialização é necessária ENTÃO executa programa IKJEFT01 com comando DB2FREE de AWS.M2.CARDDEMO.CNTL(DB2FREE), com DYNAMNBR=20, STEPLIB referenciando OEM.DB2.DAZ1.SDSNEXIT e OEMA.DB2.VERSIONA.SDSNLOAD, permitindo RC=8 como aceitável se planos não existem

19. DADO que uma data em formato string precisa ser validada QUANDO a data é fornecida com máscara de formato ENTÃO chama API CEEDAYS, valida contra códigos de feedback (FC-INVALID-DATE, FC-INSUFFICIENT-DATA, FC-BAD-DATE-VALUE, FC-INVALID-ERA, FC-UNSUPP-RANGE, FC-INVALID-MONTH, FC-BAD-PIC-STRING, FC-NON-NUMERIC-DATA, FC-YEAR-IN-ERA-ZERO), converte para formato Lillian se válida, retorna OUTPUT-LILLIAN e LS-RESULT com código de severidade, número de mensagem e descrição

20. DADO que um programa COBOL com extensões CICS precisa ser compilado QUANDO a compilação é iniciada ENTÃO executa pré-processador DFHECP1$ com entrada de AWS.M2.COBOL.SRC(IMSMQPGM), gera resultado pré-processado em &&SYSCIN com tamanho de bloco 400 bytes, valida sintaxe CICS, gera relatórios em SYSPRINT, e interrompe se erros encontrados com COND=(4,LT)

21. DADO que código COBOL pré-processado precisa ser compilado QUANDO a compilação COBOL é executada ENTÃO utiliza compilador IGYCRCTL com parâmetros NODYNAM, OBJECT, RENT, APOST, MAP, XREF, processa &&SYSCIN, gera código objeto em &&LOADSET com tamanho de bloco 3200 bytes, aloca SYSUT1-SYSUT15 em VIO/SYSDA, inclui SYSLIB com CEE.SCEESAMP, CICS.SDFHCOB, MQ.SCSQCOBC, AWS.M2.COBCOPY

22. DADO que o código objeto compilado precisa ser ligado QUANDO o linkage editor é executado ENTÃO executa IEWL combinando &&LOADSET, &&COPYLINK (stub CICS DFHELII), &&COPYMQ (stub MQ CSQCSTUB), &&COPYIMS (definições de entrada), resolve referências externas, valida endereços, gera mapa de ligação e XREF em SYSPRINT, inclui bibliotecas MQ.SCSQLOAD, SYS1.LINKLIB, CEE.SCEELKED, CICS.SDFHLOAD, IMS.SDFSRESL

23. DADO que múltiplas etapas de compilação precisam ser orquestradas QUANDO o processo de compilação é iniciado ENTÃO executa sequencialmente TRN (pré-processamento), COBOL (compilação), COPYIMS (definições), COPYLINK (stub CICS), COPYMQ (stub MQ), LKED (ligação), define variáveis HLQ=AWS.M2, CICSHLQ=CICSTS, IMSHLQ=IMS, MQHLQ=MQ, implementa COND=(4,LT) para impedir execução de etapas posteriores se falha anterior, libera datasets temporários via DISP=(OLD,DELETE)

24. DADO que erros não-críticos ocorrem durante validação de campo individual QUANDO o erro é detectado ENTÃO permite que o registro seja rejeitado mas o processamento continue com próximo registro

25. DADO que erros críticos ocorrem como arquivo de entrada inacessível QUANDO o erro é detectado ENTÃO causa parada imediata do job sem processar registros adicionais

26. DADO que a escrita de erro falha no arquivo ERROUT QUANDO a falha é detectada ENTÃO exibe mensagem de erro mas não executa ABEND, permitindo continuação do processamento

27. DADO que a escrita de mensagem de erro na fila MQ falha QUANDO MQ-CONDITION-CODE não equals MQCC-OK ENTÃO exibe MQ-ERR-DISPLAY na console como último recurso de logging e encerra execução

28. DADO que o fechamento de uma fila MQ falha QUANDO MQ-CONDITION-CODE não equals MQCC-OK ENTÃO registra erro em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE, MQ-APPL-QUEUE-NAME, exibe 'MQCLOSE ERR' e encerra execução

29. DADO que o programa está em estado inconsistente QUANDO cenário inesperado ocorre (ex: CDEMO-PGM-ENTER e CDEMO-PGM-REENTER ambos falsos) ENTÃO define ABEND-CULPRIT='COACTVWC', ABEND-CODE='0001', gera mensagem 'UNEXPECTED DATA SCENARIO' e encerra

30. DADO que operações de atualização de fraude falham QUANDO WS-FRD-UPDT-SUCCESS não indica sucesso ENTÃO executa ROLL-BACK para desfazer alterações e exibe mensagem de erro do programa COPAUS2C em WS-FRD-ACT-MSG

31. DADO que agendamento de PSB retorna condição 'TC' QUANDO PSB já estava agendado ENTÃO executa DLI TERM para encerrar agendamento anterior e reagenda PSB

32. DADO que agendamento de PSB falha QUANDO código de status IMS não é '  ' ou 'FW' ENTÃO define WS-ERR-FLG='Y' e exibe mensagem de erro contendo código de status retornado

33. DADO que atualização de registro de autorização falha QUANDO DLI REPL retorna erro ENTÃO executa ROLL-BACK, define flag de erro, constrói mensagem de erro com código de status e não persiste alterações
 
 


## Cenários de Teste

1. Verificar que quando arquivo CUSTOMER-INPUT falha ao abrir com status '35' ENTÃO mensagem 'ERROR: Cannot open CUSTOMER-INPUT, Status: 35' é exibida e programa encerra via CEE3ABD

2. Confirmar que quando registro com tipo 'Z' é processado ENTÃO WS-UNKNOWN-RECORD-TYPE-COUNT é incrementado, registro de erro com 132 caracteres é criado com timestamp, tipo 'Z', sequência '0000001', mensagem 'Unknown record type encountered' e espaços de preenchimento, e é escrito em ERROR-OUTPUT

3. Validar que quando MQOPEN para fila 'CARD.DEMO.ERROR' retorna MQ-CONDITION-CODE != MQCC-OK ENTÃO flag ERR-QUEUE-OPEN não é ativada, mensagem 'ERR MQOPEN ERR' é exibida e execução é encerrada

4. Verificar que quando erro ocorre durante processamento ENTÃO mensagem é construída em MQ-ERR-DISPLAY com todos os campos (MQ-ERROR-PARA, MQ-APPL-RETURN-MESSAGE, MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE, MQ-APPL-QUEUE-NAME), copiada para MQ-BUFFER e enviada via MQPUT com MQPMO-SYNCPOINT

5. Confirmar que quando transação finaliza ENTÃO todas as filas abertas são fechadas sequencialmente (entrada, resposta, erro) usando MQCLOSE com MQCO-NONE e validando MQ-CONDITION-CODE para cada

6. Validar que quando operações de fila são executadas ENTÃO EXEC CICS SYNCPOINT é executado antes de processar nova requisição no loop 4000-MAIN-PROCESS garantindo atomicidade

7. Verificar que quando abend não tratado ocorre ENTÃO EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) captura evento e mensagem de erro é construída com detalhes da operação

8. Confirmar que quando programa CICS não existe ENTÃO EXEC CICS HANDLE CONDITION PGMIDERR redireciona para PGMIDERR-ERR-PARA, mensagem 'This option is not installed...' é exibida em verde, e usuário retorna ao menu

9. Validar que quando operação SQL retorna SQLCODE < 0 ENTÃO mensagem 'Error accessing: [tabela]. SQLCODE: [código]' é exibida, RETURN-CODE é definido para 4, arquivo é fechado e programa encerra

10. Verificar que quando ID de conta inválido é fornecido ENTÃO WS-ERR-FLG='Y', mensagem de erro é movida para WS-MESSAGE, cursor é posicionado em ACCTIDL=-1 e tela é reenviada

11. Confirmar que quando seleção inválida é fornecida ENTÃO mensagem 'Invalid selection. Valid value is S' é exibida e tela é reenviada

12. Validar que quando tecla inválida é pressionada ENTÃO mensagem 'Invalid key pressed' é exibida e tela é reenviada

13. Verificar que quando operação CICS READ retorna DFHRESP(NOTFND) ENTÃO mensagem descritiva incluindo ID e arquivo é construída e exibida

14. Confirmar que quando operação DLI retorna status 'GE' ou 'GB' ENTÃO fim de dados é tratado apropriadamente

15. Validar que quando operação DLI retorna status 'BA', 'FH' ou 'TE' ENTÃO condição de retry é tratada

16. Verificar que quando usuário pressiona PF5 para marcar fraude ENTÃO se PA-FRAUD-CONFIRMED=verdadeiro marcação é removida, senão marcação é adicionada, programa COPAUS2C é invocado e TAKE-SYNCPOINT é executado se sucesso

17. Confirmar que quando PSB 'PSBPAUTB' precisa ser agendado ENTÃO DLI SCHD é executado, condição 'TC' é tratada com DLI TERM e reagendamento, e IMS-PSB-SCHD é definido como verdadeiro

18. Validar que quando registro de autorização é atualizado com novo status de fraude ENTÃO DLI REPL é executado, STATUS-OK resulta em TAKE-SYNCPOINT e mensagem de sucesso, erro resulta em ROLL-BACK e mensagem de erro

19. Verificar que quando múltiplas operações de banco de dados ocorrem ENTÃO EXEC CICS SYNCPOINT confirma alterações bem-sucedidas e EXEC CICS SYNCPOINT ROLLBACK desfaz alterações em caso de falha

20. Confirmar que quando novo banco de dados DB2 é criado ENTÃO programa IKJEFT01 com DB2FREE é executado, RC=8 é aceito se planos não existem, e bibliotecas STEPLIB são referenciadas corretamente

21. Validar que quando data '2024-01-15' com formato 'YYYY-MM-DD' é validada ENTÃO API CEEDAYS retorna OUTPUT-LILLIAN válido, LS-RESULT contém 'Date is valid' e RETURN-CODE=0

22. Verificar que quando data '2024-13-01' com formato 'YYYY-MM-DD' é validada ENTÃO API CEEDAYS retorna FC-INVALID-MONTH, LS-RESULT contém 'Invalid month' e RETURN-CODE indica erro

23. Confirmar que quando data 'ABC-01-15' com formato 'YYYY-MM-DD' é validada ENTÃO API CEEDAYS retorna FC-NON-NUMERIC-DATA, LS-RESULT contém 'Nonnumeric data' e RETURN-CODE indica erro

24. Validar que quando programa COBOL com extensões CICS é compilado ENTÃO pré-processador DFHECP1$ processa AWS.M2.COBOL.SRC(IMSMQPGM), gera &&SYSCIN com tamanho de bloco 400 bytes, valida sintaxe CICS e gera relatórios em SYSPRINT

25. Verificar que quando código pré-processado é compilado ENTÃO compilador IGYCRCTL utiliza parâmetros NODYNAM, OBJECT, RENT, APOST, MAP, XREF, gera código objeto em &&LOADSET com tamanho de bloco 3200 bytes e aloca SYSUT1-SYSUT15

26. Confirmar que quando código objeto é ligado ENTÃO linkage editor IEWL combina &&LOADSET, &&COPYLINK (DFHELII), &&COPYMQ (CSQCSTUB), &&COPYIMS, resolve referências externas, valida endereços e gera mapa de ligação

27. Validar que quando processo de compilação multi-etapa é executado ENTÃO etapas são executadas sequencialmente, variáveis HLQ, CICSHLQ, IMSHLQ, MQHLQ são definidas, COND=(4,LT) impede execução de etapas posteriores se falha anterior, e datasets temporários são liberados

28. Verificar que quando erro não-crítico de validação de campo ocorre ENTÃO registro é rejeitado mas processamento continua com próximo registro

29. Confirmar que quando erro crítico de arquivo inacessível ocorre ENTÃO job é parado imediatamente sem processar registros adicionais

30. Validar que quando escrita de erro em ERROUT falha ENTÃO mensagem de erro é exibida mas ABEND não é executado e processamento continua

31. Verificar que quando escrita de mensagem de erro em fila MQ falha ENTÃO MQ-ERR-DISPLAY é exibido na console como último recurso e execução é encerrada

32. Confirmar que quando fechamento de fila MQ falha ENTÃO erro é registrado em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE, MQ-APPL-QUEUE-NAME, 'MQCLOSE ERR' é exibido e execução é encerrada

33. Validar que quando cenário inesperado ocorre (CDEMO-PGM-ENTER e CDEMO-PGM-REENTER ambos falsos) ENTÃO ABEND-CULPRIT='COACTVWC', ABEND-CODE='0001', mensagem 'UNEXPECTED DATA SCENARIO' é gerada e programa encerra

34. Verificar que quando operações de atualização de fraude falham ENTÃO ROLL-BACK é executado, alterações são desfeitas e mensagem de erro de COPAUS2C é exibida

35. Confirmar que quando agendamento de PSB retorna 'TC' ENTÃO DLI TERM é executado para encerrar agendamento anterior e PSB é reagendado

36. Validar que quando agendamento de PSB falha ENTÃO WS-ERR-FLG='Y' e mensagem de erro com código de status IMS é exibida

37. Verificar que quando atualização de registro de autorização falha ENTÃO ROLL-BACK é executado, flag de erro é definida, mensagem com código de status é construída e alterações não são persistidas
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Sistema"] -->|Inicia Processamento| B["Sistema de Migração de Dados"]
    
    B --> C["Captura de Erros"]
    B --> D["Processamento de Registros"]
    B --> E["Gerenciamento de Filas MQ"]
    B --> F["Operações de Banco de Dados"]
    
    C -->|Valida Status| G["Validador de Operações"]
    G -->|Erro Detectado| H["Construtor de Mensagem de Erro"]
    H -->|Registra Erro| I["Arquivo ERROUT<br/>132 caracteres"]
    H -->|Envia Erro| J["Fila MQ<br/>CARD.DEMO.ERROR"]
    
    D -->|Processa Registro| K["Validador de Tipo<br/>C, A, X, T, D"]
    K -->|Tipo Desconhecido| L["Contador de Erros<br/>WS-UNKNOWN-RECORD-TYPE-COUNT"]
    L -->|Gera Registro Erro| I
    K -->|Tipo Válido| M["Processamento Normal"]
    
    E -->|MQOPEN| N["Gerenciador de Fila<br/>REPLY, RESP, ERROR"]
    N -->|Sucesso| O["Fila Aberta<br/>Flag Ativada"]
    N -->|Falha| P["Exibe Erro<br/>Encerra Controlado"]
    
    O -->|MQPUT com SYNCPOINT| Q["Envia Mensagem Erro"]
    Q -->|Sucesso| R["Confirma Transação"]
    Q -->|Falha| S["Último Recurso<br/>Console Log"]
    
    F -->|DLI SCHD| T["Agenda PSB<br/>PSBPAUTB"]
    T -->|Sucesso| U["Operações IMS"]
    T -->|Condição TC| V["DLI TERM<br/>Reagenda"]
    
    U -->|DLI REPL| W["Atualiza Registro"]
    W -->|Sucesso| X["TAKE-SYNCPOINT<br/>Confirma"]
    W -->|Falha| Y["ROLL-BACK<br/>Desfaz"]
    
    M -->|Continua| Z["Próximo Registro"]
    Z -->|Fim| AA["Finalização"]
    
    AA -->|MQCLOSE| AB["Fecha Todas Filas"]
    AB -->|Valida Status| AC["Encerramento Controlado<br/>9999-ABEND-PROGRAM"]
    
    P -->|Erro Crítico| AC
    S -->|Erro MQ| AC
    Y -->|Erro BD| AC
    
    R -->|Sucesso| AA
    X -->|Sucesso| AA
    
    style A fill:#e1f5ff
    style C fill:#fff3e0
    style E fill:#f3e5f5
    style F fill:#e8f5e9
    style I fill:#ffebee
    style J fill:#ffebee
    style AC fill:#ffcdd2
```
 


## Subtarefas

### Tratamento de Erros e Encerramento do Programa

Esta subtarefa implementa o mecanismo de tratamento de erros e encerramento controlado do programa. O programa valida o status de arquivo (WS-FILE-STATUS-AREA) em cada operação de abertura, leitura e escrita de arquivo. Os códigos de status esperados são '00' para sucesso e '10' para fim de arquivo (EOF). Se qualquer operação retornar um status diferente destes valores, o programa exibe uma mensagem de erro específica que inclui: o tipo de operação (abertura, leitura ou escrita), o arquivo afetado e o código de status retornado. Por exemplo, se a abertura do arquivo CUSTOMER-INPUT falhar com status '35', a mensagem será 'ERROR: Cannot open CUSTOMER-INPUT, Status: 35'. Após exibir a mensagem de erro, o programa chama a rotina 9999-ABEND-PROGRAM, que invoca a função CEE3ABD (rotina de encerramento anormal do COBOL), causando o término imediato do programa com status de erro. Este mecanismo garante que o programa não continue processando com dados corrompidos ou em estado inconsistente. As dependências incluem a disponibilidade da rotina CEE3ABD do runtime COBOL e a correta implementação das verificações de status em todas as operações de arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Captura e Registro de Erros de Processamento

Esta subtarefa captura, formata e registra todos os erros encontrados durante o processamento de importação, gravando-os no arquivo ERROUT (AWS.M2.CARDDEMO.IMPORT.ERRORS). O arquivo de erro possui RECFM=FB, LRECL=132 (comprimento padrão para relatórios de erro), BLKSIZE=0, alocação de 10 trilhas iniciais com 5 trilhas adicionais (SPACE=(TRK,(10,5),RLSE)). Cada registro de erro inclui: timestamp do erro, tipo de erro (validação, referência cruzada, formato, etc.), identificador do registro problemático (ex: ID de cliente, número de conta), descrição detalhada do problema, valor rejeitado ou inválido, contexto do processamento (qual arquivo estava sendo processado, qual linha/registro). Tipos de erro capturados: erros de validação de dados (campo obrigatório ausente, formato inválido, valor fora de intervalo), erros de integridade referencial (referência a cliente/conta inexistente), erros de formato de registro (comprimento inadequado, caracteres inválidos), erros de I/O (arquivo inacessível, espaço em disco insuficiente), erros de lógica de negócio (duplicata detectada, regra de negócio violada). Tratamento: erros não-críticos (validação de campo individual) permitem que o registro seja rejeitado mas o processamento continue; erros críticos (arquivo de entrada inacessível) causam parada imediata do job. Dependência: arquivo ERROUT deve estar acessível para escrita e ter espaço em disco disponível.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Tratamento de Registros de Tipo Desconhecido e Geração de Erros

Captura e registra registros de exportação com tipos não reconhecidos, garantindo rastreabilidade completa de anomalias. Quando um registro possui um tipo (EXPORT-REC-TYPE) que não corresponde aos seis tipos válidos ('C', 'A', 'X', 'T', 'D'), o programa incrementa o contador WS-UNKNOWN-RECORD-TYPE-COUNT em 1 unidade. Cria um registro de erro estruturado com 132 caracteres contendo: timestamp atual (FUNCTION CURRENT-DATE com 26 caracteres), separador '|', tipo de registro desconhecido (1 caractere), separador '|', número de sequência do registro (7 dígitos numéricos), separador '|', mensagem de erro 'Unknown record type encountered' (50 caracteres), e preenchimento com espaços (43 caracteres). Escreve o registro de erro no arquivo ERROR-OUTPUT usando WRITE ERROR-OUTPUT-RECORD FROM WS-ERROR-RECORD. Valida o status de escrita (WS-ERROR-STATUS); se não for '00', exibe mensagem de erro (mas não executa ABEND, permitindo continuação do processamento). Incrementa WS-ERROR-RECORDS-WRITTEN em 1 para cada erro registrado. Exemplo: um registro com tipo 'Z' geraria um erro com timestamp '2025-10-16 14:07:18.123456', tipo 'Z', sequência '0000001', mensagem 'Unknown record type encountered'. Validação: o programa não rejeita o registro, apenas o registra como erro, permitindo que o processamento continue. Tratamento de erros: falha na escrita de erro não causa ABEND, apenas exibe mensagem. Dependências: estrutura WS-ERROR-RECORD, arquivo ERROR-OUTPUT aberto em modo OUTPUT, função CURRENT-DATE do COBOL.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Abertura de Fila de Erro para Registro de Falhas

Esta subtarefa abre a fila de erro (ERROR-QUEUE-NAME = 'CARD.DEMO.ERROR') para operações de escrita usando a chamada MQOPEN. As opções configuradas são: MQOO-OUTPUT (modo de saída), MQOO-PASS-ALL-CONTEXT (passar contexto) e MQOO-FAIL-IF-QUIESCING. O identificador de objeto é armazenado em ERROR-QUEUE-HANDLE. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Em caso de sucesso, a flag ERR-QUEUE-OPEN é ativada. Se houver falha, o programa registra o erro em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE e MQ-APPL-QUEUE-NAME, exibe a mensagem 'ERR MQOPEN ERR' e encerra a execução. Esta fila é utilizada para armazenar mensagens de erro que ocorrem durante o processamento. Dependências incluem a existência da fila de erro e permissões de escrita.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Envio de Mensagens de Erro para Fila de Erro

Esta subtarefa envia mensagens de erro para a fila de erro (CARD.DEMO.ERROR) usando a chamada MQPUT. A mensagem de erro é construída em MQ-ERR-DISPLAY com a seguinte estrutura: MQ-ERROR-PARA (25 caracteres, descrição do erro), MQ-APPL-RETURN-MESSAGE (25 caracteres, mensagem de retorno), MQ-APPL-CONDITION-CODE (2 dígitos, código de condição), MQ-APPL-REASON-CODE (5 dígitos, código de razão), MQ-APPL-QUEUE-NAME (48 caracteres, nome da fila). Exemplos de mensagens de erro: 'CICS RETREIVE' com RESP: [código] [razão]; 'INP MQOPEN ERR' para falha ao abrir fila de entrada; 'OUT MQOPEN ERR' para falha ao abrir fila de saída; 'ERR MQOPEN ERR' para falha ao abrir fila de erro; 'INP MQGET ERR:' para falha ao receber mensagem; 'MQPUT ERR' para falha ao enviar mensagem; 'ERROR WHILE READING ACCTFILE' para falha ao consultar arquivo de conta. A mensagem é copiada para MQ-BUFFER com tamanho de 1000 bytes. O formato é MQFMT-STRING e o conjunto de caracteres é MQCCSI-Q-MGR. As opções de PUT são: MQPMO-SYNCPOINT, MQPMO-DEFAULT-CONTEXT e MQPMO-FAIL-IF-QUIESCING. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK. Em caso de falha ao enviar para a fila de erro, o programa exibe MQ-ERR-DISPLAY na console e encerra a execução. Dependências incluem a abertura bem-sucedida da fila de erro e a disponibilidade do gerenciador MQ.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Fechamento de Filas e Encerramento de Programa

Esta subtarefa encerra o programa de forma controlada, fechando todas as filas abertas e retornando o controle ao ambiente CICS. O procedimento verifica o status de cada fila antes de fechá-la: se REPLY-QUEUE-OPEN (fila de entrada) está ativa, executa 5000-CLOSE-INPUT-QUEUE; se RESP-QUEUE-OPEN (fila de saída) está ativa, executa 5100-CLOSE-OUTPUT-QUEUE; se ERR-QUEUE-OPEN (fila de erro) está ativa, executa 5200-CLOSE-ERROR-QUEUE. Cada fechamento usa a chamada MQCLOSE com as opções MQCO-NONE. A validação verifica se MQ-CONDITION-CODE equals MQCC-OK para cada fechamento. Se houver falha ao fechar uma fila, o programa registra o erro em MQ-APPL-CONDITION-CODE, MQ-APPL-REASON-CODE e MQ-APPL-QUEUE-NAME, exibe 'MQCLOSE ERR' e encerra a execução. Após o fechamento de todas as filas, o programa executa EXEC CICS RETURN para retornar o controle ao CICS e GOBACK para encerrar a execução. Dependências incluem a abertura bem-sucedida das filas e a configuração correta do ambiente CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Sincronização de Ponto de Controle para Garantia de Integridade

Esta subtarefa executa um ponto de sincronização (SYNCPOINT) no ambiente CICS para garantir a integridade das operações de fila de mensagens. O SYNCPOINT é executado antes de processar cada nova requisição no loop principal (procedimento 4000-MAIN-PROCESS). Este mecanismo garante que todas as operações de PUT e GET nas filas MQ sejam confirmadas atomicamente. Se todas as operações forem bem-sucedidas, a transação é confirmada (commit). Se houver qualquer falha, a transação é revertida (rollback), garantindo que nenhuma mensagem seja perdida ou duplicada. O SYNCPOINT é configurado nas opções de GET (MQGMO-SYNCPOINT) e PUT (MQPMO-SYNCPOINT) para garantir que as operações sejam parte da mesma unidade de trabalho. Dependências incluem a configuração correta do ambiente CICS e a disponibilidade do gerenciador de transações.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACCT01" class="badge">COACCT01</a>
</div>
 

### Tratamento de Erros CICS e Abend

Esta subtarefa implementa tratamento robusto de erros e condições de abend. O programa executa EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE) no início para capturar qualquer abend não tratado. Variáveis de erro incluem: WS-RESP-CD (código de resposta CICS), WS-REAS-CD (código de razão CICS), ABEND-CULPRIT (programa que causou o abend), ABEND-CODE (código do abend), ABEND-REASON (descrição do abend). Para cada operação CICS (READ, SEND MAP, RECEIVE MAP, XCTL), o RESP é capturado e avaliado. Se DFHRESP(NORMAL) não é retornado, a mensagem de erro é construída com detalhes: operação (READ/WRITE/SEND/RECEIVE), nome do arquivo/mapa, código de resposta e código de razão. Exemplo: 'File Error: READ on CXACAIX returned RESP 13,RESP2 0' indica erro de leitura no arquivo CXACAIX com RESP=13 (NOTFND). Se um cenário inesperado ocorre (por exemplo, CDEMO-PGM-ENTER e CDEMO-PGM-REENTER ambos falsos), ABEND-CULPRIT é definido como 'COACTVWC', ABEND-CODE como '0001', e mensagem 'UNEXPECTED DATA SCENARIO' é gerada. Todos os erros são armazenados em WS-RETURN-MSG e exibidos ao usuário na tela. Esta subtarefa garante que falhas sejam diagnosticáveis e não causem travamento do sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Tratamento de Erro de Programa Não Encontrado

Responsável por capturar e tratar a condição PGMIDERR (Program ID Error) que ocorre quando um programa CICS especificado não existe ou não pode ser localizado. O programa utiliza EXEC CICS HANDLE CONDITION PGMIDERR(PGMIDERR-ERR-PARA) para redirecionar o fluxo para a seção PGMIDERR-ERR-PARA quando essa condição é detectada. Na seção de tratamento de erro, o programa: (1) limpa WS-MESSAGE (MOVE SPACES); (2) define a cor da mensagem como verde (MOVE DFHGREEN TO ERRMSGC OF COADM1AO); (3) constrói mensagem de erro 'This option is not installed ...' usando STRING; (4) move a mensagem para ERRMSGO OF COADM1AO; (5) chama PERFORM SEND-MENU-SCREEN para exibir a tela com a mensagem de erro; (6) executa EXEC CICS RETURN com TRANSID e COMMAREA para retornar ao menu. Regra de negócio: quando um programa administrativo não está instalado ou disponível, o usuário recebe uma mensagem clara e permanece no menu de administração, podendo selecionar outra opção. Tratamento de erro: a condição PGMIDERR é capturada no início do programa (MAIN-PARA) e tratada de forma centralizada, evitando que a aplicação termine anormalmente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 

### Tratamento de Erros e Encerramento do Programa

Esta subtarefa implementa o mecanismo de tratamento de erros e encerramento controlado do programa. Quando uma condição de erro é detectada (SQLCODE < 0, SQLCODE = +100 para operações de atualização/exclusão, ou tipo de operação inválido), a mensagem de erro é construída usando STRING e armazenada em WS-RETURN-MSG. O procedimento 9999-ABEND é então acionado, que exibe a mensagem de erro (DISPLAY WS-RETURN-MSG) e define o RETURN-CODE para 4, indicando encerramento anormal do programa. O programa também fecha o arquivo aberto (TR-RECORD) através do procedimento 2001-CLOSE-STOP antes de encerrar. As mensagens de erro incluem contexto específico, como 'Error accessing: TRANSACTION_TYPE table. SQLCODE:' seguido do código SQL numérico (WS-VAR-SQLCODE). Exemplo: se uma operação UPDATE resultar em SQLCODE = -803 (violação de constraint), a mensagem exibida será 'Error accessing: TRANSACTION_TYPE table. SQLCODE: -803' e o programa encerrará com RETURN-CODE = 4.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Abertura de Fila de Erro para Registro de Falhas

Esta subtarefa abre a fila de erro (ERROR-QUEUE-NAME = 'CARD.DEMO.ERROR') para operações de escrita (PUT) de mensagens de erro. Utiliza a API MQOPEN com opções específicas para saída. Regras de negócio: A fila é aberta com as opções MQOO-OUTPUT, MQOO-PASS-ALL-CONTEXT e MQOO-FAIL-IF-QUIESCING. O handle da fila aberta é armazenado em ERROR-QUEUE-HANDLE. A fila de erro é aberta antes das demais filas (na rotina 1000-CONTROL) para garantir que erros de inicialização possam ser registrados. Validação: O código de condição (MQ-CONDITION-CODE) deve ser MQCC-OK. Se diferente, a flag ERR-QUEUE-OPEN não é ativada. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK, a mensagem de erro 'ERR MQOPEN ERR' é exibida via DISPLAY (não pode ser enviada para fila de erro pois ela não está disponível). A transação é encerrada via 8000-TERMINATION. Dependências: Depende da conexão com o gerenciador de filas MQ. Esta é a primeira fila a ser aberta para permitir registro de erros nas demais inicializações.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Registro de Mensagens de Erro na Fila de Erro

Esta subtarefa registra mensagens de erro na fila de erro (CARD.DEMO.ERROR) quando ocorrem falhas durante o processamento. Regras de negócio: A estrutura MQ-ERR-DISPLAY contém os seguintes campos: MQ-ERROR-PARA (25 caracteres - descrição do erro), MQ-APPL-RETURN-MESSAGE (25 caracteres - mensagem de retorno), MQ-APPL-CONDITION-CODE (2 dígitos - código de condição MQ), MQ-APPL-REASON-CODE (5 dígitos - código de razão MQ), MQ-APPL-QUEUE-NAME (48 caracteres - nome da fila afetada). A mensagem de erro é copiada para MQ-BUFFER e enviada via MQPUT com as mesmas opções de sincronização. O descritor de mensagem é configurado com FORMAT = MQFMT-STRING e CODEDCHARSETID = MQCCSI-Q-MGR. Validação: Se MQ-CONDITION-CODE = MQCC-OK, o erro foi registrado com sucesso. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK durante o envio da mensagem de erro, a estrutura MQ-ERR-DISPLAY é exibida via DISPLAY (último recurso de logging) e a transação é encerrada. Dependências: Depende da abertura bem-sucedida da fila de erro (subtarefa 4). Esta subtarefa é chamada sempre que ocorre um erro em qualquer outra operação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Fechamento de Filas e Encerramento de Transação

Esta subtarefa fecha todas as filas abertas e encerra a transação CICS. Regras de negócio: O fechamento é realizado em três etapas: (1) Se REPLY-QUEUE-OPEN está ativa, fecha a fila de entrada via 5000-CLOSE-INPUT-QUEUE; (2) Se RESP-QUEUE-OPEN está ativa, fecha a fila de resposta via 5100-CLOSE-OUTPUT-QUEUE; (3) Se ERR-QUEUE-OPEN está ativa, fecha a fila de erro via 5200-CLOSE-ERROR-QUEUE. Cada fechamento utiliza a API MQCLOSE com opção MQCO-NONE. Validação: Para cada fila, se MQ-CONDITION-CODE = MQCC-OK, o fechamento foi bem-sucedido. Tratamento de erros: Se MQ-CONDITION-CODE não for MQCC-OK durante o fechamento de qualquer fila, a mensagem de erro 'MQCLOSE ERR' é registrada com código de condição, código de razão e nome da fila. Se o fechamento da fila de entrada falhar, a transação é encerrada via 8000-TERMINATION (recursão). Se o fechamento da fila de resposta falhar, a transação é encerrada. Se o fechamento da fila de erro falhar, a mensagem de erro é registrada via 9000-ERROR antes do encerramento. Após o fechamento de todas as filas, a transação CICS é encerrada via EXEC CICS RETURN e GOBACK. Dependências: Depende do estado das flags de abertura de fila (REPLY-QUEUE-OPEN, RESP-QUEUE-OPEN, ERR-QUEUE-OPEN). Esta é a última subtarefa executada em qualquer caminho de execução (sucesso ou erro).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CODATE01" class="badge">CODATE01</a>
</div>
 

### Tratamento de Erros e Validação de Dados

Esta subtarefa implementa validação de dados de entrada e tratamento abrangente de erros em todas as operações. Validação de entrada: ID de conta (ACCTIDI) deve ser numérico (verificado com 'IS NOT NUMERIC') e não vazio (verificado com 'IS SPACES OR LOW-VALUES'). Se inválido, define WS-ERR-FLG para 'Y', move mensagem de erro para WS-MESSAGE, define ACCTIDL para -1 (cursor), e reenvia tela. Validação de seleção: campos SEL0001I a SEL0005I devem conter 'S' ou 's' para seleção válida; outros valores geram erro 'Invalid selection. Valid value is S'. Validação de tecla: apenas DFHENTER, DFHPF3, DFHPF7, DFHPF8 são válidas; outras geram erro 'Invalid key pressed'. Tratamento de erro CICS: operações READ e RECEIVE usam RESP e RESP2 para capturar códigos de resposta. DFHRESP(NORMAL) indica sucesso, DFHRESP(NOTFND) indica registro não encontrado com mensagem descritiva incluindo ID e arquivo, outros códigos indicam erro de sistema com mensagem incluindo código de resposta (WS-RESP-CD-DIS) e razão (WS-REAS-CD-DIS). Tratamento de erro IMS: operações DLI retornam status em DIBSTAT. STATUS-OK (espaços ou 'FW') indica sucesso, SEGMENT-NOT-FOUND ('GE') ou END-OF-DB ('GB') indicam fim de dados, RETRY-CONDITION ('BA', 'FH', 'TE') indicam condições de retry, outros códigos indicam erro. Mensagens de erro são construídas com STRING para concatenar múltiplos campos. Todas as mensagens de erro são movidas para WS-MESSAGE e depois para ERRMSGO (campo de mensagem de erro na tela). Flag WS-ERR-FLG controla fluxo: se 'Y', interrompe processamento; se 'N', continua. Dependências: variáveis de validação (WS-ERR-FLG, WS-RESP-CD, WS-REAS-CD, IMS-RETURN-CODE), funções de envio de tela (SEND-PAULST-SCREEN), mapa BMS com campo ERRMSGO.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS0C" class="badge">COPAUS0C</a>
</div>
 

### Marcação de Autorização como Fraude

Subtarefa acionada pela tecla PF5 que permite ao usuário marcar uma autorização como fraude ou remover a marcação de fraude existente. Implementa lógica de alternância: se a autorização já está marcada como fraude (PA-FRAUD-CONFIRMED = verdadeiro), a subtarefa remove a marcação (PA-FRAUD-REMOVED = verdadeiro); caso contrário, marca como fraude (PA-FRAUD-CONFIRMED = verdadeiro). Recupera o registro de autorização completo do banco de dados IMS, prepara dados de fraude incluindo ID da conta (WS-FRD-ACCT-ID), ID do cliente (WS-FRD-CUST-ID) e registro de autorização completo (WS-FRAUD-AUTH-RECORD), e invoca o programa de processamento de fraude (COPAUS2C) através de EXEC CICS LINK. Implementa tratamento de erros verificando o código de resposta CICS (EIBRESP) e o status de atualização de fraude (WS-FRD-UPDT-SUCCESS). Em caso de sucesso, executa TAKE-SYNCPOINT para confirmar as alterações no banco de dados. Em caso de falha, executa ROLL-BACK para desfazer as alterações e exibe mensagem de erro do programa de fraude (WS-FRD-ACT-MSG). Dependências incluem acesso ao banco de dados IMS, integração com programa COPAUS2C e gerenciamento de transações CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Gerenciamento de Ciclo de Vida de PSB IMS

Subtarefa responsável por agendar, gerenciar e liberar o PSB (Program Specification Block) 'PSBPAUTB' necessário para acessar dados de autorização no banco de dados IMS. Executa comando DLI SCHD para agendar o PSB no início de operações de leitura. Implementa tratamento de condição de erro 'TC' (PSB-SCHEDULED-MORE-THAN-ONCE) que indica que o PSB já estava agendado: neste caso, executa DLI TERM para encerrar o agendamento anterior e reagenda o PSB. Valida o resultado do agendamento verificando se o código de status IMS é '  ' ou 'FW' (STATUS-OK). Em caso de falha, define flag de erro (WS-ERR-FLG = 'Y') e exibe mensagem de erro contendo o código de status retornado. Após operações bem-sucedidas de leitura/escrita, executa TAKE-SYNCPOINT para liberar o PSB e confirmar transações. Define flag IMS-PSB-SCHD para rastrear estado do agendamento. Implementa tratamento de condições de retry para códigos 'BA' (DATABASE-UNAVAILABLE), 'FH' e 'TE' (COULD-NOT-SCHEDULE-PSB). Dependências incluem integração com DLI (Data Language Interface) do IMS e gerenciamento de transações CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Atualização de Status de Fraude em Autorização

Subtarefa que atualiza o registro de autorização no banco de dados IMS com novo status de fraude. Recebe registro de autorização modificado (WS-FRAUD-AUTH-RECORD) contendo flags de fraude atualizadas (PA-FRAUD-CONFIRMED ou PA-FRAUD-REMOVED) e data de relatório de fraude (PA-FRAUD-RPT-DATE). Executa comando DLI REPL (Replace) para atualizar o segmento PAUTDTL1 (PENDING-AUTH-DETAILS) no banco de dados IMS com dados do registro modificado. Implementa tratamento de códigos de status IMS: se STATUS-OK, executa TAKE-SYNCPOINT para confirmar alteração no banco de dados e exibe mensagem de sucesso ('AUTH FRAUD REMOVED...' se PA-FRAUD-REMOVED ou 'AUTH MARKED FRAUD...' se PA-FRAUD-CONFIRMED); outros códigos de erro executam ROLL-BACK para desfazer alteração, definem flag de erro e constroem mensagem de erro contendo o código de status. Implementa validação de integridade verificando que o registro foi recuperado com sucesso antes de tentar atualização. Dependências incluem leitura prévia do registro através de READ-AUTH-RECORD, agendamento do PSB através de SCHEDULE-PSB, acesso ao banco de dados IMS e gerenciamento de transações CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Gerenciamento de Transações e Sincronização de Banco de Dados

Subtarefa que gerencia pontos de sincronização (syncpoints) e rollback de transações no contexto CICS/IMS. Implementa duas operações principais: TAKE-SYNCPOINT executa EXEC CICS SYNCPOINT para confirmar todas as alterações de banco de dados realizadas na transação atual, liberando locks e confirmando dados persistentemente; ROLL-BACK executa EXEC CICS SYNCPOINT ROLLBACK para desfazer todas as alterações de banco de dados não confirmadas, revertendo o banco de dados ao estado anterior ao início da transação. TAKE-SYNCPOINT é invocado após operações bem-sucedidas de leitura (READ-AUTH-RECORD, READ-NEXT-AUTH-RECORD) e atualização (UPDATE-AUTH-DETAILS) para liberar recursos IMS e confirmar transações. ROLL-BACK é invocado quando operações de atualização falham (UPDATE-AUTH-DETAILS com erro) ou quando operações de fraude falham (MARK-AUTH-FRAUD com erro de programa). Implementa tratamento de condições de erro durante agendamento de PSB, onde TAKE-SYNCPOINT é executado apenas se IMS-PSB-SCHD está verdadeiro. Dependências incluem integração com CICS Transaction Server e IMS Database Manager.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COPAUS1C" class="badge">COPAUS1C</a>
</div>
 

### Inicialização e Limpeza de Planos DB2

Esta subtarefa é responsável pela liberação (free) de planos e pacotes DB2 existentes antes da criação de um novo banco de dados. O processo executa o programa IKJEFT01 com o comando DB2FREE armazenado em AWS.M2.CARDDEMO.CNTL(DB2FREE). A subtarefa implementa as seguintes regras de negócio: (1) Executa com DYNAMNBR=20 para permitir até 20 alocações dinâmicas de datasets; (2) Termina com código de retorno (RC) 8 se os planos não existirem, o que é esperado em cenários de criação de novo banco de dados; (3) Utiliza STEPLIB para referenciar as bibliotecas de saída DB2 (OEM.DB2.DAZ1.SDSNEXIT e OEMA.DB2.VERSIONA.SDSNLOAD); (4) Redireciona saída de diagnóstico para SYSOUT (*) e SYSUDUMP para captura de erros. A validação de entrada ocorre através da verificação do subsistema DB2 (SSID=DAZ1) e da disponibilidade das bibliotecas de sistema. O tratamento de erros permite que a falha desta etapa não interrompa o fluxo de criação do banco de dados, pois o código de retorno 8 é considerado aceitável. Dependências incluem a disponibilidade do subsistema DB2 DAZ1 e das bibliotecas de utilitários DB2.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREADB2" class="badge">CREADB2</a>
</div>
 

### Validação e Conversão de Formato de Data

Este subtask implementa a validação e conversão de datas em diferentes formatos para o formato Lillian (dias desde 01/01/0001), utilizando a API CEEDAYS do mainframe. O componente recebe uma data em formato string e uma máscara de formato, valida a data de acordo com as regras de negócio e retorna um código de resultado indicando o status da validação.

Regras de Negócio Implementadas:
- Aceita datas em formato string com comprimento variável (até 256 caracteres)
- Suporta múltiplos formatos de data através de máscaras de formato customizáveis
- Converte datas válidas para o formato Lillian (número de dias desde 01/01/0001), armazenado como inteiro binário de 9 dígitos com sinal
- Retorna mensagens de diagnóstico estruturadas com código de severidade e número de mensagem

Validação e Tratamento de Erros:
O componente implementa validação abrangente através de códigos de feedback específicos:
1. FC-INVALID-DATE (X'0000000000000000'): Data é válida - nenhum erro detectado
2. FC-INSUFFICIENT-DATA (X'000309CB59C3C5C5'): Dados insuficientes fornecidos para validação
3. FC-BAD-DATE-VALUE (X'000309CC59C3C5C5'): Valor de data inválido (ex: dia 32, mês 13)
4. FC-INVALID-ERA (X'000309CD59C3C5C5'): Era inválida na data fornecida
5. FC-UNSUPP-RANGE (X'000309D159C3C5C5'): Data fora do intervalo suportado
6. FC-INVALID-MONTH (X'000309D559C3C5C5'): Mês inválido (fora do intervalo 01-12)
7. FC-BAD-PIC-STRING (X'000309D659C3C5C5'): Máscara de formato (PIC string) inválida ou malformada
8. FC-NON-NUMERIC-DATA (X'000309D859C3C5C5'): Dados não numéricos encontrados em campos que devem ser numéricos
9. FC-YEAR-IN-ERA-ZERO (X'000309D959C3C5C5'): Ano dentro da era é zero, o que é inválido
10. Qualquer outro código de feedback: Data é inválida (tratamento genérico)

Estrutura de Entrada:
- LS-DATE: String de até 10 caracteres contendo a data a ser validada (ex: '2024-01-15', '01/15/2024')
- LS-DATE-FORMAT: String de até 10 caracteres contendo a máscara de formato (ex: 'YYYY-MM-DD', 'MM/DD/YYYY')

Estrutura de Saída:
- OUTPUT-LILLIAN: Inteiro binário de 9 dígitos com sinal representando a data em formato Lillian
- LS-RESULT: String de 80 caracteres contendo mensagem estruturada com:
  * Código de severidade (4 caracteres numéricos)
  * Número de mensagem (4 caracteres numéricos)
  * Descrição do resultado (15 caracteres): 'Date is valid', 'Insufficient', 'Datevalue error', 'Invalid Era', 'Unsupp. Range', 'Invalid month', 'Bad Pic String', 'Nonnumeric data', 'YearInEra is 0', ou 'Date is invalid'
  * Data testada (10 caracteres)
  * Máscara utilizada (10 caracteres)
- RETURN-CODE: Código de retorno numérico igual ao código de severidade do feedback

Dependências:
- Chamada à API CEEDAYS do sistema operacional mainframe (z/OS)
- Estrutura de feedback code padrão do mainframe para tratamento de erros
- Suporte a variáveis de comprimento variável (OCCURS DEPENDING ON)

Exemplos de Processamento:
1. Entrada: LS-DATE='2024-01-15', LS-DATE-FORMAT='YYYY-MM-DD'
   - Resultado esperado: OUTPUT-LILLIAN=738,910 (aproximadamente), WS-RESULT='Date is valid', RETURN-CODE=0

2. Entrada: LS-DATE='2024-13-01', LS-DATE-FORMAT='YYYY-MM-DD'
   - Resultado esperado: WS-RESULT='Invalid month', RETURN-CODE=código de severidade de erro

3. Entrada: LS-DATE='ABC-01-15', LS-DATE-FORMAT='YYYY-MM-DD'
   - Resultado esperado: WS-RESULT='Nonnumeric data', RETURN-CODE=código de severidade de erro

Casos Extremos Tratados:
- Datas em anos bissextos (29 de fevereiro)
- Datas históricas (antes de 1900)
- Datas futuras (além de 2099)
- Strings vazias ou com espaços em branco
- Formatos de data não reconhecidos
- Comprimentos de string inconsistentes com o conteúdo
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CSUTLDTC" class="badge">CSUTLDTC</a>
</div>
 

### Compilação e Pré-processamento de Programa COBOL com Extensões CICS

Esta subtarefa é responsável pela compilação do programa COBOL (IMSMQPGM) utilizando o pré-processador CICS (DFHECP1$) com parâmetros específicos para integração com CICS, DLI (Data Language Interface) e COBOL3. O pré-processador traduz comandos CICS embutidos no código-fonte COBOL em chamadas de sistema compatíveis com o ambiente CICS. A entrada é obtida do dataset AWS.M2.COBOL.SRC(IMSMQPGM) e o resultado pré-processado é armazenado em um dataset temporário (&&SYSCIN) com tamanho de bloco de 400 bytes. O processo valida a sintaxe CICS e gera relatórios de diagnóstico em SYSPRINT. Caso o pré-processador encontre erros de sintaxe ou comandos CICS inválidos, a compilação é interrompida com código de retorno diferente de zero. A condição COND=(4,LT) garante que etapas subsequentes sejam executadas apenas se o código de retorno for menor que 4, indicando sucesso ou avisos não-críticos.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Compilação COBOL com Otimizações e Geração de Objeto

Esta subtarefa executa a compilação COBOL propriamente dita utilizando o compilador IGYCRCTL (IBM COBOL Compiler) com parâmetros otimizados: NODYNAM (sem carregamento dinâmico de módulos), OBJECT (gera código objeto), RENT (código reentrante para ambientes multitarefa), APOST (aceita apóstrofos em strings), MAP (gera mapa de dados) e XREF (gera referência cruzada de símbolos). O compilador processa o dataset pré-processado (&&SYSCIN) e gera código objeto em &&LOADSET com tamanho de bloco de 3200 bytes. Utiliza múltiplos datasets de trabalho temporários (SYSUT1 a SYSUT15) alocados em VIO (Virtual I/O) para operações rápidas e em SYSDA para operações de maior volume. A biblioteca SYSLIB inclui: CEE.SCEESAMP (amostras do runtime C/C++), CICS.SDFHCOB (copybooks CICS), MQ.SCSQCOBC (copybooks MQ) e AWS.M2.COBCOPY (copybooks customizados). O compilador valida tipos de dados, estruturas de registro, e referências a copybooks. Erros de compilação resultam em código de retorno maior ou igual a 4, interrompendo etapas posteriores. A alocação de espaço em disco (TRK,(3,3)) garante espaço suficiente para código objeto intermediário.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Preparação de Ligação para Integração CICS

Esta subtarefa prepara o arquivo de ligação (linkage editor input) que inclui a entrada do programa (ENTRY IMSMQPGM) e a definição de nome do módulo (NAME IMSMQPGM(R), onde R indica código reentrante). O arquivo é gerado pelo utilitário IEBGENER e armazenado em &&COPYIMS com tamanho de registro lógico (LRECL) de 80 bytes e tamanho de bloco de 400 bytes. Este arquivo define como o linkage editor deve processar o módulo objeto, especificando o ponto de entrada e as características de reentrância necessárias para execução em ambiente CICS multitarefa. A validação garante que o nome do programa (IMSMQPGM) corresponda ao nome definido no código-fonte COBOL compilado.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Preparação de Ligação para Integração CICS com Stubs

Esta subtarefa prepara o arquivo de ligação que inclui o stub de ligação CICS (DFHELII), necessário para que o programa compilado possa fazer chamadas aos serviços CICS em tempo de execução. O arquivo é gerado pelo utilitário IEBGENER e armazenado em &&COPYLINK com LRECL de 80 bytes e tamanho de bloco de 400 bytes. O stub DFHELII fornece as interfaces de baixo nível para comunicação entre o programa COBOL e o kernel CICS, permitindo que comandos CICS pré-processados sejam executados corretamente. A validação garante que a biblioteca CICS.SDFHLOAD contenha o stub necessário.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Preparação de Ligação para Integração MQ com Stubs

Esta subtarefa prepara o arquivo de ligação que inclui o stub de ligação MQ (CSQCSTUB), necessário para que o programa compilado possa fazer chamadas aos serviços IBM MQ em tempo de execução. O arquivo é gerado pelo utilitário IEBGENER e armazenado em &&COPYMQ com LRECL de 80 bytes e tamanho de bloco de 400 bytes. O stub CSQCSTUB fornece as interfaces de baixo nível para comunicação entre o programa COBOL e o subsistema MQ, permitindo que operações de fila de mensagens (como PUT e GET) sejam executadas corretamente. A validação garante que a biblioteca MQ.SCSQLOAD contenha o stub necessário e que o programa tenha sido compilado com as copybooks MQ apropriadas.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Ligação de Módulos e Geração de Executável

Esta subtarefa executa o linkage editor (IEWL) para combinar o código objeto compilado (&&LOADSET), os stubs CICS (&&COPYLINK) e MQ (&&COPYMQ), e as definições de entrada (&&COPYIMS) em um módulo executável único (IMSMQPGM) armazenado em AWS.M2.CICSLOAD. O linkage editor resolve referências externas entre módulos, valida endereços de memória, e gera um mapa de ligação (LIST) e referência cruzada (XREF) em SYSPRINT. As bibliotecas de sistema incluem: MQ.SCSQLOAD (bibliotecas MQ), SYS1.LINKLIB (bibliotecas do sistema operacional), CEE.SCEELKED (runtime C/C++), CICS.SDFHLOAD (bibliotecas CICS) e IMS.SDFSRESL (bibliotecas IMS). O parâmetro PARM='LIST,XREF' gera relatórios detalhados de ligação. A condição COND=(4,LT) garante que a ligação ocorra apenas se a compilação COBOL foi bem-sucedida. O espaço alocado em VIO (TRK,(10,10)) é suficiente para tabelas de símbolos e mapas de ligação. Erros de ligação (como símbolos não resolvidos ou conflitos de endereço) resultam em código de retorno maior ou igual a 4, indicando falha na geração do executável. O módulo resultante é marcado como DISP=SHR, permitindo compartilhamento por múltiplos processos CICS.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 

### Orquestração de Processo de Compilação Multi-Etapa

Esta subtarefa coordena todo o processo de compilação em múltiplas etapas (TRN, COBOL, COPYIMS, COPYLINK, COPYMQ, LKED), garantindo que cada etapa seja executada sequencialmente e que falhas em etapas anteriores impeçam a execução de etapas posteriores. Define variáveis globais de qualificação de dataset (HLQ=AWS.M2, CICSHLQ=CICSTS, IMSHLQ=IMS, MQHLQ=MQ) que são utilizadas em todas as etapas para localizar bibliotecas de sistema e de aplicação. Implementa tratamento de erros através de condições COND=(4,LT), garantindo que: (1) se o pré-processador CICS falhar, a compilação COBOL não é executada; (2) se a compilação COBOL falhar, o linkage editor não é executado; (3) se qualquer etapa falhar, o programa não é instalado em produção. Aloca recursos de disco (SYSDA e VIO) de forma eficiente, liberando datasets temporários após cada etapa através de DISP=(OLD,DELETE). Gera relatórios de diagnóstico em SYSPRINT para cada etapa, facilitando identificação de problemas. A classe de job (CLASS=A) e notificação (NOTIFY=&SYSUID) garantem que o usuário seja informado do resultado da compilação.
 

#### Referências
<div class="badges">
  <a href="/BATCH/IMSMQCMP" class="badge">IMSMQCMP</a>
</div>
 
 
 