# Liberação de Recursos de Arquivo de Contas de Cartão de Crédito

## História de Usuário
Como um operador de processamento em lote, eu quero que o sistema feche adequadamente o arquivo de contas de cartão de crédito após processar todos os registros, validando o status de fechamento e tratando erros apropriadamente, para que os recursos sejam liberados corretamente e o processamento seja finalizado de forma segura.


## Critérios de Aceitação

1. DADO que o arquivo ACCTFILE-FILE foi aberto e todos os registros foram processados QUANDO o END-OF-FILE é marcado como 'Y' ENTÃO o arquivo deve ser fechado automaticamente

2. DADO que o arquivo ACCTFILE-FILE foi fechado com sucesso QUANDO o status de fechamento retorna '00' ENTÃO APPL-RESULT deve ser definido como 0 e o processamento deve ser concluído normalmente

3. DADO que o arquivo ACCTFILE-FILE falha no fechamento QUANDO o status de fechamento retorna um valor diferente de '00' ENTÃO APPL-RESULT deve ser definido como 12 e o programa deve encerrar com ABEND

4. DADO que ocorre um erro no fechamento do arquivo QUANDO qualquer status de erro é detectado (ex: status '39' - arquivo bloqueado) ENTÃO a mensagem 'ERROR CLOSING ACCOUNT FILE' deve ser exibida junto com o status do arquivo

5. DADO que uma mensagem de erro de fechamento é exibida QUANDO o status do arquivo é informado ENTÃO o programa deve encerrar imediatamente com ABEND após exibir a mensagem

6. DADO que o arquivo ACCTFILE-FILE precisa ser fechado QUANDO o loop de leitura termina (END-OF-FILE = 'Y') ENTÃO o fechamento deve ser a próxima operação executada, sem processamento adicional de registros

7. DADO que o arquivo ACCTFILE-FILE está fechado QUANDO o programa tenta fechar novamente ENTÃO o sistema deve validar que o arquivo estava aberto antes de tentar o fechamento
 
 


## Cenários de Teste

1. Verificar que o arquivo ACCTFILE-FILE é fechado com sucesso quando todos os registros são processados e o status retorna '00', confirmando que APPL-RESULT = 0

2. Confirmar que a mensagem 'ERROR CLOSING ACCOUNT FILE' é exibida quando o status de fechamento retorna '39' (arquivo bloqueado), o status é informado e o programa encerra com ABEND

3. Validar que APPL-RESULT é definido como 12 quando o fechamento falha com qualquer status diferente de '00'

4. Verificar que o fechamento do arquivo ocorre imediatamente após END-OF-FILE ser marcado como 'Y', sem tentar processar registros adicionais

5. Confirmar que o programa encerra com ABEND após exibir a mensagem de erro de fechamento, sem continuar o processamento

6. Validar que o sistema trata corretamente o cenário onde o arquivo foi lido com sucesso mas o fechamento falha (ex: status '39')

7. Verificar que a dependência é respeitada: o arquivo ACCTFILE-FILE deve estar aberto antes de qualquer tentativa de fechamento

8. Confirmar que o status do arquivo é exibido junto com a mensagem de erro para facilitar o diagnóstico de problemas

9. Validar o comportamento quando múltiplos status de erro diferentes de '00' são retornados (ex: '01', '39', '99') - todos devem resultar em APPL-RESULT = 12 e ABEND

10. Verificar que o processamento em lote completo funciona corretamente: leitura de registros → END-OF-FILE → fechamento do arquivo → conclusão ou erro
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Processamento em Lote"] -->|Inicia Processamento| B["Módulo de Leitura de Registros"]
    
    B -->|Lê Registros| C["ACCTFILE-FILE<br/>Arquivo de Contas"]
    
    C -->|Processa Registros| D["Módulo de Processamento<br/>de Dados"]
    
    D -->|Verifica END-OF-FILE| E{"END-OF-FILE = 'Y'?"}
    
    E -->|Não| B
    E -->|Sim| F["Módulo de Fechamento<br/>de Arquivo"]
    
    F -->|Executa CLOSE| C
    
    C -->|Retorna Status| G{"Status de<br/>Fechamento = '00'?"}
    
    G -->|Sim| H["Validador de<br/>Sucesso"]
    H -->|Define APPL-RESULT = 0| I["Conclusão Normal<br/>do Processamento"]
    
    G -->|Não| J["Validador de<br/>Erro"]
    J -->|Define APPL-RESULT = 12| K["Gerador de Mensagem<br/>de Erro"]
    K -->|Exibe 'ERROR CLOSING<br/>ACCOUNT FILE'<br/>+ Status do Arquivo| L["Sistema de<br/>Tratamento de Erro"]
    L -->|Encerra com ABEND| M["Finalização com Erro"]
    
    I -->|Libera Recursos| N["Gerenciador de<br/>Recursos do Sistema"]
    M -->|Libera Recursos| N
    
    N -->|Encerra Programa| O["Fim do Processamento"]
    
    style A fill:#e1f5ff
    style C fill:#fff3e0
    style F fill:#f3e5f5
    style G fill:#fce4ec
    style H fill:#c8e6c9
    style J fill:#ffccbc
    style I fill:#c8e6c9
    style M fill:#ffccbc
    style O fill:#e0e0e0
```
 


## Subtarefas

### Fechamento de Arquivo de Entrada

Fecha o arquivo ACCTFILE-FILE após o processamento de todos os registros. Valida o status de fechamento: status '00' indica sucesso (APPL-RESULT = 0), status diferente de '00' indica erro (APPL-RESULT = 12). Em caso de erro no fechamento, exibe mensagem 'ERROR CLOSING ACCOUNT FILE', exibe o status do arquivo, e encerra com ABEND. O fechamento é realizado após o loop de leitura terminar (quando END-OF-FILE = 'Y'). Exemplo: se o arquivo foi lido com sucesso mas o fechamento falha (status '39' - arquivo bloqueado), o programa exibe erro e encerra. Dependências: arquivo ACCTFILE-FILE deve estar aberto antes do fechamento.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 