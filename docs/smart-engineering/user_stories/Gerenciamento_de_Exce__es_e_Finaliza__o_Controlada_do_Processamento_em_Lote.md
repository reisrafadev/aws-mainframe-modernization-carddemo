# Gerenciamento de Exceções e Finalização Controlada do Processamento em Lote

## História de Usuário
Como um operador de sistema de processamento em lote de contas de cartão de crédito, eu quero que o programa trate erros críticos de forma controlada e exiba informações detalhadas sobre falhas, para que eu possa diagnosticar problemas rapidamente e encerrar o programa de forma segura sem corrupção de dados.


## Critérios de Aceitação

1. DADO que o programa está processando um arquivo de contas QUANDO ocorre uma falha crítica na abertura de arquivo ENTÃO o programa exibe uma mensagem de erro descritiva, converte o status do arquivo para formato legível e encerra com código de abend 999

2. DADO que o programa está processando um arquivo de contas QUANDO ocorre uma falha crítica no fechamento de arquivo ENTÃO o programa exibe uma mensagem de erro descritiva, converte o status do arquivo para formato legível e encerra com código de abend 999

3. DADO que o programa está processando um arquivo de contas QUANDO ocorre uma falha crítica na leitura de dados ENTÃO o programa exibe uma mensagem de erro descritiva, converte o status do arquivo para formato legível e encerra com código de abend 999

4. DADO que o programa está processando um arquivo de contas QUANDO ocorre uma falha crítica na escrita de dados ENTÃO o programa exibe uma mensagem de erro descritiva, converte o status do arquivo para formato legível e encerra com código de abend 999

5. DADO um status de arquivo numérico de dois dígitos (ex: '35') QUANDO a rotina 9910-DISPLAY-IO-STATUS é chamada ENTÃO o status é formatado como '0035' e exibido

6. DADO um status de arquivo não numérico ou iniciado com '9' (ex: '9E') QUANDO a rotina 9910-DISPLAY-IO-STATUS é chamada ENTÃO o segundo byte é convertido para número binário e exibido em formato numérico

7. DADO que uma falha crítica ocorre QUANDO a rotina 9999-ABEND-PROGRAM é invocada ENTÃO o programa ASSEMBLER 'CEE3ABD' é chamado com código de abend 999 e timing 0

8. DADO diferentes cenários de execução QUANDO o programa é finalizado ENTÃO o código de resultado (APPL-RESULT) é definido corretamente: 0 para sucesso (APPL-AOK), 8 para inicialização, 12 para erro de I/O, 16 para fim de arquivo (APPL-EOF)

9. O sistema deve encerrar de forma controlada sem deixar arquivos abertos ou em estado inconsistente

10. O sistema deve fornecer rastreabilidade completa do erro através de mensagens descritivas e status de arquivo legível
 
 


## Cenários de Teste

1. Verificar que quando um arquivo não pode ser aberto, a mensagem de erro é exibida, o status do arquivo é convertido corretamente e o programa encerra com abend 999

2. Verificar que quando um arquivo não pode ser fechado, a mensagem de erro é exibida, o status do arquivo é convertido corretamente e o programa encerra com abend 999

3. Verificar que quando uma leitura de arquivo falha, a mensagem de erro é exibida, o status do arquivo é convertido corretamente e o programa encerra com abend 999

4. Verificar que quando uma escrita de arquivo falha, a mensagem de erro é exibida, o status do arquivo é convertido corretamente e o programa encerra com abend 999

5. Confirmar que o status '35' é formatado como '0035' pela rotina 9910-DISPLAY-IO-STATUS

6. Confirmar que o status '9E' é convertido para formato numérico binário pela rotina 9910-DISPLAY-IO-STATUS

7. Confirmar que o status '90' é convertido para formato numérico binário pela rotina 9910-DISPLAY-IO-STATUS

8. Validar que a rotina 9999-ABEND-PROGRAM invoca corretamente o programa 'CEE3ABD' com código 999 e timing 0

9. Validar que APPL-RESULT é definido como 0 (APPL-AOK) quando o processamento é bem-sucedido

10. Validar que APPL-RESULT é definido como 8 quando o programa está em fase de inicialização

11. Validar que APPL-RESULT é definido como 12 quando um erro de I/O ocorre

12. Validar que APPL-RESULT é definido como 16 quando o fim de arquivo é atingido

13. Confirmar que múltiplos erros sequenciais são tratados corretamente, com cada erro gerando sua própria mensagem e status

14. Confirmar que o programa não deixa arquivos abertos após um encerramento por erro

15. Confirmar que as mensagens de erro contêm informações suficientes para diagnóstico (tipo de erro, status do arquivo, operação que falhou)
 
 

 


## Subtarefas

### Tratamento de Erros e Encerramento de Programa

Implementa mecanismo de tratamento de erros e encerramento controlado do programa. Quando um erro crítico ocorre (falha na abertura/fechamento de arquivo, falha na leitura/escrita), o programa: (1) exibe mensagem de erro descritiva, (2) exibe o status do arquivo usando a rotina 9910-DISPLAY-IO-STATUS, (3) chama a rotina 9999-ABEND-PROGRAM que invoca o programa ASSEMBLER 'CEE3ABD' com código de abend 999 e timing 0. A rotina 9910-DISPLAY-IO-STATUS converte status de arquivo em formato legível: se o status não é numérico ou começa com '9', converte o segundo byte para número binário; caso contrário, formata como '00NN' onde NN é o status de dois dígitos. Exemplo: status '35' é exibido como '0035', status '9E' é convertido e exibido em formato numérico. Códigos de resultado (APPL-RESULT): 0 = sucesso (APPL-AOK), 8 = inicialização, 12 = erro de I/O, 16 = fim de arquivo (APPL-EOF). Dependências: programa externo 'CEE3ABD' para abend, ambiente mainframe com suporte a COBOL.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT01C" class="badge">CBACT01C</a>
</div>
 
 
 