# Persistência de Registro de Array de Saldo em Arquivo Sequencial

## História de Usuário
Como um operador de processamento em lote de contas de cartão de crédito, eu quero persistir registros de histórico de saldo em um arquivo sequencial, para que os dados de saldo e débito das contas sejam armazenados de forma confiável e possam ser recuperados posteriormente.


## Critérios de Aceitação

1. DADO que um registro de array com ID de conta e 5 ocorrências de saldo/débito foi construído em memória QUANDO o registro é escrito no arquivo sequencial ARRY-FILE em modo OUTPUT ENTÃO o registro deve ser persistido com sucesso no arquivo

2. DADO que um registro de array foi escrito no arquivo ARRY-FILE QUANDO a operação de escrita é concluída ENTÃO o status retornado deve ser validado como '00' (sucesso) ou '10' (sucesso com aviso)

3. DADO que a escrita no arquivo ARRY-FILE retorna um status diferente de '00' ou '10' QUANDO a validação de status é executada ENTÃO um erro deve ser disparado e o programa deve ser encerrado com mensagem de status exibida

4. DADO que um registro de array será escrito QUANDO o arquivo ARRY-FILE não está disponível para escrita ENTÃO o programa deve falhar com tratamento de erro apropriado

5. O registro de array deve conter exatamente 120 bytes, incluindo: 11 dígitos para ID de conta + 5 ocorrências de 20 bytes cada (saldo/débito) + 4 bytes de preenchimento

6. O arquivo ARRY-FILE deve estar aberto em modo OUTPUT antes de qualquer operação de escrita

7. Cada escrita de registro deve ser validada imediatamente após a operação para garantir integridade dos dados
 
 


## Cenários de Teste

1. Verificar que um registro de array com ID '12345678901' e 5 ocorrências de saldo/débito é escrito com sucesso no arquivo ARRY-FILE e retorna status '00'

2. Confirmar que o tamanho total do registro persistido é exatamente 120 bytes conforme especificação

3. Validar que quando o status retornado é '10', a operação é considerada bem-sucedida e o programa continua normalmente

4. Verificar que quando o status retornado é diferente de '00' ou '10' (ex: '20', '30'), um erro é disparado e o programa é encerrado com a mensagem de status exibida

5. Confirmar que o arquivo ARRY-FILE permanece aberto em modo OUTPUT durante múltiplas operações de escrita sequencial

6. Validar que quando o arquivo ARRY-FILE não está disponível, a operação falha com tratamento de erro apropriado antes de tentar escrever

7. Verificar que os 5 registros de saldo/débito (20 bytes cada) são preservados corretamente no arquivo sem corrupção de dados

8. Confirmar que os 4 bytes de preenchimento são incluídos corretamente no final do registro de array

9. Validar que múltiplos registros de array podem ser escritos sequencialmente no arquivo ARRY-FILE sem interferência entre eles

10. Verificar que a validação de status ocorre imediatamente após cada escrita, antes de qualquer outra operação
 
 

 


## Subtarefas

### Escrita de Registro de Array em Arquivo Sequencial

Escreve o registro de array construído no arquivo sequencial ARRY-FILE. O arquivo é aberto em modo OUTPUT. Após cada escrita, valida o status: '00' ou '10' indicam sucesso, outros valores disparam erro. O registro de array tem tamanho aproximado de 120 bytes (11 dígitos para ID + 5 ocorrências × 20 bytes cada + 4 bytes de preenchimento). Exemplo: um registro com ID 12345678901 e 5 ocorrências de saldo/débito é escrito como um registro sequencial. Validação: verifica status após escrita. Tratamento de erro: exibe status e encerra programa em caso de falha. Dependências: arquivo ARRY-FILE deve estar disponível para escrita.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 