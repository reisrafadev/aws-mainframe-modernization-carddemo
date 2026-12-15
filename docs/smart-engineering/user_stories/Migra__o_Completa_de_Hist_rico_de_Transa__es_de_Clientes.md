# Migração Completa de Histórico de Transações de Clientes

## História de Usuário
Como um analista de migração de dados, eu quero migrar e consolidar o histórico completo de transações de clientes de múltiplas fontes para um arquivo centralizado normalizado, de modo que o sistema possa manter um registro histórico consistente, auditável e otimizado para consultas futuras.


## Critérios de Aceitação

1. DADO que existem registros de transações no arquivo TRANSACTION-INPUT QUANDO o processo de exportação é iniciado ENTÃO todos os registros são convertidos para o formato de exportação com tipo 'T', timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'

2. DADO que registros de transação foram exportados QUANDO o processo de normalização é executado ENTÃO os dados são validados (número de cartão existe em XREF, data é válida e anterior à data de processamento, valor é positivo e razoável, tipo de transação é válido) e gravados no arquivo TRNXOUT com RECFM=FB, LRECL=350 e SPACE=(TRK,(100,50),RLSE)

3. DADO que registros de exportação estão disponíveis QUANDO o mapeamento de transações é realizado ENTÃO todos os 13 campos são mapeados corretamente (ID, tipo, categoria, fonte, descrição, valor, ID do comerciante, nome, cidade, CEP, número do cartão, timestamp original e timestamp de processamento) para o arquivo TRANSACTION-OUTPUT com validação de status '00'

4. DADO que múltiplos arquivos de transações existem (AWS.M2.CARDDEMO.TRANSACT.BKUP(0) e AWS.M2.CARDDEMO.SYSTRAN(0)) QUANDO a consolidação é executada ENTÃO os arquivos são mesclados, ordenados por TRAN-ID em ordem ascendente e carregados em arquivo VSAM KSDS com DISP=(NEW,CATLG,DELETE) e SPACE=(CYL,(1,1),RLSE)

5. DADO que registros de autorização pendente foram extraídos do IMS QUANDO a inserção em arquivos GSAM é realizada ENTÃO segmentos raiz (PENDING-AUTH-SUMMARY) são inseridos no PASFLPCB e segmentos filhos (PENDING-AUTH-DETAILS) são inseridos no PADFLPCB através da função CBLTDLI com operação ISRT, mantendo a ordem: raiz primeiro, depois todos os filhos

6. DADO que um registro de transação possui dados inválidos QUANDO o processo de normalização tenta processar ENTÃO o registro é rejeitado e registrado no ERROUT com número de cartão, data e valor para rastreamento

7. DADO que uma operação de inserção GSAM falha QUANDO o status PCB retorna diferente de espaço em branco ENTÃO o programa exibe mensagem de erro incluindo o status e a área de feedback de chave (KEYFB), seguido de ABEND com código 16

8. DADO que o processo de exportação, normalização, mapeamento, consolidação e inserção GSAM é concluído com sucesso QUANDO todos os passos são executados ENTÃO os contadores WS-TRAN-RECORDS-EXPORTED, WS-TRAN-RECORDS-IMPORTED e registros GSAM inseridos refletem o volume total processado sem perdas de dados

9. DADO que transações com status 'recusada' são processadas QUANDO a normalização valida os dados ENTÃO o código de resposta deve ser válido e presente

10. DADO que transações com status 'aprovada' são processadas QUANDO a normalização valida os dados ENTÃO a transação deve ter sido processada dentro de janela de tempo aceitável (diferença entre TRAN-PROC-TS e TRAN-ORIG-TS dentro de limites razoáveis)

11. DADO que valores de transação são armazenados QUANDO o mapeamento é realizado ENTÃO os valores são mantidos em centavos (ex: R$ 150,50 = 15050) sem transformação aritmética

12. DADO que o PA-ACCT-ID é validado antes da inserção GSAM QUANDO o segmento raiz é processado ENTÃO se PA-ACCT-ID não for numérico, o segmento é pulado sem inserção
 
 


## Cenários de Teste

1. Verificar que cada transação lida do TRANSACTION-INPUT gera exatamente um registro de exportação com todos os campos mapeados corretamente e contador WS-TRAN-RECORDS-EXPORTED incrementado

2. Confirmar que o processo de normalização rejeita uma transação quando o número de cartão não existe no arquivo XREF e registra o erro no ERROUT

3. Validar que uma transação com data posterior à data de processamento é rejeitada durante a normalização

4. Verificar que uma transação com valor negativo é rejeitada e registrada como erro

5. Confirmar que uma transação com valor superior a 10 vezes o limite de crédito da conta é rejeitada

6. Validar que um tipo de transação inválido (não reconhecido pelo sistema) causa rejeição do registro

7. Verificar que o mapeamento de 13 campos de transação ocorre sem transformação de dados, mantendo valores originais

8. Confirmar que uma falha na escrita do TRANSACTION-OUTPUT com status diferente de '00' causa ABEND imediato

9. Validar que o arquivo TRNXOUT é criado com RECFM=FB, LRECL=350 e alocação SPACE=(TRK,(100,50),RLSE) conforme especificado

10. Verificar que múltiplos arquivos de transações (TRANSACT.BKUP e SYSTRAN) são consolidados em um único arquivo ordenado por TRAN-ID

11. Confirmar que o arquivo consolidado é carregado em VSAM KSDS com versão incremental (+1) e histórico de versões mantido

12. Validar que o DISP=SHR nos arquivos de entrada preserva os dados após processamento

13. Verificar que o DISP=(NEW,CATLG,DELETE) no arquivo de saída cria novo arquivo, cataloga e deleta em caso de erro

14. Confirmar que segmentos raiz PENDING-AUTH-SUMMARY são inseridos no PASFLPCB antes dos segmentos filhos

15. Validar que todos os segmentos filhos PENDING-AUTH-DETAILS associados a um raiz são inseridos no PADFLPCB na sequência correta

16. Verificar que uma falha na inserção GSAM com status PCB diferente de espaço em branco exibe mensagem de erro com status e KEYFB, seguido de ABEND código 16

17. Confirmar que PA-ACCT-ID não numérico causa skip do segmento raiz sem inserção GSAM

18. Validar que transações com status 'recusada' possuem código de resposta válido após normalização

19. Verificar que transações com status 'aprovada' foram processadas dentro de janela de tempo aceitável (TRAN-PROC-TS - TRAN-ORIG-TS dentro de limites)

20. Confirmar que valores em centavos (ex: 15050 para R$ 150,50) são mantidos sem conversão durante mapeamento

21. Validar que o arquivo TRANSACTION-INPUT está disponível e aberto antes de iniciar exportação, caso contrário exibe mensagem de erro e encerra

22. Verificar que estruturas de dados CVTRA05Y (copybook de transação) e CVEXPORT (copybook de exportação) são utilizadas corretamente

23. Confirmar que o processo completo (exportação → normalização → mapeamento → consolidação → inserção GSAM) executa sem perdas de dados

24. Validar que o contador WS-TRAN-RECORDS-EXPORTED reflete número exato de transações exportadas com sucesso

25. Verificar que o contador WS-TRAN-RECORDS-IMPORTED reflete número exato de transações importadas com sucesso

26. Confirmar que transações de múltiplos tipos (débito, crédito, ajuste) são processadas corretamente mantendo tipo original

27. Validar que exemplo de transação (R$ 150,50, tipo 'D', categoria 'COMPRA', comerciante 'SUPERMERCADO ABC', São Paulo, CEP '01310-100', timestamps '2025-10-16 14:07:18' e '2025-10-16 14:08:00') é processada corretamente através de todos os passos

28. Verificar que o SYSOUT=* permite rastreamento de erros durante consolidação e carregamento VSAM

29. Confirmar que espaço em disco é alocado dinamicamente com SPACE=(CYL,(1,1),RLSE) permitindo liberação de espaço não utilizado

30. Validar que dependências (CVTRA05Y, CVEXPORT, PCBs PASFLPCB e PADFLPCB, função CBLTDLI) estão disponíveis antes de iniciar processo
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Migração"] -->|Inicia Processo| B["Orquestrador de Migração"]
    
    B --> C["Módulo de Exportação"]
    C -->|Lê Transações| D["Fontes Múltiplas<br/>TRANSACTION-INPUT<br/>TRANSACT.BKUP<br/>SYSTRAN"]
    C -->|Formata com Tipo T<br/>Timestamp e Sequência| E["Arquivo de Exportação<br/>EXPORT-TEMP"]
    
    E --> F["Módulo de Normalização"]
    F -->|Valida Dados| G["Validador de Transações<br/>- Cartão em XREF<br/>- Data Válida<br/>- Valor Positivo<br/>- Tipo Válido"]
    
    G -->|Registros Válidos| H["Arquivo Normalizado<br/>TRNXOUT<br/>RECFM=FB, LRECL=350"]
    G -->|Registros Inválidos| I["Arquivo de Erros<br/>ERROUT"]
    
    H --> J["Módulo de Mapeamento"]
    J -->|Mapeia 13 Campos<br/>ID, Tipo, Categoria<br/>Fonte, Descrição, Valor<br/>Comerciante, Localização<br/>Cartão, Timestamps| K["Arquivo de Saída<br/>TRANSACTION-OUTPUT<br/>Status 00"]
    
    K --> L["Módulo de Consolidação"]
    L -->|Mescla Múltiplas Fontes| M["Consolidador de Dados<br/>Ordena por TRAN-ID<br/>Remove Duplicatas"]
    
    M --> N["Arquivo Consolidado<br/>VSAM KSDS<br/>DISP=NEW,CATLG,DELETE"]
    
    N --> O["Módulo de Inserção GSAM"]
    O -->|Extrai do IMS| P["Dados de Autorização<br/>Pendente"]
    
    P -->|Insere Segmentos Raiz| Q["GSAM - PASFLPCB<br/>PENDING-AUTH-SUMMARY"]
    Q -->|Insere Segmentos Filhos| R["GSAM - PADFLPCB<br/>PENDING-AUTH-DETAILS"]
    
    O -->|Valida PA-ACCT-ID| S["Validador GSAM<br/>Numérico?"]
    S -->|Válido| R
    S -->|Inválido| T["Skip Segmento"]
    
    R --> U["Repositório Centralizado<br/>Histórico Consolidado<br/>Normalizado e Auditável"]
    
    U --> V["Contadores de Sucesso<br/>WS-TRAN-RECORDS-EXPORTED<br/>WS-TRAN-RECORDS-IMPORTED<br/>Registros GSAM Inseridos"]
    
    I --> W["Relatório de Auditoria<br/>Rastreamento de Erros<br/>e Rejeições"]
    
    V --> X["Analista de Migração<br/>Confirmação de Conclusão<br/>Sem Perdas de Dados"]
    W --> X
    
    O -->|Erro PCB| Y["Tratamento de Erro<br/>Exibe Status e KEYFB<br/>ABEND Código 16"]
    Y --> X
    
    style A fill:#e1f5ff
    style U fill:#c8e6c9
    style X fill:#fff9c4
    style I fill:#ffccbc
    style Y fill:#ffccbc
```
 


## Subtarefas

### Exportação de Registros de Transações

Esta subtarefa processa todos os registros de transações do arquivo TRANSACTION-INPUT e os converte em registros de exportação. Para cada transação lida, um novo registro de exportação é criado com tipo 'T' (Transaction), timestamp formatado, número de sequência incrementado, ID da filial '0001' e código de região 'NORTH'. Os campos da transação são mapeados para o registro de exportação, incluindo: ID da transação, código de tipo de transação (TRAN-TYPE-CD), código de categoria (TRAN-CAT-CD), fonte da transação (TRAN-SOURCE), descrição (TRAN-DESC), valor da transação (TRAN-AMT), ID do comerciante (TRAN-MERCHANT-ID), nome do comerciante (TRAN-MERCHANT-NAME), cidade do comerciante (TRAN-MERCHANT-CITY), CEP do comerciante (TRAN-MERCHANT-ZIP), número do cartão utilizado (TRAN-CARD-NUM), timestamp original da transação (TRAN-ORIG-TS) e timestamp de processamento (TRAN-PROC-TS). O processo lê sequencialmente até encontrar o status de fim de arquivo (WS-TRANSACTION-EOF = '10'). Cada registro é escrito com validação de status '00'. Se houver erro na leitura ou escrita, o programa exibe mensagem de erro e encerra. Um contador (WS-TRAN-RECORDS-EXPORTED) é incrementado para cada transação exportada com sucesso. A validação garante que o arquivo TRANSACTION-INPUT esteja disponível e aberto. As dependências incluem a estrutura de dados CVTRA05Y (copybook de transação) e a estrutura CVEXPORT (copybook do registro de exportação).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Normalização e Separação de Dados de Transação

Esta subtarefa extrai registros de transação do arquivo de exportação e os normaliza, gravando-os no arquivo TRNXOUT (AWS.M2.CARDDEMO.TRANSACT.IMPORT). O arquivo de saída possui RECFM=FB, LRECL=350 (comprimento de registro de 350 bytes) e BLKSIZE=0. A alocação de espaço é de 100 trilhas iniciais com 50 trilhas adicionais (SPACE=(TRK,(100,50),RLSE)), refletindo o volume potencialmente grande de transações históricas. Os dados de transação incluem: número de cartão, data/hora da transação, valor da transação, tipo de transação (compra, saque, pagamento, etc.), comerciante/descrição, status de autorização, código de resposta. Validações implementadas: confirmação de que o número de cartão existe no arquivo XREF, verificação de que a data da transação é válida e anterior à data de processamento, validação de que o valor da transação é positivo e razoável (ex: não excede limite de crédito da conta por mais de 10x), confirmação de que o tipo de transação é um valor válido do sistema. Regras de negócio: transações podem ser de múltiplos tipos (débito, crédito, ajuste), valores são armazenados em centavos (ex: R$ 150,50 = 15050), transações com status 'recusada' devem ter código de resposta válido, transações com status 'aprovada' devem ter sido processadas dentro de janela de tempo aceitável. Cálculos: nenhum cálculo aritmético é realizado nesta etapa; valores são apenas validados e transferidos. Tratamento de erros: transações com dados inválidos são rejeitadas e registradas no ERROUT com número de cartão, data e valor para rastreamento. Dependência: validação referencial com dados de cartão/conta já processados.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Processamento e Mapeamento de Registros de Transação

Extrai dados de transação do registro de exportação e mapeia para o formato normalizado do arquivo de saída TRANSACTION-OUTPUT. Inicializa o registro TRAN-RECORD com INITIALIZE. Realiza mapeamento de 13 campos de transação: ID da transação (EXP-TRAN-ID → TRAN-ID), código de tipo de transação (EXP-TRAN-TYPE-CD → TRAN-TYPE-CD), código de categoria (EXP-TRAN-CAT-CD → TRAN-CAT-CD), fonte da transação (EXP-TRAN-SOURCE → TRAN-SOURCE), descrição (EXP-TRAN-DESC → TRAN-DESC), valor da transação (EXP-TRAN-AMT → TRAN-AMT), ID do comerciante (EXP-TRAN-MERCHANT-ID → TRAN-MERCHANT-ID), nome do comerciante (EXP-TRAN-MERCHANT-NAME → TRAN-MERCHANT-NAME), cidade do comerciante (EXP-TRAN-MERCHANT-CITY → TRAN-MERCHANT-CITY), CEP do comerciante (EXP-TRAN-MERCHANT-ZIP → TRAN-MERCHANT-ZIP), número do cartão (EXP-TRAN-CARD-NUM → TRAN-CARD-NUM), timestamp original (EXP-TRAN-ORIG-TS → TRAN-ORIG-TS), e timestamp de processamento (EXP-TRAN-PROC-TS → TRAN-PROC-TS). Escreve o registro no arquivo TRANSACTION-OUTPUT com validação de status. Se o status não for '00', exibe mensagem de erro e executa ABEND. Incrementa WS-TRAN-RECORDS-IMPORTED em 1 para cada transação importada com sucesso. Exemplo: uma transação pode ter valor de R$ 150,50 (EXP-TRAN-AMT), tipo 'D' (débito), categoria 'COMPRA', comerciante 'SUPERMERCADO ABC' em 'São Paulo' com CEP '01310-100', timestamp original '2025-10-16 14:07:18' e timestamp de processamento '2025-10-16 14:08:00'. Validação: todos os campos são copiados sem transformação. Tratamento de erros: falha na escrita causa ABEND. Dependências: estrutura EXPORT-RECORD com campos EXP-TRAN-*, estrutura TRAN-RECORD via COPY CVTRA05Y, arquivo TRANSACTION-OUTPUT aberto em modo OUTPUT.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Consolidação de Arquivos de Transações

Esta subtarefa é responsável por combinar múltiplos arquivos de transações em um único arquivo consolidado. O componente executa um processo de dois passos:

1. **Ordenação de Transações (STEP05R)**: Utiliza o programa SORT do mainframe para mesclar dois arquivos de origem:
   - AWS.M2.CARDDEMO.TRANSACT.BKUP(0): Arquivo de backup de transações atuais
   - AWS.M2.CARDDEMO.SYSTRAN(0): Arquivo de transações geradas pelo sistema

   As transações são ordenadas por TRAN-ID (identificador de transação) em ordem ascendente (A). O TRAN-ID é um campo de caracteres com 16 posições (posição 1, comprimento 16, tipo CH).

2. **Carregamento em Arquivo VSAM (STEP10)**: Após a consolidação e ordenação, o arquivo combinado é carregado em um arquivo VSAM KSDS (Key Sequenced Data Set) usando o programa IDCAMS com o comando REPRO (reprodução).

**Regras de Negócio**:
- As transações de múltiplas fontes devem ser consolidadas em uma única visão ordenada
- A ordenação por TRAN-ID garante que as transações sejam processadas em sequência consistente
- O arquivo de saída é catalogado com versão incremental (+1), permitindo histórico de versões

**Validação e Tratamento de Erros**:
- O DISP=SHR (compartilhado) nos arquivos de entrada garante que os dados não sejam deletados após o processamento
- O DISP=(NEW,CATLG,DELETE) no arquivo de saída garante que um novo arquivo seja criado, catalogado no sistema de arquivos, e deletado em caso de erro
- O espaço em disco é alocado dinamicamente com SPACE=(CYL,(1,1),RLSE), permitindo liberação de espaço não utilizado
- A saída de diagnóstico é direcionada para SYSOUT=*, permitindo rastreamento de erros

**Dependências**:
- Depende da disponibilidade dos arquivos de transações de backup e sistema
- Requer acesso ao catálogo de dados do mainframe para registrar o novo arquivo consolidado
- Depende do programa SORT e IDCAMS disponíveis no ambiente mainframe
- Integra-se com o sistema de armazenamento VSAM para persistência de dados consolidados
 

#### Referências
<div class="badges">
  <a href="/BATCH/COMBTRAN" class="badge">COMBTRAN</a>
</div>
 

### Inserção de Registros de Autorização em Arquivos GSAM

Esta subtarefa realiza a inserção de registros de autorização extraídos do IMS em arquivos GSAM (Generalized Sequential Access Method) para fins de migração e exportação de dados. O processo implementa duas operações de inserção distintas: (1) Inserção de segmentos raiz (PENDING-AUTH-SUMMARY) no arquivo GSAM PASFLPCB através da função CBLTDLI com operação ISRT (Insert); (2) Inserção de segmentos filhos (PENDING-AUTH-DETAILS) no arquivo GSAM PADFLPCB através da mesma função ISRT. Antes de cada inserção, o componente inicializa as estruturas de dados: ROOT-SEG-KEY é preenchido com PA-ACCT-ID (ID da conta de autorização pendente) extraído do segmento raiz; CHILD-SEG-REC é preenchido com os dados completos do segmento filho. Regras de negócio: (1) Cada segmento raiz é escrito uma única vez no arquivo GSAM de autorização resumida; (2) Todos os segmentos filhos associados a um segmento raiz são escritos no arquivo GSAM de autorização detalhada; (3) A ordem de inserção é mantida: primeiro o segmento raiz, depois todos os seus filhos, antes de passar para o próximo segmento raiz. Tratamento de erros: Após cada chamada ISRT, o código verifica o status PASFL-PCB-STATUS ou PADFL-PCB-STATUS - se diferente de espaço em branco, indica falha na inserção e o programa exibe mensagens de erro incluindo o status e a área de feedback de chave (KEYFB), seguido de ABEND com código 16. Validação: O componente valida se PA-ACCT-ID é numérico antes de processar o segmento raiz; se não for numérico, o segmento é pulado sem inserção. Dependências: O componente depende dos PCBs PASFLPCB (para arquivo GSAM de autorização resumida) e PADFLPCB (para arquivo GSAM de autorização detalhada), e da função CBLTDLI do IMS para executar operações de inserção.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/DBUNLDGS" class="badge">DBUNLDGS</a>
</div>
 
 
 