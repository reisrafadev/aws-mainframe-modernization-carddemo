# Gerar Relatório de Cartões de Crédito com Processamento de Arquivo VSAM

## História de Usuário
Como um analista de dados de cartões de crédito, eu quero processar um arquivo VSAM indexado de cartões de crédito de forma segura e confiável, lendo todos os registros sequencialmente e gerando um relatório, para que eu possa auditar e validar os dados dos cartões armazenados no mainframe com tratamento robusto de erros.


## Critérios de Aceitação

1. DADO que o arquivo CARDFILE está disponível no sistema como um dataset KSDS QUANDO o programa inicia a execução ENTÃO o arquivo deve ser aberto em modo de leitura sequencial com acesso indexado utilizando o número do cartão como chave primária

2. DADO que o arquivo CARDFILE foi aberto com sucesso QUANDO o programa executa a leitura sequencial ENTÃO cada registro de 150 bytes (16 bytes de número do cartão + 134 bytes de dados adicionais) deve ser lido e exibido na saída padrão

3. DADO que o programa está lendo registros QUANDO encontra o fim do arquivo (EOF com status '10') ENTÃO a flag END-OF-FILE deve ser acionada para 'Y' e o loop de leitura deve ser encerrado

4. DADO que todos os registros foram processados QUANDO o programa executa a operação de fechamento ENTÃO o arquivo CARDFILE deve ser fechado de forma segura, liberando todos os buffers e desvinculando o arquivo do programa

5. DADO que uma operação de arquivo retorna um status QUANDO o status é '00' ENTÃO APPL-RESULT deve ser definido como 0 indicando sucesso

6. DADO que uma operação de arquivo retorna um status diferente de '00' e '10' QUANDO ocorre um erro durante abertura, leitura ou fechamento ENTÃO APPL-RESULT deve ser definido como 12 e uma mensagem de erro específica deve ser exibida

7. DADO que uma operação de arquivo retorna status EOF ('10') QUANDO a leitura sequencial atinge o fim do arquivo ENTÃO APPL-RESULT deve ser definido como 16

8. DADO que um erro crítico é detectado QUANDO o status do arquivo é convertido para diagnóstico ENTÃO o status de 2 caracteres deve ser convertido para formato numérico de 4 dígitos e exibido com o prefixo 'FILE STATUS IS: NNNN'

9. DADO que um erro crítico é detectado durante operações de arquivo QUANDO a conversão de status é concluída ENTÃO o programa deve executar encerramento anormal (ABEND) com código 999 através da rotina CEE3ABD com parâmetro TIMING = 0

10. DADO que o status do arquivo é '10' (EOF) QUANDO a conversão de status é realizada ENTÃO o resultado deve ser exibido como '0010'

11. DADO que o status do arquivo é '00' (sucesso) QUANDO a conversão de status é realizada ENTÃO o resultado deve ser exibido como '0000'

12. DADO que o status do arquivo inicia com '9' (erro não-padrão) QUANDO a conversão de status é realizada ENTÃO o primeiro caractere deve ser movido para posição 1, o segundo caractere convertido para valor binário de 2 bytes e depois para valor numérico de 3 dígitos nas posições 2-4
 
 


## Cenários de Teste

1. Verificar que o arquivo CARDFILE é aberto com sucesso quando está disponível como dataset KSDS e CARDFILE-STATUS retorna '00', resultando em APPL-RESULT = 0

2. Confirmar que a abertura do arquivo falha com mensagem 'ERROR OPENING CARDFILE' quando CARDFILE-STATUS retorna um valor diferente de '00', APPL-RESULT é definido como 12 e ABEND 999 é executado

3. Validar que cada registro de 150 bytes é lido corretamente quando CARDFILE-STATUS = '00' durante a leitura sequencial

4. Confirmar que cada registro lido é exibido na saída padrão através do comando DISPLAY

5. Validar que o loop de leitura continua até que CARDFILE-STATUS = '10' (EOF) seja encontrado

6. Verificar que quando EOF é detectado (CARDFILE-STATUS = '10'), a flag END-OF-FILE é acionada para 'Y' e APPL-RESULT é definido como 16

7. Confirmar que quando um erro ocorre durante a leitura (CARDFILE-STATUS diferente de '00' e '10'), a mensagem 'ERROR READING CARDFILE' é exibida, APPL-RESULT = 12 e ABEND 999 é executado

8. Validar que o arquivo é fechado com sucesso quando CARDFILE-STATUS = '00' após a conclusão da leitura, resultando em APPL-RESULT = 0

9. Confirmar que o fechamento falha com mensagem 'ERROR CLOSING CARDFILE' quando CARDFILE-STATUS retorna um valor diferente de '00', APPL-RESULT = 12 e ABEND 999 é executado

10. Verificar que o status '10' é convertido e exibido como 'FILE STATUS IS: 0010'

11. Verificar que o status '00' é convertido e exibido como 'FILE STATUS IS: 0000'

12. Validar que um status iniciado com '9' é convertido especialmente com o primeiro caractere na posição 1 e o segundo caractere convertido para valor binário de 2 bytes e depois numérico de 3 dígitos

13. Confirmar que a rotina CEE3ABD é chamada com ABCODE = 999 e TIMING = 0 quando um erro crítico é detectado

14. Validar que o programa gera um dump de memória e registra a falha nos logs do sistema operacional quando ABEND 999 é executado

15. Verificar que todos os buffers são liberados e o arquivo é adequadamente desvinculado quando o fechamento é bem-sucedido, evitando vazamento de recursos

16. Confirmar que o processamento completo (abertura, leitura de todos os registros, fechamento) é executado sem erros quando o arquivo contém múltiplos registros válidos

17. Validar que o programa trata corretamente um arquivo vazio (EOF imediato após abertura)

18. Verificar que o programa trata corretamente um arquivo com um único registro
 
 

 


## Subtarefas

### Abertura de Arquivo de Cartões

Responsável pela abertura do arquivo VSAM (Virtual Storage Access Method) indexado que contém os dados dos cartões de crédito. O programa tenta abrir o arquivo CARDFILE em modo de leitura sequencial com acesso indexado, utilizando o número do cartão (FD-CARD-NUM) como chave primária. O status do arquivo é monitorado através do campo CARDFILE-STATUS. Se o status retornar '00', a operação é bem-sucedida e APPL-RESULT é definido como 0. Qualquer outro status resulta em APPL-RESULT = 12, indicando erro. Em caso de falha na abertura (status diferente de '00'), o programa exibe a mensagem 'ERROR OPENING CARDFILE', converte o status do arquivo para um formato numérico de 4 dígitos e executa o procedimento de encerramento anormal (ABEND) com código 999. O arquivo deve estar disponível no sistema de arquivos do mainframe e estar configurado como um dataset KSDS (Key-Sequenced Data Set) para acesso indexado sequencial.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>
</div>
 

### Leitura Sequencial de Registros de Cartões

Implementa a lógica de leitura sequencial de registros do arquivo de cartões. O programa executa um loop contínuo que lê cada registro do arquivo CARDFILE até encontrar o fim do arquivo (EOF). Cada registro lido contém 150 bytes: 16 bytes para o número do cartão (FD-CARD-NUM) e 134 bytes para dados adicionais do cartão (FD-CARD-DATA). O status de cada operação de leitura é verificado: se CARDFILE-STATUS = '00', a leitura foi bem-sucedida e APPL-RESULT é definido como 0; se CARDFILE-STATUS = '10', indica fim de arquivo (EOF) e APPL-RESULT é definido como 16, acionando a flag END-OF-FILE para 'Y' e encerrando o loop; qualquer outro status resulta em APPL-RESULT = 12 e dispara um erro. O programa exibe cada registro lido na saída padrão através do comando DISPLAY. A leitura continua até que todos os registros sejam processados ou um erro seja encontrado. Em caso de erro durante a leitura (status diferente de '00' e '10'), o programa exibe 'ERROR READING CARDFILE', converte o status para formato numérico e executa ABEND com código 999.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>
</div>
 

### Fechamento de Arquivo de Cartões

Responsável pelo fechamento seguro do arquivo CARDFILE após a conclusão da leitura de todos os registros. O programa executa a operação CLOSE no arquivo e verifica o status retornado. Se CARDFILE-STATUS = '00', a operação foi bem-sucedida e APPL-RESULT é definido como 0 (através da subtração de APPL-RESULT de si mesmo). Se o status for diferente de '00', APPL-RESULT é definido como 12, indicando erro no fechamento. Em caso de falha (status diferente de '00'), o programa exibe a mensagem 'ERROR CLOSING CARDFILE', converte o status do arquivo para formato numérico de 4 dígitos e executa o procedimento de encerramento anormal (ABEND) com código 999. Este procedimento garante que todos os buffers sejam liberados e que o arquivo seja adequadamente desvinculado do programa, evitando vazamento de recursos do sistema.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>
</div>
 

### Tratamento e Conversão de Status de Arquivo

Implementa a lógica de conversão e exibição de códigos de status de arquivo para fins de diagnóstico e tratamento de erros. O programa recebe um status de arquivo de 2 caracteres (IO-STATUS) e o converte para um formato numérico de 4 dígitos (IO-STATUS-04) para exibição. Se o status não for numérico ou se o primeiro caractere for '9' (indicando erro não-padrão), o programa realiza uma conversão especial: move o primeiro caractere para a posição 1 de IO-STATUS-04, converte o segundo caractere para um valor binário de 2 bytes e depois para um valor numérico de 3 dígitos que é movido para as posições 2-4 de IO-STATUS-04. Se o status for numérico e o primeiro caractere não for '9', o programa simplesmente move '0000' para IO-STATUS-04 e depois sobrescreve as posições 3-4 com os 2 caracteres do status original. Por exemplo, um status de arquivo '10' (EOF) seria exibido como '0010', enquanto um status '00' (sucesso) seria exibido como '0000'. Qualquer status iniciado com '9' indica uma condição de erro severa do sistema de arquivos. O status convertido é exibido através do comando DISPLAY com o prefixo 'FILE STATUS IS: NNNN'.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>
</div>
 

### Encerramento Anormal do Programa

Implementa o procedimento de encerramento anormal (ABEND) do programa quando erros críticos são detectados durante operações de arquivo. O programa chama a rotina do sistema operacional CEE3ABD (COBOL Exception Handling - Abnormal End) passando dois parâmetros: ABCODE (código de encerramento anormal) definido como 999 e TIMING (tempo de espera) definido como 0. O código 999 é um código de erro customizado que indica uma falha crítica no processamento do arquivo de cartões. O parâmetro TIMING = 0 especifica que o encerramento deve ocorrer imediatamente sem aguardar. Este procedimento é acionado quando: (1) o arquivo não pode ser aberto, (2) ocorre um erro durante a leitura de registros (diferente de EOF), ou (3) o arquivo não pode ser fechado. O ABEND garante que o programa seja terminado de forma controlada, gerando um dump de memória para análise de diagnóstico e registrando a falha nos logs do sistema operacional do mainframe.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT02C" class="badge">CBACT02C</a>
</div>
 
 
 