# Diagnóstico e Tratamento Centralizado de Erros de Operações de Arquivo

## História de Usuário
Como um operador de sistema de gestão de dados de referência cruzada de cartões, eu quero diagnosticar e tratar erros de operações de arquivo de forma centralizada e padronizada, para que todos os problemas de I/O sejam identificados, registrados e tratados consistentemente, prevenindo corrupção de dados e facilitando a análise de falhas.


## Critérios de Aceitação

1. DADO que uma operação de arquivo é solicitada QUANDO o programa recebe um identificador de arquivo válido (LK-M03B-DD) e uma operação (OPEN/READ/READ-K/CLOSE) ENTÃO o programa roteia a operação para o processador apropriado (1000-TRNXFILE-PROC, 2000-XREFFILE-PROC, 3000-CUSTFILE-PROC ou 4000-ACCTFILE-PROC)

2. DADO que uma operação de arquivo retorna um status QUANDO o status é numérico e diferente de '9' na primeira posição ENTÃO o programa formata o status como '00NN' onde NN é o código de 2 dígitos (exemplo: '0010' para EOF, '0004' para registro não encontrado) e exibe 'FILE STATUS IS: 00NN'

3. DADO que uma operação de arquivo retorna um status QUANDO o status é não-numérico OU a primeira posição é '9' ENTÃO o programa converte a primeira posição para IO-STATUS-04(1:1), converte a segunda posição para valor binário de 4 dígitos em IO-STATUS-0403 e exibe 'FILE STATUS IS: NNNN' (exemplo: '0092' para arquivo não aberto)

4. DADO que um identificador de arquivo inválido é fornecido QUANDO o programa recebe um LK-M03B-DD que não corresponde a nenhum arquivo conhecido ENTÃO o programa executa GOBACK sem processar a operação

5. DADO que uma operação de arquivo é executada QUANDO o status retornado é capturado do arquivo específico (TRNXFILE-STATUS, XREFFILE-STATUS, CUSTFILE-STATUS ou ACCTFILE-STATUS) ENTÃO o programa move o status para LK-M03B-RC antes de retornar ao chamador

6. DADO que seis arquivos precisam ser abertos no início do processamento QUANDO o programa inicia ENTÃO abre sequencialmente: DALYTRAN-FILE (INPUT/sequencial), TRANSACT-FILE (OUTPUT/aleatório), XREF-FILE (INPUT/aleatório), DALYREJS-FILE (OUTPUT/sequencial), ACCOUNT-FILE (I-O/aleatório) e TCATBAL-FILE (I-O/aleatório), verificando status '00' para cada um

7. DADO que um arquivo falha ao abrir QUANDO o status de abertura não é '00' ENTÃO o programa exibe mensagem específica do arquivo e aborta chamando 9999-ABEND-PROGRAM

8. DADO que o processamento foi concluído QUANDO o programa finaliza ENTÃO fecha todos os seis arquivos na ordem inversa de abertura, verificando status '00' para cada fechamento

9. DADO que um fechamento de arquivo falha QUANDO o status de fechamento não é '00' ENTÃO o programa exibe mensagem de erro e aborta chamando 9999-ABEND-PROGRAM

10. DADO que um erro crítico de I/O é detectado QUANDO o status é diferente de '00' e não é EOF ('10') ENTÃO o programa chama a rotina Z-ABEND-PROGRAM que invoca CEE3ABD com código de abend 999 e timing 0, encerrando o programa imediatamente

11. DADO que IO-STATUS contém um código de erro QUANDO a rotina 9910-DISPLAY-IO-STATUS é chamada ENTÃO a rotina valida se IO-STATUS é numérico e diferencia entre erros de sistema (IO-STAT1 = '9') e erros normais

12. DADO que variáveis de status estão definidas em WORKING-STORAGE QUANDO a rotina de diagnóstico é executada ENTÃO utiliza IO-STATUS, IO-STATUS-04, TWO-BYTES-BINARY e TWO-BYTES-ALPHA para conversão e exibição de status

13. DADO que códigos de status padrão COBOL são retornados QUANDO operações de arquivo são executadas ENTÃO o programa reconhece e trata: '00' (sucesso), '10' (fim de arquivo), '04' (registro não encontrado), '23' (chave não encontrada), '92' (arquivo não aberto), '93' (arquivo não fechado) e '12' (erro de I/O)
 
 


## Cenários de Teste

1. Verificar que o programa roteia corretamente para 1000-TRNXFILE-PROC quando LK-M03B-DD = 'TRNXFILE' e executa a operação solicitada em LK-M03B-OPER

2. Verificar que o programa roteia corretamente para 2000-XREFFILE-PROC quando LK-M03B-DD = 'XREFFILE' e executa a operação solicitada

3. Verificar que o programa roteia corretamente para 3000-CUSTFILE-PROC quando LK-M03B-DD = 'CUSTFILE' e executa a operação solicitada

4. Verificar que o programa roteia corretamente para 4000-ACCTFILE-PROC quando LK-M03B-DD = 'ACCTFILE' e executa a operação solicitada

5. Confirmar que quando IO-STATUS = '00' (sucesso), o programa exibe 'FILE STATUS IS: 0000' e continua o processamento

6. Confirmar que quando IO-STATUS = '10' (EOF), o programa exibe 'FILE STATUS IS: 0010' e trata como condição normal

7. Confirmar que quando IO-STATUS = '04' (registro não encontrado), o programa exibe 'FILE STATUS IS: 0004' e registra o erro

8. Confirmar que quando IO-STATUS = '23' (chave não encontrada), o programa exibe 'FILE STATUS IS: 0023' e trata como erro de validação

9. Confirmar que quando IO-STATUS = '92' (arquivo não aberto), o programa converte para '0092' e exibe 'FILE STATUS IS: 0092'

10. Confirmar que quando IO-STATUS = '93' (arquivo não fechado), o programa converte para '0093' e exibe 'FILE STATUS IS: 0093'

11. Confirmar que quando IO-STATUS = '12' (erro de I/O), o programa exibe 'FILE STATUS IS: 0012' e aborta com código 999

12. Validar que quando IO-STAT1 = '9' (erro de sistema), o programa executa conversão especial movendo IO-STAT1 para posição 1 de IO-STATUS-04

13. Validar que quando IO-STAT2 é um caractere não-numérico, o programa converte para valor binário de 4 dígitos em IO-STATUS-0403

14. Validar que quando LK-M03B-DD contém um identificador inválido, o programa executa GOBACK sem processar

15. Validar que o programa abre DALYTRAN-FILE em modo INPUT com acesso sequencial e verifica status '00'

16. Validar que o programa abre TRANSACT-FILE em modo OUTPUT com acesso aleatório e verifica status '00'

17. Validar que o programa abre XREF-FILE em modo INPUT com acesso aleatório e verifica status '00'

18. Validar que o programa abre DALYREJS-FILE em modo OUTPUT com acesso sequencial e verifica status '00'

19. Validar que o programa abre ACCOUNT-FILE em modo I-O com acesso aleatório e verifica status '00'

20. Validar que o programa abre TCATBAL-FILE em modo I-O com acesso aleatório e verifica status '00'

21. Validar que quando a abertura de DALYTRAN-FILE falha, o programa exibe mensagem específica e aborta

22. Validar que quando a abertura de TRANSACT-FILE falha, o programa exibe mensagem específica e aborta

23. Validar que quando a abertura de XREF-FILE falha, o programa exibe mensagem específica e aborta

24. Validar que quando a abertura de DALYREJS-FILE falha, o programa exibe mensagem específica e aborta

25. Validar que quando a abertura de ACCOUNT-FILE falha, o programa exibe mensagem específica e aborta

26. Validar que quando a abertura de TCATBAL-FILE falha, o programa exibe mensagem específica e aborta

27. Validar que o programa fecha TCATBAL-FILE primeiro, depois ACCOUNT-FILE, DALYREJS-FILE, XREF-FILE, TRANSACT-FILE e DALYTRAN-FILE por último

28. Validar que quando o fechamento de qualquer arquivo falha, o programa exibe mensagem de erro e aborta

29. Validar que quando um erro crítico é detectado (status ≠ '00' e ≠ '10'), o programa chama Z-ABEND-PROGRAM com código 999

30. Validar que a rotina 9910-DISPLAY-IO-STATUS verifica se IO-STATUS é numérico antes de processar

31. Validar que a rotina 9910-DISPLAY-IO-STATUS diferencia entre erros de sistema (IO-STAT1 = '9') e erros normais

32. Validar que o programa move o status capturado para LK-M03B-RC antes de retornar ao chamador

33. Validar que o programa utiliza variáveis IO-STATUS, IO-STATUS-04, TWO-BYTES-BINARY e TWO-BYTES-ALPHA definidas em WORKING-STORAGE

34. Validar que quando IO-STATUS é não-numérico, o programa executa conversão especial com formatação '9NNN'

35. Validar que quando IO-STATUS é numérico normal, o programa formata como '00NN' com o código original nas posições 3-4

36. Validar que o programa reconhece e trata corretamente todos os códigos de status padrão COBOL: '00', '10', '04', '23', '92', '93' e '12'

37. Validar que mensagens de diagnóstico seguem o formato 'FILE STATUS IS: NNNN' onde NNNN é o código convertido

38. Validar que o programa não causa corrupção de dados quando erros de I/O ocorrem

39. Validar que todos os problemas de I/O são registrados para análise posterior
 
 

 


## Subtarefas

### Conversão e Exibição de Status de Arquivo

Rotina 9910-DISPLAY-IO-STATUS converte códigos de status VSAM em formato legível para diagnóstico. O status de arquivo é composto por dois caracteres (IO-STAT1 e IO-STAT2). Se IO-STATUS não for numérico OU IO-STAT1 = '9' (indicando erro de sistema), a rotina executa conversão especial: move IO-STAT1 para posição 1 de IO-STATUS-04, converte IO-STAT2 (caractere) para valor binário de 4 dígitos em IO-STATUS-0403. Exemplo: status '92' (arquivo não aberto) é exibido como '0092'. Para status numéricos normais, a rotina move '0000' para IO-STATUS-04 e sobrescreve as posições 3-4 com o status original. Exemplo: status '10' (EOF) é exibido como '0010'. A exibição segue formato 'FILE STATUS IS: NNNN' onde NNNN é o código convertido. Códigos de status comuns: '00' = sucesso, '10' = fim de arquivo, '04' = registro não encontrado, '92' = arquivo não aberto, '93' = arquivo não fechado. Validações: verifica se IO-STATUS é numérico; diferencia entre erros de sistema (IO-STAT1 = '9') e erros normais. Dependências: variáveis IO-STATUS, IO-STATUS-04, TWO-BYTES-BINARY, TWO-BYTES-ALPHA devem estar definidas em WORKING-STORAGE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>
</div>
 

### Roteamento de Operações de Arquivo e Tratamento de Status

Implementa o mecanismo central de roteamento que direciona operações de arquivo para o processador apropriado baseado no identificador de arquivo (LK-M03B-DD) e executa tratamento de status de erro. O programa utiliza estrutura EVALUATE para rotear para um dos quatro processadores: 'TRNXFILE' → 1000-TRNXFILE-PROC, 'XREFFILE' → 2000-XREFFILE-PROC, 'CUSTFILE' → 3000-CUSTFILE-PROC, 'ACCTFILE' → 4000-ACCTFILE-PROC. Cada processador executa a operação solicitada (OPEN/READ/READ-K/CLOSE) conforme indicado em LK-M03B-OPER e retorna o status da operação em LK-M03B-RC. Validação: se LK-M03B-DD não corresponder a nenhum arquivo conhecido, o programa executa GOBACK sem processar. Tratamento de status: cada processador captura o status de arquivo específico (TRNXFILE-STATUS, XREFFILE-STATUS, CUSTFILE-STATUS, ACCTFILE-STATUS) e o move para LK-M03B-RC antes de retornar ao chamador. Códigos de status padrão COBOL: '00' = sucesso, '10' = fim de arquivo, '23' = chave não encontrada, outros valores indicam erros específicos de I/O. Dependência: programa chamador deve fornecer valores válidos em LK-M03B-DD, LK-M03B-OPER, LK-M03B-KEY, e LK-M03B-KEY-LN; o programa retorna controle via GOBACK após cada operação.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>
</div>
 

### Tratamento e Diagnóstico de Erros de Operações de Arquivo

Esta subtarefa implementa um mecanismo robusto de tratamento e diagnóstico de erros para todas as operações de arquivo. O programa utiliza códigos de status de arquivo COBOL de 2 caracteres (IO-STATUS) que são decompostos em dois componentes: IO-STAT1 (primeiro caractere) e IO-STAT2 (segundo caractere). Para status numéricos normais (IO-STAT1 não é '9'), o programa formata a saída como '00NN' onde NN é o código de status de 2 dígitos (exemplo: '0010' para EOF, '0004' para registro não encontrado). Para status não-numéricos ou quando IO-STAT1 é '9', o programa converte o segundo caractere para um valor binário de 2 bytes e depois para um número de 3 dígitos, formatando como 'NNNN' (exemplo: '9999' para erro crítico). Cada operação de arquivo (abertura, leitura, fechamento) valida seu status e exibe mensagens descritivas. Se um erro crítico for detectado (status diferente de '00' e não EOF), o programa chama a rotina Z-ABEND-PROGRAM que invoca a função CEE3ABD do COBOL com código de abend 999 e timing 0, encerrando o programa imediatamente. Esta abordagem garante que erros de I/O não causem corrupção de dados e que todos os problemas sejam registrados para análise.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 

### Gerenciamento de Abertura e Fechamento de Arquivos

Esta subtarefa gerencia o ciclo de vida de seis arquivos utilizados pelo programa. Abertura: (1) DALYTRAN-FILE - abre em modo INPUT com acesso sequencial para leitura de transações diárias. (2) TRANSACT-FILE - abre em modo OUTPUT com acesso aleatório para escrita de transações lançadas. (3) XREF-FILE - abre em modo INPUT com acesso aleatório para validação de cartões. (4) DALYREJS-FILE - abre em modo OUTPUT com acesso sequencial para escrita de rejeições. (5) ACCOUNT-FILE - abre em modo I-O (entrada/saída) com acesso aleatório para leitura e atualização de contas. (6) TCATBAL-FILE - abre em modo I-O com acesso aleatório para leitura e atualização de saldos por categoria. Cada abertura verifica se o status de arquivo é '00' (sucesso). Se falhar, exibe mensagem específica do arquivo e aborta o programa chamando 9999-ABEND-PROGRAM. Fechamento: Realiza fechamento de todos os seis arquivos na ordem inversa de abertura, verificando status '00' para cada um. Se qualquer fechamento falhar, exibe mensagem de erro e aborta. Esta estrutura garante que todos os arquivos sejam adequadamente abertos antes do processamento e fechados após, mesmo em caso de erro, prevenindo corrupção de dados e vazamento de recursos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN02C" class="badge">CBTRN02C</a>
</div>
 

### Tratamento de Erros de Operações de Arquivo

Esta subtarefa implementa o tratamento centralizado de erros de operações de arquivo. O programa utiliza a rotina 9910-DISPLAY-IO-STATUS para diagnosticar e exibir erros. A rotina verifica se IO-STATUS é numérico ou se IO-STAT1 = '9' (indicando erro não-numérico). Se não-numérico, converte IO-STAT1 para IO-STATUS-04(1:1), converte IO-STAT2 para TWO-BYTES-BINARY e depois para IO-STATUS-0403, exibindo 'FILE STATUS IS: NNNN' com o código convertido. Se numérico, move '0000' para IO-STATUS-04 e copia IO-STATUS para IO-STATUS-04(3:2), exibindo 'FILE STATUS IS: NNNN' com o código. Códigos de status comuns: '00' = sucesso, '10' = fim de arquivo, '23' = chave não encontrada (INVALID KEY), '12' = erro de I/O. Exemplo: status '23' é exibido como 'FILE STATUS IS: 0023'. Esta rotina é chamada sempre que um erro de arquivo é detectado, fornecendo diagnóstico detalhado. Dependências: IO-STATUS deve estar definido com o código de erro do arquivo.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN03C" class="badge">CBTRN03C</a>
</div>
 
 
 