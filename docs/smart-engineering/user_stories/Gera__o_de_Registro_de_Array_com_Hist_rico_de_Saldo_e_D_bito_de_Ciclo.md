# Geração de Registro de Array com Histórico de Saldo e Débito de Ciclo

## História de Usuário
Como um analista de processamento em lote de cartão de crédito, eu quero gerar um registro de array contendo o ID da conta e múltiplas ocorrências de pares de dados (saldo atual e débito do ciclo), para que eu possa manter um histórico estruturado dos saldos e débitos das contas para fins de auditoria e reconciliação.


## Critérios de Aceitação

1. DADO uma conta de cartão de crédito com saldo atual de 5000.50 QUANDO o programa processa a conta ENTÃO o registro de array é criado com ARR-ACCT-ID preenchido com o ID da conta

2. DADO uma conta sendo processada QUANDO o programa popula as ocorrências do array ENTÃO a ocorrência 1 contém o saldo atual da conta e débito fixo de 1005.00

3. DADO uma conta sendo processada QUANDO o programa popula as ocorrências do array ENTÃO a ocorrência 2 contém o saldo atual da conta e débito fixo de 1525.00

4. DADO uma conta sendo processada QUANDO o programa popula as ocorrências do array ENTÃO a ocorrência 3 contém saldo de -1025.00 e débito de -2500.00 (representando créditos ou ajustes)

5. DADO uma conta sendo processada QUANDO o programa popula as ocorrências do array ENTÃO as ocorrências 4 e 5 permanecem com valores iniciais (0, 0) sem preenchimento

6. DADO valores de débito a serem armazenados QUANDO o programa persiste os dados ENTÃO os débitos são armazenados em formato COMP-3 (compactado)

7. DADO múltiplas contas em processamento em lote QUANDO cada conta é processada ENTÃO cada registro de array é construído independentemente com seus respectivos dados

8. DADO a estrutura de conta definida no copybook CVACT01Y QUANDO o programa constrói o array ENTÃO a estrutura é respeitada e utilizada corretamente
 
 


## Cenários de Teste

1. Verificar que o registro de array é criado com exatamente 5 ocorrências de pares (saldo, débito) quando uma conta é processada

2. Confirmar que o ARR-ACCT-ID é preenchido corretamente com o identificador único da conta processada

3. Validar que a ocorrência 1 sempre contém o saldo atual da conta e o débito fixo de 1005.00 independentemente do saldo

4. Validar que a ocorrência 2 sempre contém o saldo atual da conta e o débito fixo de 1525.00 independentemente do saldo

5. Validar que a ocorrência 3 sempre contém valores negativos (saldo -1025.00 e débito -2500.00) representando créditos ou ajustes

6. Confirmar que as ocorrências 4 e 5 permanecem com valores iniciais (0, 0) e não são modificadas durante o processamento

7. Verificar que os valores de débito são armazenados em formato COMP-3 (compactado) e podem ser recuperados corretamente

8. Testar o processamento de uma conta com saldo positivo (ex: 5000.50) e validar que o array é preenchido corretamente

9. Testar o processamento de uma conta com saldo negativo e validar que o array é preenchido corretamente

10. Testar o processamento de uma conta com saldo zero e validar que o array é preenchido corretamente

11. Confirmar que múltiplas contas processadas em lote geram arrays independentes sem contaminação de dados entre registros

12. Validar que a estrutura do copybook CVACT01Y é utilizada corretamente na construção do array

13. Testar o comportamento quando o saldo atual da conta é um valor decimal com múltiplas casas (ex: 5000.50) e confirmar a precisão

14. Confirmar que o programa não modifica as ocorrências 4 e 5 mesmo quando valores de débito adicionais estão disponíveis
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Processamento em Lote"] -->|Inicia Processamento| B["Motor de Processamento em Lote"]
    
    B -->|Lê Contas| C["Fonte de Dados de Contas"]
    C -->|Retorna Dados da Conta| B
    
    B -->|Processa Cada Conta| D["Construtor de Registro Array"]
    
    D -->|Extrai ID da Conta| E["Copybook CVACT01Y"]
    D -->|Popula ARR-ACCT-ID| F["Registro de Array"]
    
    D -->|Obtém Saldo Atual| G["Dados da Conta"]
    D -->|Define Pares Saldo/Débito| H["Gerador de Ocorrências"]
    
    H -->|Ocorrência 1: Saldo + Débito 1005.00| F
    H -->|Ocorrência 2: Saldo + Débito 1525.00| F
    H -->|Ocorrência 3: Saldo -1025.00 + Débito -2500.00| F
    H -->|Ocorrências 4 e 5: Valores Iniciais 0,0| F
    
    F -->|Formata Débitos em COMP-3| I["Codificador COMP-3"]
    I -->|Dados Compactados| J["Persistência de Dados"]
    
    J -->|Armazena Registros| K["Repositório de Histórico"]
    
    K -->|Disponibiliza para| L["Auditoria e Reconciliação"]
    
    B -->|Processa Próxima Conta| D
    B -->|Finaliza Lote| M["Relatório de Processamento"]
    
    M -->|Entrega Resultado| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style F fill:#f3e5f5
    style K fill:#e8f5e9
    style L fill:#fce4ec
```
 


## Subtarefas

### Construção de Registro de Array com Múltiplas Ocorrências

Cria um registro de array contendo o ID da conta e 5 ocorrências de pares de dados (saldo atual e débito do ciclo). Para cada conta processada, o programa popula: ARR-ACCT-ID com o ID da conta, e então preenche 5 ocorrências com dados específicos. Exemplo de preenchimento: Ocorrência 1: saldo = saldo atual da conta, débito = 1005.00; Ocorrência 2: saldo = saldo atual da conta, débito = 1525.00; Ocorrência 3: saldo = -1025.00, débito = -2500.00; Ocorrências 4 e 5: não são preenchidas no código atual (permanecem com valores iniciais). Se a conta tem saldo de 5000.50, o array conterá: [5000.50, 1005.00], [5000.50, 1525.00], [-1025.00, -2500.00], [0, 0], [0, 0]. O débito é armazenado em formato COMP-3 (compactado). Regra de negócio: os valores de débito nas ocorrências 1 e 2 são fixos (1005.00 e 1525.00), enquanto a ocorrência 3 contém valores negativos que podem representar créditos ou ajustes. Dependências: copybook CVACT01Y para definição de estrutura de conta.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 