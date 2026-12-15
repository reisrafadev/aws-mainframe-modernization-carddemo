# Processamento em Lote de Dados de Tipos de Transação com Backup e Migração para VSAM

## História de Usuário
Como um administrador de sistema de gerenciamento de cartão de crédito, eu quero processar em lote dados de tipos de transação e suas categorias, incluindo leitura sequencial, carregamento em banco de dados, backup de versões anteriores e migração para estrutura VSAM indexada, para que eu possa manter um histórico completo de dados, garantir integridade referencial e otimizar o acesso aos dados de tipos de transação através de indexação.


## Critérios de Aceitação

1. DADO um arquivo de entrada contendo registros de tipos de transação com formato válido (coluna 1: tipo de operação, colunas 2-3: código numérico 00-99, colunas 4-53: descrição até 50 caracteres) QUANDO o programa inicia a leitura sequencial ENTÃO cada registro deve ser lido sequencialmente até EOF, linhas comentadas (iniciadas com '*') devem ser ignoradas, e o status de abertura do arquivo deve ser validado retornando erro se diferente de '00'

2. DADO que o arquivo de entrada foi lido com sucesso QUANDO o carregamento em massa na tabela TRANSACTION_TYPE é executado através do utilitário DSNTEP4 ENTÃO os dados devem ser inseridos no banco de dados CARDDEMO, a execução deve ser condicional apenas após sucesso da criação do banco de dados (COND=(0,NE)), e mensagens de erro devem ser capturadas em SYSPRINT, SYSTSPRT e SYSUDUMP

3. DADO que o carregamento de tipos de transação foi concluído com sucesso QUANDO o carregamento em massa na tabela TRANSACTION_TYPE_CATEGORY é executado ENTÃO os dados de categorias devem ser inseridos no banco de dados CARDDEMO, a execução deve ser condicional após sucesso das etapas anteriores (COND=(0,NE)), e a integridade referencial deve ser mantida

4. DADO que existem dados anteriores nos arquivos TRANTYPE.PS e TRANCATG.PS QUANDO a etapa de backup é executada ENTÃO o arquivo TRANTYPE.PS deve ser copiado para uma nova geração GDG com sufixo (+1) usando IEBGENER, o arquivo TRANCATG.PS deve ser copiado para seu respectivo GDG, ambos com especificações LRECL=60, RECFM=FB, BLKSIZE=600, e a execução deve ser condicional ao sucesso da etapa anterior (COND=(0,NE))

5. DADO que os backups foram criados com sucesso QUANDO a etapa de limpeza de arquivos anteriores é executada ENTÃO os arquivos TRANTYPE.PS e TRANCATG.PS devem ser deletados com DISP=(MOD,DELETE,DELETE), a execução deve ser condicional (COND=(0,NE)), e se os arquivos não existirem nenhum erro deve ser gerado

6. DADO que os dados foram carregados no DB2 QUANDO a extração de dados da tabela TRANSACTION_TYPE é executada ENTÃO os dados devem ser formatados em arquivo sequencial TRANTYPE.PS com 60 caracteres por registro (TR_TYPE + TR_DESCRIPTION em CHAR(50) + 8 zeros), ordenados por TR_TYPE crescente, com RECFM=FB, LRECL=60, BLKSIZE=600, e a execução deve ser condicional (COND=(0,NE))

7. DADO que a extração de tipos de transação foi bem-sucedida QUANDO a extração de dados da tabela TRANSACTION_TYPE_CATEGORY é executada ENTÃO os dados devem ser formatados em arquivo sequencial TRANCATG.PS com 60 caracteres por registro (TRC_TYPE_CODE + TRC_TYPE_CATEGORY + TRC_CAT_DATA em CHAR(50) + 4 zeros), ordenados por TRC_TYPE_CODE e TRC_TYPE_CATEGORY crescentes, com RECFM=FB, LRECL=60, BLKSIZE=600, e a execução deve ser condicional (COND=(4,LT))

8. DADO que o arquivo TRANTYPE.PS contém dados válidos QUANDO a exclusão de arquivo VSAM existente é executada ENTÃO o cluster VSAM 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS' deve ser deletado usando IDCAMS com comando DELETE CLUSTER, o comando SET MAXCC=0 deve garantir código de retorno 0 mesmo se o arquivo não existir, e nenhum erro deve interromper o processamento

9. DADO que o arquivo VSAM anterior foi removido QUANDO a criação de novo arquivo VSAM KSDS é executada ENTÃO um cluster VSAM denominado 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS' deve ser criado com alocação de 1 cilindro primário e 5 cilindros secundários no volume 'AWSHJ1', chave de 2 bytes na posição 0, tamanho de registro fixo em 60 bytes, SHAREOPTIONS(1 4), ERASE habilitado, e estrutura de índice automática

10. DADO que o arquivo VSAM KSDS foi criado com sucesso QUANDO a migração de dados do arquivo sequencial para VSAM é executada ENTÃO o comando REPRO do IDCAMS deve copiar todos os registros de 'AWS.M2.CARDDEMO.TRANTYPE.PS' para 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS', cada registro deve ser indexado automaticamente pela chave de 2 bytes, e nenhum registro deve ser perdido ou corrompido

11. DADO que o arquivo de entrada contém operações de manutenção (ADD, DELETE, UPDATE) QUANDO o programa COBTUPDT processa o arquivo ENTÃO operações ADD devem inserir novos tipos de transação, operações UPDATE devem modificar registros existentes, operações DELETE devem remover registros, linhas comentadas (coluna 1 = '*') devem ser ignoradas, e registros duplicados em ADD devem ser rejeitados com erro registrado

12. DADO que o programa COBTUPDT está processando registros QUANDO validação de entrada é realizada ENTÃO o código de operação (coluna 1) deve ser validado como A, D, U ou *, o tipo de transação (colunas 2-3) deve ser validado como numérico entre 00-99, a descrição (colunas 4-53) deve aceitar até 50 caracteres alfanuméricos, e registros malformados devem gerar avisos no relatório SYSTSPRT

13. DADO que o programa COBTUPDT está executando operações de DELETE QUANDO um tipo de transação está associado a transações ativas ENTÃO a deleção deve ser bloqueada para manter integridade referencial, um erro deve ser registrado no arquivo de saída, e o processamento deve continuar com registros subsequentes

14. DADO que o arquivo de entrada está vazio ou contém apenas comentários QUANDO o job é executado ENTÃO o programa deve executar sem erros críticos, nenhuma alteração deve ser realizada no banco de dados, e um código de retorno de sucesso deve ser retornado

15. DADO que o processamento em lote foi concluído QUANDO o relatório de execução é gerado ENTÃO o arquivo SYSTSPRT deve conter detalhes de cada operação realizada, erros de validação devem ser listados com número da linha problemática, códigos de retorno devem indicar status geral (sucesso, avisos ou falhas críticas), e o relatório deve ser adequado para auditoria e monitoramento

16. DADO que o job JCL foi configurado com todas as dependências QUANDO a execução completa do processamento em lote é realizada ENTÃO a sequência de etapas deve ser: leitura sequencial → carregamento DB2 tipos → carregamento DB2 categorias → backup TRANTYPE → backup TRANCATG → limpeza arquivos → extração TRANSACTION_TYPE → extração TRANSACTION_TYPE_CATEGORY → exclusão VSAM → criação VSAM → migração para VSAM, cada etapa deve ser condicional ao sucesso da anterior, e o job deve ser auditável através de logs e relatórios

17. DADO que o arquivo de entrada contém registros com descrições maiores que 50 caracteres QUANDO a extração de dados do DB2 é realizada ENTÃO as descrições devem ser truncadas automaticamente pelo CAST para CHAR(50), o preenchimento com espaços deve ser aplicado para manter 60 caracteres por registro, e nenhum dado deve ser perdido além do truncamento esperado

18. DADO que a conexão com o banco de dados DB2 sistema DAZ1 falha QUANDO a extração de dados é tentada ENTÃO o programa deve retornar código de erro apropriado, a próxima etapa não deve ser executada, SYSUDUMP deve capturar informações de diagnóstico, e SYSTSPRT deve conter mensagens de erro descritivas

19. DADO que o volume 'AWSHJ1' não possui espaço disponível QUANDO a criação do arquivo VSAM é tentada ENTÃO a operação deve falhar com mensagem de erro apropriada, o cluster VSAM não deve ser criado parcialmente, e o processamento subsequente deve ser bloqueado pela condição COND=(0,NE)

20. DADO que o arquivo sequencial TRANTYPE.PS contém registros com tamanho diferente de 60 bytes QUANDO a migração para VSAM é executada ENTÃO o comando REPRO deve detectar a incompatibilidade, um erro deve ser gerado, e nenhum registro deve ser inserido no arquivo VSAM de destino
 
 


## Cenários de Teste

1. Verificar que a leitura sequencial processa corretamente um arquivo com 100 registros válidos, 5 linhas comentadas e 2 linhas em branco, confirmando que apenas os 100 registros válidos são processados e as linhas comentadas são ignoradas

2. Confirmar que o carregamento em massa na tabela TRANSACTION_TYPE através do DSNTEP4 insere todos os registros sem duplicação, mantém a integridade dos dados e retorna código de sucesso quando o banco de dados CARDDEMO está disponível

3. Validar que o carregamento em massa na tabela TRANSACTION_TYPE_CATEGORY respeita a integridade referencial, rejeitando categorias cujo tipo de transação não existe na tabela TRANSACTION_TYPE

4. Verificar que o backup do arquivo TRANTYPE.PS cria uma nova geração GDG com sufixo (+1), mantém as 5 gerações mais recentes conforme LIMIT(5), e descarta automaticamente gerações antigas

5. Confirmar que o backup do arquivo TRANCATG.PS funciona de forma independente e paralela ao backup de TRANTYPE.PS, ambos criando gerações GDG com especificações corretas

6. Validar que a limpeza de arquivos anteriores deleta TRANTYPE.PS e TRANCATG.PS sem gerar erros mesmo se os arquivos não existirem, e libera o espaço em disco automaticamente

7. Verificar que a extração de dados da tabela TRANSACTION_TYPE formata corretamente cada registro com 60 caracteres (TR_TYPE + TR_DESCRIPTION em CHAR(50) + 8 zeros), ordena por TR_TYPE crescente, e cria arquivo TRANTYPE.PS com RECFM=FB

8. Confirmar que a extração de dados da tabela TRANSACTION_TYPE_CATEGORY formata corretamente cada registro com 60 caracteres (TRC_TYPE_CODE + TRC_TYPE_CATEGORY + TRC_CAT_DATA em CHAR(50) + 4 zeros), ordena por TRC_TYPE_CODE e TRC_TYPE_CATEGORY, e cria arquivo TRANCATG.PS

9. Validar que a exclusão de arquivo VSAM existente remove completamente o cluster 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS' sem deixar resíduos, e não gera erro se o arquivo não existir

10. Verificar que a criação de arquivo VSAM KSDS cria estrutura com chave de 2 bytes na posição 0, tamanho de registro fixo 60 bytes, alocação de 1 cilindro primário + 5 secundários, e índice automático funcional

11. Confirmar que a migração de dados para VSAM copia todos os registros do arquivo sequencial sem perda ou corrupção, indexa corretamente pela chave de 2 bytes, e permite acesso rápido aos dados através do índice

12. Validar que o programa COBTUPDT processa corretamente operação ADD para inserir novo tipo de transação com código 01 e descrição 'Compra em Loja Física', rejeitando duplicatas com mensagem de erro

13. Verificar que o programa COBTUPDT processa corretamente operação UPDATE para modificar descrição de tipo de transação existente, atualizando o registro no banco de dados

14. Confirmar que o programa COBTUPDT processa corretamente operação DELETE para remover tipo de transação que não está associado a transações ativas, bloqueando a deleção se houver referências ativas

15. Validar que linhas comentadas (coluna 1 = '*') são ignoradas pelo programa COBTUPDT e não geram erros ou avisos

16. Verificar que registros com código de operação inválido (diferente de A, D, U, *) geram aviso no relatório SYSTSPRT com número da linha problemática

17. Confirmar que registros com tipo de transação fora do intervalo 00-99 são rejeitados com mensagem de erro descritiva

18. Validar que descrições com mais de 50 caracteres são aceitas mas truncadas para 50 caracteres no banco de dados

19. Verificar que o arquivo de entrada vazio é processado sem erros críticos, retornando código de sucesso e não realizando alterações

20. Confirmar que o relatório SYSTSPRT contém detalhes de cada operação (ADD, UPDATE, DELETE), lista erros com contexto completo, e fornece resumo final com contagem de operações bem-sucedidas e falhadas

21. Validar que a sequência completa de etapas do job JCL executa na ordem correta, respeitando todas as condições COND=(0,NE) e COND=(4,LT), e gera logs auditáveis em cada etapa

22. Verificar que descrições com menos de 50 caracteres são preenchidas com espaços para manter 60 caracteres por registro na extração do DB2

23. Confirmar que a falha de conexão com DB2 sistema DAZ1 retorna código de erro apropriado, impede execução de etapas subsequentes, e registra mensagens de diagnóstico em SYSTSPRT e SYSUDUMP

24. Validar que a falta de espaço em disco no volume 'AWSHJ1' impede a criação do arquivo VSAM e retorna mensagem de erro clara

25. Verificar que registros com tamanho diferente de 60 bytes no arquivo sequencial causam falha na migração para VSAM com mensagem de erro apropriada

26. Confirmar que o programa COBTUPDT mantém integridade referencial ao tentar deletar tipo de transação associado a transações ativas, bloqueando a operação e registrando erro

27. Validar que múltiplas categorias para o mesmo tipo de transação são extraídas corretamente como registros separados no arquivo TRANCATG.PS

28. Verificar que o arquivo VSAM criado permite acesso rápido através de índice, suporta SHAREOPTIONS(1 4) para leitura concorrente, e mantém dados seguros com ERASE habilitado

29. Confirmar que o GDG para backup de tipos de transação mantém histórico de 5 gerações, descartando automaticamente gerações antigas quando limite é atingido

30. Validar que o processamento em lote é idempotente, permitindo re-execução sem corrupção de dados ou duplicação de registros
 
 

 


## Subtarefas

### Leitura Sequencial de Registros de Tipos de Transação

Esta subtarefa é responsável pela leitura sequencial de registros de um arquivo de entrada (TR-RECORD) contendo informações sobre tipos de transação. O programa abre o arquivo em modo sequencial e lê cada registro até encontrar o final do arquivo (EOF). Cada registro contém três campos: INPUT-REC-TYPE (1 caractere - tipo de operação), INPUT-REC-NUMBER (2 caracteres - código do tipo de transação) e INPUT-REC-DESC (50 caracteres - descrição do tipo de transação). O processo continua até que a flag LASTREC seja definida como 'Y', indicando o fim do arquivo. A validação do status de abertura do arquivo (WS-INF-STATUS) verifica se a operação foi bem-sucedida (status '00'). Caso contrário, uma mensagem de erro é exibida. Cada registro lido é armazenado em WS-INPUT-REC para processamento subsequente. O programa trata linhas comentadas (iniciadas com '*') ignorando-as durante o processamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COBTUPDT" class="badge">COBTUPDT</a>
</div>
 

### Carregamento de Dados da Tabela de Tipos de Transação

Esta subtarefa carrega dados na tabela de tipos de transação (TRANSACTION_TYPE) utilizando o utilitário DSNTEP4 do DB2. O processo é executado pelo programa IKJEFT01 com DYNAMNBR=20 e condição COND=(0,NE), significando que a etapa será executada apenas se nenhuma etapa anterior terminar com código de retorno 0. As regras de negócio incluem: (1) Leitura de dados de entrada do arquivo AWS.M2.CARDDEMO.CNTL(DB2LTTYP) contendo registros de tipos de transação; (2) Utilização de configuração DSNTEP4 armazenada em AWS.M2.CARDDEMO.CNTL(DB2TEP41); (3) Carregamento em massa dos dados na tabela de tipos de transação do banco de dados CARDDEMO; (4) Execução condicional apenas após sucesso da criação do banco de dados. A validação de entrada verifica a existência e integridade do arquivo de dados DB2LTTYP e da configuração DB2TEP41. O tratamento de erros captura mensagens através de SYSPRINT, SYSTSPRT e SYSUDUMP. Dependências incluem a conclusão bem-sucedida da etapa de criação do banco de dados (CRCRDDB) e a disponibilidade dos arquivos de dados de tipos de transação.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREADB2" class="badge">CREADB2</a>
</div>
 

### Carregamento de Dados da Tabela de Categorias de Tipos de Transação

Esta subtarefa carrega dados na tabela de categorias de tipos de transação (TRANSACTION_TYPE_CATEGORY) utilizando o utilitário DSNTEP4 do DB2. O processo é executado pelo programa IKJEFT01 com DYNAMNBR=20 e condição COND=(0,NE), garantindo execução apenas após sucesso das etapas anteriores. As regras de negócio implementadas incluem: (1) Leitura de dados de entrada do arquivo AWS.M2.CARDDEMO.CNTL(DB2LTCAT) contendo registros de categorias de tipos de transação; (2) Utilização de configuração DSNTEP4 armazenada em AWS.M2.CARDDEMO.CNTL(DB2TEP41); (3) Carregamento em massa dos dados na tabela de categorias de tipos de transação; (4) Execução condicional após sucesso das etapas anteriores. A validação de entrada verifica a existência e integridade do arquivo de dados DB2LTCAT e da configuração DB2TEP41. O tratamento de erros captura mensagens através de SYSPRINT, SYSTSPRT e SYSUDUMP. Dependências incluem a conclusão bem-sucedida da etapa de carregamento de tipos de transação (LDTTYPE) e a disponibilidade dos arquivos de dados de categorias de tipos de transação. Esta subtarefa é crítica para estabelecer a estrutura de categorização de transações necessária para o funcionamento do sistema de gerenciamento de cartão de crédito.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CREADB2" class="badge">CREADB2</a>
</div>
 

### Criação de Grupos de Dados Geracionais (GDG) para Tipos de Transação

Este subtask é responsável pela criação e configuração de um Grupo de Dados Geracional (GDG) para armazenar backups de dados de tipos de transação. O componente utiliza o programa IDCAMS para definir a estrutura GDG com o nome 'AWS.M2.CARDDEMO.TRANTYPE.BKUP'. A configuração estabelece um limite de 5 gerações (LIMIT(5)), o que significa que apenas as 5 versões mais recentes do dataset serão mantidas, com as versões antigas sendo automaticamente descartadas (SCRATCH). Após a criação da estrutura GDG, o sistema copia dados do dataset de origem 'AWS.M2.CARDDEMO.TRANTYPE.PS' para a primeira geração do backup usando o programa IEBGENER. O dataset de destino é configurado com características específicas: comprimento de registro (LRECL) de 60 bytes, formato de registro fixo bloqueado (RECFM=FB), tamanho de bloco (BLKSIZE) de 600 bytes, e alocação de espaço de 1 trilha com 1 trilha adicional (SPACE=(TRK,(1,1),RLSE)). O mecanismo de condição (COND=(0,NE)) garante que o STEP20 só será executado se o STEP10 completar com código de retorno diferente de zero, implementando tratamento de erro. Dependências incluem a existência prévia do dataset de origem e acesso aos recursos de armazenamento do mainframe.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DEFGDGD" class="badge">DEFGDGD</a>
</div>
 

### Processamento em Lote de Manutenção de Tabela de Transações DB2

Este subtask implementa um job JCL (Job Control Language) que executa um programa COBOL (COBTUPDT) para realizar operações de manutenção em lote na tabela de transações do DB2. O componente permite que administradores do sistema insiram, atualizem ou removam registros de tipos de transação através de um arquivo de entrada estruturado.

Regras de Negócio Implementadas:
- Suporta três operações principais: ADD (Adicionar), DELETE (Deletar) e UPDATE (Atualizar)
- Permite comentários no arquivo de entrada através do caractere '*' na coluna 1
- Cada registro de transação possui um tipo numérico (colunas 2-3) e uma descrição (colunas 4-53)

Estrutura do Arquivo de Entrada (INPFILE):
- Coluna 1: Código de operação (A=Adicionar, D=Deletar, U=Atualizar, *=Comentário)
- Colunas 2-3: Tipo de Transação (valor numérico de 00 a 99)
- Colunas 4-53: Descrição da Transação (até 50 caracteres)

Exemplo de Entrada:
A01Compra em Loja Física
U02Compra Online - Atualizado
D03
*Esta é uma linha de comentário

Validação de Entrada:
- O código de operação (coluna 1) deve ser um dos valores permitidos: A, D, U ou *
- O tipo de transação (colunas 2-3) deve ser um valor numérico válido entre 00 e 99
- A descrição (colunas 4-53) pode conter até 50 caracteres alfanuméricos
- Linhas iniciadas com '*' são ignoradas como comentários

Tratamento de Casos Extremos:
- Registros duplicados: Ao tentar adicionar um tipo de transação que já existe, o sistema rejeita a operação e registra um erro
- Deleção de registros em uso: Se um tipo de transação está associado a transações ativas, a deleção é bloqueada para manter integridade referencial
- Arquivo vazio: Se o arquivo de entrada não contém registros válidos, o job executa sem erros mas não realiza nenhuma alteração
- Registros malformados: Linhas que não seguem o formato esperado são ignoradas ou geram avisos no relatório de execução

Mecanismo de Tratamento de Erros:
- O programa COBTUPDT valida cada registro antes de executar a operação
- Erros de validação são registrados no arquivo de saída SYSTSPRT com detalhes da linha problemática
- O job continua processando registros subsequentes mesmo após encontrar erros
- Códigos de retorno indicam o status geral da execução (sucesso, avisos ou falhas críticas)

Dependências e Integrações:
- Depende do programa COBOL COBTUPDT para executar a lógica de processamento
- Utiliza o plano DB2 'CARDDEMO' para acessar a tabela de transações
- Requer acesso às bibliotecas DB2 (SDSNLOAD, SDSNEXIT) e à biblioteca de programas (AWS.M2.CARDDEMO.LOADLIB)
- Utiliza a biblioteca DBRMLIB (Database Request Module Library) que contém os módulos compilados de acesso ao DB2
- Conecta-se ao sistema DB2 'DAZ1' para executar as operações de banco de dados
- O arquivo de entrada INPFILE deve estar disponível e acessível no momento da execução
- Gera relatório de execução em SYSTSPRT para auditoria e monitoramento
 

#### Referências
<div class="badges">
  <a href="/BATCH/MNTTRDB2" class="badge">MNTTRDB2</a>
</div>
 

### Backup de Arquivo de Tipo de Transação

Esta subtarefa realiza o backup da versão anterior do arquivo de tipos de transação (TRANTYPE.PS) para um arquivo Generation Data Group (GDG) antes de processar novos dados. O componente utiliza o utilitário IEBGENER para copiar o arquivo existente para uma nova geração de backup com o sufixo (+1), criando um histórico de versões anteriores.

Regras de Negócio:
- O backup é executado apenas se a etapa anterior foi bem-sucedida (COND=(0,NE))
- O arquivo de backup é catalogado automaticamente no GDG para rastreamento histórico
- Especificações do arquivo: LRECL=60 (comprimento de registro fixo), RECFM=FB (formato de bloco fixo), BLKSIZE=600 (tamanho de bloco)
- Alocação de espaço: 1 trilha (TRK) primária e 1 trilha secundária com liberação automática (RLSE)

Edge Cases e Tratamento:
- Se o arquivo TRANTYPE.PS não existir, a etapa falha graciosamente sem impactar etapas subsequentes
- A condição COND=(0,NE) garante que o backup só ocorra se a etapa anterior não retornar código de retorno 0
- Espaço alocado é automaticamente liberado após a conclusão (RLSE)

Validação e Restrições:
- O arquivo de origem deve estar disponível com DISP=SHR (compartilhado)
- O novo arquivo de backup deve ser criado com DISP=(NEW,CATLG) para garantir que seja um novo arquivo catalogado

Dependências:
- Depende da existência prévia do arquivo TRANTYPE.PS
- Depende do utilitário IEBGENER do mainframe
- Integra-se com o sistema de GDG do mainframe para versionamento automático
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>
</div>
 

### Backup de Arquivo de Categoria de Tipo de Transação

Esta subtarefa realiza o backup da versão anterior do arquivo de categorias de tipos de transação (TRANCATG.PS) para um arquivo Generation Data Group (GDG) antes de processar novos dados. Similar ao backup de tipos de transação, utiliza o utilitário IEBGENER para preservar o histórico de dados de categorias.

Regras de Negócio:
- O backup é executado apenas se a etapa anterior foi bem-sucedida (COND=(0,NE))
- O arquivo de backup é catalogado automaticamente no GDG com sufixo (+1)
- Especificações do arquivo: LRECL=60 (comprimento de registro fixo), RECFM=FB (formato de bloco fixo), BLKSIZE=600 (tamanho de bloco)
- Alocação de espaço: 1 trilha (TRK) primária e 1 trilha secundária com liberação automática (RLSE)

Edge Cases e Tratamento:
- Se o arquivo TRANCATG.PS não existir, a etapa falha graciosamente
- A condição COND=(0,NE) garante execução condicional baseada no sucesso da etapa anterior
- Espaço alocado é automaticamente liberado após conclusão

Validação e Restrições:
- O arquivo de origem deve estar disponível com DISP=SHR (compartilhado)
- O novo arquivo de backup deve ser criado com DISP=(NEW,CATLG)

Dependências:
- Depende da existência prévia do arquivo TRANCATG.PS
- Depende do utilitário IEBGENER do mainframe
- Integra-se com o sistema de GDG para versionamento automático
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>
</div>
 

### Limpeza de Arquivos de Execução Anterior

Esta subtarefa remove os arquivos de dados de tipos de transação e categorias de tipos de transação da execução anterior para preparar o ambiente para novos dados. Utiliza o utilitário IEFBR14 (programa nulo) com disposições de arquivo para deletar dados.

Regras de Negócio:
- A limpeza é executada apenas se as etapas anteriores foram bem-sucedidas (COND=(0,NE))
- Dois arquivos são deletados: TRANTYPE.PS e TRANCATG.PS
- Disposição de arquivo: DISP=(MOD,DELETE,DELETE) garante que o arquivo seja modificado, deletado após sucesso e deletado após falha
- Alocação de espaço: 1 trilha (TRK) primária e 1 trilha secundária

Edge Cases e Tratamento:
- Se os arquivos não existirem, o IEFBR14 não gera erro (comportamento esperado)
- A condição COND=(0,NE) garante que a limpeza só ocorra se as etapas anteriores forem bem-sucedidas
- Falhas na limpeza não interrompem o processamento subsequente

Validação e Restrições:
- Ambos os arquivos devem estar em UNIT=SYSDA (disco DASD)
- A disposição DELETE garante que nenhum dado seja retido após a operação

Dependências:
- Depende do utilitário IEFBR14 do mainframe
- Depende do sucesso das etapas anteriores de backup (STEP10 e STEP20)
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>
</div>
 

### Extração de Dados de Tipos de Transação do DB2

Esta subtarefa extrai dados da tabela TRANSACTION_TYPE do banco de dados DB2 (CARDDEMO.TRANSACTION_TYPE) e os formata em um arquivo sequencial (TRANTYPE.PS) para uso em relatórios de transações. A extração utiliza o programa IKJEFT01 (TSO/ISPF) com SQL dinâmico.

Regras de Negócio:
- Execução condicional: COND=(0,NE) garante que a extração ocorra apenas se as etapas anteriores forem bem-sucedidas
- Consulta SQL: SELECT com CAST e CONCAT para formatar dados
- Formato de saída: Cada registro tem 60 caracteres (CHAR(60))
- Estrutura do registro:
  * Campo 1: TR_TYPE (tipo de transação)
  * Campo 2: TR_DESCRIPTION (descrição da transação, convertida para CHAR(50))
  * Campo 3: Preenchimento com 8 zeros ('0') para alinhamento
  * Total: 60 caracteres por registro
- Ordenação: Dados ordenados por TR_TYPE em ordem crescente
- Formato de arquivo: RECFM=FB (registro de comprimento fixo), LRECL=60, BLKSIZE=600
- Alocação de espaço: 1 trilha (TRK) primária e 1 trilha secundária com liberação automática (RLSE)

Cálculos e Exemplos:
- Exemplo de registro formatado:
  * TR_TYPE = "01"
  * TR_DESCRIPTION = "PURCHASE" (8 caracteres)
  * Resultado: "01PURCHASE" + 42 espaços + 8 zeros = 60 caracteres
  * Fórmula: CONCAT(CONCAT(TR_TYPE, CAST(TR_DESCRIPTION AS CHAR(50))), REPEAT('0',8))

Edge Cases e Tratamento:
- Se a tabela TRANSACTION_TYPE estiver vazia, um arquivo vazio é criado (sem erro)
- Se a conexão DB2 falhar, o programa retorna código de erro e a etapa subsequente (STEP50) não é executada
- Descrições com mais de 50 caracteres são truncadas automaticamente pelo CAST
- Descrições com menos de 50 caracteres são preenchidas com espaços

Validação e Restrições:
- Conexão DB2 obrigatória ao sistema DAZ1
- Tabela CARDDEMO.TRANSACTION_TYPE deve existir e estar acessível
- Usuário executando o job deve ter permissões SELECT na tabela
- Bibliotecas STEPLIB obrigatórias: OEM.DB2.DAZ1.RUNLIB.LOAD e OEMA.DB2.VERSIONA.SDSNLOAD

Tratamento de Erros:
- Código de retorno 0: Sucesso
- Código de retorno 4: Aviso (execução continua)
- Código de retorno > 4: Erro (próxima etapa não executa)
- SYSUDUMP captura dump de memória em caso de abend
- SYSTSPRT captura saída de diagnóstico do TSO

Dependências:
- Depende do programa IKJEFT01 (TSO/ISPF)
- Depende do programa DSNTIAUL (DB2 Unload Utility)
- Depende da disponibilidade do banco de dados DB2 sistema DAZ1
- Depende da tabela CARDDEMO.TRANSACTION_TYPE
- Depende das bibliotecas de carga DB2 (STEPLIB)
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>
</div>
 

### Extração de Dados de Categorias de Tipos de Transação do DB2

Esta subtarefa extrai dados da tabela TRANSACTION_TYPE_CATEGORY do banco de dados DB2 (CARDDEMO.TRANSACTION_TYPE_CATEGORY) e os formata em um arquivo sequencial (TRANCATG.PS) para uso em relatórios de transações. A extração utiliza o programa IKJEFT01 (TSO/ISPF) com SQL dinâmico.

Regras de Negócio:
- Execução condicional: COND=(4,LT) garante que a extração ocorra apenas se a etapa anterior retornar código de retorno menor que 4 (sucesso ou aviso)
- Consulta SQL: SELECT com concatenação de múltiplos campos
- Formato de saída: Cada registro tem 60 caracteres (CHAR(60))
- Estrutura do registro:
  * Campo 1: TRC_TYPE_CODE (código do tipo de transação)
  * Campo 2: TRC_TYPE_CATEGORY (categoria do tipo de transação)
  * Campo 3: TRC_CAT_DATA (dados da categoria, convertidos para CHAR(50))
  * Campo 4: Preenchimento com 4 zeros ('0') para alinhamento
  * Total: 60 caracteres por registro
- Ordenação: Dados ordenados primeiro por TRC_TYPE_CODE, depois por TRC_TYPE_CATEGORY em ordem crescente
- Formato de arquivo: RECFM=FB (registro de comprimento fixo), LRECL=60, BLKSIZE=600
- Alocação de espaço: 1 trilha (TRK) primária e 1 trilha secundária com liberação automática (RLSE)

Cálculos e Exemplos:
- Exemplo de registro formatado:
  * TRC_TYPE_CODE = "01"
  * TRC_TYPE_CATEGORY = "A"
  * TRC_CAT_DATA = "RETAIL" (6 caracteres)
  * Resultado: "01A" + "RETAIL" + 44 espaços + 4 zeros = 60 caracteres
  * Fórmula: TRC_TYPE_CODE || TRC_TYPE_CATEGORY || CAST(TRC_CAT_DATA AS CHAR(50)) || REPEAT('0',4)

Edge Cases e Tratamento:
- Se a tabela TRANSACTION_TYPE_CATEGORY estiver vazia, um arquivo vazio é criado (sem erro)
- Se a conexão DB2 falhar, o programa retorna código de erro
- Dados com mais de 50 caracteres são truncados automaticamente pelo CAST
- Dados com menos de 50 caracteres são preenchidos com espaços
- Múltiplas categorias para o mesmo tipo de transação são incluídas como registros separados

Validação e Restrições:
- Conexão DB2 obrigatória ao sistema DAZ1
- Tabela CARDDEMO.TRANSACTION_TYPE_CATEGORY deve existir e estar acessível
- Usuário executando o job deve ter permissões SELECT na tabela
- Bibliotecas STEPLIB obrigatórias: OEM.DB2.DAZ1.RUNLIB.LOAD e OEMA.DB2.VERSIONA.SDSNLOAD

Tratamento de Erros:
- Código de retorno 0: Sucesso
- Código de retorno 4: Aviso (execução continua)
- Código de retorno > 4: Erro (job termina)
- SYSUDUMP captura dump de memória em caso de abend
- SYSTSPRT captura saída de diagnóstico do TSO

Dependências:
- Depende do programa IKJEFT01 (TSO/ISPF)
- Depende do programa DSNTIAUL (DB2 Unload Utility)
- Depende da disponibilidade do banco de dados DB2 sistema DAZ1
- Depende da tabela CARDDEMO.TRANSACTION_TYPE_CATEGORY
- Depende das bibliotecas de carga DB2 (STEPLIB)
- Depende do sucesso da etapa anterior (STEP40) para execução
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANEXTR" class="badge">TRANEXTR</a>
</div>
 

### Exclusão de Arquivo VSAM Existente de Tipos de Transação

Esta subtarefa é responsável pela limpeza e remoção de qualquer arquivo VSAM (Virtual Storage Access Method) de tipos de transação pré-existente antes de criar uma nova estrutura. O componente executa o programa IDCAMS (IBM Data Class Access Method Services) para deletar o cluster VSAM denominado 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS'. A operação utiliza a instrução DELETE com a opção CLUSTER para remover completamente a estrutura de dados indexada. O comando SET MAXCC = 0 garante que o código de retorno máximo seja resetado para 0, permitindo que o job continue mesmo se o arquivo não existir (tratamento de erro gracioso). Esta abordagem evita conflitos de duplicação e garante um estado limpo antes da criação de novos dados. A dependência principal é a disponibilidade do programa IDCAMS no ambiente mainframe e permissões adequadas para deletar recursos de armazenamento.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>
</div>
 

### Criação de Arquivo VSAM Indexado para Tipos de Transação

Esta subtarefa cria uma nova estrutura de arquivo VSAM do tipo KSDS (Keyed Sequential Data Set) para armazenar dados de tipos de transação. O comando DEFINE CLUSTER especifica os seguintes parâmetros: (1) Nome do cluster: 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS'; (2) Alocação de espaço: 1 cilindro primário e 5 cilindros secundários no volume 'AWSHJ1'; (3) Estrutura de chave: 2 bytes de comprimento começando na posição 0 do registro, permitindo indexação por tipo de transação; (4) Tamanho de registro: fixo em 60 bytes (tanto mínimo quanto máximo); (5) Opções de compartilhamento: SHAREOPTIONS(1 4) permite leitura concorrente mas escrita exclusiva; (6) Segurança: ERASE garante que dados antigos sejam apagados antes de reutilizar espaço; (7) Tipo de índice: INDEXED cria automaticamente estrutura de índice para acesso rápido. O arquivo é dividido em dois componentes: DATA (armazena registros de dados) e INDEX (armazena estrutura de índice). A validação implícita garante que o volume 'AWSHJ1' existe e possui espaço disponível. Dependências incluem disponibilidade do IDCAMS e permissões de alocação de espaço em disco.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>
</div>
 

### Migração de Dados de Tipos de Transação de Arquivo Sequencial para VSAM

Esta subtarefa transfere dados de tipos de transação de um arquivo sequencial (PS - Physical Sequential) para o arquivo VSAM recém-criado. O processo utiliza o comando REPRO (Reproduce) do IDCAMS com dois arquivos: (1) INFILE(TRANTYPE) - arquivo de entrada sequencial 'AWS.M2.CARDDEMO.TRANTYPE.PS' contendo dados brutos de tipos de transação em formato flat file; (2) OUTFILE(TTYPVSAM) - arquivo de saída VSAM 'AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS' que receberá os dados. O comando REPRO copia registros sequencialmente do arquivo de entrada e os insere no arquivo VSAM, utilizando automaticamente a chave definida (2 bytes na posição 0) para indexação. Validações implícitas incluem: verificação de que o arquivo sequencial de entrada existe e contém dados válidos; confirmação de que o arquivo VSAM de destino foi criado com sucesso e está acessível; validação de que cada registro possui exatamente 60 bytes conforme especificado. Tratamento de erros inclui falha se o arquivo de entrada não existir ou se houver incompatibilidade de tamanho de registro. Dependências incluem a existência prévia do arquivo sequencial 'AWS.M2.CARDDEMO.TRANTYPE.PS' e a conclusão bem-sucedida da subtarefa anterior de criação do VSAM.
 

#### Referências
<div class="badges">
  <a href="/BATCH/TRANTYPE" class="badge">TRANTYPE</a>
</div>
 
 
 