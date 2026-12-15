# Inicializar e Configurar o Ambiente de Exportação de Dados de Clientes

## História de Usuário
Como um administrador de sistema de exportação de dados, eu quero inicializar e configurar completamente o ambiente de exportação com timestamp formatado e abertura validada de todos os arquivos necessários, para que o processo de migração de dados de clientes possa começar com segurança e rastreabilidade.


## Critérios de Aceitação

1. DADO que o programa de exportação é iniciado QUANDO a data atual (YYYYMMDD) e hora (HHMMSS) são fornecidas ENTÃO o timestamp deve ser formatado no padrão ISO (YYYY-MM-DD HH:MM:SS.00) com exatamente 26 caracteres

2. DADO um timestamp com data 20250116 e hora 14070018 QUANDO o programa formata o timestamp ENTÃO o resultado deve ser '2025-01-16 14:07:00.00'

3. DADO que o programa necessita dos arquivos de entrada QUANDO o programa inicia ENTÃO deve abrir sequencialmente os cinco arquivos de entrada (CUSTOMER-INPUT, ACCOUNT-INPUT, XREF-INPUT, TRANSACTION-INPUT, CARD-INPUT) com organização INDEXED e acesso SEQUENTIAL

4. DADO que o programa necessita do arquivo de saída QUANDO o programa inicia ENTÃO deve abrir o arquivo EXPORT-OUTPUT com organização INDEXED e acesso SEQUENTIAL

5. DADO que um arquivo é aberto QUANDO a operação de abertura é executada ENTÃO o status do arquivo correspondente (WS-CUSTOMER-STATUS, WS-ACCOUNT-STATUS, WS-XREF-STATUS, WS-TRANSACTION-STATUS, WS-CARD-STATUS ou WS-EXPORT-STATUS) deve ser validado e deve conter o valor '00' para indicar sucesso

6. DADO que um arquivo falha na abertura QUANDO o status retorna um valor diferente de '00' ENTÃO o programa deve exibir uma mensagem de erro específica indicando qual arquivo falhou e seu código de status exato

7. DADO que um arquivo não pode ser aberto com sucesso QUANDO a validação de status falha ENTÃO o programa deve encerrar imediatamente através da rotina 9999-ABEND-PROGRAM

8. DADO que todos os arquivos são necessários para o processo QUANDO qualquer um dos seis arquivos (cinco de entrada e um de saída) não puder ser aberto ENTÃO o programa não deve prosseguir com a exportação

9. DADO que o programa depende de arquivos normalizados do CardDemo QUANDO o programa inicia ENTÃO os arquivos de dados normalizados devem estar disponíveis e acessíveis

10. DADO que o programa precisa escrever dados exportados QUANDO o programa inicia ENTÃO deve haver capacidade de escrita no arquivo de exportação de destino (EXPORT-OUTPUT)
 
 


## Cenários de Teste

1. Verificar que o timestamp é formatado corretamente para '2025-01-16 14:07:00.00' quando data é 20250116 e hora é 14070018

2. Verificar que o timestamp possui exatamente 26 caracteres no formato ISO (YYYY-MM-DD HH:MM:SS.00)

3. Confirmar que todos os cinco arquivos de entrada (CUSTOMER-INPUT, ACCOUNT-INPUT, XREF-INPUT, TRANSACTION-INPUT, CARD-INPUT) são abertos sequencialmente quando disponíveis

4. Confirmar que o arquivo de saída (EXPORT-OUTPUT) é aberto com sucesso quando o programa inicia

5. Validar que todos os arquivos são abertos com organização INDEXED e acesso SEQUENTIAL conforme especificado

6. Validar que o status '00' é retornado para cada arquivo quando a abertura é bem-sucedida

7. Validar que uma mensagem de erro específica é exibida quando CUSTOMER-INPUT falha na abertura com status diferente de '00'

8. Validar que uma mensagem de erro específica é exibida quando ACCOUNT-INPUT falha na abertura com status diferente de '00'

9. Validar que uma mensagem de erro específica é exibida quando XREF-INPUT falha na abertura com status diferente de '00'

10. Validar que uma mensagem de erro específica é exibida quando TRANSACTION-INPUT falha na abertura com status diferente de '00'

11. Validar que uma mensagem de erro específica é exibida quando CARD-INPUT falha na abertura com status diferente de '00'

12. Validar que uma mensagem de erro específica é exibida quando EXPORT-OUTPUT falha na abertura com status diferente de '00'

13. Confirmar que o programa encerra através da rotina 9999-ABEND-PROGRAM quando qualquer arquivo falha na abertura

14. Confirmar que o programa não prossegue com a exportação quando CUSTOMER-INPUT não pode ser aberto

15. Confirmar que o programa não prossegue com a exportação quando qualquer um dos arquivos de entrada não pode ser aberto

16. Confirmar que o programa não prossegue com a exportação quando EXPORT-OUTPUT não pode ser aberto

17. Verificar que o código de status exato é incluído na mensagem de erro para facilitar diagnóstico

18. Verificar que os arquivos de dados normalizados do CardDemo estão disponíveis antes da inicialização

19. Verificar que há capacidade de escrita no diretório de destino do arquivo EXPORT-OUTPUT

20. Verificar que o programa aguarda a disponibilidade de todos os arquivos antes de prosseguir com a exportação
 
 

 


## Subtarefas

### Inicialização e Configuração do Ambiente de Exportação

Esta subtarefa é responsável pela inicialização completa do programa de exportação, incluindo a geração de timestamp e abertura de todos os arquivos necessários. O processo começa com a aceitação da data atual no formato YYYYMMDD e da hora no formato HHMMSS, que são então formatados para o padrão ISO (YYYY-MM-DD HH:MM:SS.00) com 26 caracteres. Por exemplo, se a data for 20250116 e a hora for 14070018, o timestamp formatado será '2025-01-16 14:07:00.00'. O programa abre sequencialmente cinco arquivos de entrada (CUSTOMER-INPUT, ACCOUNT-INPUT, XREF-INPUT, TRANSACTION-INPUT, CARD-INPUT) e um arquivo de saída (EXPORT-OUTPUT), todos com organização INDEXED e acesso SEQUENTIAL. Cada abertura de arquivo é validada através do status de arquivo (WS-CUSTOMER-STATUS, WS-ACCOUNT-STATUS, etc.), esperando o valor '00' para sucesso. Se qualquer arquivo não puder ser aberto (status diferente de '00'), o programa exibe uma mensagem de erro específica indicando qual arquivo falhou e seu código de status, e então encerra o programa através da rotina 9999-ABEND-PROGRAM. As dependências incluem a disponibilidade dos arquivos de dados normalizados do CardDemo e a capacidade de escrita no arquivo de exportação de destino.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBEXPORT" class="badge">CBEXPORT</a>
</div>
 
 
 