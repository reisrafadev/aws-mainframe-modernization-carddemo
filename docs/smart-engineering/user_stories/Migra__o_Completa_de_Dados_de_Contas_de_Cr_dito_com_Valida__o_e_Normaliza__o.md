# Migração Completa de Dados de Contas de Crédito com Validação e Normalização

## História de Usuário
Como um analista de migração de dados, eu quero processar, normalizar e exportar registros de contas de crédito do sistema legado para um novo formato padronizado, validando a integridade dos dados em cada etapa, para que os dados de contas sejam migrados com precisão e rastreabilidade completa.


## Critérios de Aceitação

1. DADO que o arquivo ACCOUNT-INPUT contém registros de contas de crédito QUANDO o processo de exportação é iniciado ENTÃO todos os registros são lidos sequencialmente até encontrar o status de fim de arquivo (WS-ACCOUNT-EOF = '10')

2. DADO um registro de conta válido no arquivo de entrada QUANDO o registro é processado ENTÃO um novo registro de exportação é criado com tipo 'A' (Account), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'

3. DADO que um registro de exportação foi criado QUANDO o mapeamento de campos é realizado ENTÃO todos os 12 campos obrigatórios são mapeados corretamente: ID da conta, status ativo, saldo atual, limite de crédito, limite de crédito em dinheiro, data de abertura, data de expiração, data de reemissão, crédito do ciclo atual, débito do ciclo atual, CEP e ID do grupo

4. DADO um registro mapeado QUANDO o registro é escrito no arquivo ACCOUNT-OUTPUT ENTÃO a validação de status retorna '00' e o registro é gravado com sucesso no arquivo ACCTOUT com RECFM=FB, LRECL=300 e BLKSIZE=0

5. DADO que o arquivo de saída foi alocado QUANDO o processo inicia ENTÃO o espaço é alocado com 50 trilhas iniciais e 25 trilhas adicionais (SPACE=(TRK,(50,25),RLSE))

6. DADO um número de conta no arquivo de entrada QUANDO a normalização é processada ENTÃO o sistema valida que o número de conta é único e rejeita duplicatas

7. DADO um saldo de conta QUANDO a validação é executada ENTÃO o sistema confirma que o saldo está dentro de limites razoáveis (não negativo ou não excedendo limite de crédito em 200%)

8. DADO uma taxa de juros de conta QUANDO a validação é executada ENTÃO o sistema valida que a taxa está no intervalo aceitável de 0% a 50% ao ano

9. DADO uma data de abertura de conta QUANDO a validação é executada ENTÃO o sistema confirma que a data é anterior à data de processamento

10. DADO um registro com dados inválidos QUANDO o processamento é realizado ENTÃO o registro é rejeitado e documentado no arquivo ERROUT com identificação da conta problemática e motivo da rejeição

11. DADO contas inativas ou fechadas QUANDO o processamento é realizado ENTÃO o sistema marca essas contas com status apropriado no arquivo de saída

12. DADO saldos negativos em uma conta QUANDO o processamento é realizado ENTÃO o sistema interpreta corretamente como crédito a favor do cliente

13. DADO um limite de crédito QUANDO a validação é executada ENTÃO o sistema confirma que o limite é maior que zero

14. DADO que cada conta é exportada com sucesso QUANDO o processamento é concluído ENTÃO o contador WS-ACCOUNT-RECORDS-EXPORTED é incrementado em 1

15. DADO que cada conta é importada com sucesso QUANDO o processamento é concluído ENTÃO o contador WS-ACCOUNT-RECORDS-IMPORTED é incrementado em 1

16. DADO um erro na leitura ou escrita de arquivo QUANDO o erro é detectado ENTÃO o programa exibe mensagem de erro descritiva e encerra com ABEND

17. DADO que o arquivo ACCOUNT-INPUT não está disponível QUANDO o processo tenta abrir o arquivo ENTÃO o programa exibe mensagem de erro e encerra

18. DADO um registro com status de escrita diferente de '00' QUANDO a validação é executada ENTÃO o programa exibe mensagem de erro e executa ABEND

19. DADO que o processo foi concluído com sucesso QUANDO o arquivo ACCOUNT-OUTPUT é consultado ENTÃO todos os registros exportados estão presentes com dados normalizados e validados
 
 


## Cenários de Teste

1. Verificar que o arquivo ACCOUNT-INPUT é lido sequencialmente e o processo para quando WS-ACCOUNT-EOF = '10'

2. Confirmar que cada registro de conta lido gera um registro de exportação com tipo 'A', timestamp, sequência incrementada, filial '0001' e região 'NORTH'

3. Validar que os 12 campos de conta são mapeados corretamente: ID da conta, status, saldo atual (ACCT-CURR-BAL), limite de crédito (ACCT-CREDIT-LIMIT), limite de crédito em dinheiro (ACCT-CASH-CREDIT-LIMIT), data de abertura, data de expiração, data de reemissão, crédito do ciclo atual (ACCT-CURR-CYC-CREDIT), débito do ciclo atual (ACCT-CURR-CYC-DEBIT), CEP e ID do grupo

4. Verificar que o arquivo ACCTOUT é criado com RECFM=FB, LRECL=300, BLKSIZE=0 e alocação de espaço (TRK,(50,25),RLSE)

5. Confirmar que números de conta duplicados são detectados e rejeitados durante a normalização

6. Validar que saldos negativos são aceitos como crédito a favor do cliente

7. Verificar que saldos que excedem o limite de crédito em mais de 200% são rejeitados

8. Confirmar que taxas de juros fora do intervalo 0% a 50% ao ano são rejeitadas

9. Validar que datas de abertura posteriores à data de processamento são rejeitadas

10. Verificar que registros com dados inválidos são documentados no arquivo ERROUT com identificação da conta e motivo da rejeição

11. Confirmar que contas inativas ou fechadas recebem status apropriado no arquivo de saída

12. Validar que limites de crédito zero ou negativos são rejeitados

13. Verificar que o contador WS-ACCOUNT-RECORDS-EXPORTED é incrementado corretamente para cada conta exportada

14. Confirmar que o contador WS-ACCOUNT-RECORDS-IMPORTED é incrementado corretamente para cada conta importada

15. Validar que a ausência do arquivo ACCOUNT-INPUT causa erro e encerramento do programa

16. Verificar que erros de leitura/escrita exibem mensagens descritivas e causam ABEND

17. Confirmar que status de escrita diferente de '00' causa erro e ABEND

18. Validar que o registro ACCOUNT-RECORD é inicializado com INITIALIZE antes do mapeamento

19. Verificar que todos os registros no arquivo ACCOUNT-OUTPUT possuem dados normalizados e validados

20. Confirmar que a estrutura CVACT01Y (copybook da conta) é utilizada corretamente no mapeamento

21. Validar que a estrutura CVEXPORT (copybook do registro de exportação) é utilizada corretamente na exportação

22. Testar cenário com 100 contas válidas para garantir processamento em lote

23. Testar cenário com 10 contas inválidas intercaladas com 90 válidas para validar rejeição seletiva

24. Testar cenário com arquivo vazio (apenas status EOF) para garantir tratamento correto

25. Testar cenário com limite de crédito de R$ 10.000,00, limite de crédito em dinheiro de R$ 3.000,00, saldo de R$ 2.500,00, crédito do ciclo de R$ 5.000,00 e débito do ciclo de R$ 2.500,00 para validar mapeamento de valores reais
 
 

 


## Subtarefas

### Exportação de Registros de Contas

Esta subtarefa processa todos os registros de contas do arquivo ACCOUNT-INPUT e os converte em registros de exportação. Para cada conta lida, um novo registro de exportação é criado com tipo 'A' (Account), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'. Os campos da conta são mapeados para o registro de exportação, incluindo: ID da conta, status ativo, saldo atual (ACCT-CURR-BAL), limite de crédito (ACCT-CREDIT-LIMIT), limite de crédito em dinheiro (ACCT-CASH-CREDIT-LIMIT), data de abertura, data de expiração, data de reemissão, crédito do ciclo atual (ACCT-CURR-CYC-CREDIT), débito do ciclo atual (ACCT-CURR-CYC-DEBIT), CEP do endereço e ID do grupo. O processo lê sequencialmente até encontrar o status de fim de arquivo (WS-ACCOUNT-EOF = '10'). Cada registro é escrito com validação de status '00'. Se houver erro na leitura ou escrita, o programa exibe mensagem de erro e encerra. Um contador (WS-ACCOUNT-RECORDS-EXPORTED) é incrementado para cada conta exportada com sucesso. A validação garante que o arquivo ACCOUNT-INPUT esteja disponível e aberto. As dependências incluem a estrutura de dados CVACT01Y (copybook da conta) e a estrutura CVEXPORT (copybook do registro de exportação).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Normalização e Separação de Dados de Conta

Esta subtarefa extrai registros de dados de conta de crédito do arquivo de exportação e os normaliza, gravando-os no arquivo ACCTOUT (AWS.M2.CARDDEMO.ACCTDATA.IMPORT). O arquivo de saída possui RECFM=FB, LRECL=300 (comprimento de registro de 300 bytes) e BLKSIZE=0. A alocação de espaço é de 50 trilhas iniciais com 25 trilhas adicionais (SPACE=(TRK,(50,25),RLSE)). Os dados de conta incluem informações como número de conta, saldo atual, limite de crédito, taxa de juros, data de abertura e status da conta. Validações implementadas: verificação de que o número de conta é único, confirmação de que o saldo está dentro de limites razoáveis (ex: não negativo ou não excedendo limite de crédito em 200%), validação de taxa de juros em intervalo aceitável (ex: 0% a 50% ao ano), confirmação de que a data de abertura é anterior à data de processamento. Regras de negócio: contas inativas ou fechadas são marcadas com status apropriado, saldos negativos indicam crédito a favor do cliente, limite de crédito deve ser maior que zero. Tratamento de erros: registros com dados de conta inválidos são rejeitados e documentados no ERROUT com identificação da conta problemática e motivo da rejeição. Dependência: os dados de conta devem estar correlacionados com dados de cliente já processados.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Processamento e Mapeamento de Registros de Conta

Extrai dados de conta de crédito do registro de exportação e mapeia para o formato normalizado do arquivo de saída ACCOUNT-OUTPUT. Inicializa o registro ACCOUNT-RECORD com INITIALIZE. Realiza mapeamento de 12 campos: ID da conta (EXP-ACCT-ID → ACCT-ID), status ativo, saldo atual (EXP-ACCT-CURR-BAL → ACCT-CURR-BAL), limite de crédito (EXP-ACCT-CREDIT-LIMIT → ACCT-CREDIT-LIMIT), limite de crédito em dinheiro (EXP-ACCT-CASH-CREDIT-LIMIT → ACCT-CASH-CREDIT-LIMIT), data de abertura, data de expiração, data de reemissão, crédito do ciclo atual (EXP-ACCT-CURR-CYC-CREDIT → ACCT-CURR-CYC-CREDIT), débito do ciclo atual (EXP-ACCT-CURR-CYC-DEBIT → ACCT-CURR-CYC-DEBIT), CEP da conta, e ID do grupo. Escreve o registro no arquivo ACCOUNT-OUTPUT com validação de status. Se o status não for '00', exibe mensagem de erro e executa ABEND. Incrementa WS-ACCOUNT-RECORDS-IMPORTED em 1 para cada conta importada com sucesso. Exemplo de dados: uma conta pode ter limite de crédito de R$ 10.000,00 (EXP-ACCT-CREDIT-LIMIT), limite de crédito em dinheiro de R$ 3.000,00 (EXP-ACCT-CASH-CREDIT-LIMIT), saldo atual de R$ 2.500,00 (EXP-ACCT-CURR-BAL), crédito do ciclo atual de R$ 5.000,00 (EXP-ACCT-CURR-CYC-CREDIT), e débito do ciclo atual de R$ 2.500,00 (EXP-ACCT-CURR-CYC-DEBIT). Validação: todos os campos são copiados sem transformação. Tratamento de erros: falha na escrita causa ABEND. Dependências: estrutura EXPORT-RECORD com campos EXP-ACCT-*, estrutura ACCOUNT-RECORD via COPY CVACT01Y, arquivo ACCOUNT-OUTPUT aberto em modo OUTPUT.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 
 
 