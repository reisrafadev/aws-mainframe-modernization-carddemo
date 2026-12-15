# Categorização Automática de Transações Diárias

## História de Usuário
Como um analista de processamento de transações, eu quero que o sistema categorize automaticamente cada transação diária em suas categorias específicas, validando regras de negócio e limites, para que as transações sejam corretamente classificadas e apenas transações válidas sejam processadas.


## Critérios de Aceitação

1. DADO uma transação diária com código de tipo válido QUANDO o sistema processa a transação ENTÃO ela deve ser classificada em uma das categorias: compras no débito, compras no crédito, saques, transferências, pagamentos, devoluções ou ajustes

2. DADO uma transação de compra QUANDO o sistema valida a transação ENTÃO o valor deve ser positivo e a transação deve ser permitida para o tipo de cartão utilizado

3. DADO uma transação de saque QUANDO o sistema valida a transação ENTÃO o valor deve estar dentro do limite diário permitido para saques

4. DADO uma transação de devolução QUANDO o sistema valida a transação ENTÃO deve existir uma transação original válida referenciada e o sistema deve permitir a devolução

5. DADO uma transação de ajuste QUANDO o sistema valida a transação ENTÃO deve conter justificativa e estar de acordo com as regras de negócio

6. DADO um código de tipo de transação desconhecido QUANDO o sistema processa a transação ENTÃO a transação deve ser rejeitada com mensagem de erro clara

7. DADO um código de tipo de transação descontinuado (inativo) QUANDO o sistema valida a transação ENTÃO a transação deve ser rejeitada

8. DADO uma transação com categoria inválida ou que não atende às regras de negócio QUANDO o sistema processa a transação ENTÃO ela deve ser marcada para revisão manual com motivo documentado

9. DADO uma transação de compra em cartão não permitido para esse tipo QUANDO o sistema valida a transação ENTÃO a transação deve ser rejeitada

10. O sistema deve consultar as tabelas de referência de tipos de transação para validar cada código

11. O sistema deve aplicar as regras de negócio específicas por tipo de cartão durante a categorização

12. O sistema deve registrar o resultado da categorização (sucesso, rejeição ou marcação para revisão) com timestamp e motivo
 
 


## Cenários de Teste

1. Verificar que uma transação de compra no débito com valor positivo e cartão permitido é categorizada corretamente como 'compras no débito'

2. Verificar que uma transação de compra no crédito com valor positivo e cartão permitido é categorizada corretamente como 'compras no crédito'

3. Verificar que um saque dentro do limite diário é categorizado como 'saque' e aprovado

4. Verificar que um saque que excede o limite diário é rejeitado com mensagem de erro específica

5. Verificar que uma transferência com dados válidos é categorizada como 'transferência'

6. Verificar que um pagamento com dados válidos é categorizado como 'pagamento'

7. Verificar que uma devolução referenciando uma transação original válida é categorizada como 'devolução'

8. Verificar que uma devolução sem transação original referenciada é rejeitada

9. Verificar que um ajuste com justificativa válida é categorizado como 'ajuste'

10. Verificar que um ajuste sem justificativa é marcado para revisão manual

11. Verificar que um código de tipo de transação desconhecido resulta em rejeição com mensagem de erro

12. Verificar que um código de tipo de transação descontinuado (inativo) resulta em rejeição

13. Verificar que uma compra em cartão não permitido para esse tipo de transação é rejeitada

14. Verificar que uma compra com valor negativo é rejeitada

15. Verificar que o sistema consulta corretamente a tabela de referência de tipos de transação

16. Verificar que o sistema aplica as regras de negócio específicas por tipo de cartão (débito vs crédito)

17. Verificar que transações marcadas para revisão manual contêm motivo documentado e timestamp

18. Verificar que o sistema processa múltiplas transações em lote mantendo a integridade de cada categorização

19. Verificar que o sistema registra auditoria de todas as categorizações realizadas

20. Verificar que o sistema trata corretamente valores decimais e diferentes moedas (se aplicável)
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Processamento"] -->|Submete Transações| B["Sistema de Categorização"]
    
    B --> C["Validador de Código de Tipo"]
    C -->|Consulta| D["Tabela de Referência<br/>Tipos de Transação"]
    D -->|Retorna Status| C
    
    C -->|Código Válido e Ativo| E["Motor de Categorização"]
    C -->|Código Inválido ou Inativo| F["Rejeição"]
    
    E --> G["Validador de Regras<br/>de Negócio"]
    
    G --> H["Validador por Tipo<br/>de Cartão"]
    H -->|Consulta| I["Tabela de Referência<br/>Tipos de Cartão"]
    I -->|Retorna Regras| H
    
    G --> J["Validador de Limites<br/>e Valores"]
    J -->|Consulta| K["Tabela de Limites<br/>Diários"]
    K -->|Retorna Limites| J
    
    G --> L["Validador de<br/>Referências"]
    L -->|Consulta| M["Histórico de<br/>Transações"]
    M -->|Retorna Dados| L
    
    H -->|Válido| N["Classificação<br/>em Categoria"]
    J -->|Válido| N
    L -->|Válido| N
    
    H -->|Inválido| O["Marcação para<br/>Revisão Manual"]
    J -->|Inválido| O
    L -->|Inválido| O
    
    N --> P["Transação Categorizada<br/>com Sucesso"]
    O --> Q["Transação Marcada<br/>para Revisão"]
    F --> R["Transação Rejeitada"]
    
    P --> S["Registro de Auditoria<br/>e Timestamp"]
    Q --> S
    R --> S
    
    S --> T["Banco de Dados<br/>de Transações"]
    
    T -->|Resultado| U["Relatório para<br/>Analista"]
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style N fill:#c8e6c9
    style O fill:#ffe0b2
    style F fill:#ffcdd2
    style S fill:#f3e5f5
    style T fill:#eceff1
```
 


## Subtarefas

### Classificação e Categorização de Transações

Este subtask classifica cada transação diária em categorias específicas baseado no tipo de operação. As categorias incluem: compras no débito, compras no crédito, saques, transferências, pagamentos, devoluções e ajustes. A classificação é determinada por um código de tipo de transação presente no registro. Regras de negócio aplicadas: transações de compra devem ter valor positivo, saques devem estar dentro do limite diário permitido, devoluções devem referenciar uma transação original válida, ajustes devem ser justificados. Validações incluem verificação se o tipo de transação é reconhecido no sistema, se o código está ativo (não descontinuado), e se a transação é permitida para o tipo de cartão utilizado. Tratamento de erros: tipos de transação desconhecidos são rejeitados, transações com categorias inválidas são marcadas para revisão manual. Dependências incluem tabelas de referência de tipos de transação e regras de negócio por tipo de cartão.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.DALYTRAN.PS" class="badge">AWS.M2.CARDDEMO.DALYTRAN.PS</a>
</div>
 
 
 