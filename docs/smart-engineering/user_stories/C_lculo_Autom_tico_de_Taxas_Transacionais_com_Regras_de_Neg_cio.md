# Cálculo Automático de Taxas Transacionais com Regras de Negócio

## História de Usuário
Como um processador de transações, eu quero calcular automaticamente as taxas e encargos aplicáveis a cada transação conforme regras de negócio específicas, para que o sistema aplique corretamente os valores devidos e garanta conformidade regulatória.


## Critérios de Aceitação

1. DADO uma transação com valor, tipo e categoria de cartão QUANDO o sistema processa a transação ENTÃO a taxa é calculada usando a fórmula: (Valor da Transação × Percentual de Taxa) + Taxa Fixa

2. DADO uma transação de compra de R$ 1.000,00 com taxa de 2,5% + R$ 5,00 de taxa fixa QUANDO o cálculo é realizado ENTÃO o resultado é R$ 30,00

3. DADO uma transação internacional QUANDO o sistema calcula a taxa ENTÃO uma taxa adicional de 1,5% é aplicada ao valor base

4. DADO uma transação realizada fora do horário comercial QUANDO o sistema calcula a taxa ENTÃO uma taxa adicional de 0,5% é aplicada

5. DADO uma transação com valor abaixo de R$ 10,00 QUANDO o sistema calcula a taxa ENTÃO a taxa mínima de R$ 0,50 é aplicada

6. DADO uma transação com valor acima de R$ 100.000,00 QUANDO o sistema calcula a taxa ENTÃO a taxa máxima de 3% é aplicada

7. DADO um cliente com status VIP QUANDO uma transação é processada ENTÃO um desconto de 50% é aplicado sobre o valor total de taxas

8. DADO uma transação QUANDO o sistema valida a taxa calculada ENTÃO verifica se não excede limites regulatórios e registra erro crítico se exceder

9. DADO uma transação QUANDO o sistema valida saldo ENTÃO confirma que o cliente possui saldo suficiente para cobrir taxa + valor da transação

10. DADO uma indisponibilidade da tabela de taxas QUANDO o sistema processa uma transação ENTÃO utiliza taxa padrão como fallback

11. DADO um cálculo que resulta em valor negativo QUANDO o sistema processa ENTÃO registra um erro crítico e não processa a transação

12. DADO transações de tipos diferentes (compra vs. saque) QUANDO o sistema calcula taxas ENTÃO aplica percentuais e taxas fixas diferenciadas por tipo

13. DADO cartões de categorias diferentes (premium vs. standard) QUANDO o sistema calcula taxas ENTÃO aplica taxas específicas por categoria

14. DADO uma transação doméstica vs. internacional QUANDO o sistema calcula taxas ENTÃO aplica taxas diferenciadas por localização geográfica
 
 


## Cenários de Teste

1. Verificar que o cálculo básico de taxa está correto quando uma transação de R$ 1.000,00 com 2,5% + R$ 5,00 resulta em R$ 30,00

2. Confirmar que transações internacionais recebem taxa adicional de 1,5% quando processadas

3. Validar que transações fora do horário comercial (ex: 22h) recebem taxa adicional de 0,5%

4. Verificar que transações abaixo de R$ 10,00 aplicam taxa mínima de R$ 0,50 e não calculam percentual

5. Confirmar que transações acima de R$ 100.000,00 são limitadas a taxa máxima de 3%

6. Validar que clientes VIP recebem desconto de 50% sobre o valor total de taxas calculadas

7. Verificar que o sistema rejeita transações quando o cliente não possui saldo suficiente para cobrir taxa + valor

8. Confirmar que o sistema utiliza taxa padrão quando a tabela de taxas não está disponível

9. Validar que o sistema registra erro crítico quando o cálculo resulta em valor negativo

10. Verificar que transações de compra e saque possuem taxas diferenciadas

11. Confirmar que cartões premium e standard recebem taxas diferentes

12. Validar que a taxa calculada não excede limites regulatórios estabelecidos

13. Verificar comportamento quando múltiplos modificadores são aplicados (ex: cliente VIP + transação internacional + fora do horário)

14. Confirmar que o sistema registra auditoria de todas as taxas calculadas para conformidade regulatória

15. Validar que transações com valores extremos (muito baixos e muito altos) são tratadas corretamente conforme regras de mínimo e máximo
 
 


## Diagrama
```mermaid
flowchart TD
    A["Transação Recebida"] --> B["Validador de Transação"]
    
    B --> C{"Dados Válidos?"}
    C -->|Não| D["Registrar Erro Crítico"]
    C -->|Sim| E["Motor de Cálculo de Taxas"]
    
    E --> F["Extrator de Parâmetros"]
    F --> G["Tabela de Taxas"]
    F --> H["Perfil do Cliente"]
    F --> I["Contexto da Transação"]
    
    G --> J["Calculadora de Taxa Base"]
    H --> J
    I --> J
    
    J --> K["Aplicador de Modificadores"]
    K --> L["Taxa Internacional?"]
    K --> M["Fora do Horário?"]
    K --> N["Cliente VIP?"]
    K --> O["Valor Extremo?"]
    
    L --> P["Agregador de Taxas"]
    M --> P
    N --> P
    O --> P
    
    P --> Q["Validador de Limites"]
    Q --> R{"Dentro dos Limites Regulatórios?"}
    R -->|Não| D
    R -->|Sim| S["Validador de Saldo"]
    
    S --> T{"Saldo Suficiente?"}
    T -->|Não| U["Rejeitar Transação"]
    T -->|Sim| V["Registrador de Auditoria"]
    
    V --> W["Aplicador de Taxa"]
    W --> X["Transação Processada"]
    
    D --> Y["Fallback: Taxa Padrão"]
    Y --> V
    
    style A fill:#e1f5ff
    style X fill:#c8e6c9
    style D fill:#ffcdd2
    style U fill:#ffcdd2
    style E fill:#fff9c4
    style Q fill:#f3e5f5
```
 


## Subtarefas

### Cálculo de Taxas e Encargos

Este subtask calcula as taxas e encargos aplicáveis a cada transação conforme as regras de negócio. Fórmula base: Taxa Total = (Valor da Transação × Percentual de Taxa) + Taxa Fixa. Exemplo: para uma transação de R$ 1.000,00 com taxa de 2,5% + R$ 5,00 de taxa fixa = (1.000 × 0,025) + 5,00 = R$ 30,00. As taxas variam por: tipo de transação (compras têm taxa diferente de saques), categoria de cartão (premium vs. standard), localização geográfica (transações internacionais têm taxa adicional de 1,5%), e horário (transações fora do horário comercial podem ter taxa adicional de 0,5%). Regras especiais: transações abaixo de R$ 10,00 podem ter taxa mínima de R$ 0,50, transações acima de R$ 100.000,00 têm taxa máxima de 3%, clientes VIP podem ter desconto de 50% nas taxas. Validações: verificação se a taxa calculada não excede limites regulatórios, confirmação de que o cliente tem saldo suficiente para cobrir taxa + valor da transação. Tratamento de erros: se tabela de taxas não estiver disponível, usa-se taxa padrão; se cálculo resultar em valor negativo, registra-se como erro crítico. Dependências incluem tabelas de taxas por tipo de transação, tabelas de clientes VIP, e configurações de limites regulatórios.
 

#### Referências
<div class="badges">
  <a href="/MARKUP/AWS.M2.CARDDEMO.DALYTRAN.PS" class="badge">AWS.M2.CARDDEMO.DALYTRAN.PS</a>
</div>
 
 
 