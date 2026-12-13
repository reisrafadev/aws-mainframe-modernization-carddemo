# Exibição de Dados de Conta para Auditoria e Monitoramento

## História de Usuário
Como um auditor ou operador de sistema, eu quero visualizar todos os dados detalhados da conta de cartão de crédito processada, para que eu possa monitorar, auditar e validar a integridade das informações processadas em lote.


## Critérios de Aceitação

1. DADO que um registro de conta foi lido com sucesso (status '00') QUANDO a rotina 1100-DISPLAY-ACCT-RECORD é executada ENTÃO todos os 11 campos da conta devem ser exibidos com seus respectivos rótulos descritivos

2. DADO que a exibição de dados de conta é solicitada QUANDO o registro é processado ENTÃO os seguintes campos devem ser exibidos: ACCT-ID, ACCT-ACTIVE-STATUS, ACCT-CURR-BAL, ACCT-CREDIT-LIMIT, ACCT-CASH-CREDIT-LIMIT, ACCT-OPEN-DATE, ACCT-EXPIRAION-DATE, ACCT-REISSUE-DATE, ACCT-CURR-CYC-CREDIT, ACCT-CURR-CYC-DEBIT e ACCT-GROUP-ID

3. DADO que cada campo deve ser exibido com formatação consistente QUANDO a rotina de exibição é executada ENTÃO cada campo deve ser apresentado no formato 'NOME-DO-CAMPO : valor'

4. DADO que um registro de conta foi processado com sucesso QUANDO a exibição é finalizada ENTÃO uma linha de separação ('-----') deve ser exibida após cada registro para melhor legibilidade

5. DADO que os registros de validação foram construídos QUANDO a exibição de dados é realizada ENTÃO os campos VBRC-REC1 e VBRC-REC2 devem ser exibidos após sua construção

6. DADO que um registro de conta apresenta status de leitura diferente de '00' QUANDO a rotina de exibição é acionada ENTÃO nenhum dado de conta deve ser exibido e o processamento deve ser interrompido

7. Sistema deve garantir que todos os valores numéricos (saldos, limites, débitos e créditos) sejam exibidos com formatação apropriada e precisão decimal

8. Sistema deve garantir que todos os valores de data sejam exibidos em formato consistente e legível

9. Funcionalidade deve manter a ordem de exibição dos campos conforme especificado para facilitar a auditoria padronizada
 
 


## Cenários de Teste

1. Verificar que todos os 11 campos são exibidos quando um registro de conta com status '00' é processado

2. Confirmar que cada campo é exibido com seu rótulo descritivo seguido pelo valor no formato 'NOME : valor'

3. Validar que uma linha de separação ('-----') é exibida após cada registro de conta para melhor legibilidade

4. Verificar que os campos VBRC-REC1 e VBRC-REC2 são exibidos após sua construção durante o processamento

5. Confirmar que nenhum dado é exibido quando o status de leitura do registro é diferente de '00'

6. Validar que valores monetários (ACCT-CURR-BAL, ACCT-CREDIT-LIMIT, ACCT-CASH-CREDIT-LIMIT, ACCT-CURR-CYC-CREDIT, ACCT-CURR-CYC-DEBIT) são exibidos com formatação decimal apropriada

7. Validar que valores de data (ACCT-OPEN-DATE, ACCT-EXPIRAION-DATE, ACCT-REISSUE-DATE) são exibidos em formato consistente

8. Confirmar que o status ativo (ACCT-ACTIVE-STATUS) é exibido de forma clara e interpretável

9. Verificar que o ID da conta (ACCT-ID) e ID do grupo (ACCT-GROUP-ID) são exibidos corretamente

10. Validar que múltiplos registros de conta são exibidos sequencialmente com separadores entre eles

11. Confirmar que a exibição não interfere no processamento subsequente do lote

12. Validar que a funcionalidade funciona corretamente quando integrada com o sistema de DISPLAY disponível
 
 


## Diagrama
```mermaid
flowchart TD
    A["Auditor/Operador de Sistema"] -->|Solicita Visualização| B["Interface de Exibição"]
    
    C["Arquivo de Lote<br/>Cartão de Crédito"] -->|Lê Registro| D["Módulo de Leitura<br/>de Registro"]
    
    D -->|Valida Status| E{"Status = '00'?"}
    
    E -->|Não| F["Interrompe<br/>Processamento"]
    E -->|Sim| G["Rotina 1100<br/>DISPLAY-ACCT-RECORD"]
    
    G -->|Extrai Dados| H["Extrator de Campos<br/>da Conta"]
    
    H -->|11 Campos| I["Formatador de Dados"]
    
    I -->|Formata Valores| J["Validador de Formato"]
    
    J -->|Valida Numéricos| K["Formatador Numérico<br/>Precisão Decimal"]
    J -->|Valida Datas| L["Formatador de Data<br/>Formato Consistente"]
    
    K --> M["Construtor de Registros<br/>de Validação"]
    L --> M
    
    M -->|VBRC-REC1<br/>VBRC-REC2| N["Gerador de Saída<br/>Formatada"]
    
    N -->|Aplica Rótulos| O["Renderizador de Exibição<br/>NOME : valor"]
    
    O -->|Adiciona Separadores| P["Formatador de Legibilidade<br/>Linhas de Separação"]
    
    P -->|Saída Formatada| B
    
    B -->|Exibe Dados| A
    
    A -->|Monitora/Audita| Q["Validação de Integridade<br/>dos Dados"]
    
    Q -->|Próximo Registro| D
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#f3e5f5
    style E fill:#ffe0b2
    style F fill:#ffcdd2
    style G fill:#c8e6c9
    style M fill:#b2dfdb
    style Q fill:#f0f4c3
```
 


## Subtarefas

### Exibição de Dados de Conta para Auditoria

Exibe todos os campos do registro de conta processado para fins de auditoria e monitoramento. A rotina 1100-DISPLAY-ACCT-RECORD exibe 11 campos: ACCT-ID (ID da conta), ACCT-ACTIVE-STATUS (status ativo), ACCT-CURR-BAL (saldo atual), ACCT-CREDIT-LIMIT (limite de crédito), ACCT-CASH-CREDIT-LIMIT (limite de crédito em dinheiro), ACCT-OPEN-DATE (data de abertura), ACCT-EXPIRAION-DATE (data de expiração), ACCT-REISSUE-DATE (data de reemissão), ACCT-CURR-CYC-CREDIT (crédito do ciclo atual), ACCT-CURR-CYC-DEBIT (débito do ciclo atual), ACCT-GROUP-ID (ID do grupo). Cada campo é exibido com um rótulo descritivo seguido pelo valor. Exemplo: 'ACCT-ID : 12345678901', 'ACCT-CURR-BAL : 5000.50'. A exibição é feita apenas quando a leitura do registro é bem-sucedida (status '00'). Uma linha de separação ('-----') é exibida após cada registro para melhor legibilidade. Também exibe VBRC-REC1 e VBRC-REC2 após sua construção. Dependências: capacidade de exibição do sistema (DISPLAY), dados de conta já lidos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 