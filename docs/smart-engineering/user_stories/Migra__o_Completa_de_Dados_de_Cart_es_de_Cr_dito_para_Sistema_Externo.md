# Migração Completa de Dados de Cartões de Crédito para Sistema Externo

## História de Usuário
Como um analista de integração de dados, eu quero migrar registros de cartões de crédito do mainframe para um servidor FTP externo, passando por processamento, mapeamento e validação de dados, para que os sistemas remotos recebam dados de cartão sincronizados e confiáveis.


## Critérios de Aceitação

1. DADO que o arquivo CARD-INPUT contém registros de cartões de crédito QUANDO o processo de exportação é iniciado ENTÃO todos os registros são lidos sequencialmente até o status de fim de arquivo (WS-CARD-EOF = '10')

2. DADO que cada cartão é lido do arquivo CARD-INPUT QUANDO um novo registro de exportação é criado ENTÃO o registro contém tipo 'D' (Card), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'

3. DADO que um registro de exportação é criado QUANDO os campos de cartão são mapeados ENTÃO todos os 6 campos são copiados sem transformação: número do cartão (CARD-NUM), ID da conta (CARD-ACCT-ID), código CVV (CARD-CVV-CD), nome em relevo (CARD-EMBOSSED-NAME), data de expiração (CARD-EXPIRAION-DATE) e status ativo (CARD-ACTIVE-STATUS)

4. DADO que o registro de exportação é processado QUANDO o registro CARD-RECORD é inicializado com INITIALIZE ENTÃO os dados são mapeados do formato de exportação (EXP-CARD-*) para o formato normalizado de saída (CARD-*)

5. DADO que cada cartão é exportado com sucesso QUANDO o registro é escrito no arquivo CARD-OUTPUT ENTÃO o contador WS-CARD-RECORDS-EXPORTED é incrementado em 1 e o contador WS-CARD-RECORDS-IMPORTED é incrementado em 1

6. DADO que um registro é escrito em arquivo QUANDO a validação de status é realizada ENTÃO o status deve ser '00', caso contrário uma mensagem de erro é exibida e o programa executa ABEND

7. DADO que todos os registros foram processados QUANDO o arquivo CARD-OUTPUT está completo ENTÃO o job JCL FTPJCLS é executado para transferência via FTP

8. DADO que o job FTPJCLS é submetido QUANDO a conexão FTP é estabelecida ENTÃO a conexão é realizada com o servidor em endereço IP 172.31.21.124 com autenticação via credenciais (carddemousr/ftpdemo1)

9. DADO que a autenticação FTP é bem-sucedida QUANDO o modo de transferência é configurado ENTÃO o modo ASCII é utilizado para garantir compatibilidade com sistemas heterogêneos

10. DADO que o modo de transferência está configurado QUANDO a navegação de diretório é realizada ENTÃO o sistema navega para o diretório /ftpfolder no servidor remoto

11. DADO que o diretório de destino foi alcançado QUANDO o arquivo é transferido ENTÃO o dataset mainframe 'AWS.M2.CARDEMO.FTP.TEST' é enviado para o arquivo 'welcome.txt' no servidor remoto

12. DADO que a transferência é concluída QUANDO a sessão FTP é encerrada ENTÃO o comando QUIT é executado garantindo encerramento apropriado mesmo em caso de falha

13. DADO que o job JCL é executado QUANDO a alocação de recursos é realizada ENTÃO a memória é alocada automaticamente (REGION=0M) para o job e 2048K para o programa FTP

14. DADO que o job está em execução QUANDO o tempo máximo é atingido ENTÃO o limite de 1440 minutos (24 horas) garante que jobs travados não consumam recursos indefinidamente

15. DADO que o job é concluído QUANDO a notificação é enviada ENTÃO o usuário que submeteu o job (&SYSUID) recebe notificação com status de conclusão ou falha

16. DADO que o arquivo CARD-INPUT não está disponível QUANDO o processo de exportação é iniciado ENTÃO uma mensagem de erro é exibida e o programa encerra

17. DADO que ocorre erro na leitura ou escrita de arquivo QUANDO o processo está em execução ENTÃO uma mensagem de erro é exibida e o programa encerra com tratamento apropriado

18. DADO que o servidor FTP está indisponível QUANDO a conexão é tentada ENTÃO o job falha após timeout de 20 segundos

19. DADO que as credenciais FTP são inválidas QUANDO a autenticação é realizada ENTÃO a autenticação falha e o job é encerrado

20. DADO que o dataset mainframe não existe QUANDO o comando PUT é executado ENTÃO o comando falha com erro de dataset não encontrado

21. DADO que o diretório remoto não existe ou não tem permissões QUANDO o comando PUT é executado ENTÃO o comando falha com erro de permissão ou diretório não encontrado

22. DADO que a conexão de rede é perdida QUANDO a transferência está em progresso ENTÃO o arquivo pode ser parcialmente transferido e o job registra o erro
 
 


## Cenários de Teste

1. Verificar que o arquivo CARD-INPUT é lido sequencialmente e todos os registros são processados até o status de fim de arquivo (WS-CARD-EOF = '10')

2. Confirmar que cada cartão lido gera um registro de exportação com tipo 'D', timestamp formatado, número de sequência incrementado, filial '0001' e região 'NORTH'

3. Validar que os 6 campos de cartão (número, ID da conta, CVV, nome em relevo, data de expiração, status) são mapeados corretamente do registro de exportação para o arquivo CARD-OUTPUT

4. Verificar que um cartão com número '4532123456789012', CVV '123', nome 'JOÃO DA SILVA', expiração '12/2027', status 'A' e conta '98765432' é processado corretamente

5. Confirmar que o contador WS-CARD-RECORDS-EXPORTED é incrementado para cada cartão exportado com sucesso

6. Confirmar que o contador WS-CARD-RECORDS-IMPORTED é incrementado para cada cartão importado com sucesso

7. Validar que quando o status de escrita não é '00', uma mensagem de erro é exibida e o programa executa ABEND

8. Verificar que o job JCL FTPJCLS é executado com classe de job 'A' e classe de mensagem 'H'

9. Confirmar que a conexão FTP é estabelecida com o servidor 172.31.21.124 usando credenciais carddemousr/ftpdemo1

10. Validar que o modo de transferência ASCII é configurado para compatibilidade com sistemas heterogêneos

11. Verificar que o sistema navega para o diretório /ftpfolder no servidor remoto

12. Confirmar que o arquivo do dataset 'AWS.M2.CARDEMO.FTP.TEST' é enviado para 'welcome.txt' no servidor remoto

13. Validar que o comando QUIT encerra a sessão FTP apropriadamente

14. Verificar que a memória é alocada automaticamente (REGION=0M) para o job e 2048K para o programa FTP

15. Confirmar que o limite de tempo de 1440 minutos é respeitado e jobs que excedem são cancelados

16. Validar que o usuário recebe notificação (NOTIFY=&SYSUID) com resultado da execução do job

17. Verificar que quando o arquivo CARD-INPUT não está disponível, uma mensagem de erro é exibida e o programa encerra

18. Confirmar que erros na leitura ou escrita de arquivo resultam em mensagem de erro e encerramento do programa

19. Validar que quando o servidor FTP está indisponível, o job falha após timeout de 20 segundos

20. Verificar que credenciais FTP inválidas resultam em falha de autenticação e encerramento do job

21. Confirmar que quando o dataset mainframe não existe, o comando PUT falha com erro apropriado

22. Validar que quando o diretório remoto não existe ou não tem permissões, o comando PUT falha com erro apropriado

23. Verificar que a perda de conexão de rede durante transferência resulta em arquivo parcialmente transferido e erro registrado

24. Confirmar que o nível de mensagem (1,1) registra todas as mensagens de JCL e execução do programa para auditoria

25. Validar que a estrutura de dados CVACT02Y (copybook de cartão) é utilizada corretamente no mapeamento

26. Verificar que a estrutura CVEXPORT (copybook do registro de exportação) é utilizada corretamente na criação de registros

27. Confirmar que o arquivo CARD-OUTPUT é aberto em modo OUTPUT e recebe todos os registros processados

28. Validar que o identificador único do job (JOB01598) permite rastreamento em logs do sistema

29. Verificar que quando a memória alocada (2048K) é insuficiente, o job falha com erro de memória

30. Confirmar que quando o usuário não tem permissões para submeter jobs, a submissão é rejeitada

31. Validar que quando o sistema de notificação está indisponível, o job é executado mas o usuário não recebe confirmação
 
 

 


## Subtarefas

### Exportação de Registros de Cartões

Esta subtarefa processa todos os registros de cartões do arquivo CARD-INPUT e os converte em registros de exportação. Para cada cartão lido, um novo registro de exportação é criado com tipo 'D' (Card), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'. Os campos do cartão são mapeados para o registro de exportação, incluindo: número do cartão (CARD-NUM), ID da conta associada (CARD-ACCT-ID), código CVV (CARD-CVV-CD), nome gravado no cartão (CARD-EMBOSSED-NAME), data de expiração (CARD-EXPIRAION-DATE) e status ativo (CARD-ACTIVE-STATUS). O processo lê sequencialmente até encontrar o status de fim de arquivo (WS-CARD-EOF = '10'). Cada registro é escrito com validação de status '00'. Se houver erro na leitura ou escrita, o programa exibe mensagem de erro e encerra. Um contador (WS-CARD-RECORDS-EXPORTED) é incrementado para cada cartão exportado com sucesso. A validação garante que o arquivo CARD-INPUT esteja disponível e aberto. As dependências incluem a estrutura de dados CVACT02Y (copybook de cartão) e a estrutura CVEXPORT (copybook do registro de exportação).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Processamento e Mapeamento de Registros de Cartão

Extrai dados de cartão de crédito do registro de exportação e mapeia para o formato normalizado do arquivo de saída CARD-OUTPUT. Inicializa o registro CARD-RECORD com INITIALIZE. Realiza mapeamento de 6 campos de cartão: número do cartão (EXP-CARD-NUM → CARD-NUM), ID da conta associada (EXP-CARD-ACCT-ID → CARD-ACCT-ID), código CVV (EXP-CARD-CVV-CD → CARD-CVV-CD), nome em relevo (EXP-CARD-EMBOSSED-NAME → CARD-EMBOSSED-NAME), data de expiração (EXP-CARD-EXPIRAION-DATE → CARD-EXPIRAION-DATE), e status ativo (EXP-CARD-ACTIVE-STATUS → CARD-ACTIVE-STATUS). Escreve o registro no arquivo CARD-OUTPUT com validação de status. Se o status não for '00', exibe mensagem de erro e executa ABEND. Incrementa WS-CARD-RECORDS-IMPORTED em 1 para cada cartão importado com sucesso. Exemplo: um cartão pode ter número '4532123456789012', CVV '123', nome em relevo 'JOÃO DA SILVA', data de expiração '12/2027', status 'A' (ativo), associado à conta '98765432'. Validação: todos os campos são copiados sem transformação. Tratamento de erros: falha na escrita causa ABEND. Dependências: estrutura EXPORT-RECORD com campos EXP-CARD-*, estrutura CARD-RECORD via COPY CVACT02Y, arquivo CARD-OUTPUT aberto em modo OUTPUT.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Transferência de Arquivo via FTP para Sistema Externo

Este subtask implementa a transferência de arquivos do mainframe para um servidor FTP externo, permitindo a exportação de dados de cartão de crédito para sistemas remotos. O componente executa um job JCL (Job Control Language) que estabelece uma conexão FTP com um servidor remoto e envia arquivos de dados do mainframe.

Regras de Negócio Implementadas:
- Conexão com servidor FTP em endereço IP 172.31.21.124
- Autenticação via credenciais de usuário (carddemousr) e senha (ftpdemo1)
- Modo de transferência ASCII para garantir compatibilidade com sistemas heterogêneos
- Navegação para diretório específico (/ftpfolder) no servidor remoto
- Envio de arquivo do dataset mainframe 'AWS.M2.CARDEMO.FTP.TEST' para arquivo 'welcome.txt' no servidor remoto

Configurações e Parâmetros:
- Job Class: A (prioridade padrão)
- Message Class: H (histórico)
- Message Level: (1,1) - registra todas as mensagens de JCL e execução
- Region: 0M (memória automática) para o job principal
- Timeout FTP: 20 segundos (comentado, sujeito a ativação)
- Região de execução do programa FTP: 2048K
- Time Limit: 1440 minutos (24 horas)

Validação de Entrada:
- Validação de conectividade com servidor FTP através do endereço IP
- Validação de credenciais de usuário e senha antes da autenticação
- Validação de existência do dataset mainframe 'AWS.M2.CARDEMO.FTP.TEST' antes da transferência
- Validação do caminho de diretório remoto (/ftpfolder) para permissões de escrita

Tratamento de Erros:
- Comando QUIT garante encerramento apropriado da sessão FTP mesmo em caso de falha
- Notificação automática ao usuário (NOTIFY=&SYSUID) com status de conclusão ou falha do job
- Message Level (1,1) fornece rastreamento completo de erros e avisos durante a execução
- Timeout de 20 segundos previne travamento indefinido em caso de indisponibilidade do servidor

Dependências:
- Disponibilidade do servidor FTP em 172.31.21.124
- Credenciais de acesso válidas e ativas no servidor FTP
- Dataset mainframe 'AWS.M2.CARDEMO.FTP.TEST' deve existir e conter dados válidos de cartão de crédito
- Permissões de escrita no diretório /ftpfolder do servidor remoto
- Conectividade de rede entre o mainframe e o servidor FTP
- Programa FTP disponível no ambiente mainframe

Casos Extremos:
- Se o servidor FTP estiver indisponível, o job falhará após o timeout de 20 segundos
- Se as credenciais forem inválidas, a autenticação falhará e o job será encerrado
- Se o dataset mainframe não existir, o comando PUT falhará com erro de dataset não encontrado
- Se o diretório remoto não existir ou não tiver permissões de escrita, o comando PUT falhará
- Se a conexão de rede for perdida durante a transferência, o arquivo pode ser parcialmente transferido
 

#### Referências
<div class="badges">
  <a href="/BATCH/FTPJCLS" class="badge">FTPJCLS</a>
</div>
 

### Execução de Job JCL para Processamento de Transferência de Dados

Este subtask gerencia a execução do job JCL (FTPJCLS) que orquestra todo o processo de transferência de dados via FTP. O job define os parâmetros de execução, alocação de recursos e configurações de notificação necessários para transferir dados de cartão de crédito do mainframe para sistemas externos.

Configurações de Execução:
- Job Name: FTPJCLS com identificador JOB01598
- Classe de Job: A (prioridade padrão para processamento em lote)
- Classe de Mensagem: H (histórico - mantém mensagens para auditoria)
- Nível de Mensagem: (1,1) - registra todas as mensagens de JCL e de execução do programa
- Alocação de Memória: 0M (automática) para o job, 2048K para o programa FTP
- Tempo Máximo de Execução: 1440 minutos (24 horas)
- Notificação: Enviada ao usuário que submeteu o job (&SYSUID)

Sequência de Operações:
1. Conexão ao servidor FTP (172.31.21.124)
2. Autenticação com credenciais de usuário
3. Definição de modo de transferência (ASCII)
4. Verificação de diretório atual (pwd)
5. Listagem de conteúdo (dir)
6. Navegação para diretório de destino (cd /ftpfolder)
7. Transferência de arquivo (PUT)
8. Encerramento de sessão (QUIT)

Tratamento de Recursos:
- Alocação automática de memória (REGION=0M) permite que o sistema aloque recursos conforme necessário
- Limite de tempo de 1440 minutos garante que jobs travados não consumam recursos indefinidamente
- Classe de mensagem H preserva logs completos para auditoria e troubleshooting

Notificação e Monitoramento:
- Notificação automática ao usuário (NOTIFY=&SYSUID) com resultado da execução
- Mensagens de JCL e execução registradas para análise de falhas
- Identificação única do job (JOB01598) para rastreamento em logs do sistema

Dependências:
- Programa FTP disponível no ambiente mainframe
- Permissões de submissão de job para o usuário
- Fila de jobs do mainframe operacional
- Sistema de notificação de jobs funcional

Casos Extremos:
- Se o job exceder 1440 minutos, será cancelado automaticamente
- Se a memória alocada (2048K) for insuficiente, o job falhará com erro de memória
- Se o usuário não tiver permissões para submeter jobs, a submissão será rejeitada
- Se o sistema de notificação estiver indisponível, o usuário não receberá confirmação de conclusão
 

#### Referências
<div class="badges">
  <a href="/BATCH/FTPJCLS" class="badge">FTPJCLS</a>
</div>
 
 
 