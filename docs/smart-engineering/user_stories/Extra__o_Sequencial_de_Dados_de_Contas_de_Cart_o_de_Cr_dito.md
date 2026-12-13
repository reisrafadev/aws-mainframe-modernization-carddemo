# Extração Sequencial de Dados de Contas de Cartão de Crédito

## História de Usuário
Como um analista de processamento em lote, eu quero ler sequencialmente os registros de contas de cartão de crédito do arquivo ACCTFILE, para que eu possa processar e validar os dados de cada conta de forma confiável e controlada.


## Critérios de Aceitação

1. DADO que o arquivo ACCTFILE (KSDS/VSAM) está disponível e acessível no sistema de arquivos QUANDO o programa inicia a leitura sequencial ENTÃO o arquivo deve ser aberto em modo INPUT com acesso sequencial

2. DADO que o arquivo está aberto em modo INPUT QUANDO cada registro é lido ENTÃO o programa deve validar o status de arquivo após cada operação de leitura

3. DADO que um registro é lido com sucesso ENTÃO o status do arquivo deve ser '00' e o programa deve processar o registro contendo ID de conta (11 dígitos numéricos) e 289 bytes de dados adicionais

4. DADO que o programa atinge o fim do arquivo ENTÃO o status do arquivo deve ser '10' (EOF) e a variável END-OF-FILE deve ser acionada para encerrar o loop de processamento

5. DADO que um status de arquivo diferente de '00' ou '10' é retornado ENTÃO o programa deve exibir o status do erro e encerrar com ABEND

6. DADO que o loop de processamento está ativo ENTÃO o programa deve continuar lendo registros sequencialmente até que END-OF-FILE seja verdadeiro

7. DADO que todos os registros foram processados ENTÃO o arquivo deve ser fechado adequadamente e o programa deve encerrar com sucesso
 
 


## Cenários de Teste

1. Verificar que o arquivo ACCTFILE é aberto corretamente em modo INPUT quando o programa é iniciado

2. Confirmar que cada registro lido contém exatamente 11 dígitos numéricos para o ID de conta seguidos de 289 bytes de dados adicionais

3. Validar que o status '00' é retornado quando um registro é lido com sucesso e o processamento continua

4. Validar que o status '10' é retornado quando o fim do arquivo é atingido e o loop de processamento é encerrado corretamente

5. Confirmar que a variável END-OF-FILE é acionada quando o status '10' é detectado

6. Verificar que qualquer status diferente de '00' ou '10' dispara a exibição do código de erro e encerramento com ABEND

7. Validar que o programa processa múltiplos registros sequencialmente sem perder dados ou pular registros

8. Confirmar que o arquivo é fechado adequadamente após o término do processamento

9. Verificar o comportamento quando o arquivo ACCTFILE não está disponível ou não é acessível (erro de abertura)

10. Validar que o programa mantém a sequência correta de leitura mesmo com um grande volume de registros

11. Confirmar que a lógica de controle do loop responde corretamente à variável END-OF-FILE em diferentes cenários
 
 

 


## Subtarefas

### Leitura Sequencial de Arquivo de Contas

Realiza a leitura sequencial do arquivo indexado (KSDS/VSAM) de contas de cartão de crédito. O programa abre o arquivo ACCTFILE em modo INPUT com acesso sequencial, lendo cada registro até encontrar o fim do arquivo (status '10'). Cada registro contém um ID de conta de 11 dígitos numéricos e 289 bytes de dados adicionais. O programa valida o status de arquivo após cada leitura: status '00' indica sucesso, status '10' indica fim de arquivo (EOF), e qualquer outro status dispara um erro. Em caso de erro, o programa exibe o status do arquivo e encerra com ABEND. A lógica de controle utiliza a variável END-OF-FILE para determinar quando parar o loop de processamento. Dependências: arquivo ACCTFILE deve estar disponível e acessível no sistema de arquivos.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 