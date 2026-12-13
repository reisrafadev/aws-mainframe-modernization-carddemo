# Tratamento de Falhas Críticas em Processamento em Lote com Encerramento Controlado

## História de Usuário
Como um operador de sistema de processamento em lote de cartões, eu quero que o programa detecte falhas críticas e execute um encerramento controlado com mensagens de diagnóstico detalhadas, para que o sistema operacional capture o estado da aplicação e permita análise de problemas sem deixar dados inconsistentes.


## Critérios de Aceitação

1. DADO que o programa está processando operações DLI QUANDO uma operação DLI retorna um status de erro crítico (diferente de '  ' para sucesso ou 'GB'/'GE' para EOF) ENTÃO o programa exibe mensagem de diagnóstico incluindo tipo de operação, DIBSTAT e contexto (PA-ACCT-ID, contadores)

2. DADO que ocorre erro ao abrir arquivo XREFFILE QUANDO a operação de abertura retorna status diferente de '00' ENTÃO o programa exibe mensagem 'ABENDING PROGRAM' e executa encerramento anormal com ABCODE=999 e TIMING=0

3. DADO que ocorre erro ao fechar arquivo XREFFILE QUANDO a operação de fechamento falha ENTÃO o programa executa rotina 9999-ABEND-PROGRAM chamando CEE3ABD com parâmetros ABCODE=999 e TIMING=0

4. DADO que ocorre erro de leitura de arquivo QUANDO o status de leitura é diferente de '00' e '10' (EOF) ENTÃO o programa registra o erro e aciona encerramento anormal imediato

5. DADO que uma operação crítica de arquivo falha QUANDO o programa verifica APPL-RESULT após a operação ENTÃO executa procedimento 9910-DISPLAY-IO-STATUS que formata e exibe o status em formato legível

6. DADO que o status de arquivo é não-numérico ou começa com '9' QUANDO o programa formata a mensagem de erro ENTÃO converte o segundo byte para formato numérico de 4 dígitos

7. DADO que o status de arquivo é numérico normal QUANDO o programa formata a mensagem de erro ENTÃO exibe os dois dígitos do status no formato 'NNNN'

8. DADO que ocorrem condições de retry (DIBSTAT='BA', 'FH' ou 'TE') QUANDO o programa identifica essas condições ENTÃO registra como RETRY-CONDITION mas não implementa retry automático, deixando para JCL ou scheduler

9. DADO que o processamento é concluído com sucesso QUANDO todas as operações completam sem erros críticos ENTÃO exibe contadores 'TRANSACTIONS PROCESSED: [WS-TRANSACTION-COUNT]' e 'TRANSACTIONS REJECTED: [WS-REJECT-COUNT]'

10. DADO que WS-REJECT-COUNT > 0 ao final do processamento QUANDO o programa conclui com avisos ENTÃO define RETURN-CODE=4 para indicar conclusão com avisos

11. DADO que WS-REJECT-COUNT = 0 ao final do processamento QUANDO o programa conclui com sucesso ENTÃO retorna com RETURN-CODE padrão (0)

12. DADO que um erro crítico ocorre QUANDO a rotina 9999-ABEND-PROGRAM é executada ENTÃO o programa encerra imediatamente retornando controle ao sistema operacional com código de erro 999

13. DADO que APPL-RESULT é verificado após operação crítica QUANDO o valor não é APPL-AOK (0) ENTÃO o programa executa 9910-DISPLAY-IO-STATUS para diagnóstico

14. DADO que variáveis ABCODE e TIMING estão definidas QUANDO a rotina CEE3ABD é chamada ENTÃO ambas devem estar no formato BINARY para processamento correto

15. DADO que a biblioteca CEE3ABD está disponível no ambiente COBOL QUANDO o programa executa encerramento anormal ENTÃO a chamada à rotina CEE3ABD é bem-sucedida
 
 


## Cenários de Teste

1. Verificar que quando arquivo XREFFILE não pode ser aberto, o programa exibe 'ABENDING PROGRAM' e executa CEE3ABD com ABCODE=999 e TIMING=0

2. Confirmar que quando arquivo XREFFILE não pode ser fechado, o programa aciona encerramento anormal imediato

3. Validar que quando erro de leitura diferente de EOF ocorre, o programa registra o erro e encerra com ABCODE=999

4. Verificar que DIBSTAT='BA' (DATABASE UNAVAILABLE) é identificado como erro crítico e exibe mensagem de diagnóstico apropriada

5. Confirmar que DIBSTAT='II' (DUPLICATE SEGMENT FOUND) é tratado como erro crítico com mensagem de contexto

6. Validar que DIBSTAT='GP' (WRONG PARENTAGE) é identificado e registrado com informações de hierarquia incorreta

7. Verificar que DIBSTAT='TC' (PSB SCHEDULED MORE THAN ONCE) é tratado como erro crítico

8. Confirmar que DIBSTAT='TE' (COULD NOT SCHEDULE PSB) é identificado como RETRY-CONDITION mas não implementa retry automático

9. Validar que status 'BA', 'FH', 'TE' são marcados como RETRY-CONDITION para tratamento por JCL/scheduler

10. Verificar que procedimento 9910-DISPLAY-IO-STATUS formata corretamente status não-numéricos começando com '9'

11. Confirmar que procedimento 9910-DISPLAY-IO-STATUS formata corretamente status numéricos normais como 'NNNN'

12. Validar que contadores 'TRANSACTIONS PROCESSED' e 'TRANSACTIONS REJECTED' são exibidos ao final do processamento bem-sucedido

13. Verificar que RETURN-CODE=4 é definido quando WS-REJECT-COUNT > 0 ao final do processamento

14. Confirmar que RETURN-CODE=0 é retornado quando WS-REJECT-COUNT = 0 e processamento é bem-sucedido

15. Validar que APPL-RESULT=0 (APPL-AOK) indica sucesso e não aciona 9910-DISPLAY-IO-STATUS

16. Verificar que APPL-RESULT=8 (erro inicial) aciona procedimento de diagnóstico

17. Confirmar que APPL-RESULT=12 (erro de I/O) aciona procedimento de diagnóstico

18. Validar que APPL-RESULT=16 (EOF) é tratado como condição normal, não como erro

19. Verificar que mensagem 'ABENDING PROGRAM' é exibida antes de chamar CEE3ABD

20. Confirmar que TIMING=0 garante encerramento imediato sem espera

21. Validar que ABCODE=999 é identificado como código customizado do programa CardDemo

22. Verificar que operação AUTH SUMMARY READ com erro exibe tipo de operação na mensagem de diagnóstico

23. Confirmar que operação AUTH DETAIL READ com erro exibe tipo de operação na mensagem de diagnóstico

24. Validar que operação AUTH DETAIL DELETE com erro exibe tipo de operação na mensagem de diagnóstico

25. Verificar que operação AUTH SUMMARY DELETE com erro exibe tipo de operação na mensagem de diagnóstico

26. Confirmar que operação CHKP com erro exibe tipo de operação na mensagem de diagnóstico

27. Validar que PA-ACCT-ID é incluído no contexto de diagnóstico quando disponível

28. Verificar que contadores de registros processados são incluídos no contexto de diagnóstico

29. Confirmar que sistema operacional recebe RETURN-CODE 16 quando programa executa GOBACK após erro crítico

30. Validar que encerramento anormal não permite continuação do programa com dados inconsistentes

31. Verificar que estado do programa é capturável pelo sistema operacional para análise pós-abend
 
 

 


## Subtarefas

### Encerramento Anormal de Programa

Rotina 9999-ABEND-PROGRAM executa encerramento anormal (ABEND) do programa quando erros críticos ocorrem. A rotina chama a função CEE3ABD (COBOL Exception Handling) com dois parâmetros: ABCODE (código de encerramento) definido como 999 e TIMING (tempo de espera) definido como 0. O código 999 é um código de usuário que identifica encerramento anormal específico do programa CardDemo. TIMING = 0 indica encerramento imediato sem espera. Antes de chamar CEE3ABD, a rotina exibe mensagem 'ABENDING PROGRAM' para registrar o evento. O ABEND é acionado quando: (1) arquivo XREFFILE não pode ser aberto, (2) arquivo XREFFILE não pode ser fechado, (3) erro de leitura diferente de EOF ocorre. Regra de negócio: encerramento anormal garante que o programa não continue com dados inconsistentes e permite que o sistema operacional capture o estado para análise. Dependências: biblioteca CEE3ABD deve estar disponível no ambiente COBOL; variáveis ABCODE e TIMING devem estar definidas como BINARY.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>
</div>
 

### Tratamento de Erros e Abend

Esta subtarefa implementa o mecanismo de tratamento de erros críticos que resulta em encerramento controlado do programa. Quando qualquer operação DLI retorna um status diferente do esperado (não '  ' para sucesso, não 'GB'/'GE' para fim de dados), o programa exibe mensagens de diagnóstico detalhadas incluindo: tipo de operação que falhou (AUTH SUMMARY READ, AUTH DETAIL READ, AUTH DETAIL DELETE, AUTH SUMMARY DELETE, CHKP), status de erro DIBSTAT, e contexto adicional como PA-ACCT-ID ou contadores de registros processados. Exemplos de erros tratados: DIBSTAT = 'BA' (DATABASE UNAVAILABLE) indica banco de dados indisponível; DIBSTAT = 'II' (DUPLICATE SEGMENT FOUND) indica duplicação de dados; DIBSTAT = 'GP' (WRONG PARENTAGE) indica hierarquia incorreta; DIBSTAT = 'TC' (PSB SCHEDULED MORE THAN ONCE) indica agendamento duplicado de PSB; DIBSTAT = 'TE' (COULD NOT SCHEDULE PSB) indica falha no agendamento. O programa executa PERFORM 9999-ABEND que define RETURN-CODE = 16 e executa GOBACK, sinalizando falha ao sistema operacional. Tratamento de condições de retry: status 'BA', 'FH', 'TE' são identificados como RETRY-CONDITION mas o programa não implementa retry automático, deixando isso para o JCL ou scheduler. Dependências: todas as operações DLI devem retornar DIBSTAT válido, sistema operacional deve interpretar RETURN-CODE 16 como falha.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBPAUP0C" class="badge">CBPAUP0C</a>
</div>
 

### Tratamento de Erros e Abortamento de Programa

Esta subtarefa implementa mecanismo robusto de tratamento de erros e abortamento controlado. O programa utiliza variável APPL-RESULT (9 dígitos binários com sinal) para rastrear status de operações, com valores: 0 (sucesso - APPL-AOK), 8 (erro inicial), 12 (erro de I/O), 16 (EOF - APPL-EOF). Após cada operação crítica de arquivo, o programa verifica o status e define APPL-RESULT apropriadamente. Se APPL-AOK não for verdadeiro, executa procedimento 9910-DISPLAY-IO-STATUS que formata e exibe o status de arquivo em formato legível. Para status não-numéricos ou começando com '9', converte o segundo byte para formato numérico de 4 dígitos. Para status numéricos normais, exibe como 'NNNN' com os dois dígitos do status. Se um erro crítico ocorrer, o programa chama 9999-ABEND-PROGRAM que: (1) Exibe mensagem 'ABENDING PROGRAM'. (2) Define TIMING = 0 e ABCODE = 999. (3) Chama rotina CEE3ABD (abortamento COBOL) com esses parâmetros. Ao final do processamento bem-sucedido, exibe contadores: 'TRANSACTIONS PROCESSED: [WS-TRANSACTION-COUNT]' e 'TRANSACTIONS REJECTED: [WS-REJECT-COUNT]'. Se WS-REJECT-COUNT > 0, define RETURN-CODE = 4 para indicar conclusão com avisos. Caso contrário, retorna com RETURN-CODE padrão (0).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Tratamento de Falhas Críticas e Abend

Esta subtarefa implementa o tratamento de falhas críticas que resultam em abend (abnormal end) do programa. A rotina 9999-ABEND-PROGRAM exibe 'ABENDING PROGRAM', move 0 para TIMING (tempo de espera em segundos), move 999 para ABCODE (código de abend), e chama a rotina de sistema CEE3ABD (COBOL Exception Handling) com ABCODE e TIMING como parâmetros. O código de abend 999 é um código customizado que indica falha crítica do programa CardDemo. Esta rotina é chamada quando: (1) erro ao abrir arquivo (status diferente de '00'), (2) erro ao ler arquivo (status diferente de '00' e '10'), (3) erro ao escrever arquivo (status diferente de '00'), (4) chave não encontrada em consulta de arquivo indexado (INVALID KEY). O abend encerra imediatamente o programa e retorna controle ao sistema operacional com código de erro 999. Dependências: rotina CEE3ABD deve estar disponível no sistema; ABCODE e TIMING devem estar definidos como BINARY.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 
 
 