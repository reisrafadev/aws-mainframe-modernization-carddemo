# Persistência de Dados de Conta Transformados em Arquivo Sequencial

## História de Usuário
Como um operador de processamento em lote, eu quero persistir os registros de contas de cartão de crédito transformados em um arquivo sequencial de saída, para que os dados processados sejam armazenados de forma confiável e validada.


## Critérios de Aceitação

1. DADO que o arquivo OUT-FILE está disponível para escrita QUANDO um registro de conta transformado é processado ENTÃO o registro deve ser escrito no arquivo sequencial com sucesso

2. DADO que um registro de conta contém 11 campos estruturados com tamanho total de aproximadamente 60 bytes QUANDO a escrita é realizada ENTÃO o registro deve ser persistido com a estrutura completa (ID, status, saldo, limite e demais campos)

3. DADO que a escrita de um registro foi executada QUANDO o status do arquivo é consultado ENTÃO o programa deve validar se o status retornado é '00' (sucesso) ou '10' (sucesso com aviso)

4. DADO que o status do arquivo após escrita é diferente de '00' ou '10' QUANDO a validação é realizada ENTÃO o programa deve exibir mensagem de erro com o status retornado e executar ABEND (encerramento anormal)

5. DADO que múltiplos registros de contas precisam ser persistidos QUANDO cada registro é processado sequencialmente ENTÃO o programa deve validar o status após cada escrita antes de prosseguir para o próximo registro

6. DADO que ocorre uma falha na escrita do registro QUANDO o programa detecta a falha ENTÃO deve exibir mensagem de erro descritiva e encerrar a execução do programa

7. DADO que o espaço em disco é insuficiente ou o arquivo não está disponível QUANDO a tentativa de escrita é realizada ENTÃO o programa deve capturar o erro, exibir mensagem apropriada e executar ABEND
 
 


## Cenários de Teste

1. Verificar que um registro de conta com ID '12345678901', status 'A', saldo '5000.50' e limite '10000.00' é escrito corretamente no arquivo sequencial com aproximadamente 60 bytes

2. Confirmar que após cada escrita bem-sucedida, o status do arquivo retorna '00' ou '10' e o programa continua processando o próximo registro

3. Validar que quando o status do arquivo retorna um valor diferente de '00' ou '10' (ex: '30', '92'), o programa exibe a mensagem de erro com o status específico e executa ABEND

4. Verificar que o programa valida o status do arquivo imediatamente após cada operação de escrita antes de prosseguir

5. Confirmar que múltiplos registros de contas são persistidos sequencialmente no arquivo OUT-FILE mantendo a ordem de processamento

6. Validar que quando o arquivo OUT-FILE não está disponível para escrita, o programa exibe mensagem de erro e encerra com ABEND

7. Verificar que quando o espaço em disco é insuficiente, o programa captura a condição de erro, exibe mensagem apropriada e executa ABEND

8. Confirmar que a estrutura de cada registro escrito contém todos os 11 campos esperados com os tamanhos corretos

9. Validar que o programa não prossegue para o próximo registro se a escrita do registro atual falhar

10. Verificar que mensagens de erro exibem informações suficientes para diagnóstico (status do arquivo, tipo de erro, contexto)
 
 


## Diagrama
```mermaid
flowchart TD
    A["Operador de Processamento em Lote"] -->|Inicia Processamento| B["Motor de Processamento"]
    
    B -->|Recupera Registro| C["Registros de Contas Transformados"]
    C -->|Passa Registro| B
    
    B -->|Estrutura Registro<br/>11 Campos ~60 bytes| D["Validador de Estrutura"]
    D -->|Valida Formato| E{Estrutura Válida?}
    
    E -->|Sim| F["Escritor de Arquivo Sequencial"]
    E -->|Não| Z1["Exibir Erro e ABEND"]
    
    F -->|Escreve no OUT-FILE| G["Arquivo Sequencial de Saída"]
    
    F -->|Consulta Status| H["Monitor de Status do Arquivo"]
    H -->|Retorna Status| I{Status = 00 ou 10?}
    
    I -->|Sim| J["Registro Persistido com Sucesso"]
    I -->|Não| Z2["Exibir Erro com Status<br/>e Executar ABEND"]
    
    J -->|Próximo Registro| K{Mais Registros?}
    K -->|Sim| B
    K -->|Não| L["Processamento Concluído"]
    
    G -->|Monitorar Disponibilidade| M["Gerenciador de Recursos"]
    M -->|Espaço Insuficiente?| Z3["Capturar Erro<br/>Exibir Mensagem<br/>Executar ABEND"]
    M -->|Arquivo Indisponível?| Z4["Capturar Erro<br/>Exibir Mensagem<br/>Executar ABEND"]
    
    F -->|Falha na Escrita| Z5["Exibir Erro Descritivo<br/>Encerrar Execução"]
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style G fill:#f3e5f5
    style L fill:#e8f5e9
    style Z1 fill:#ffebee
    style Z2 fill:#ffebee
    style Z3 fill:#ffebee
    style Z4 fill:#ffebee
    style Z5 fill:#ffebee
```
 


## Subtarefas

### Escrita de Registro de Conta em Arquivo Sequencial

Escreve o registro de conta transformado no arquivo de saída sequencial (OUT-FILE). O arquivo é aberto em modo OUTPUT. Após cada escrita, o programa valida o status do arquivo: status '00' ou '10' indicam sucesso, qualquer outro status dispara erro com exibição do status e ABEND do programa. O registro escrito contém 11 campos estruturados com tamanho total de aproximadamente 60 bytes. Exemplo: um registro com ID 12345678901, status 'A', saldo 5000.50, limite 10000.00 é escrito como um registro sequencial. Validação: o programa verifica se a escrita foi bem-sucedida antes de prosseguir para o próximo registro. Tratamento de erro: qualquer falha na escrita causa exibição de mensagem de erro e encerramento do programa. Dependências: arquivo OUT-FILE deve estar disponível para escrita, espaço em disco suficiente.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 