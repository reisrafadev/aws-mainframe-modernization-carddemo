# Migração Completa de Dados de Relacionamento Cliente-Conta-Cartão do IMS

## História de Usuário
Como um analista de migração de dados, eu quero migrar e exportar todos os registros de relacionamento cliente-conta-cartão do banco de dados IMS DBPAUTP0 para arquivos normalizados, de modo que os dados sejam preservados com integridade referencial e possam ser importados no novo sistema.


## Critérios de Aceitação

1. DADO que o banco de dados IMS DBPAUTP0 contém registros de relacionamento cliente-conta-cartão QUANDO o processo de migração é iniciado ENTÃO o dataset de saída anterior é removido completamente do catálogo do sistema

2. DADO que o dataset de saída AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0 precisa ser criado QUANDO a alocação é executada ENTÃO o dataset é alocado com LRECL=27990, RECFM=VB, BLKSIZE=0, 600 cilindros primários e 100 secundários, e catalogado com sucesso

3. DADO que os parâmetros de ativação do banco de dados precisam ser configurados QUANDO o arquivo DFSCTL é preparado ENTÃO a instrução 'SBPARM ACTIV=COND' é definida para ativação condicional do banco de dados

4. DADO que os arquivos de reconciliação IMS (RECON1, RECON2, RECON3) devem estar disponíveis QUANDO o descarregamento é iniciado ENTÃO todos os três arquivos são acessados com disposição SHR (compartilhado) e sua integridade é validada

5. DADO que áreas de trabalho temporária são necessárias QUANDO o programa DFSRRC00 é executado ENTÃO os datasets DFSWRK01 e DFSSRT01 são alocados como DUMMY para otimizar performance

6. DADO que o banco de dados DBPAUTP0 deve ser descarregado QUANDO o programa DFSRRC00 é executado com parâmetros ULU, DFSURGU0 ENTÃO todos os registros são extraídos em formato sequencial com LRECL=27990 e armazenados no dataset de saída

7. DADO que registros de referência cruzada (XREF) são lidos do arquivo XREF-INPUT QUANDO cada registro é processado ENTÃO um novo registro de exportação é criado com tipo 'X', timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'

8. DADO que registros XREF são exportados QUANDO o contador WS-XREF-RECORDS-EXPORTED é incrementado ENTÃO cada XREF exportado com sucesso é contabilizado e o status de validação é '00'

9. DADO que dados de referência cruzada precisam ser normalizados QUANDO os registros são extraídos do arquivo de exportação ENTÃO os campos EXP-XREF-CARD-NUM, EXP-XREF-CUST-ID e EXP-XREF-ACCT-ID são mapeados para XREF-CARD-NUM, XREF-CUST-ID e XREF-ACCT-ID

10. DADO que o arquivo XREFOUT deve ser criado QUANDO os dados normalizados são gravados ENTÃO o arquivo é alocado com RECFM=FB, LRECL=50, BLKSIZE=0, 25 trilhas iniciais e 10 trilhas adicionais (SPACE=(TRK,(25,10),RLSE))

11. DADO que cada referência cruzada é processada QUANDO o registro CARD-XREF-RECORD é inicializado e escrito ENTÃO o status de escrita é validado como '00' e WS-XREF-RECORDS-IMPORTED é incrementado

12. DADO que validações de integridade referencial devem ser aplicadas QUANDO registros XREF são processados ENTÃO referências cruzadas órfãs (apontando para cliente ou conta inexistente) são rejeitadas e registradas no ERROUT

13. DADO que regras de negócio de relacionamento devem ser garantidas QUANDO dados são migrados ENTÃO um cliente pode ter múltiplas contas, uma conta pode ter múltiplos cartões, e cada cartão está associado a exatamente uma conta e um cliente

14. DADO que não devem existir referências cruzadas duplicadas QUANDO dados são validados ENTÃO o sistema verifica se não existem registros duplicados com mesmo cliente-conta-cartão

15. DADO que o número de cartão deve estar em formato correto QUANDO registros XREF são validados ENTÃO o formato do número de cartão é verificado antes da importação

16. DADO que o arquivo XREF-INPUT atinge fim de arquivo QUANDO o status WS-XREF-EOF é igual a '10' ENTÃO o processamento sequencial é encerrado corretamente

17. DADO que erros podem ocorrer durante leitura ou escrita QUANDO uma falha é detectada ENTÃO uma mensagem de erro é exibida e o programa executa ABEND

18. DADO que o descarregamento do banco de dados pode falhar QUANDO um erro é capturado ENTÃO um dump de sistema (SYSUDUMP) é gerado com espaço de 605 bytes por registro, 500 registros primários e 500 secundários

19. DADO que múltiplas bibliotecas IMS devem estar acessíveis QUANDO o programa DFSRRC00 é executado ENTÃO as bibliotecas SDFSRESL, LOADLIB, PSBLIB e DBDLIB são acessadas com sucesso

20. DADO que o dataset de saída pode não ter espaço suficiente QUANDO registros são descarregados ENTÃO o sistema valida se há espaço suficiente antes de iniciar o descarregamento, e se falhar, o job é cancelado e o dataset é deletado automaticamente
 
 


## Cenários de Teste

1. Verificar que o dataset AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0 é completamente removido do catálogo quando a limpeza é executada antes de um novo processo

2. Confirmar que o dataset de saída é alocado com as especificações corretas (LRECL=27990, RECFM=VB, BLKSIZE=0) e catalogado com sucesso

3. Validar que o arquivo DFSCTL contém a instrução 'SBPARM ACTIV=COND' e que o parâmetro é aceito pelo programa DFSRRC00

4. Verificar que os arquivos RECON1, RECON2 e RECON3 são acessados com disposição SHR e sua integridade é validada antes do descarregamento

5. Confirmar que os datasets DFSWRK01 e DFSSRT01 são alocados como DUMMY e não consomem espaço de disco real

6. Validar que o programa DFSRRC00 descarrega todos os registros do banco de dados DBPAUTP0 com sucesso e armazena no dataset de saída

7. Verificar que cada registro XREF lido do arquivo XREF-INPUT gera um registro de exportação com tipo 'X', timestamp formatado, número de sequência incrementado, filial '0001' e região 'NORTH'

8. Confirmar que o contador WS-XREF-RECORDS-EXPORTED é incrementado corretamente para cada XREF exportado com status '00'

9. Validar que os campos EXP-XREF-CARD-NUM, EXP-XREF-CUST-ID e EXP-XREF-ACCT-ID são mapeados corretamente para XREF-CARD-NUM, XREF-CUST-ID e XREF-ACCT-ID

10. Verificar que o arquivo XREFOUT é criado com RECFM=FB, LRECL=50, BLKSIZE=0 e alocação de 25 trilhas iniciais com 10 trilhas adicionais

11. Confirmar que o registro CARD-XREF-RECORD é inicializado corretamente e escrito com validação de status '00'

12. Validar que WS-XREF-RECORDS-IMPORTED é incrementado para cada referência cruzada importada com sucesso

13. Verificar que referências cruzadas órfãs (apontando para cliente ou conta inexistente) são rejeitadas e registradas no ERROUT

14. Confirmar que referências cruzadas duplicadas (mesmo cliente-conta-cartão) são detectadas e rejeitadas

15. Validar que números de cartão em formato incorreto são rejeitados durante a validação

16. Verificar que o processamento sequencial é encerrado corretamente quando WS-XREF-EOF = '10'

17. Confirmar que uma mensagem de erro é exibida e o programa executa ABEND quando ocorre erro na leitura ou escrita

18. Validar que um dump de sistema (SYSUDUMP) é gerado com as especificações corretas quando o descarregamento falha

19. Verificar que as bibliotecas SDFSRESL, LOADLIB, PSBLIB e DBDLIB são acessadas com sucesso durante a execução

20. Confirmar que o sistema valida espaço suficiente antes de iniciar o descarregamento e cancela o job se não houver espaço

21. Validar que um cliente pode ter múltiplas contas e uma conta pode ter múltiplos cartões conforme as regras de negócio

22. Verificar que cada cartão está associado a exatamente uma conta e um cliente

23. Confirmar que o arquivo XREF-INPUT está disponível e aberto antes do processamento

24. Validar que a estrutura de dados CVACT03Y (copybook XREF) e CVEXPORT (copybook do registro de exportação) estão disponíveis

25. Verificar que o processamento de 1.000 registros XREF completa com sucesso e todos os contadores são incrementados corretamente

26. Confirmar que o processamento de 10.000 registros XREF não causa falha de espaço ou performance degradada

27. Validar que um cartão com número '4532123456789012' associado ao cliente '00012345' e conta '98765432' é processado corretamente

28. Verificar que campos XREF são copiados sem transformação durante o mapeamento

29. Confirmar que a falha na escrita causa ABEND conforme especificado no tratamento de erros
 
 

 


## Subtarefas

### Exportação de Registros de Referência Cruzada (XREF)

Esta subtarefa processa todos os registros de referência cruzada do arquivo XREF-INPUT, que estabelecem o relacionamento entre cartões, clientes e contas. Para cada registro XREF lido, um novo registro de exportação é criado com tipo 'X' (Cross-Reference), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'. Os campos mapeados incluem: número do cartão (XREF-CARD-NUM), ID do cliente (XREF-CUST-ID) e ID da conta (XREF-ACCT-ID). Estes registros são críticos para manter a integridade referencial durante a migração, pois estabelecem as ligações entre as três entidades principais. O processo lê sequencialmente até encontrar o status de fim de arquivo (WS-XREF-EOF = '10'). Cada registro é escrito com validação de status '00'. Se houver erro na leitura ou escrita, o programa exibe mensagem de erro e encerra. Um contador (WS-XREF-RECORDS-EXPORTED) é incrementado para cada XREF exportado com sucesso. A validação garante que o arquivo XREF-INPUT esteja disponível e aberto. As dependências incluem a estrutura de dados CVACT03Y (copybook XREF) e a estrutura CVEXPORT (copybook do registro de exportação).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Normalização e Separação de Dados de Referência Cruzada de Cartão

Esta subtarefa extrai e normaliza registros de referência cruzada (cross-reference) que mapeiam o relacionamento entre clientes, contas e cartões, gravando-os no arquivo XREFOUT (AWS.M2.CARDDEMO.CARDXREF.IMPORT). O arquivo de saída possui RECFM=FB, LRECL=50 (comprimento compacto de 50 bytes) e BLKSIZE=0. A alocação de espaço é de 25 trilhas iniciais com 10 trilhas adicionais (SPACE=(TRK,(25,10),RLSE)), refletindo o tamanho menor deste arquivo de referência. Os dados de XREF incluem tipicamente: ID de cliente, número de conta, número de cartão (ou identificador de cartão), e status do relacionamento. Validações: confirmação de que cada referência cruzada aponta para cliente e conta válidos já processados, verificação de que não existem referências cruzadas duplicadas (mesmo cliente-conta-cartão), validação de que o número de cartão está no formato correto. Regras de negócio: um cliente pode ter múltiplas contas, uma conta pode ter múltiplos cartões, cada cartão deve estar associado a exatamente uma conta e um cliente. Tratamento de erros: referências cruzadas órfãs (apontando para cliente ou conta inexistente) são rejeitadas e registradas no ERROUT. Dependência crítica: este arquivo depende da conclusão bem-sucedida do processamento de dados de cliente e conta, pois valida integridade referencial.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Processamento e Mapeamento de Registros de Referência Cruzada Cartão-Conta-Cliente

Extrai dados de referência cruzada (XREF) do registro de exportação e mapeia para o formato normalizado do arquivo de saída XREF-OUTPUT. Inicializa o registro CARD-XREF-RECORD com INITIALIZE. Realiza mapeamento de 3 campos essenciais que estabelecem o relacionamento entre cartão, cliente e conta: número do cartão (EXP-XREF-CARD-NUM → XREF-CARD-NUM), ID do cliente (EXP-XREF-CUST-ID → XREF-CUST-ID), e ID da conta (EXP-XREF-ACCT-ID → XREF-ACCT-ID). Este registro de referência cruzada é crítico para manter a integridade referencial entre as três entidades principais do sistema. Escreve o registro no arquivo XREF-OUTPUT com validação de status. Se o status não for '00', exibe mensagem de erro e executa ABEND. Incrementa WS-XREF-RECORDS-IMPORTED em 1 para cada referência cruzada importada com sucesso. Exemplo: um cartão com número '4532123456789012' pode estar associado ao cliente '00012345' e à conta '98765432'. Validação: todos os campos são copiados sem transformação. Tratamento de erros: falha na escrita causa ABEND. Dependências: estrutura EXPORT-RECORD com campos EXP-XREF-*, estrutura CARD-XREF-RECORD via COPY CVACT03Y, arquivo XREF-OUTPUT aberto em modo OUTPUT.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Limpeza de Dataset de Saída

Responsável pela exclusão segura do dataset de saída anterior antes de iniciar um novo processo de descarregamento de dados. O componente executa o programa IEFBR14 (utilidade padrão do mainframe para operações de dataset) com a disposição MOD (modificar) seguida de DELETE para remover completamente o dataset AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0 do catálogo do sistema. Este passo é crítico para evitar conflitos de dados duplicados e garantir que apenas dados atualizados sejam processados. A operação aloca espaço em trilhas (TRK) com zero blocos iniciais, indicando uma limpeza completa. Caso o dataset não exista, a operação falha graciosamente sem interromper o job. Dependências: Sistema de armazenamento SYSDA do mainframe.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 

### Descarregamento de Banco de Dados IMS (DBPAUTP0)

Executa o programa DFSRRC00 (utilidade de descarregamento de banco de dados IMS) para extrair dados da estrutura de banco de dados hierárquico DBPAUTP0 em formato sequencial. O programa utiliza parâmetros específicos: ULU (Unload Utility), DFSURGU0 (módulo de descarregamento), e DBPAUTP0 (identificador do banco de dados). O dataset de saída é configurado com especificações técnicas: LRECL=27990 (comprimento máximo de registro), RECFM=VB (formato de registro variável com blocos), BLKSIZE=0 (tamanho de bloco otimizado automaticamente), e espaço alocado de 32274 bytes por trilha com 600 cilindros primários e 100 secundários. A alocação utiliza RLSE (liberar espaço não utilizado) para otimizar armazenamento. O programa acessa múltiplas bibliotecas: SDFSRESL (biblioteca de recursos IMS), LOADLIB (programas customizados), PSBLIB (definições de programa), e DBDLIB (definições de banco de dados). Regra de negócio: O banco de dados DBPAUTP0 contém informações de autenticação e relacionamento de cartões que devem ser extraídas em sua totalidade para fins de migração. Tratamento de erros: Dump de sistema (SYSUDUMP) é capturado em caso de falha, com espaço de 605 bytes por registro, 500 registros primários e 500 secundários. Dependências: Bibliotecas IMS (OEMA.IMS.IMSP.SDFSRESL, OEM.IMS.IMSP.PSBLIB, OEM.IMS.IMSP.DBDLIB), datasets de banco de dados (OEM.IMS.IMSP.PAUTHDB, OEM.IMS.IMSP.PAUTHDBX), e arquivos de reconciliação (RECON1, RECON2, RECON3).
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 

### Alocação e Catalogação de Dataset de Saída

Gerencia a criação e catalogação do dataset de saída que receberá os dados descarregados do banco de dados IMS. O dataset AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0 é alocado com disposição (,CATLG,DELETE), significando: nenhuma ação se existir (primeira vírgula), catalogar o dataset após criação bem-sucedida, e deletar em caso de falha do job. A alocação especifica: UNIT=SYSDA (unidade de disco padrão), SPACE=(32274,(600,100),RLSE) onde 32274 é o tamanho da trilha, 600 cilindros primários, 100 cilindros secundários, e RLSE libera espaço não utilizado. DCB (Data Control Block) define: LRECL=27990 (registros podem ter até 27.990 bytes), RECFM=VB (registros de comprimento variável com blocos), BLKSIZE=0 (otimização automática de tamanho de bloco). Regra de negócio: O dataset deve ser suficientemente grande para acomodar todos os registros do banco de dados DBPAUTP0 sem falhas de espaço. Exemplo: Se cada registro de relacionamento cliente-conta-cartão ocupa em média 500 bytes, com 600 cilindros primários (aproximadamente 600 × 15 MB = 9 GB), o sistema pode armazenar aproximadamente 18 milhões de registros. Validação: O sistema valida se há espaço suficiente antes de iniciar o descarregamento. Tratamento de erros: Se a alocação falhar, o job inteiro é cancelado e o dataset é deletado automaticamente. Dependências: Sistema de armazenamento SYSDA, catálogo do mainframe.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 

### Configuração de Parâmetros de Ativação do Banco de Dados

Define os parâmetros de controle para ativação condicional do banco de dados IMS durante o processo de descarregamento. O arquivo DFSCTL contém a instrução 'SBPARM ACTIV=COND', que especifica ativação condicional (COND) do banco de dados. Esta configuração permite que o IMS ative o banco de dados apenas se necessário, otimizando recursos do sistema. Regra de negócio: A ativação condicional garante que o banco de dados não seja bloqueado desnecessariamente durante o descarregamento, permitindo outras operações de leitura simultâneas. Validação: O parâmetro ACTIV=COND é validado pelo programa DFSRRC00 antes de processar. Tratamento de erros: Se o parâmetro for inválido, o programa retorna código de erro e o job falha. Dependências: Programa DFSRRC00, arquivo de definição de banco de dados DFSVSMDB.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 

### Gerenciamento de Arquivos de Reconciliação IMS

Fornece acesso aos três arquivos de reconciliação (RECON) do sistema IMS, que rastreiam o histórico de alterações e estado do banco de dados. Os datasets RECON1, RECON2 e RECON3 (OEM.IMS.IMSP.RECON1, OEM.IMS.IMSP.RECON2, OEM.IMS.IMSP.RECON3) são acessados com disposição SHR (compartilhado), permitindo leitura simultânea por múltiplos processos. Regra de negócio: Os arquivos RECON mantêm um registro sequencial de todas as transações e alterações no banco de dados. O IMS utiliza estes arquivos para: (1) Recuperação de falhas - reconstruir o estado do banco de dados após uma falha; (2) Auditoria - rastrear quem alterou o quê e quando; (3) Sincronização - garantir consistência entre múltiplas cópias do banco de dados. Exemplo: Se uma transação foi registrada em RECON1 às 14:30:00 e o sistema falhou às 14:30:15, o IMS pode usar RECON1 para recuperar até o ponto de falha. Validação: O sistema valida a integridade dos arquivos RECON antes de iniciar o descarregamento. Tratamento de erros: Se qualquer arquivo RECON estiver corrompido, o programa DFSRRC00 retorna erro e o job falha com mensagem de diagnóstico. Dependências: Sistema IMS, datasets RECON1, RECON2, RECON3.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 

### Alocação de Áreas de Trabalho Temporária

Aloca datasets temporários (DFSWRK01 e DFSSRT01) para operações de trabalho e classificação durante o descarregamento. Ambos são definidos como DUMMY, significando que não utilizam espaço de disco real - são apenas placeholders para operações que podem não necessitar de armazenamento persistente. Regra de negócio: A utilização de DUMMY datasets otimiza performance ao evitar I/O de disco desnecessário para operações intermediárias. Se o programa DFSRRC00 necessitar de espaço de trabalho, ele pode usar memória virtual (paging) em vez de disco. Validação: O sistema valida se há memória suficiente para operações de trabalho. Tratamento de erros: Se a memória for insuficiente, o programa falha com erro de espaço de trabalho. Dependências: Memória do sistema, programa DFSRRC00.
 

#### Referências
<div class="badges">
  <a href="/BATCH/DBPAUTP0" class="badge">DBPAUTP0</a>
</div>
 
 
 