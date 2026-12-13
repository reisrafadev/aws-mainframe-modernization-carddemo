# Migração Completa de Dados de Perfil de Cliente com Validação e Roteamento

## História de Usuário
Como um analista de migração de dados, eu quero processar, normalizar e validar registros de clientes de um arquivo de exportação multi-tipo, roteando cada registro para seu processador específico, para que eu possa garantir a integridade dos dados de clientes migrados do sistema legado para o novo ambiente.


## Critérios de Aceitação

1. DADO que o arquivo CUSTOMER-INPUT contém registros de clientes válidos QUANDO o programa inicia o processamento ENTÃO cada cliente é convertido em um registro de exportação com tipo 'C', timestamp formatado, número de sequência incrementado (começando em 0), ID da filial '0001' e código de região 'NORTH'

2. DADO que o arquivo de exportação contém 19 campos de dados de cliente QUANDO o mapeamento é realizado ENTÃO todos os campos (ID do cliente, nomes, endereço em 3 linhas, estado, país, CEP, até 2 telefones, SSN, ID governamental, data de nascimento em YYYY-MM-DD, ID EFT, indicador de titular de cartão e score FICO) são copiados para o registro normalizado

3. DADO que o arquivo CUSTOUT deve ser criado com configurações específicas QUANDO a normalização é executada ENTÃO o arquivo é alocado com RECFM=FB, LRECL=500, BLKSIZE=0, SPACE=(TRK,(50,25),RLSE) e DISP=(NEW,CATLG,DELETE)

4. DADO que registros de exportação são lidos sequencialmente QUANDO cada leitura é realizada ENTÃO o programa valida que o status é '00' (sucesso) ou '10' (EOF), incrementando WS-TOTAL-RECORDS-READ para cada leitura bem-sucedida

5. DADO que o arquivo de exportação contém múltiplos tipos de registro QUANDO cada registro é processado ENTÃO o programa classifica por tipo (C=Cliente, A=Conta, X=Referência Cruzada, T=Transação, D=Cartão) e roteia para a rotina de processamento apropriada (2300-2700)

6. DADO que registros com tipos desconhecidos são encontrados QUANDO a classificação é realizada ENTÃO o programa incrementa WS-UNKNOWN-RECORD-TYPE-COUNT e gera um registro de erro com timestamp, tipo de registro, número de sequência e mensagem de erro

7. DADO que dados de cliente são extraídos do registro de exportação QUANDO o mapeamento para CUSTOMER-OUTPUT é realizado ENTÃO o registro CUSTOMER-RECORD é inicializado com INITIALIZE e todos os 19 campos são mapeados campo-a-campo sem transformação adicional

8. DADO que um registro de cliente é escrito no arquivo CUSTOMER-OUTPUT QUANDO a operação WRITE é executada ENTÃO o status é validado como '00'; se falhar, uma mensagem de erro é exibida e o programa executa ABEND

9. DADO que cada cliente é exportado com sucesso QUANDO a operação é concluída ENTÃO o contador WS-CUSTOMER-RECORDS-EXPORTED é incrementado e o contador total WS-TOTAL-RECORDS-EXPORTED também é incrementado

10. DADO que dados de cliente contêm campos obrigatórios QUANDO a validação é executada ENTÃO o programa verifica identificador de cliente, nome, endereço e informações de contato; registros inválidos são gravados no arquivo ERROUT com contexto completo

11. DADO que duplicatas de cliente (mesmo ID) são detectadas QUANDO a normalização é realizada ENTÃO o programa remove duplicatas e mantém apenas um registro por cliente

12. DADO que caracteres especiais ou campos vazios são encontrados QUANDO o processamento ocorre ENTÃO o programa trata caracteres especiais com codificação apropriada e preenche campos vazios com valores padrão ou marcadores de nulo

13. DADO que o arquivo CUSTOMER-INPUT está disponível e aberto corretamente QUANDO a leitura sequencial é iniciada ENTÃO o programa continua até encontrar o status de EOF (WS-CUSTOMER-EOF = '10')

14. DADO que um erro de leitura ocorre (status diferente de '00' e não EOF) QUANDO o processamento está em andamento ENTÃO o programa exibe mensagem de erro e encerra imediatamente

15. DADO que um erro de escrita ocorre QUANDO um registro é gravado ENTÃO o programa encerra imediatamente com mensagem de erro

16. DADO que todos os registros de exportação foram processados QUANDO a validação de integridade é executada ENTÃO o programa exibe 'CBIMPORT: Import validation completed' e 'CBIMPORT: No validation errors detected'

17. DADO que o processamento é concluído QUANDO a validação de integridade é realizada ENTÃO o programa pode ser expandido para incluir verificações de integridade referencial, somas de verificação, intervalos de valores, formatos de data, números de cartão (Luhn), SSN e documentos governamentais
 
 


## Cenários de Teste

1. Verificar que cada cliente do arquivo CUSTOMER-INPUT é convertido em um registro de exportação com tipo 'C' quando o processamento é iniciado

2. Confirmar que o número de sequência começa em 0 e incrementa de 1 em 1 para cada cliente exportado

3. Validar que o ID da filial '0001' e código de região 'NORTH' são atribuídos a todos os registros de exportação

4. Verificar que o timestamp é formatado corretamente em cada registro de exportação

5. Confirmar que todos os 19 campos de cliente são mapeados corretamente do registro de exportação para o registro normalizado

6. Validar que o arquivo CUSTOUT é criado com as configurações corretas (RECFM=FB, LRECL=500, BLKSIZE=0, SPACE=(TRK,(50,25),RLSE))

7. Verificar que o arquivo CUSTOUT é catalogado no sistema de arquivos mainframe com DISP=(NEW,CATLG,DELETE)

8. Confirmar que registros de exportação são lidos sequencialmente até encontrar o status EOF ('10')

9. Validar que WS-TOTAL-RECORDS-READ é incrementado para cada leitura bem-sucedida (status '00')

10. Verificar que o programa exibe mensagem de erro e executa ABEND quando um erro de leitura ocorre (status diferente de '00' e '10')

11. Confirmar que registros do tipo 'C' (Cliente) são roteados para a rotina 2300

12. Validar que registros do tipo 'A' (Conta) são roteados para a rotina 2400

13. Verificar que registros do tipo 'X' (Referência Cruzada) são roteados para a rotina 2500

14. Confirmar que registros do tipo 'T' (Transação) são roteados para a rotina 2600

15. Validar que registros do tipo 'D' (Cartão) são roteados para a rotina 2650

16. Verificar que registros com tipos desconhecidos são roteados para a rotina 2700 e WS-UNKNOWN-RECORD-TYPE-COUNT é incrementado

17. Confirmar que registros de erro para tipos desconhecidos incluem timestamp, tipo de registro, número de sequência e mensagem de erro

18. Validar que o registro CUSTOMER-RECORD é inicializado com INITIALIZE antes do mapeamento

19. Verificar que todos os campos de cliente são copiados sem transformação adicional durante o mapeamento

20. Confirmar que o status de escrita é validado como '00' após WRITE CUSTOMER-RECORD

21. Validar que o programa exibe mensagem de erro e executa ABEND quando a escrita falha

22. Verificar que WS-CUSTOMER-RECORDS-EXPORTED é incrementado para cada cliente exportado com sucesso

23. Confirmar que WS-TOTAL-RECORDS-EXPORTED é incrementado para cada cliente exportado com sucesso

24. Validar que campos obrigatórios (identificador de cliente, nome, endereço, informações de contato) são verificados

25. Verificar que registros com dados inválidos são gravados no arquivo ERROUT com contexto completo

26. Confirmar que duplicatas de cliente (mesmo ID) são removidas durante a normalização

27. Validar que caracteres especiais são tratados com codificação apropriada

28. Verificar que campos vazios são preenchidos com valores padrão ou marcadores de nulo

29. Confirmar que a data de nascimento está no formato YYYY-MM-DD

30. Validar que o programa exibe 'CBIMPORT: Import validation completed' após processar todos os registros

31. Verificar que o programa exibe 'CBIMPORT: No validation errors detected' quando nenhum erro é encontrado

32. Confirmar que o programa continua até encontrar o status EOF (WS-CUSTOMER-EOF = '10') no arquivo CUSTOMER-INPUT

33. Validar que o arquivo EXPORT-INPUT é lido com registros de 500 caracteres mapeados para a estrutura EXPORT-RECORD

34. Verificar que a estrutura EXPORT-RECORD é definida via COPY CVEXPORT

35. Confirmar que a estrutura CVCUS01Y (copybook do cliente) é utilizada para mapeamento de dados

36. Validar que a estrutura CVEXPORT (copybook do registro de exportação) é utilizada para leitura de registros

37. Verificar que o programa valida que o tipo de registro (EXPORT-REC-TYPE) está presente e é um caractere único

38. Confirmar que o loop de processamento utiliza PERFORM UNTIL WS-EXPORT-EOF para controlar a iteração

39. Validar que cada registro lido é processado pela rotina 2200-PROCESS-RECORD-BY-TYPE para classificação

40. Verificar que o arquivo CUSTOMER-INPUT está disponível e aberto corretamente antes do processamento

41. Confirmar que o arquivo EXPORT-INPUT está aberto em modo INPUT

42. Validar que o arquivo CUSTOMER-OUTPUT está aberto em modo OUTPUT

43. Verificar que o arquivo ERROUT está disponível para registrar erros de validação

44. Confirmar que a alocação de espaço permite crescimento dinâmico com 50 trilhas iniciais e 25 trilhas adicionais

45. Validar que a disposição RLSE libera espaço não utilizado no arquivo CUSTOUT

46. Verificar que um arquivo anterior é deletado quando DISP=(NEW,CATLG,DELETE) é aplicado

47. Confirmar que o novo arquivo é catalogado no sistema de arquivos mainframe após a criação
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Migração"] -->|Inicia Processamento| B["Sistema de Processamento de Migração"]
    
    B --> C["Leitor de Arquivo de Entrada"]
    C -->|CUSTOMER-INPUT| D["Registro de Exportação"]
    
    D --> E["Classificador de Tipo de Registro"]
    
    E -->|Tipo C - Cliente| F["Processador de Cliente"]
    E -->|Tipo A - Conta| G["Processador de Conta"]
    E -->|Tipo X - Referência Cruzada| H["Processador de Referência"]
    E -->|Tipo T - Transação| I["Processador de Transação"]
    E -->|Tipo D - Cartão| J["Processador de Cartão"]
    E -->|Tipo Desconhecido| K["Gerador de Erro"]
    
    F --> L["Normalizador de Dados"]
    G --> L
    H --> L
    I --> L
    J --> L
    
    L --> M["Validador de Integridade"]
    M -->|Campos Obrigatórios| N["Verificador de Duplicatas"]
    M -->|Caracteres Especiais| O["Tratador de Codificação"]
    M -->|Campos Vazios| P["Preenchedor de Padrões"]
    
    N --> Q["Escritor de Saída"]
    O --> Q
    P --> Q
    K --> R["Arquivo ERROUT"]
    
    Q -->|Status Validado| S["Arquivo CUSTOUT"]
    Q -->|Erro de Escrita| T["ABEND com Mensagem de Erro"]
    
    S --> U["Validador Final de Integridade"]
    U -->|Sucesso| V["Relatório de Conclusão"]
    U -->|Erro| R
    
    V -->|Mensagens de Sucesso| A
    R -->|Contexto Completo de Erro| A
    T -->|Encerramento| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style F fill:#f3e5f5
    style G fill:#f3e5f5
    style H fill:#f3e5f5
    style I fill:#f3e5f5
    style J fill:#f3e5f5
    style K fill:#ffebee
    style L fill:#e8f5e9
    style M fill:#e8f5e9
    style N fill:#e8f5e9
    style O fill:#e8f5e9
    style P fill:#e8f5e9
    style Q fill:#fce4ec
    style S fill:#c8e6c9
    style R fill:#ffcdd2
    style U fill:#e8f5e9
    style V fill:#c8e6c9
```
 


## Subtarefas

### Exportação de Registros de Clientes

Esta subtarefa processa todos os registros de clientes do arquivo CUSTOMER-INPUT e os converte em registros de exportação padronizados. Para cada cliente lido, um novo registro de exportação é criado com tipo 'C' (Customer), timestamp formatado, número de sequência incrementado (começando em 0 e incrementando de 1 em 1 para cada registro), ID da filial '0001' e código de região 'NORTH'. Os campos do cliente são mapeados diretamente para o registro de exportação, incluindo: ID do cliente, nomes (primeiro, meio, último), endereço (3 linhas, estado, país, CEP), números de telefone (até 2), SSN (número de seguro social), ID emitido pelo governo, data de nascimento no formato YYYY-MM-DD, ID da conta EFT, indicador de titular de cartão principal e pontuação de crédito FICO. O processo lê sequencialmente até encontrar o status de fim de arquivo (WS-CUSTOMER-EOF = '10'). Cada registro é escrito no arquivo de exportação com validação de status '00'. Se houver erro na leitura (status diferente de '00' e não EOF), o programa exibe mensagem de erro e encerra. Se houver erro na escrita, o programa também encerra. Um contador (WS-CUSTOMER-RECORDS-EXPORTED) é incrementado para cada cliente exportado com sucesso, e o contador total (WS-TOTAL-RECORDS-EXPORTED) também é incrementado. A validação de entrada garante que o arquivo CUSTOMER-INPUT esteja disponível e aberto corretamente. As dependências incluem a estrutura de dados CVCUS01Y (copybook do cliente) e a estrutura CVEXPORT (copybook do registro de exportação).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Normalização e Separação de Dados de Cliente

Esta subtarefa extrai registros de dados de cliente do arquivo de exportação multi-registro e os normaliza em um formato padrão, gravando-os no arquivo CUSTOUT (AWS.M2.CARDDEMO.CUSTDATA.IMPORT). O arquivo de saída é configurado com RECFM=FB (Fixed Block), LRECL=500 (comprimento de registro fixo de 500 bytes) e BLKSIZE=0 (tamanho de bloco otimizado automaticamente). A alocação de espaço é de 50 trilhas iniciais com 25 trilhas adicionais conforme necessário (SPACE=(TRK,(50,25),RLSE)), permitindo crescimento dinâmico. Os dados de cliente são validados quanto a campos obrigatórios (como identificador de cliente, nome, endereço, informações de contato) e formatados conforme padrão de destino. Regras de negócio incluem: remoção de duplicatas de cliente (mesmo ID de cliente), tratamento de caracteres especiais e codificação, preenchimento de campos vazios com valores padrão ou marcadores de nulo. Erros de validação de dados de cliente (campos inválidos, comprimento inadequado) são registrados no arquivo ERROUT com contexto completo do registro problemático. A disposição DISP=(NEW,CATLG,DELETE) garante que um arquivo anterior seja deletado e o novo arquivo seja catalogado no sistema de arquivos mainframe.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Leitura Sequencial de Registros de Exportação

Implementa a leitura sequencial de registros do arquivo de exportação de migração. O programa lê registros de 500 caracteres do arquivo EXPORT-INPUT usando a instrução READ com a cláusula INTO para mapear para a estrutura EXPORT-RECORD. O processo continua até encontrar o status '10' (EOF - End of File). Para cada leitura bem-sucedida (status '00'), incrementa o contador WS-TOTAL-RECORDS-READ em 1 unidade. Se ocorrer um erro de leitura (status diferente de '00' e '10'), o programa exibe mensagem de erro com o código de status e executa ABEND. O loop de processamento utiliza a estrutura PERFORM UNTIL WS-EXPORT-EOF para controlar a iteração. Cada registro lido é então processado pela rotina 2200-PROCESS-RECORD-BY-TYPE para classificação e tratamento específico. Validação: o programa valida que o status de leitura é sempre '00' ou '10', rejeitando qualquer outro valor. Dependências: arquivo EXPORT-INPUT aberto em modo INPUT, estrutura EXPORT-RECORD definida via COPY CVEXPORT, e rotina de processamento por tipo de registro.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Classificação e Roteamento de Registros por Tipo

Implementa a lógica de classificação de registros de exportação baseada no tipo de registro (EXPORT-REC-TYPE) e roteia cada registro para a rotina de processamento apropriada. Utiliza a estrutura EVALUATE WHEN para comparar o campo EXPORT-REC-TYPE com seis tipos válidos: 'C' (Customer/Cliente), 'A' (Account/Conta), 'X' (Cross-reference/Referência Cruzada), 'T' (Transaction/Transação), 'D' (Card/Cartão), e qualquer outro tipo é tratado como desconhecido (WHEN OTHER). Para cada tipo válido, executa a rotina de processamento correspondente (2300, 2400, 2500, 2600, 2650). Registros com tipos desconhecidos são capturados pela cláusula WHEN OTHER e roteados para a rotina 2700-PROCESS-UNKNOWN-RECORD, que incrementa o contador WS-UNKNOWN-RECORD-TYPE-COUNT e gera um registro de erro. Esta abordagem garante que nenhum registro seja perdido ou ignorado silenciosamente. Validação: o programa valida que o tipo de registro está presente e é um caractere único. Tratamento de erros: registros desconhecidos são registrados com timestamp, tipo de registro, número de sequência e mensagem de erro. Dependências: campo EXPORT-REC-TYPE do registro de exportação, rotinas de processamento específicas por tipo (2300-2700).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Processamento e Mapeamento de Registros de Cliente

Extrai dados de cliente do registro de exportação e mapeia para o formato normalizado do arquivo de saída CUSTOMER-OUTPUT. Inicializa o registro CUSTOMER-RECORD com INITIALIZE para limpar dados anteriores. Realiza mapeamento campo-a-campo de 19 campos de dados: ID do cliente (EXP-CUST-ID → CUST-ID), nome completo (primeiro, meio, último), três linhas de endereço, código de estado, código de país, CEP, dois números de telefone, SSN (número de segurança social), ID de documento governamental, data de nascimento (formato YYYY-MM-DD), ID de conta EFT (transferência eletrônica de fundos), indicador de titular de cartão principal, e pontuação de crédito FICO. Cada campo é copiado diretamente do registro de exportação para o registro de cliente normalizado. Após o mapeamento completo, escreve o registro no arquivo CUSTOMER-OUTPUT usando WRITE CUSTOMER-RECORD. Valida o status de escrita (WS-CUSTOMER-STATUS) comparando com '00'; se falhar, exibe mensagem de erro e executa ABEND. Incrementa o contador WS-CUSTOMER-RECORDS-IMPORTED em 1 para cada cliente importado com sucesso. Validação: todos os campos são copiados como-estão, sem transformação ou validação adicional (a validação ocorre em etapa posterior). Tratamento de erros: falha na escrita causa ABEND imediato. Dependências: estrutura EXPORT-RECORD com campos EXP-CUST-*, estrutura CUSTOMER-RECORD via COPY CVCUS01Y, arquivo CUSTOMER-OUTPUT aberto em modo OUTPUT.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Validação de Integridade de Importação

Executa validação de integridade após o processamento de todos os registros de exportação. Atualmente, o programa exibe mensagens indicando que a validação foi concluída e que nenhum erro de validação foi detectado. Esta é uma etapa de placeholder que pode ser expandida para incluir validações mais robustas, como: verificação de integridade referencial (garantir que todos os IDs de cliente referenciados em contas existem), verificação de somas de verificação (checksums) se implementadas no arquivo de exportação, validação de intervalos de valores (ex: saldos não negativos, limites de crédito positivos), validação de formatos de data (YYYY-MM-DD), validação de números de cartão (algoritmo de Luhn), validação de SSN e documentos governamentais. Atualmente, o programa apenas exibe: 'CBIMPORT: Import validation completed' e 'CBIMPORT: No validation errors detected'. Dependências: conclusão do processamento de todos os registros, estruturas de dados normalizadas nos arquivos de saída.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 
 
 