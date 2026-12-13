# Relatório Consolidado de Conclusão da Migração de Dados de Clientes

## História de Usuário
Como um analista de migração de dados, eu quero gerar um relatório consolidado de conclusão que inclua estatísticas detalhadas de exportação e importação de todos os tipos de registros, para que eu possa validar a integridade da migração e identificar potenciais problemas no processamento dos dados.


## Critérios de Aceitação

1. DADO que o programa DBUNLDGS foi inicializado com sucesso QUANDO o sistema aceita a data atual em formato YYMMDD e o dia do ano em formato YYDDD ENTÃO as variáveis de trabalho são inicializadas e a mensagem 'STARTING PROGRAM DBUNLDGS' é exibida com a data do sistema

2. DADO que todos os registros foram processados durante a exportação QUANDO o processo de exportação é finalizado ENTÃO um relatório de estatísticas de exportação é gerado contendo: número total de registros de clientes exportados (WS-CUSTOMER-RECORDS-EXPORTED), número total de registros de contas exportados (WS-ACCOUNT-RECORDS-EXPORTED), número total de registros XREF exportados (WS-XREF-RECORDS-EXPORTED), número total de registros de transações exportados (WS-TRAN-RECORDS-EXPORTED), número total de registros de cartões exportados (WS-CARD-RECORDS-EXPORTED) e o número total geral de registros exportados (WS-TOTAL-RECORDS-EXPORTED)

3. DADO que todos os sete arquivos de entrada e saída foram processados QUANDO o processo de importação é finalizado ENTÃO todos os arquivos (EXPORT-INPUT, CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT, ERROR-OUTPUT) são fechados sequencialmente e a mensagem 'CBIMPORT: Import completed' é exibida

4. DADO que a importação foi concluída QUANDO o relatório de estatísticas de importação é gerado ENTÃO o relatório contém: total de registros lidos (WS-TOTAL-RECORDS-READ), número de clientes importados (WS-CUSTOMER-RECORDS-IMPORTED), número de contas importadas (WS-ACCOUNT-RECORDS-IMPORTED), número de referências cruzadas importadas (WS-XREF-RECORDS-IMPORTED), número de transações importadas (WS-TRAN-RECORDS-IMPORTED), número de cartões importados (WS-CARD-RECORDS-IMPORTED), número de registros de erro escritos (WS-ERROR-RECORDS-WRITTEN) e número de tipos de registro desconhecidos encontrados (WS-UNKNOWN-RECORD-TYPE-COUNT)

5. DADO que o processamento de todos os registros foi concluído QUANDO a finalização do processo é executada ENTÃO a mensagem 'CLOSING THE FILE' é exibida e o programa retorna ao programa chamador com GOBACK

6. DADO que ocorreu um erro durante a inicialização ou processamento QUANDO o programa detecta a falha ENTÃO o procedimento 9999-ABEND é executado, exibindo 'DBUNLDGS ABENDING ...' e retornando código de erro 16

7. Sistema deve manter contadores precisos de cada tipo de registro (clientes, contas, XREFs, transações e cartões) durante todo o processamento, incrementando-os conforme cada registro é processado

8. Sistema deve calcular corretamente o total geral de registros exportados como a soma de todos os contadores individuais (exemplo: 1.000 + 2.500 + 3.000 + 50.000 + 5.000 = 61.500)

9. Sistema deve manter flags de controle de fluxo (WS-END-OF-ROOT-SEG, WS-END-OF-CHILD-SEG) para gerenciar o loop de processamento até que todos os registros sejam lidos

10. Recurso deve validar que a estrutura de dados PRM-INFO contém parâmetros de configuração válidos (P-EXPIRY-DAYS, P-CHKP-FREQ, P-DEBUG-FLAG) antes de iniciar o processamento
 
 


## Cenários de Teste

1. Verificar que o programa exibe a data atual do sistema no formato YYMMDD quando iniciado

2. Confirmar que o programa aceita o dia do ano em formato YYDDD do sistema operacional

3. Validar que todos os contadores de registros (WS-CUSTOMER-RECORDS-EXPORTED, WS-ACCOUNT-RECORDS-EXPORTED, WS-XREF-RECORDS-EXPORTED, WS-TRAN-RECORDS-EXPORTED, WS-CARD-RECORDS-EXPORTED) são inicializados em zero

4. Verificar que o relatório de exportação exibe corretamente o total geral de registros como soma de todos os tipos quando 1.000 clientes, 2.500 contas, 3.000 XREFs, 50.000 transações e 5.000 cartões são exportados (total esperado: 61.500)

5. Confirmar que o relatório de importação lista todos os oito componentes obrigatórios (total lido, clientes, contas, XREFs, transações, cartões, erros, tipos desconhecidos)

6. Validar que a mensagem 'CBIMPORT: Import completed' é exibida após o fechamento bem-sucedido de todos os sete arquivos

7. Verificar que os sete arquivos (EXPORT-INPUT, CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT, ERROR-OUTPUT) são fechados na sequência correta

8. Confirmar que a mensagem 'CLOSING THE FILE' é exibida antes do programa retornar ao chamador

9. Validar que o programa retorna código de erro 16 quando ocorre falha durante a inicialização

10. Verificar que o programa exibe 'DBUNLDGS ABENDING ...' quando um erro crítico é detectado

11. Confirmar que o programa executa a sequência correta: 1000-INITIALIZE → loop 2000-FIND-NEXT-AUTH-SUMMARY → 4000-FILE-CLOSE → GOBACK

12. Validar que o loop de processamento continua até que WS-END-OF-ROOT-SEG seja definido como 'Y'

13. Verificar que o relatório de importação identifica corretamente o número de registros de erro quando 5 erros são encontrados

14. Confirmar que o relatório de importação identifica corretamente tipos de registro desconhecidos quando 2 tipos desconhecidos são encontrados

15. Validar que os contadores de registros deletados (WS-NO-SUMRY-DELETED, WS-NO-DTL-DELETED) são inicializados corretamente

16. Verificar que o programa acessa corretamente os parâmetros de configuração da estrutura PRM-INFO (P-EXPIRY-DAYS, P-CHKP-FREQ, P-DEBUG-FLAG)

17. Confirmar que o relatório de exportação é exibido apenas após o fechamento bem-sucedido de todos os arquivos de saída

18. Validar que o programa trata corretamente o cenário onde nenhum registro é processado (todos os contadores em zero)

19. Verificar que o programa mantém precisão nos contadores mesmo quando processa um grande volume de registros (ex: 100.000+ registros)

20. Confirmar que as mensagens de status indicam sucesso da exportação/importação quando todos os registros são processados sem erros
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Migração"] -->|Inicia Programa| B["DBUNLDGS<br/>Inicialização"]
    
    B -->|Valida Parâmetros| C["PRM-INFO<br/>Configuração"]
    B -->|Inicializa Contadores| D["Variáveis de Trabalho<br/>Exportação"]
    
    C -->|Parâmetros Válidos| E{Inicialização<br/>Bem-sucedida?}
    E -->|Não| F["9999-ABEND<br/>Código Erro 16"]
    F -->|Retorna| A
    
    E -->|Sim| G["1000-INITIALIZE<br/>Exibe Data/Hora"]
    
    G --> H["Arquivo de Entrada<br/>EXPORT-INPUT"]
    H --> I["Loop 2000<br/>Processamento de Registros"]
    
    I --> J["Contadores por Tipo"]
    J -->|Clientes| K["WS-CUSTOMER-RECORDS-EXPORTED"]
    J -->|Contas| L["WS-ACCOUNT-RECORDS-EXPORTED"]
    J -->|XREFs| M["WS-XREF-RECORDS-EXPORTED"]
    J -->|Transações| N["WS-TRAN-RECORDS-EXPORTED"]
    J -->|Cartões| O["WS-CARD-RECORDS-EXPORTED"]
    
    K --> P["Cálculo Total<br/>WS-TOTAL-RECORDS-EXPORTED"]
    L --> P
    M --> P
    N --> P
    O --> P
    
    I -->|Fim de Dados| Q["Relatório de Exportação<br/>Estatísticas Detalhadas"]
    Q --> R["Arquivos de Saída<br/>por Tipo de Registro"]
    
    R --> S["4000-FILE-CLOSE<br/>Fechamento Sequencial"]
    S -->|Fecha 7 Arquivos| T["EXPORT-INPUT<br/>CUSTOMER-OUTPUT<br/>ACCOUNT-OUTPUT<br/>XREF-OUTPUT<br/>TRANSACTION-OUTPUT<br/>CARD-OUTPUT<br/>ERROR-OUTPUT"]
    
    T --> U["Processamento de Importação<br/>CBIMPORT"]
    
    U --> V["Contadores de Importação"]
    V -->|Total Lido| W["WS-TOTAL-RECORDS-READ"]
    V -->|Clientes| X["WS-CUSTOMER-RECORDS-IMPORTED"]
    V -->|Contas| Y["WS-ACCOUNT-RECORDS-IMPORTED"]
    V -->|XREFs| Z["WS-XREF-RECORDS-IMPORTED"]
    V -->|Transações| AA["WS-TRAN-RECORDS-IMPORTED"]
    V -->|Cartões| AB["WS-CARD-RECORDS-IMPORTED"]
    V -->|Erros| AC["WS-ERROR-RECORDS-WRITTEN"]
    V -->|Desconhecidos| AD["WS-UNKNOWN-RECORD-TYPE-COUNT"]
    
    W --> AE["Relatório de Importação<br/>Consolidado"]
    X --> AE
    Y --> AE
    Z --> AE
    AA --> AE
    AB --> AE
    AC --> AE
    AD --> AE
    
    AE --> AF["Validação de Integridade<br/>Exportação vs Importação"]
    AF --> AG["Identificação de Problemas<br/>Discrepâncias e Erros"]
    
    AG --> AH["Mensagem Sucesso<br/>CBIMPORT: Import completed"]
    AH --> AI["CLOSING THE FILE"]
    AI --> AJ["GOBACK<br/>Retorna ao Chamador"]
    
    AJ -->|Entrega Relatório| A
    
    style B fill:#e1f5ff
    style Q fill:#c8e6c9
    style AE fill:#c8e6c9
    style AF fill:#fff9c4
    style AG fill:#fff9c4
    style F fill:#ffcdd2
```
 


## Subtarefas

### Geração de Relatório de Estatísticas de Exportação

Esta subtarefa é responsável pela finalização do processo de exportação e geração de um relatório detalhado com estatísticas de processamento. Após o fechamento de todos os arquivos de entrada e saída, o programa exibe um relatório consolidado que inclui: número total de registros de clientes exportados (WS-CUSTOMER-RECORDS-EXPORTED), número total de registros de contas exportados (WS-ACCOUNT-RECORDS-EXPORTED), número total de registros XREF exportados (WS-XREF-RECORDS-EXPORTED), número total de registros de transações exportados (WS-TRAN-RECORDS-EXPORTED), número total de registros de cartões exportados (WS-CARD-RECORDS-EXPORTED) e o número total geral de registros exportados (WS-TOTAL-RECORDS-EXPORTED). Por exemplo, se foram exportados 1.000 clientes, 2.500 contas, 3.000 XREFs, 50.000 transações e 5.000 cartões, o total seria 61.500 registros. Cada contador é incrementado durante o processamento de seus respectivos registros. O programa também exibe mensagens de status indicando que a exportação foi concluída com sucesso. Estas estatísticas são críticas para validar a integridade da migração e garantir que todos os dados foram processados. As dependências incluem a correta manutenção de todos os contadores durante o processamento e o fechamento bem-sucedido de todos os arquivos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 

### Finalização de Importação e Geração de Relatório de Estatísticas

Encerra o processo de importação, fecha todos os arquivos abertos e gera um relatório consolidado de estatísticas de importação. Fecha sequencialmente os sete arquivos: EXPORT-INPUT, CUSTOMER-OUTPUT, ACCOUNT-OUTPUT, XREF-OUTPUT, TRANSACTION-OUTPUT, CARD-OUTPUT, e ERROR-OUTPUT. Exibe um relatório detalhado contendo: mensagem de conclusão 'CBIMPORT: Import completed', total de registros lidos (WS-TOTAL-RECORDS-READ), número de clientes importados (WS-CUSTOMER-RECORDS-IMPORTED), número de contas importadas (WS-ACCOUNT-RECORDS-IMPORTED), número de referências cruzadas importadas (WS-XREF-RECORDS-IMPORTED), número de transações importadas (WS-TRAN-RECORDS-IMPORTED), número de cartões importados (WS-CARD-RECORDS-IMPORTED), número de registros de erro escritos (WS-ERROR-RECORDS-WRITTEN), e número de tipos de registro desconhecidos encontrados (WS-UNKNOWN-RECORD-TYPE-COUNT). Exemplo de relatório: 'Total Records Read: 1000', 'Customers Imported: 250', 'Accounts Imported: 300', 'XRefs Imported: 450', 'Transactions Imported: 5000', 'Cards Imported: 350', 'Errors Written: 5', 'Unknown Record Types: 2'. Este relatório fornece visibilidade completa sobre o sucesso da importação e identifica potenciais problemas (ex: número de erros elevado, tipos desconhecidos detectados). Dependências: conclusão do processamento de todos os registros, fechamento bem-sucedido de todos os arquivos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBIMPORT" class="badge">CBIMPORT</a>
</div>
 

### Inicialização e Finalização do Processo de Exportação

Esta subtarefa gerencia a inicialização do programa DBUNLDGS e a finalização do processo de exportação de dados de autorização. Na inicialização (procedimento 1000-INITIALIZE): (1) Aceita a data atual do sistema em formato YYMMDD através do comando ACCEPT CURRENT-DATE FROM DATE; (2) Aceita o dia do ano em formato YYDDD através do comando ACCEPT CURRENT-YYDDD FROM DAY; (3) Inicializa variáveis de trabalho incluindo contadores de registros processados (WS-NO-SUMRY-READ, WS-NO-DTL-READ), contadores de registros deletados (WS-NO-SUMRY-DELETED, WS-NO-DTL-DELETED), e flags de controle de fluxo (WS-END-OF-ROOT-SEG, WS-END-OF-CHILD-SEG); (4) Exibe mensagens de inicialização incluindo 'STARTING PROGRAM DBUNLDGS' e a data atual do sistema. Na finalização (procedimento 4000-FILE-CLOSE): (1) Exibe mensagem 'CLOSING THE FILE' indicando conclusão do processamento; (2) Encerra o programa com GOBACK retornando ao programa chamador. Tratamento de erros: Se ocorrer erro durante a inicialização (como falha ao abrir arquivos de saída - código comentado), o programa executa 9999-ABEND que exibe 'DBUNLDGS ABENDING ...' e retorna código de erro 16. Fluxo de controle: O programa principal (MAIN-PARA) executa a sequência: 1000-INITIALIZE, depois loop 2000-FIND-NEXT-AUTH-SUMMARY até WS-END-OF-ROOT-SEG='Y', depois 4000-FILE-CLOSE, e finalmente GOBACK. Dependências: O componente depende do sistema operacional para fornecer data/hora do sistema, e da estrutura de dados PRM-INFO que contém parâmetros de configuração como P-EXPIRY-DAYS (dias de expiração), P-CHKP-FREQ (frequência de checkpoint), e P-DEBUG-FLAG (flag de debug).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/DBUNLDGS" class="badge">DBUNLDGS</a>
</div>
 
 
 