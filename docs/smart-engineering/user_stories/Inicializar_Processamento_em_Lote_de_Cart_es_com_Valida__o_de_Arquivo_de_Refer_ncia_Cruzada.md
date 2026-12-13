# Inicializar Processamento em Lote de Cartões com Validação de Arquivo de Referência Cruzada

## História de Usuário
Como um operador de sistema de processamento de cartões de crédito, eu quero que o programa abra e valide automaticamente o arquivo VSAM de referência cruzada (XREFFILE) no início do processamento em lote, para que eu possa garantir que os dados de referência cruzada estão disponíveis e acessíveis antes de processar os cartões.


## Critérios de Aceitação

1. DADO que o arquivo XREFFILE está pré-alocado no sistema de arquivos mainframe em formato VSAM KSDS QUANDO o programa inicia o processamento em lote ENTÃO o arquivo deve ser aberto com acesso sequencial utilizando a chave primária FD-XREF-CARD-NUM (16 caracteres)

2. DADO que o arquivo XREFFILE foi aberto com sucesso QUANDO o programa valida o status de abertura ENTÃO o código de status XREFFILE-STATUS deve retornar '00' e APPL-RESULT deve ser definido como 0

3. DADO que o arquivo XREFFILE não pode ser aberto QUANDO o programa detecta um status de erro diferente de '00' ENTÃO APPL-RESULT deve ser definido como 12 e uma mensagem de erro 'ERROR OPENING XREFFILE' deve ser exibida

4. DADO que ocorre falha na abertura do arquivo XREFFILE QUANDO o programa executa o tratamento de erro ENTÃO o status de arquivo deve ser convertido para formato legível através da rotina 9910-DISPLAY-IO-STATUS e o programa deve executar encerramento anormal (ABEND) com código 999

5. O arquivo XREFFILE deve estar disponível e acessível no sistema de arquivos mainframe antes da execução do processamento em lote

6. A rotina de tratamento de erros 9910-DISPLAY-IO-STATUS deve ser invocada para converter e exibir o status de arquivo em formato legível em caso de falha
 
 


## Cenários de Teste

1. Verificar que o arquivo XREFFILE é aberto com sucesso quando está pré-alocado e acessível no sistema, confirmando que XREFFILE-STATUS retorna '00' e APPL-RESULT é definido como 0

2. Confirmar que a mensagem 'ERROR OPENING XREFFILE' é exibida quando o arquivo não pode ser aberto, validando que APPL-RESULT é definido como 12

3. Validar que o programa executa ABEND com código 999 quando o status de abertura do arquivo retorna um código de erro diferente de '00'

4. Verificar que a rotina 9910-DISPLAY-IO-STATUS é chamada para converter o status de arquivo para formato legível quando ocorre erro na abertura

5. Confirmar que o acesso ao arquivo XREFFILE é configurado como sequencial com chave primária baseada no número do cartão (FD-XREF-CARD-NUM com 16 caracteres)

6. Validar o comportamento do programa quando o arquivo XREFFILE não está pré-alocado, confirmando que um código de status apropriado é retornado e o tratamento de erro é executado

7. Verificar que o programa aguarda a disponibilidade do arquivo XREFFILE antes de prosseguir com o processamento em lote

8. Confirmar que múltiplas tentativas de abertura do arquivo XREFFILE resultam em comportamento consistente e previsível
 
 

 


## Subtarefas

### Abertura de Arquivo de Referência Cruzada

Responsável pela abertura do arquivo VSAM indexado (XREFFILE) que contém dados de referência cruzada de cartões de crédito. O arquivo é configurado com acesso sequencial e chave primária baseada no número do cartão (FD-XREF-CARD-NUM com 16 caracteres). A rotina valida o status de abertura do arquivo através do código de status XREFFILE-STATUS. Se o status retornar '00', a operação é bem-sucedida (APPL-RESULT = 0). Qualquer outro status resulta em APPL-RESULT = 12, indicando erro. Em caso de falha na abertura, o programa exibe mensagem 'ERROR OPENING XREFFILE', converte o status de arquivo para formato legível e executa encerramento anormal (ABEND) com código 999. O arquivo deve estar disponível no sistema de arquivos mainframe e estar em formato VSAM KSDS (Keyed Sequential Data Set). Dependências: arquivo XREFFILE deve estar pré-alocado e acessível; rotina 9910-DISPLAY-IO-STATUS para tratamento de erros.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>
</div>
 
 
 