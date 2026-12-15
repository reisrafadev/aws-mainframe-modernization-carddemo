# Persistência de Registros de Comprimento Variável em Arquivo VBRC

## História de Usuário
Como um operador de processamento em lote de contas de cartão de crédito, eu quero escrever registros de comprimento variável (VBRC-REC1 e VBRC-REC2) em um arquivo com suporte a tamanho dinâmico, para que os dados sejam persistidos corretamente com validação de integridade e tratamento robusto de erros.


## Critérios de Aceitação

1. DADO que o arquivo VBRC-FILE está aberto em modo OUTPUT com suporte a registros variáveis (RECORDING MODE IS V, tamanho de 10 a 80 bytes) QUANDO o registro VBRC-REC1 é processado ENTÃO o comprimento WS-RECD-LEN é definido como 12 bytes, o conteúdo é copiado para os primeiros 12 bytes de VBR-REC e o registro é escrito com sucesso

2. DADO que VBRC-REC1 foi escrito com sucesso QUANDO o registro VBRC-REC2 é processado ENTÃO o comprimento WS-RECD-LEN é definido como 39 bytes, o conteúdo é copiado para os primeiros 39 bytes de VBR-REC e o registro é escrito com sucesso

3. DADO que um registro foi escrito no arquivo VBRC-FILE QUANDO a operação de escrita é concluída ENTÃO o status do arquivo é validado e deve retornar '00' (sucesso) ou '10' (sucesso com condição)

4. DADO que uma operação de escrita retorna um status diferente de '00' ou '10' QUANDO a validação de status é executada ENTÃO uma mensagem de erro é exibida contendo o código de status e o programa é encerrado com ABEND

5. DADO que múltiplos registros de comprimento variável são processados QUANDO cada escrita é realizada ENTÃO a validação de status ocorre após cada operação de forma independente

6. O sistema deve garantir que registros com tamanho entre 10 e 80 bytes sejam aceitos e processados corretamente

7. O sistema deve rejeitar operações quando o arquivo VBRC-FILE não está disponível para escrita, exibindo mensagem de erro apropriada
 
 


## Cenários de Teste

1. Verificar que VBRC-REC1 com 12 bytes é escrito corretamente no arquivo VBRC-FILE quando o status retorna '00'

2. Verificar que VBRC-REC2 com 39 bytes é escrito corretamente no arquivo VBRC-FILE após VBRC-REC1 quando o status retorna '00'

3. Confirmar que o comprimento WS-RECD-LEN é definido como 12 para VBRC-REC1 antes da escrita

4. Confirmar que o comprimento WS-RECD-LEN é definido como 39 para VBRC-REC2 antes da escrita

5. Validar que o status '10' (sucesso com condição) é tratado como sucesso e não dispara erro

6. Validar que qualquer status diferente de '00' ou '10' dispara exibição de mensagem de erro com o código de status específico

7. Validar que o programa é encerrado com ABEND quando um status de erro é detectado

8. Confirmar que a validação de status ocorre imediatamente após cada operação de escrita

9. Verificar que o conteúdo de VBRC-REC1 é copiado corretamente para os primeiros 12 bytes de VBR-REC

10. Verificar que o conteúdo de VBRC-REC2 é copiado corretamente para os primeiros 39 bytes de VBR-REC

11. Validar que registros com tamanho inferior a 10 bytes são rejeitados

12. Validar que registros com tamanho superior a 80 bytes são rejeitados

13. Confirmar que o arquivo VBRC-FILE permanece aberto em modo OUTPUT durante todo o processamento

14. Validar que quando o arquivo VBRC-FILE não está disponível, uma mensagem de erro apropriada é exibida e o programa é encerrado

15. Verificar que múltiplas escritas sequenciais mantêm a integridade dos dados e validação de status independente
 
 

 


## Subtarefas

### Escrita de Registros de Comprimento Variável

Escreve os dois registros de comprimento variável (VBRC-REC1 e VBRC-REC2) no arquivo VBRC-FILE que suporta registros de tamanho variável (RECORDING MODE IS V, tamanho de 10 a 80 bytes). Para VBRC-REC1: define WS-RECD-LEN = 12, copia VBRC-REC1 para os primeiros 12 bytes de VBR-REC, e escreve. Para VBRC-REC2: define WS-RECD-LEN = 39, copia VBRC-REC2 para os primeiros 39 bytes de VBR-REC, e escreve. O arquivo é aberto em modo OUTPUT. Após cada escrita, valida o status: '00' ou '10' indicam sucesso, outros valores disparam erro com exibição de status e ABEND. Exemplo: VBRC-REC1 de 12 bytes é escrito como registro variável, seguido por VBRC-REC2 de 39 bytes. Validação: verifica status após cada escrita. Tratamento de erro: exibe mensagem de erro e encerra programa. Dependências: arquivo VBRC-FILE deve estar disponível para escrita, suporte a registros variáveis.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 