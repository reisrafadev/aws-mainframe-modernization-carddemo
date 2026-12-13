# Inicialização de Recursos de Arquivo para Processamento em Lote de Contas de Cartão de Crédito

## História de Usuário
Como um operador de processamento em lote, eu quero que o sistema abra e valide automaticamente todos os arquivos necessários (entrada e saída) no início do processamento, para que eu tenha garantia de que todos os recursos estão disponíveis e o programa possa prosseguir com segurança ou falhar de forma controlada.


## Critérios de Aceitação

1. DADO que o programa inicia o processamento QUANDO todos os arquivos estão configurados corretamente no ambiente ENTÃO o sistema abre sequencialmente: ACCTFILE-FILE (INPUT, INDEXED), OUT-FILE (OUTPUT, sequencial), ARRY-FILE (OUTPUT, sequencial) e VBRC-FILE (OUTPUT, variável) retornando status '00' para cada abertura

2. DADO que um arquivo é aberto com sucesso QUANDO o status retornado é '00' ENTÃO o sistema define APPL-RESULT = 0 e continua para o próximo arquivo

3. DADO que um arquivo falha na abertura QUANDO o status retornado é diferente de '00' ENTÃO o sistema define APPL-RESULT = 12 e exibe mensagem de erro específica do arquivo com o status retornado

4. DADO que ocorre erro na abertura de qualquer arquivo QUANDO a mensagem de erro é exibida ENTÃO o programa encerra imediatamente com ABEND sem tentar abrir arquivos subsequentes

5. DADO que ACCTFILE-FILE não pode ser aberto QUANDO o status retornado é '35' (arquivo não encontrado) ENTÃO o sistema exibe 'ERROR OPENING ACCTFILE', exibe o status '35' e encerra com ABEND

6. DADO que múltiplos arquivos de saída precisam ser abertos QUANDO ACCTFILE-FILE foi aberto com sucesso ENTÃO o sistema abre OUT-FILE, ARRY-FILE e VBRC-FILE na sequência especificada

7. DADO que todos os arquivos foram abertos com sucesso QUANDO o processo de inicialização é concluído ENTÃO APPL-RESULT = 0 e o programa está pronto para processar dados

8. O sistema deve validar permissões de acesso apropriadas para cada arquivo antes de tentar a abertura

9. O sistema deve manter a ordem de abertura obrigatória: ACCTFILE-FILE primeiro, seguido pelos três arquivos de saída

10. O sistema deve registrar o status específico de cada arquivo para fins de auditoria e diagnóstico
 
 


## Cenários de Teste

1. Verificar que o sistema abre ACCTFILE-FILE com sucesso quando o arquivo existe e está configurado como INPUT com organização INDEXED, retornando status '00' e APPL-RESULT = 0

2. Verificar que o sistema abre OUT-FILE com sucesso após ACCTFILE-FILE, configurado como OUTPUT com organização sequencial, retornando status '00'

3. Verificar que o sistema abre ARRY-FILE com sucesso após OUT-FILE, configurado como OUTPUT com organização sequencial, retornando status '00'

4. Verificar que o sistema abre VBRC-FILE com sucesso após ARRY-FILE, configurado como OUTPUT com organização variável, retornando status '00'

5. Confirmar que quando ACCTFILE-FILE não existe (status '35'), o sistema exibe 'ERROR OPENING ACCTFILE', exibe o status '35', define APPL-RESULT = 12 e encerra com ABEND

6. Confirmar que quando OUT-FILE não pode ser criado (status diferente de '00'), o sistema exibe mensagem de erro específica, não tenta abrir ARRY-FILE ou VBRC-FILE, e encerra com ABEND

7. Confirmar que quando ARRY-FILE falha na abertura (status diferente de '00'), o sistema exibe mensagem de erro, não tenta abrir VBRC-FILE, e encerra com ABEND

8. Confirmar que quando VBRC-FILE falha na abertura (status diferente de '00'), o sistema exibe mensagem de erro e encerra com ABEND

9. Validar que o sistema respeita a ordem obrigatória de abertura e não tenta abrir arquivos de saída antes de ACCTFILE-FILE

10. Validar que o sistema trata corretamente diferentes códigos de status de erro (ex: '35' - arquivo não encontrado, '37' - permissão negada, '39' - arquivo não encontrado em INDEXED)

11. Validar que quando todos os arquivos são abertos com sucesso, APPL-RESULT permanece em 0 e o programa está pronto para processar dados

12. Validar que as mensagens de erro exibem claramente qual arquivo falhou e qual foi o status retornado para facilitar diagnóstico

13. Validar que o sistema não deixa arquivos parcialmente abertos em caso de falha (rollback de recursos)

14. Validar que o sistema verifica permissões de acesso antes de tentar abrir cada arquivo
 
 

 


## Subtarefas

### Abertura de Múltiplos Arquivos de Entrada e Saída

Abre quatro arquivos necessários para o processamento: ACCTFILE-FILE (entrada, modo INPUT, organização INDEXED), OUT-FILE (saída, modo OUTPUT, sequencial), ARRY-FILE (saída, modo OUTPUT, sequencial), e VBRC-FILE (saída, modo OUTPUT, variável). Cada abertura é validada: status '00' indica sucesso (APPL-RESULT = 0), status diferente de '00' indica erro (APPL-RESULT = 12). Em caso de erro em qualquer abertura, o programa exibe mensagem de erro específica do arquivo, exibe o status do arquivo, e encerra com ABEND. Ordem de abertura: ACCTFILE primeiro (entrada), depois os três arquivos de saída. Exemplo: se ACCTFILE não puder ser aberto (status '35' - arquivo não encontrado), o programa exibe 'ERROR OPENING ACCTFILE' e encerra. Dependências: todos os arquivos devem estar configurados no ambiente (JCL ou equivalente), permissões de acesso apropriadas.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 