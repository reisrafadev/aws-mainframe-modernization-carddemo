# Finalização Segura de Processamento em Lote de Cartões com Limpeza de Recursos

## História de Usuário
Como um operador de sistema de processamento de cartões, eu quero finalizar de forma segura e ordenada o processamento em lote de cartões, incluindo fechamento de arquivos, limpeza de autorizações expiradas e liberação de recursos, para que os dados sejam preservados com integridade e os recursos do sistema sejam liberados adequadamente sem travamentos.


## Critérios de Aceitação

1. DADO que o processamento em lote de cartões foi concluído QUANDO o programa inicia a rotina de finalização ENTÃO todos os seis arquivos de dados (DALYTRAN-FILE, CUSTOMER-FILE, XREF-FILE, CARD-FILE, ACCOUNT-FILE, TRANSACT-FILE) devem ser fechados na sequência correta

2. DADO que o arquivo XREFFILE está aberto QUANDO a rotina 9000-XREFFILE-CLOSE é executada ENTÃO o status de fechamento deve ser validado e APPL-RESULT deve ser zerado se o status retornar '00'

3. DADO que o fechamento do XREFFILE retorna status diferente de '00' QUANDO a validação de status é realizada ENTÃO APPL-RESULT deve ser definido como 12, mensagem 'ERROR CLOSING XREFFILE' deve ser exibida, a rotina 9910-DISPLAY-IO-STATUS deve converter o status para formato legível e o programa deve executar ABEND com código 999

4. DADO que o processamento em lote está finalizado QUANDO o programa IMS CBPAUP0C é executado através do JCL CBPAUP0J ENTÃO as autorizações de transações expiradas devem ser identificadas e removidas do banco de dados IMS utilizando o PSB 'PSBPAUTB'

5. DADO que o programa CBPAUP0C é executado como BMP (Batch Message Processing) QUANDO o processamento de autorizações expiradas é realizado ENTÃO o programa deve processar múltiplas autorizações em modo batch com os parâmetros 'BMP,CBPAUP0C,PSBPAUTB' e SYSIN '00,00001,00001,Y'

6. DADO que o arquivo TRNXFILE contém registros de transações QUANDO a operação de leitura sequencial é realizada ENTÃO cada registro de 334 bytes (16 dígitos de cartão + 16 caracteres de ID de transação + 318 bytes de dados) deve ser lido corretamente e carregado em buffer de 1000 bytes

7. DADO que o arquivo XREFFILE contém dados de referência cruzada QUANDO a operação de leitura sequencial é realizada ENTÃO cada registro de 50 bytes (16 caracteres de número de cartão + 34 bytes de dados de referência) deve ser lido corretamente e carregado em buffer de 1000 bytes

8. DADO que qualquer arquivo falha no fechamento com status diferente de '00' QUANDO a validação de status é realizada ENTÃO o programa deve exibir mensagem de erro específica do arquivo, converter o código de status para formato numérico de 4 dígitos e executar ABEND com código 999 sem tentar fechar os arquivos subsequentes

9. DADO que o ambiente IMS está disponível QUANDO o JCL CBPAUP0J é submetido ENTÃO as bibliotecas IMS (STEPLIB, DFSRESLB, PROCLIB), arquivos PSB e DBD devem ser validados e o programa compilado CBPAUP0C deve estar presente na LOADLIB

10. DADO que o processamento em lote é finalizado QUANDO o programa executa a sequência de fechamento ENTÃO todos os buffers devem ser sincronizados, nenhum dado deve ser perdido e os recursos do sistema devem ser liberados completamente

11. DADO que nenhuma autorização expirada é encontrada durante a execução do CBPAUP0C QUANDO o programa processa o banco de dados ENTÃO o programa deve executar normalmente sem processar registros e retornar status de sucesso

12. DADO que o banco de dados IMS está indisponível QUANDO o programa CBPAUP0C tenta acessar os dados ENTÃO o programa deve falhar com ABEND e gerar dump de diagnóstico para análise

13. DADO que a biblioteca LOADLIB não contém o programa CBPAUP0C QUANDO o JCL CBPAUP0J tenta executar ENTÃO a etapa EXEC deve falhar com mensagem de erro apropriada

14. DADO que o processamento em lote envolve grande volume de autorizações QUANDO o programa CBPAUP0C é executado ENTÃO a configuração REGION=0M deve alocar toda a memória disponível para suportar o processamento

15. DADO que o job é submetido por um usuário QUANDO o processamento em lote é concluído ENTÃO notificação de conclusão deve ser enviada ao usuário através de NOTIFY=&SYSUID

16. DADO que múltiplos datasets de saída estão configurados QUANDO erros ocorrem durante o processamento ENTÃO SYSOUT, SYSABOUT, ABENDAID e IMSERR devem capturar informações de erro e SYSUDUMP deve capturar dumps de memória em caso de ABEND
 
 


## Cenários de Teste

1. Verificar que o arquivo XREFFILE é fechado com sucesso quando o status retorna '00' e APPL-RESULT é zerado através de subtração

2. Confirmar que mensagem 'ERROR CLOSING XREFFILE' é exibida quando o status de fechamento é diferente de '00'

3. Validar que a rotina 9910-DISPLAY-IO-STATUS converte corretamente o código de status de arquivo para formato legível

4. Verificar que o programa executa ABEND com código 999 quando o fechamento do XREFFILE falha

5. Confirmar que todos os seis arquivos (DALYTRAN-FILE, CUSTOMER-FILE, XREF-FILE, CARD-FILE, ACCOUNT-FILE, TRANSACT-FILE) são fechados na sequência correta

6. Validar que o programa não continua para o próximo arquivo se qualquer fechamento falhar, mas sim aborta imediatamente

7. Verificar que o programa CBPAUP0C é executado como BMP através do executor padrão DFSRRC00 com PSB 'PSBPAUTB'

8. Confirmar que autorizações de transações expiradas são identificadas e removidas do banco de dados IMS

9. Validar que o processamento de autorizações ocorre em modo batch com os parâmetros corretos 'BMP,CBPAUP0C,PSBPAUTB'

10. Verificar que registros do TRNXFILE com 334 bytes são lidos sequencialmente e carregados corretamente em buffer de 1000 bytes

11. Confirmar que o status de operação TRNXFILE-STATUS retorna '00' para sucesso e outros valores para falhas específicas (ex: '10' para fim de arquivo, '23' para erro de acesso)

12. Validar que registros do XREFFILE com 50 bytes são lidos sequencialmente e carregados corretamente em buffer de 1000 bytes

13. Verificar que o status de operação XREFFILE-STATUS retorna '00' para sucesso e outros valores para falhas

14. Confirmar que a chave composta do TRNXFILE (16 dígitos de cartão + 16 caracteres de ID de transação) é processada corretamente

15. Validar que a chave primária do XREFFILE (16 caracteres de número de cartão) é utilizada corretamente para correlacionar dados

16. Verificar que as bibliotecas IMS (STEPLIB, DFSRESLB, PROCLIB) são validadas antes da execução do CBPAUP0C

17. Confirmar que os arquivos PSB e DBD necessários estão disponíveis e acessíveis

18. Validar que o programa compilado CBPAUP0C está presente na LOADLIB antes da execução

19. Verificar que SYSOUT, SYSABOUT, ABENDAID e IMSERR capturam corretamente informações de erro

20. Confirmar que SYSUDUMP captura dumps de memória em caso de ABEND

21. Validar que IEFRDER e IMSLOGR são configurados como DUMMY para evitar erros de I/O desnecessários

22. Verificar que MSGLEVEL=(1,1) fornece rastreamento completo de mensagens de erro

23. Confirmar que o programa executa normalmente quando nenhuma autorização expirada é encontrada

24. Validar que o programa falha com ABEND quando o banco de dados IMS está indisponível

25. Verificar que dump de diagnóstico é gerado quando o banco de dados IMS está indisponível

26. Confirmar que o JCL falha na etapa EXEC quando a biblioteca LOADLIB não contém o programa CBPAUP0C

27. Validar que REGION=0M aloca toda a memória disponível para suportar processamento de grandes volumes

28. Verificar que notificação de conclusão é enviada ao usuário através de NOTIFY=&SYSUID

29. Confirmar que buffers são sincronizados durante o fechamento de todos os arquivos

30. Validar que nenhum dado é perdido durante a sequência de fechamento ordenado

31. Verificar que recursos do sistema são liberados completamente após finalização

32. Confirmar que o arquivo XREFFILE permanece fechado mesmo que erros tenham ocorrido durante leitura para evitar travamento de recursos

33. Validar que a ordem de fechamento garante sincronização de buffers e integridade de dados

34. Verificar que mensagens de erro específicas são exibidas para cada arquivo que falha no fechamento
 
 

 


## Subtarefas

### Fechamento de Arquivo de Referência Cruzada

Responsável pelo fechamento seguro do arquivo XREFFILE após conclusão do processamento sequencial. A rotina 9000-XREFFILE-CLOSE valida o status de fechamento através de XREFFILE-STATUS. Se o status retornar '00', a operação é bem-sucedida (APPL-RESULT é zerado através de subtração). Qualquer outro status resulta em APPL-RESULT = 12, indicando erro no fechamento. Em caso de falha, o programa exibe mensagem 'ERROR CLOSING XREFFILE', converte o status de arquivo para formato legível através da rotina 9910-DISPLAY-IO-STATUS e executa encerramento anormal (ABEND) com código 999. O fechamento é essencial para liberar recursos do sistema e garantir integridade dos dados. Regra de negócio: o arquivo deve ser fechado mesmo que erros tenham ocorrido durante leitura, para evitar travamento de recursos. Dependências: arquivo deve estar aberto; rotina 9910-DISPLAY-IO-STATUS para tratamento de erros; rotina 9999-ABEND-PROGRAM para encerramento anormal.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>
</div>
 

### Execução de Programa IMS para Limpeza de Autorizações Expiradas

Este subtask é responsável pela execução do programa COBOL CBPAUP0C através do ambiente IMS (Information Management System) para identificar e remover autorizações de transações que expiraram do banco de dados. O componente CBPAUP0J é um JCL (Job Control Language) que orquestra a execução em lote dessa operação crítica de manutenção.

Regras de Negócio Implementadas:
- O programa executa como um BMP (Batch Message Processing) do IMS, permitindo processamento em lote de múltiplas autorizações
- Utiliza o PSB (Program Specification Block) 'PSBPAUTB' que define a estrutura de acesso aos dados de autorização no banco de dados IMS
- O programa DFSRRC00 é o executor padrão do IMS que carrega e executa o programa CBPAUP0C
- Processa autorizações em modo batch, não interativo, para melhor performance

Parâmetros de Execução:
- PARM='BMP,CBPAUP0C,PSBPAUTB': Define o tipo de execução (BMP), o programa a executar (CBPAUP0C) e o PSB a utilizar (PSBPAUTB)
- SYSIN com parâmetros '00,00001,00001,Y': Configura o processamento com valores de controle específicos

Validação de Entrada:
- O JCL valida a disponibilidade das bibliotecas IMS (STEPLIB, DFSRESLB, PROCLIB)
- Verifica a existência dos arquivos PSB e DBD (Database Description) necessários para acesso aos dados
- Confirma que as bibliotecas de load (LOADLIB) contêm o programa compilado CBPAUP0C

Tratamento de Erros:
- Aloca múltiplos datasets de saída para captura de erros: SYSOUT, SYSABOUT, ABENDAID, IMSERR
- SYSUDUMP captura dumps de memória em caso de abend (abnormal end)
- IEFRDER e IMSLOGR são configurados como DUMMY para evitar erros de I/O desnecessários
- Mensagens de erro são direcionadas para SYSOUT com MSGLEVEL=(1,1) para rastreamento completo

Dependências:
- Depende da disponibilidade do ambiente IMS e suas bibliotecas de sistema (IMS.SDFSRESL, IMS.PROCLIB)
- Requer acesso às bibliotecas de programa (XXXXXXXX.PROD.LOADLIB) onde o programa CBPAUP0C está compilado
- Depende do banco de dados IMS estar disponível e acessível através do PSB PSBPAUTB
- Requer que o programa CBPAUP0C esteja compilado e linkado corretamente

Edge Cases e Tratamento:
- Se nenhuma autorização expirada for encontrada, o programa executa normalmente sem processar registros
- Se o banco de dados IMS estiver indisponível, o programa falha com abend e gera dump de diagnóstico
- Se a biblioteca LOADLIB não contiver o programa, o JCL falha na etapa EXEC
- Configuração REGION=0M aloca toda a memória disponível para suportar processamento de grandes volumes de autorizações
- NOTIFY=&SYSUID envia notificação de conclusão ao usuário que submeteu o job
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBPAUP0J" class="badge">CBPAUP0J</a>
</div>
 

### Processamento de Arquivo de Transações (TRNXFILE)

Responsável pelo gerenciamento do ciclo de vida do arquivo de transações indexado durante o processamento em lote de relatórios de transações. Este subtask implementa operações sequenciais de leitura sobre o arquivo TRNXFILE, que contém registros de transações organizados por chave composta (número do cartão de 16 dígitos + ID da transação de 16 caracteres). O arquivo possui estrutura de 334 bytes por registro (16 + 16 + 318 bytes de dados). As operações suportadas incluem: (1) OPEN - abre o arquivo em modo INPUT para leitura sequencial; (2) READ - lê o próximo registro sequencialmente do arquivo e carrega em buffer de 1000 bytes; (3) CLOSE - fecha o arquivo liberando recursos. O status de cada operação é capturado em código de dois dígitos (TRNXFILE-STATUS) e retornado ao programa chamador. Validação de erro: códigos de status '00' indicam sucesso, enquanto outros valores indicam falhas específicas (ex: '10' = fim de arquivo, '23' = erro de acesso). Dependências: o arquivo deve estar pré-existente e acessível no sistema de arquivos indexado; o programa chamador (presumivelmente CBSTM03A ou similar) é responsável por fornecer o nome do arquivo via variável de ambiente TRNXFILE.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>
</div>
 

### Processamento de Arquivo de Referência Cruzada (XREFFILE)

Gerencia operações de leitura sequencial sobre o arquivo de referência cruzada XREFFILE, que mapeia números de cartão (chave primária de 16 caracteres) para dados de referência de 34 bytes. Este arquivo é utilizado para correlacionar cartões com suas informações de referência durante a geração de relatórios de transações. As operações implementadas são: (1) OPEN - abre o arquivo em modo INPUT para acesso sequencial; (2) READ - lê registros sequencialmente e carrega em buffer de 1000 bytes; (3) CLOSE - encerra o acesso ao arquivo. Cada registro possui 50 bytes totais (16 + 34). O status de operação é retornado em formato de dois dígitos. Tratamento de erro: falhas de acesso são capturadas e reportadas através do código de status XREFFILE-STATUS. Validação: o arquivo deve estar em formato indexado com organização sequencial; a chave de acesso é o número do cartão de 16 caracteres. Dependência: requer que o arquivo XREFFILE esteja disponível e configurado no ambiente de execução.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBSTM03B" class="badge">CBSTM03B</a>
</div>
 

### Fechamento de Múltiplos Arquivos de Dados

Esta subtarefa gerencia o fechamento ordenado de todos os seis arquivos de dados abertos durante a inicialização. Os arquivos são fechados na seguinte sequência: (1) DALYTRAN-FILE, (2) CUSTOMER-FILE, (3) XREF-FILE, (4) CARD-FILE, (5) ACCOUNT-FILE, (6) TRANSACT-FILE. Cada operação de fechamento valida o status de retorno: '00' indica sucesso, qualquer outro valor indica erro crítico. Se o status for diferente de '00', o programa exibe mensagem de erro específica do arquivo que falhou, converte o código de status para formato numérico de 4 dígitos e executa abend com código 999. A ordem de fechamento é importante para garantir que os buffers sejam sincronizados e que nenhum dado seja perdido. Se qualquer arquivo não puder ser fechado adequadamente, o programa não continua para o próximo arquivo, mas sim aborta imediatamente. Esta subtarefa é executada após o processamento de todos os registros de transação, garantindo limpeza apropriada de recursos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBTRN01C" class="badge">CBTRN01C</a>
</div>
 
 
 