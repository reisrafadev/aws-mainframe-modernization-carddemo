# Processamento em Lote de Dados de Clientes e Contas com Acesso Sequencial e Aleatório

## História de Usuário
Como um operador de processamento em lote, eu quero processar arquivos de clientes e contas com operações de abertura, leitura sequencial/aleatória, fechamento e tratamento de erros, para que eu possa recuperar e processar dados de clientes e contas de forma confiável com diagnóstico adequado de falhas.


## Critérios de Aceitação

1. DADO que o arquivo CUSTFILE (VSAM KSDS) está disponível no ambiente QUANDO o programa executa a operação OPEN INPUT ENTÃO o status retornado em CUSTFILE-STATUS deve ser '00' e APPL-RESULT deve ser zerado (APPL-AOK ativado)

2. DADO que o arquivo CUSTFILE está aberto com sucesso QUANDO o programa executa READ sequencial com INTO clause ENTÃO cada registro deve ser armazenado em CUSTOMER-RECORD e exibido via DISPLAY, com CUSTFILE-STATUS retornando '00' para sucesso

3. DADO que o programa está lendo registros sequencialmente QUANDO a condição de fim de arquivo é encontrada ENTÃO CUSTFILE-STATUS deve retornar '10', APPL-RESULT deve ser definido como 16, END-OF-FILE deve ser ativado como 'Y' e o loop PERFORM UNTIL deve encerrar

4. DADO que ocorre um erro durante leitura de registro (status ≠ '00' e ≠ '10') QUANDO o programa valida CUSTFILE-STATUS ENTÃO APPL-RESULT deve ser definido como 12, mensagem 'ERROR READING CUSTOMER FILE' deve ser exibida, Z-DISPLAY-IO-STATUS deve converter o status para formato legível e CEE3ABD deve ser chamado com código de abend 999

5. DADO que o arquivo CUSTFILE está aberto QUANDO o programa executa CLOSE ENTÃO CUSTFILE-STATUS deve retornar '00', APPL-RESULT deve ser zerado e APPL-AOK deve ser ativado

6. DADO que o fechamento do arquivo falha (CUSTFILE-STATUS ≠ '00') QUANDO o programa valida o status ENTÃO APPL-RESULT deve ser definido como 12, mensagem 'ERROR CLOSING CUSTOMER FILE' deve ser exibida, Z-DISPLAY-IO-STATUS deve converter o status e CEE3ABD deve ser chamado com código de abend 999

7. DADO que um erro de I/O ocorre com status VSAM (IO-STAT1 = '9') QUANDO Z-DISPLAY-IO-STATUS é invocada ENTÃO o status deve ser convertido para formato numérico de 4 dígitos (IO-STATUS-04) com primeiro dígito sendo IO-STAT1 e 3 dígitos numéricos extraídos de IO-STAT2 convertido para binário

8. DADO que um erro de I/O ocorre com status padrão (ex: '10' para fim de arquivo) QUANDO Z-DISPLAY-IO-STATUS é invocada ENTÃO o status deve ser formatado como '00XX' onde XX são os dois dígitos do status original e mensagem 'FILE STATUS IS: NNNN' deve ser exibida

9. DADO que ocorre erro crítico de I/O (abertura, leitura ou fechamento) QUANDO Z-ABEND-PROGRAM é invocada ENTÃO CEE3ABD deve ser chamado com ABCODE = 999 e TIMING = 0 para encerramento imediato e registro em job log

10. DADO que o programa necessita acessar um cliente específico QUANDO READ-K é executado no arquivo CUSTFILE com chave fornecida em LK-M03B-KEY ENTÃO o registro deve ser recuperado em LK-M03B-FLDT (1000 bytes) com status '00' ou código de erro '23' se chave não encontrada

11. DADO que a chave de cliente é fornecida em LK-M03B-KEY QUANDO o programa valida o comprimento em LK-M03B-KEY-LN ENTÃO o comprimento não deve exceder 25 caracteres e a chave deve ser convertida para formato de 9 dígitos numéricos (PIC 9(09))

12. DADO que o programa necessita acessar uma conta específica QUANDO READ-K é executado no arquivo ACCTFILE com chave fornecida em LK-M03B-KEY ENTÃO o registro deve ser recuperado em buffer de 1000 bytes com status '00' ou código de erro '23' se chave não encontrada

13. DADO que a chave de conta é fornecida em LK-M03B-KEY QUANDO o programa valida o comprimento em LK-M03B-KEY-LN ENTÃO o comprimento não deve exceder 25 caracteres e a chave deve ser convertida para formato de 11 dígitos numéricos (PIC 9(11))

14. DADO que ACCTFILE está aberto QUANDO READ-K é executado com chave válida ENTÃO ACCTFILE-STATUS deve retornar '00' e o registro deve ser carregado no buffer de 1000 bytes

15. DADO que ACCTFILE está aberto QUANDO READ-K é executado com chave inválida ENTÃO ACCTFILE-STATUS deve retornar código de erro (ex: '23') e nenhum registro deve ser carregado

16. DADO que o programa inicia QUANDO APPL-RESULT não é validado como APPL-AOK (= 0) ENTÃO o programa não deve prosseguir para leitura de registros e deve executar tratamento de erro apropriado

17. DADO que estrutura CVCUS01Y está copiada via COPY statement QUANDO CUSTOMER-RECORD é utilizado ENTÃO a estrutura deve conter FD-CUST-ID (9 dígitos numéricos) como chave primária e 491 bytes de dados de cliente

18. DADO que arquivo CUSTFILE contém múltiplos registros QUANDO processamento sequencial é executado ENTÃO todos os registros devem ser lidos e exibidos até fim de arquivo, com END-OF-FILE ativado ao final
 
 


## Cenários de Teste

1. Verificar que abertura bem-sucedida do arquivo CUSTFILE retorna status '00' e ativa APPL-AOK quando arquivo está disponível no ambiente

2. Confirmar que leitura sequencial de registro válido retorna status '00', armazena dados em CUSTOMER-RECORD e exibe o registro via DISPLAY

3. Validar que condição de fim de arquivo (status '10') ativa END-OF-FILE = 'Y', define APPL-RESULT = 16 e encerra loop PERFORM UNTIL corretamente

4. Verificar que erro de leitura (status ≠ '00' e ≠ '10') define APPL-RESULT = 12, exibe mensagem de erro, converte status via Z-DISPLAY-IO-STATUS e executa abend 999

5. Confirmar que fechamento bem-sucedido do arquivo retorna status '00' e zera APPL-RESULT (ativa APPL-AOK)

6. Validar que erro no fechamento (status ≠ '00') define APPL-RESULT = 12, exibe mensagem 'ERROR CLOSING CUSTOMER FILE', converte status e executa abend 999

7. Verificar que status VSAM com IO-STAT1 = '9' é convertido para formato '9NNN' onde NNN é conversão numérica de IO-STAT2 em binário

8. Confirmar que status padrão (ex: '10') é formatado como '0010' e exibido com mensagem 'FILE STATUS IS: 0010'

9. Validar que abend com código 999 é executado imediatamente (TIMING = 0) quando erro crítico ocorre

10. Verificar que abend com código 999 é registrado em job log do mainframe para análise posterior

11. Confirmar que READ-K em CUSTFILE com chave válida recupera registro em LK-M03B-FLDT com status '00'

12. Validar que READ-K em CUSTFILE com chave inválida retorna status '23' (chave não encontrada)

13. Verificar que comprimento de chave em LK-M03B-KEY-LN é validado para não exceder 25 caracteres

14. Confirmar que chave de cliente é convertida para formato de 9 dígitos numéricos (PIC 9(09)) antes de acesso

15. Validar que READ-K em ACCTFILE com chave válida recupera registro em buffer de 1000 bytes com status '00'

16. Verificar que READ-K em ACCTFILE com chave inválida retorna status '23'

17. Confirmar que comprimento de chave de conta em LK-M03B-KEY-LN é validado para não exceder 25 caracteres

18. Validar que chave de conta é convertida para formato de 11 dígitos numéricos (PIC 9(11)) antes de acesso

19. Verificar que ACCTFILE-STATUS é retornado corretamente ao programa chamador para diagnóstico

20. Confirmar que programa não prossegue para leitura quando APPL-RESULT ≠ 0 (APPL-AOK não ativado)

21. Validar que arquivo CUSTFILE não permanece aberto após encerramento do programa

22. Verificar que arquivo ACCTFILE não permanece aberto após encerramento do programa

23. Confirmar que processamento sequencial de múltiplos registros em CUSTFILE lê e exibe todos os registros até fim de arquivo

24. Validar que estrutura CUSTOMER-RECORD contém FD-CUST-ID como chave primária de 9 dígitos

25. Verificar que rotina Z-DISPLAY-IO-STATUS está disponível e funcional para conversão de status em todos os cenários de erro

26. Confirmar que rotina CEE3ABD está disponível no ambiente de runtime COBOL para execução de abend

27. Validar que mensagens de erro são exibidas com clareza para diagnóstico de problemas de I/O

28. Verificar que acesso aleatório via READ-K não interfere com processamento sequencial subsequente

29. Confirmar que buffers LK-M03B-FLDT (1000 bytes) e ACCTFILE (1000 bytes) são suficientes para registros recuperados

30. Validar que programa mantém estado consistente após cada operação de I/O bem-sucedida ou com erro
 
 

 


## Subtarefas

### Abertura de Arquivo de Clientes

Responsável pela abertura do arquivo indexado VSAM (KSDS - Keyed Sequential Data Set) contendo registros de clientes. O programa executa a operação OPEN INPUT no arquivo CUSTFILE-FILE, que é organizado como um arquivo indexado com acesso sequencial. A chave primária do arquivo é FD-CUST-ID (número de cliente de 9 dígitos numéricos). O status da operação é capturado em CUSTFILE-STATUS, onde o valor '00' indica sucesso. Em caso de falha na abertura (qualquer status diferente de '00'), o programa define APPL-RESULT como 12 (código de erro) e executa procedimentos de tratamento de erro que incluem exibição do status de arquivo e encerramento anormal do programa via chamada à rotina CEE3ABD com código de abend 999. O programa valida se APPL-AOK (APPL-RESULT = 0) está ativo antes de prosseguir para a leitura de registros. Dependências: arquivo CUSTFILE deve estar disponível no ambiente de execução; estrutura de dados CVCUS01Y (copiada via COPY statement) deve estar definida.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
</div>
 

### Leitura Sequencial de Registros de Clientes

Implementa a leitura sequencial de registros do arquivo de clientes usando a operação READ com INTO clause. Cada registro lido é armazenado em CUSTOMER-RECORD (estrutura definida em CVCUS01Y). O programa processa registros até encontrar a condição de fim de arquivo. O status de leitura é verificado em CUSTFILE-STATUS: valor '00' indica leitura bem-sucedida (APPL-RESULT = 0), valor '10' indica fim de arquivo (APPL-RESULT = 16, ativa flag END-OF-FILE = 'Y'), e qualquer outro valor indica erro de leitura (APPL-RESULT = 12). Cada registro lido com sucesso é exibido via DISPLAY CUSTOMER-RECORD. O programa implementa um loop PERFORM UNTIL que continua enquanto END-OF-FILE ≠ 'Y'. Tratamento de erros: se APPL-EOF (APPL-RESULT = 16) é ativado, o programa encerra normalmente; se outro erro ocorre, o programa exibe mensagem 'ERROR READING CUSTOMER FILE', converte o status de arquivo para formato legível via Z-DISPLAY-IO-STATUS e executa abend. Validação: o programa valida se APPL-AOK está ativo antes de processar o registro. Dependências: arquivo CUSTFILE deve estar aberto; estrutura CUSTOMER-RECORD deve estar definida em CVCUS01Y.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
</div>
 

### Fechamento de Arquivo de Clientes

Responsável pelo fechamento apropriado do arquivo CUSTFILE-FILE após conclusão do processamento de todos os registros. O programa executa a operação CLOSE no arquivo e valida o status retornado em CUSTFILE-STATUS. Se o status for '00' (sucesso), APPL-RESULT é zerado (APPL-RESULT = 0, ativa APPL-AOK). Se o fechamento falhar (status ≠ '00'), APPL-RESULT é definido como 12 (código de erro). Em caso de erro, o programa exibe mensagem 'ERROR CLOSING CUSTOMER FILE', converte o status de arquivo para formato legível via Z-DISPLAY-IO-STATUS e executa abend com código 999. Esta rotina garante que recursos de arquivo sejam liberados adequadamente e que o programa não termine com arquivo aberto. Dependências: arquivo CUSTFILE deve estar aberto; rotina Z-DISPLAY-IO-STATUS deve estar disponível para tratamento de erros.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
</div>
 

### Tratamento e Exibição de Status de Arquivo

Implementa a conversão e exibição de códigos de status de arquivo VSAM em formato legível para diagnóstico de erros. A rotina Z-DISPLAY-IO-STATUS recebe o status de arquivo em IO-STATUS (dois caracteres: IO-STAT1 e IO-STAT2) e o converte para um formato numérico de 4 dígitos (IO-STATUS-04) para exibição. Lógica de conversão: se IO-STATUS não é numérico OU IO-STAT1 = '9' (indicando erro VSAM), o programa move IO-STAT1 para a primeira posição de IO-STATUS-04, converte IO-STAT2 para binário de 2 bytes e extrai a representação numérica para IO-STATUS-0403 (3 dígitos). Caso contrário, o programa formata o status como '00XX' onde XX são os dois dígitos do status original. Exemplo: status '10' (fim de arquivo) é exibido como '0010'; status '92' (erro VSAM) é exibido como '9NN' onde NN é a conversão numérica do segundo caractere. A mensagem exibida é 'FILE STATUS IS: NNNN' seguida pelo código formatado. Esta rotina é chamada sempre que um erro de I/O ocorre durante abertura, leitura ou fechamento de arquivo. Dependências: variáveis IO-STATUS, TWO-BYTES-BINARY, TWO-BYTES-ALPHA devem estar definidas em WORKING-STORAGE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
</div>
 

### Encerramento Anormal do Programa

Implementa o encerramento controlado do programa em caso de erros críticos de I/O. A rotina Z-ABEND-PROGRAM chama a função CEE3ABD (rotina de abend do COBOL runtime) com dois parâmetros: ABCODE (código de abend, definido como 999) e TIMING (definido como 0, indicando abend imediato sem delay). O código de abend 999 é um código customizado que identifica erros de processamento de arquivo no programa CBCUS01C. Esta rotina é invocada quando: (1) falha na abertura do arquivo CUSTFILE, (2) erro durante leitura de registro (status ≠ '00' e ≠ '10'), ou (3) falha no fechamento do arquivo. O abend garante que o programa não continue em estado inconsistente e que o erro seja registrado no job log do mainframe para análise posterior. Dependências: biblioteca de runtime COBOL (CEE3ABD) deve estar disponível no ambiente de execução.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBCUS01C" class="badge">CBCUS01C</a>
</div>
 

### Processamento de Arquivo de Clientes (CUSTFILE) com Acesso por Chave

Implementa operações de acesso aleatório ao arquivo de clientes CUSTFILE para recuperação de dados de cliente durante o processamento de relatórios. O arquivo contém registros de 500 bytes (9 dígitos de ID de cliente + 491 bytes de dados de cliente). As operações suportadas são: (1) OPEN - abre o arquivo em modo INPUT para acesso aleatório; (2) READ-K (leitura por chave) - recupera um registro específico usando a chave de cliente fornecida pelo programa chamador, onde a chave é extraída de LK-M03B-KEY com comprimento definido em LK-M03B-KEY-LN (máximo 25 caracteres, sendo 9 dígitos utilizados para ID de cliente); (3) CLOSE - fecha o arquivo. Validação de entrada: o comprimento da chave (LK-M03B-KEY-LN) deve ser validado para não exceder 25 caracteres; a chave é convertida para o formato de ID de cliente de 9 dígitos (PIC 9(09)). Tratamento de erro: se o registro não for encontrado, o status retorna código de erro específico (ex: '23' = chave não encontrada); operações bem-sucedidas retornam status '00'. O registro recuperado é carregado no buffer LK-M03B-FLDT de 1000 bytes. Dependência: requer que o arquivo CUSTFILE esteja indexado e acessível; o programa chamador deve fornecer chaves válidas de cliente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>
</div>
 

### Processamento de Arquivo de Contas (ACCTFILE) com Acesso por Chave

Gerencia operações de acesso aleatório ao arquivo de contas ACCTFILE para recuperação de dados de conta durante processamento em lote. O arquivo contém registros de 300 bytes (11 dígitos numéricos de ID de conta + 289 bytes de dados de conta). As operações implementadas são: (1) OPEN - abre o arquivo em modo INPUT para acesso aleatório; (2) READ-K (leitura por chave) - recupera um registro de conta específico usando chave fornecida pelo programa chamador, onde a chave é extraída de LK-M03B-KEY com comprimento em LK-M03B-KEY-LN (máximo 25 caracteres, sendo 11 dígitos utilizados para ID de conta numérico); (3) CLOSE - fecha o arquivo. Validação de entrada: a chave é convertida para formato numérico de 11 dígitos (PIC 9(11)); o comprimento da chave não deve exceder 25 caracteres. Tratamento de erro: se a conta não existir, retorna código de status de erro (ex: '23' = chave não encontrada); sucesso retorna '00'. O registro recuperado é carregado em buffer de 1000 bytes. Mecanismo de retorno de status: ACCTFILE-STATUS é retornado ao programa chamador para diagnóstico. Dependência: arquivo ACCTFILE deve estar indexado e acessível; o programa chamador é responsável por fornecer IDs de conta válidos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>
</div>
 
 
 