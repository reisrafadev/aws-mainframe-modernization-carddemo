# Recuperação Sequencial de Dados de Mapeamento Cartão-Conta do Arquivo de Referência Cruzada

## História de Usuário
Como um analista de dados de referência cruzada, eu quero recuperar sequencialmente todos os registros de mapeamento cartão-conta do arquivo XREFFILE, para que eu possa processar e validar os dados de associação entre cartões e suas contas correspondentes.


## Critérios de Aceitação

1. DADO que o arquivo XREFFILE está aberto e contém registros de mapeamento cartão-conta QUANDO o programa inicia a leitura sequencial ENTÃO cada registro deve ser lido com sucesso até atingir o fim de arquivo (EOF)

2. DADO um registro lido com status '00' (sucesso) QUANDO a rotina 1000-XREFFILE-GET-NEXT processa a leitura ENTÃO o APPL-RESULT deve ser definido como 0 (APPL-AOK) e o registro contendo FD-XREF-CARD-NUM (16 caracteres) e FD-XREF-DATA (34 caracteres) deve ser exibido

3. DADO que o programa está processando registros sequencialmente QUANDO atinge o fim do arquivo ENTÃO o status '10' deve ser retornado, APPL-RESULT deve ser definido como 16 (APPL-EOF), END-OF-FILE deve ser marcado como 'Y' e o loop de processamento deve ser encerrado normalmente

4. DADO um status de erro diferente de '00' ou '10' (ex: '04' - registro não encontrado, '92' - arquivo não aberto) QUANDO a rotina 1000-XREFFILE-GET-NEXT processa a leitura ENTÃO APPL-RESULT deve ser definido como 12, uma mensagem de erro deve ser exibida via rotina 9910-DISPLAY-IO-STATUS, o status deve ser convertido para diagnóstico e o programa deve encerrar anormalmente (ABEND)

5. DADO que o programa está em execução QUANDO cada registro é processado com sucesso ENTÃO o loop PERFORM UNTIL deve continuar enquanto END-OF-FILE ≠ 'Y' e cada registro deve ser exibido via DISPLAY antes de processar o próximo

6. DADO que o arquivo XREFFILE não está aberto QUANDO o programa tenta iniciar a leitura ENTÃO o status '92' deve ser retornado, APPL-RESULT deve ser definido como 12 e o programa deve encerrar com tratamento de erro apropriado
 
 


## Cenários de Teste

1. Verificar que o programa lê sequencialmente todos os registros do arquivo XREFFILE quando o arquivo contém múltiplos registros válidos com status '00'

2. Confirmar que o programa encerra normalmente quando atinge o fim do arquivo (status '10') e que END-OF-FILE é marcado como 'Y'

3. Validar que cada registro lido contém exatamente 16 caracteres no campo FD-XREF-CARD-NUM e 34 caracteres no campo FD-XREF-DATA

4. Verificar que o programa exibe cada registro via DISPLAY antes de processar o próximo registro na sequência

5. Confirmar que quando um status de erro '04' (registro não encontrado) é retornado, o APPL-RESULT é definido como 12 e a rotina 9910-DISPLAY-IO-STATUS é acionada para diagnóstico

6. Validar que quando um status de erro '92' (arquivo não aberto) é retornado, o programa encerra anormalmente com ABEND e mensagem de erro apropriada

7. Verificar que o loop PERFORM UNTIL continua iterando enquanto END-OF-FILE ≠ 'Y' e para quando END-OF-FILE = 'Y'

8. Confirmar que APPL-RESULT = 0 (APPL-AOK) é definido para leituras bem-sucedidas (status '00')

9. Confirmar que APPL-RESULT = 16 (APPL-EOF) é definido quando o fim do arquivo é atingido (status '10')

10. Validar que qualquer status diferente de '00' ou '10' resulta em APPL-RESULT = 12 e encerramento anormal do programa

11. Verificar que o arquivo XREFFILE deve estar aberto antes de iniciar o processamento sequencial

12. Confirmar que a conversão de status para diagnóstico é realizada corretamente quando erros ocorrem
 
 


## Diagrama
```mermaid
flowchart TD
    A["Analista de Dados<br/>Referência Cruzada"] -->|Inicia Processamento| B["Controlador Principal<br/>XREFFILE"]
    
    B -->|Verifica Estado| C{"Arquivo XREFFILE<br/>Aberto?"}
    
    C -->|Não| D["Tratador de Erros<br/>Status 92"]
    D -->|APPL-RESULT = 12| E["Rotina 9910<br/>DISPLAY-IO-STATUS"]
    E -->|Diagnóstico| F["ABEND<br/>Encerramento Anormal"]
    
    C -->|Sim| G["Loop de Leitura Sequencial<br/>PERFORM UNTIL"]
    
    G -->|Executa| H["Rotina 1000<br/>XREFFILE-GET-NEXT"]
    
    H -->|Lê Registro| I{"Verifica<br/>Status"}
    
    I -->|Status 00<br/>Sucesso| J["Processa Registro<br/>FD-XREF-CARD-NUM<br/>FD-XREF-DATA"]
    J -->|APPL-RESULT = 0| K["Exibe Registro<br/>via DISPLAY"]
    K -->|END-OF-FILE = N| G
    
    I -->|Status 10<br/>Fim Arquivo| L["Define EOF<br/>END-OF-FILE = Y"]
    L -->|APPL-RESULT = 16| M["Encerramento Normal<br/>Loop Finalizado"]
    
    I -->|Status 04, 92<br/>ou Outro Erro| N["Tratador de Erros<br/>Status Diferente"]
    N -->|APPL-RESULT = 12| E
    
    M -->|Retorna Controle| A
    F -->|Retorna Controle| A
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style G fill:#f3e5f5
    style H fill:#f3e5f5
    style J fill:#e8f5e9
    style K fill:#e8f5e9
    style L fill:#e8f5e9
    style M fill:#c8e6c9
    style D fill:#ffebee
    style E fill:#ffebee
    style F fill:#c62828,color:#fff
    style N fill:#ffebee
```
 


## Subtarefas

### Leitura Sequencial de Registros de Referência Cruzada

Executa leitura sequencial de registros do arquivo XREFFILE até atingir fim de arquivo (EOF). Cada registro contém dois campos: FD-XREF-CARD-NUM (número do cartão com 16 caracteres) e FD-XREF-DATA (dados associados com 34 caracteres). A rotina 1000-XREFFILE-GET-NEXT processa cada leitura com validação de status. Status '00' indica sucesso (APPL-RESULT = 0) e o registro é exibido. Status '10' indica fim de arquivo (APPL-RESULT = 16, END-OF-FILE = 'Y'), encerrando o loop de processamento. Qualquer outro status (ex: '04' - registro não encontrado, '92' - arquivo não aberto) resulta em APPL-RESULT = 12 e encerramento anormal. O programa implementa loop PERFORM UNTIL que continua enquanto END-OF-FILE ≠ 'Y'. Cada registro lido é exibido via DISPLAY antes de processar o próximo. Validações: verifica se APPL-AOK (valor 0) para continuar ou se APPL-EOF (valor 16) para encerrar. Tratamento de erros: qualquer status diferente de '00' ou '10' dispara exibição de erro, conversão de status e ABEND. Dependências: arquivo deve estar aberto; rotina 9910-DISPLAY-IO-STATUS para diagnóstico de erros.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/CBACT03C" class="badge">CBACT03C</a>
</div>
 
 
 