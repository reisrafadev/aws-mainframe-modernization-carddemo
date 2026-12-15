# Configuração de Roteamento de Transações e Navegação de Menu Administrativo

## História de Usuário
Como um administrador do sistema de cartão de crédito, eu quero configurar programas CICS, mapear transações e gerenciar a navegação entre menus administrativos, para que os usuários possam acessar diferentes funcionalidades de forma segura e organizada através de um fluxo de controle bem definido.


## Critérios de Aceitação

1. DADO que o sistema CICS está inicializado com os 13 programas COBOL compilados no LOADLIB QUANDO o usuário digita um TRANSID válido (CC00, CCAD, CCT1-CCT4, CCDM) ENTÃO o programa correspondente é carregado e executado com sucesso

2. DADO que um programa administrativo está ativo QUANDO o usuário pressiona a tecla ENTER após selecionar uma opção numérica válida ENTÃO o sistema recebe o mapa da tela (COADM1A) e extrai o valor da opção sem espaços em branco

3. DADO que a opção do usuário foi extraída e convertida para numérico QUANDO a validação é executada ENTÃO o sistema verifica se a opção é numérica, não é zero e não excede CDEMO-ADMIN-OPT-COUNT

4. DADO que a validação da opção falhou QUANDO o usuário tenta prosseguir ENTÃO uma mensagem de erro 'Please enter a valid option number...' é exibida e o mapa é reenviado para correção

5. DADO que a opção é válida e numericamente correta QUANDO o sistema verifica se está instalada ENTÃO confirma se CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)(1:5) não começa com 'DUMMY'

6. DADO que a opção selecionada está instalada QUANDO o sistema executa XCTL ENTÃO o controle é transferido para o programa administrativo correspondente com COMMAREA contendo contexto de navegação (CDEMO-FROM-TRANID='CA00', CDEMO-FROM-PROGRAM='COADM01C')

7. DADO que a opção selecionada não está instalada QUANDO o usuário tenta acessá-la ENTÃO uma mensagem 'This option is not installed ...' é exibida em verde (DFHGREEN) e o menu permanece ativo

8. DADO que o usuário pressiona PFK03 (tecla de sair) em um programa QUANDO o programa verifica CDEMO-FROM-TRANID ENTÃO se vazio ou LOW-VALUES, navega para menu principal (LIT-MENUTRANID='CM00', LIT-MENUPGM='COMEN01C'); caso contrário, retorna para o programa chamador

9. DADO que um programa está transferindo controle para outro QUANDO executa XCTL ENTÃO a COMMAREA é atualizada com CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-LAST-MAPSET e CDEMO-LAST-MAP para manter histórico de navegação

10. DADO que um programa é reentrado (CDEMO-PGM-REENTER=verdadeiro) QUANDO processa a entrada do usuário ENTÃO decide se reenvia a tela em caso de erro ou processa os dados em caso de sucesso

11. DADO que todos os 13 programas COBOL estão definidos com DA(ANY) QUANDO o sistema inicia ENTÃO permite acesso dinâmico sem necessidade de pré-carregamento

12. DADO que TASKDATAL(ANY) está configurado QUANDO dados de tarefa são passados entre programas ENTÃO permite transferência de dados de qualquer tamanho entre programas

13. DADO que múltiplas transações estão mapeadas QUANDO o sistema valida configuração ENTÃO cada TRANSID é único dentro do grupo CARDDEMO e não há duplicatas ativas

14. DADO que um programa não é encontrado no LOADLIB QUANDO o usuário tenta acessá-lo ENTÃO a transação falha com erro de programa não encontrado e CICS gera condição PGMIDERR

15. DADO que nomes de programa são definidos QUANDO o sistema valida configuração ENTÃO nenhum nome excede 8 caracteres e cada programa possui um mapset correspondente

16. DADO que o contexto de programa está armazenado em CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA QUANDO um programa é chamado ENTÃO CA-FROM-PROGRAM, CA-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-FROM-TRANID, CDEMO-TO-PROGRAM e CDEMO-TO-TRANID são acessíveis e mantêm rastreabilidade
 
 


## Cenários de Teste

1. Verificar que ao digitar TRANSID 'CC00' o programa COSGN00C (login) é carregado e executado corretamente

2. Verificar que ao digitar TRANSID 'CCAD' o programa COADM00C (administração) é carregado e exibe o menu administrativo

3. Verificar que ao digitar TRANSID 'CCT1' o programa COTSTP1C (teste 1) é carregado sem erros

4. Confirmar que quando o usuário digita opção '1' válida, o sistema extrai corretamente o valor numérico removendo espaços em branco

5. Confirmar que quando o usuário digita opção '0' ou deixa em branco, a validação falha e mensagem de erro é exibida

6. Confirmar que quando o usuário digita opção '99' que excede CDEMO-ADMIN-OPT-COUNT, a validação falha com mensagem apropriada

7. Confirmar que quando o usuário digita caracteres não-numéricos como 'AB', a validação falha e mensagem de erro é exibida

8. Validar que quando uma opção válida e instalada é selecionada, XCTL transfere controle para o programa correto com COMMAREA intacta

9. Validar que quando uma opção válida mas não instalada (começa com 'DUMMY') é selecionada, mensagem verde 'This option is not installed ...' é exibida

10. Validar que quando PFK03 é pressionado e CDEMO-FROM-TRANID está vazio, o sistema navega para menu principal (CM00/COMEN01C)

11. Validar que quando PFK03 é pressionado e CDEMO-FROM-TRANID contém valor, o sistema retorna para o programa chamador original

12. Validar que antes de XCTL, CDEMO-FROM-TRANID é definido como 'CAVW' e CDEMO-FROM-PROGRAM como 'COACTVWC' mantendo histórico

13. Validar que CDEMO-USRTYP-USER é definido como verdadeiro e CDEMO-PGM-ENTER é definido como verdadeiro antes de transferência

14. Validar que CDEMO-LAST-MAPSET e CDEMO-LAST-MAP são atualizados com valores atuais antes de XCTL

15. Validar que quando programa é reentrado (CDEMO-PGM-REENTER=verdadeiro), processa inputs corretamente e decide entre reenvio ou processamento

16. Validar que RECEIVE MAP (COADM1A) armazena resposta em WS-RESP-CD e WS-REAS-CD corretamente

17. Validar que loop PERFORM VARYING decrementa WS-IDX corretamente até encontrar caractere não-espaço

18. Validar que INSPECT substitui todos os espaços por '0' em WS-OPTION-X antes de conversão numérica

19. Validar que quando programa destino não existe, CICS gera condição PGMIDERR capturada por HANDLE CONDITION

20. Validar que todos os 13 programas (COSGN00C, COACT00C, COACTVWC, COACTUPC, COACTDEC, equivalentes de cartão, COTRN00C, COTRNVWC, COTRNVDC, COTRNATC, COBIL00C, COADM00C, COTSTP1C-4C) estão compilados e disponíveis

21. Validar que DA(ANY) permite acesso dinâmico sem pré-carregamento de programas

22. Validar que TASKDATAL(ANY) permite passagem de dados de qualquer tamanho entre programas

23. Validar que cada TRANSID (CC00, CCAD, CCT1-4, CCDM) é único e não há duplicatas ativas

24. Validar que nenhum nome de programa excede 8 caracteres e todos possuem mapsets correspondentes

25. Validar que quando múltiplas opções são selecionadas sequencialmente, contexto de navegação é mantido corretamente

26. Validar que CARDDEMO-COMMAREA é preservada durante transferências de controle entre programas

27. Validar que mensagens de erro são exibidas corretamente com formatação apropriada (verde para opção não instalada)

28. Validar que fluxo pseudo-conversacional do CICS funciona corretamente com reentrada de programa
 
 


## Diagrama
```mermaid
flowchart TD
    A["Usuário Administrador"] -->|Digita TRANSID| B["Roteador de Transações CICS"]
    
    B -->|CC00, CCAD, CCT1-CCT4, CCDM| C["Mapeador de Programas"]
    
    C -->|Valida TRANSID| D{TRANSID Válido?}
    
    D -->|Não| E["Erro: TRANSID Inválido"]
    D -->|Sim| F["Carregador de Programas COBOL"]
    
    F -->|Acessa LOADLIB| G["Repositório de Programas<br/>13 Programas Compilados"]
    
    G -->|Programa Encontrado| H["Executor de Programa"]
    G -->|Programa Não Encontrado| I["Erro: PGMIDERR"]
    
    H -->|Exibe Tela| J["Interface de Menu Administrativo"]
    
    J -->|Usuário Seleciona Opção| K["Receptor de Mapa COADM1A"]
    
    K -->|Extrai Valor da Opção| L["Validador de Opção"]
    
    L -->|Valida Formato| M{Opção Válida?}
    
    M -->|Não Numérica ou Zero| N["Mensagem de Erro<br/>Reenvia Mapa"]
    M -->|Excede Limite| N
    M -->|Sim| O["Verificador de Instalação"]
    
    O -->|Verifica DUMMY| P{Programa Instalado?}
    
    P -->|Não Instalado| Q["Mensagem Verde<br/>Opção Não Disponível"]
    P -->|Instalado| R["Gerenciador de Contexto de Navegação"]
    
    R -->|Prepara COMMAREA| S["Histórico de Navegação<br/>FROM-TRANID, FROM-PROGRAM<br/>LAST-MAPSET, LAST-MAP"]
    
    S -->|XCTL| T["Transferidor de Controle"]
    
    T -->|Transfere para Programa Destino| U["Programa Administrativo Ativo"]
    
    U -->|Usuário Pressiona PFK03| V["Verificador de Contexto"]
    
    V -->|FROM-TRANID Vazio| W["Navegador para Menu Principal<br/>CM00 / COMEN01C"]
    V -->|FROM-TRANID Preenchido| X["Retornador para Programa Chamador"]
    
    W -->|Retorna| J
    X -->|Retorna| J
    
    N -->|Correção| J
    Q -->|Tenta Novamente| J
    
    R -->|Armazena Contexto| Y["Armazenador de Estado<br/>CARDDEMO-COMMAREA<br/>WS-THIS-PROGCOMMAREA"]
    
    Y -->|Mantém Rastreabilidade| S
    
    style A fill:#e1f5ff
    style B fill:#fff3e0
    style C fill:#fff3e0
    style F fill:#fff3e0
    style G fill:#f3e5f5
    style H fill:#fff3e0
    style J fill:#e1f5ff
    style K fill:#fff3e0
    style L fill:#fff3e0
    style O fill:#fff3e0
    style R fill:#fff3e0
    style S fill:#f3e5f5
    style T fill:#fff3e0
    style U fill:#e8f5e9
    style V fill:#fff3e0
    style W fill:#e8f5e9
    style X fill:#e8f5e9
    style Y fill:#f3e5f5
```
 


## Subtarefas

### Definição de Programas CICS e Mapeamento de Transações

Este subtask define todos os programas COBOL que implementam a lógica de negócio da aplicação e mapeia transações CICS para esses programas. O componente define 13 programas principais: (1) COSGN00C - Programa de login que autentica usuários; (2) COACT00C - Menu principal de contas; (3) COACTVWC - Visualização de detalhes da conta; (4) COACTUPC - Atualização de informações da conta; (5) COACTDEC - Desativação de conta; (6) Programas equivalentes para cartões; (7) COTRN00C - Menu de transações; (8) COTRNVWC - Relatório de transações; (9) COTRNVDC - Detalhes de transações; (10) COTRNATC - Adição de transações; (11) COBIL00C - Processamento de pagamento de contas; (12) COADM00C - Menu administrativo; (13) COTSTP1C, COTSTP2C, COTSTP3C, COTSTP4C - Programas de teste. Cada programa é definido com DA(ANY) permitindo acesso dinâmico. Mapeamento de transações: (1) CC00 → COSGN00C (login); (2) CCAD → COADM00C (administração); (3) CCT1 → COTSTP1C (teste 1); (4) CCT2 → COTSTP2C (teste 2); (5) CCT3 → COTSTP3C (teste 3); (6) CCT4 → COTSTP4C (teste 4); (7) CCDM → COADM00C (menu administrativo alternativo). Regras de negócio: (1) Cada transação CICS possui um identificador único de 4 caracteres (TRANSID) que o usuário digita para iniciar a operação; (2) Transações são mapeadas para programas específicos que implementam a lógica correspondente; (3) TASKDATAL(ANY) permite que dados de tarefa de qualquer tamanho sejam passados entre programas; (4) Programas são definidos com DA(ANY) para permitir acesso dinâmico sem necessidade de pré-carregamento; (5) Todos os programas estão agrupados sob CARDDEMO para gerenciamento centralizado. Validação: (1) Programas devem estar compilados e disponíveis no LOADLIB; (2) Nomes de programa não podem exceder 8 caracteres; (3) Identificadores de transação (TRANSID) devem ser únicos dentro do grupo; (4) Cada programa deve ter um mapset correspondente para exibição de tela. Tratamento de erros: (1) Se um programa não for encontrado no LOADLIB, a transação falhará com erro de programa não encontrado; (2) Se um TRANSID for duplicado, apenas a primeira definição será ativa; (3) Erros de compilação de programa devem ser corrigidos antes da reexecução. Dependências: (1) Requer que todos os programas COBOL sejam compilados e linkeditados; (2) Depende da disponibilidade do LOADLIB; (3) Programas devem ser definidos após seus mapsets correspondentes; (4) Requer CICS TS V5.6 ou compatível; (5) Programas podem chamar uns aos outros, criando dependências de sequência de execução.
 

#### Referências
<div class="badges">
  <a href="/BATCH/CBADMCDJ" class="badge">CBADMCDJ</a>
</div>
 

### Gerenciamento de Contexto de Programa e Navegação entre Telas

Esta subtarefa gerencia o fluxo de controle entre programas e telas da aplicação. O programa armazena contexto em CARDDEMO-COMMAREA e WS-THIS-PROGCOMMAREA, que incluem CA-FROM-PROGRAM (programa chamador), CA-FROM-TRANID (transação chamadora), CDEMO-FROM-PROGRAM, CDEMO-FROM-TRANID, CDEMO-TO-PROGRAM, CDEMO-TO-TRANID. Quando PFK03 (tecla de função 3 - sair) é pressionado, o programa determina para onde navegar: se CDEMO-FROM-TRANID está vazio ou em LOW-VALUES, navega para o menu principal (LIT-MENUTRANID = 'CM00', LIT-MENUPGM = 'COMEN01C'); caso contrário, retorna para o programa chamador. Antes de XCTL (transferência de controle), o programa define CDEMO-FROM-TRANID = 'CAVW' e CDEMO-FROM-PROGRAM = 'COACTVWC' para manter histórico de navegação. CDEMO-USRTYP-USER é definido como verdadeiro, CDEMO-PGM-ENTER é definido como verdadeiro, e CDEMO-LAST-MAPSET/CDEMO-LAST-MAP são atualizados com valores atuais. O XCTL é executado com PROGRAM(CDEMO-TO-PROGRAM) e COMMAREA(CARDDEMO-COMMAREA). Na reentrada (CDEMO-PGM-REENTER = verdadeiro), o programa processa inputs e decide se envia a tela novamente (em caso de erro) ou processa os dados (em caso de sucesso). Esta subtarefa implementa o padrão de navegação pseudo-conversacional do CICS.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COACTVWC" class="badge">COACTVWC</a>
</div>
 

### Processamento de Entrada do Usuário e Validação de Opção

Responsável por receber, validar e processar a entrada do usuário quando a tecla ENTER é pressionada. O programa primeiro recebe o mapa da tela (COADM1A) usando EXEC CICS RECEIVE, armazenando a resposta em WS-RESP-CD e WS-REAS-CD. Em seguida, extrai o valor da opção digitada (OPTIONI OF COADM1AI) removendo espaços em branco à direita através de um loop PERFORM VARYING que decrementa WS-IDX de LENGTH OF OPTIONI até encontrar um caractere não-espaço ou WS-IDX = 1. O valor extraído é convertido para numérico: primeiro move-se para WS-OPTION-X (PIC X(02) JUST RIGHT), depois substitui-se todos os espaços por '0' usando INSPECT, e finalmente converte-se para WS-OPTION (PIC 9(02)). Validações aplicadas: (1) WS-OPTION deve ser numérico (IF WS-OPTION IS NOT NUMERIC); (2) WS-OPTION não pode ser zero (WS-OPTION = ZEROS); (3) WS-OPTION não pode exceder CDEMO-ADMIN-OPT-COUNT. Se qualquer validação falhar, WS-ERR-FLG é definido como 'Y' e mensagem de erro 'Please enter a valid option number...' é exibida. Exemplo: se o usuário digita '3', WS-OPTION recebe valor 3; se digita '0' ou deixa em branco, a validação falha. Se a validação passa, o programa verifica se a opção selecionada está instalada (CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)(1:5) NOT = 'DUMMY'). Se instalada, executa XCTL para o programa correspondente; caso contrário, exibe mensagem 'This option is not installed ...' em verde (DFHGREEN).
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 

### Roteamento para Programas de Opção Administrativa

Responsável por rotear o usuário para o programa administrativo correspondente à opção selecionada. Quando uma opção válida e instalada é selecionada, o programa executa EXEC CICS XCTL (eXtended ConTroL) para transferir o controle para o programa especificado em CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION). Antes da transferência, o programa prepara a COMMAREA com informações de contexto: (1) CDEMO-FROM-TRANID recebe WS-TRANID ('CA00'); (2) CDEMO-FROM-PROGRAM recebe WS-PGMNAME ('COADM01C'); (3) CDEMO-PGM-CONTEXT é zerado (MOVE ZEROS). A COMMAREA inteira é passada para o programa destino, permitindo que ele saiba de onde foi chamado e possa retornar se necessário. Regra de negócio: se CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION) começa com 'DUMMY', a opção não está instalada e não há transferência de controle. Dependência: requer que CDEMO-ADMIN-OPT-PGMNAME seja preenchido com nomes de programas CICS válidos. Tratamento de erro: se o programa destino não existir, CICS gera condição PGMIDERR que é capturada pelo HANDLE CONDITION, redirecionando para PGMIDERR-ERR-PARA.
 

#### Referências
<div class="badges">
  <a href="/PROGRAM/COADM01C" class="badge">COADM01C</a>
</div>
 
 
 