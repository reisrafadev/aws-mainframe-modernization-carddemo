# Gerenciamento Automatizado de Versão e Compilação de Código COBOL no Mainframe

## História de Usuário
Como um administrador de sistema de cartão de crédito, eu quero automatizar o processo de injeção de versão, validação de conectividade, sincronização de módulos e compilação de arquivos COBOL no mainframe, para que o código-fonte seja rastreado, versionado e compilado de forma consistente e confiável sem intervenção manual.


## Critérios de Aceitação

1. DADO um arquivo de código-fonte COBOL (.cbl) no repositório Git QUANDO o script de compilação é executado ENTÃO as informações de versão (Ver: CardDemo_v2.0-<revisioncount> Date: <timestamp>) devem ser injetadas ou atualizadas no arquivo com a sintaxe de comentário apropriada (      * para COBOL)

2. DADO um arquivo de código-fonte em formato DOS QUANDO o script processa o arquivo ENTÃO o arquivo deve ser convertido automaticamente para formato Unix removendo caracteres de retorno de carro (\r) antes da injeção de versão

3. DADO múltiplos tipos de arquivo (COBOL .cbl, JCL .jcl, BMS .bms, Python .py) QUANDO o script identifica o tipo de arquivo ENTÃO deve aplicar a sintaxe de comentário correta (      * para COBOL, //* para JCL, * para BMS, ## para Python)

4. DADO um arquivo sem informações de versão QUANDO o script injeta a versão ENTÃO deve adicionar um bloco de três linhas (comentário vazio, versão completa, comentário vazio) no início do arquivo

5. DADO um arquivo com informações de versão existentes QUANDO o script executa novamente ENTÃO deve substituir apenas a linha de versão existente mantendo o restante do arquivo intacto

6. DADO um arquivo inválido ou inexistente QUANDO o script tenta processar ENTÃO deve retornar código de erro 99 e exibir mensagem de erro apropriada

7. DADO um tipo de arquivo desconhecido QUANDO o script tenta processar ENTÃO deve retornar código de erro 99 e rejeitar o processamento

8. DADO tags Git existentes no repositório QUANDO o script executa ENTÃO deve remover todas as tags exceto a versão atual (v2.0) e garantir que apenas uma tag ativa existe

9. DADO o túnel FTP para Ensono não está em execução QUANDO o script valida conectividade ENTÃO deve exibir mensagem 'FTP Tunnel to Ensono not running.' e interromper a execução

10. DADO o túnel FTP para Ensono está ativo QUANDO o script valida conectividade ENTÃO deve detectar exatamente um processo contendo '2121:' (além do grep) e prosseguir com a compilação

11. DADO um arquivo com extensão diferente de .cbl QUANDO o script valida o tipo de arquivo para compilação ENTÃO deve exibir mensagem 'Only files with cbl extension can be compiled on mainframe' e interromper a execução

12. DADO um arquivo COBOL válido (.cbl) QUANDO o script valida o tipo de arquivo ENTÃO deve permitir prosseguir com o processo de compilação

13. DADO um template JCL (compile_batch.jcl.template) com placeholder 'ZZZZZZZZ' QUANDO o script gera o JCL específico ENTÃO deve substituir todas as ocorrências de 'ZZZZZZZZ' pelo nome base do arquivo sem extensão usando sed

14. DADO uma falha na substituição de variáveis do template JCL QUANDO o script executa sed ENTÃO deve exibir mensagem 'JCL template substition failed rc = <código_erro>' e interromper a execução

15. DADO um arquivo JCL gerado com sucesso QUANDO o script envia para o mainframe ENTÃO deve conectar ao localhost porta 2121 via tnftp e executar comandos: pwd, quote site filetype=JES, put <arquivo.tmp>, bye

16. DADO o arquivo JCL enviado com sucesso para o mainframe QUANDO o script finaliza ENTÃO deve remover o arquivo temporário (.tmp) do sistema de arquivos local

17. DADO um caminho de módulo completo (ex: /home/user/scripts/COBOL_PROG.cbl) QUANDO o script extrai o nome do módulo ENTÃO deve retornar apenas o nome base sem caminho e sem extensão (ex: COBOL_PROG)

18. DADO um módulo formatado com 80 caracteres por linha QUANDO o script realiza upload para o mainframe ENTÃO deve conectar ao localhost porta 2121 e enviar para o PDS correto (AWS.M2.CARDDEMO.<tipo_módulo>(<nome_módulo>))

19. DADO o comando make -f Makefile QUANDO o script sincroniza módulos com mainframe ENTÃO deve executar o Makefile para orquestrar upload de arquivos-fonte e dependências

20. DADO diferenças entre arquivo original e modificado QUANDO o script injeta versão ENTÃO deve exibir as diferenças usando comando diff para feedback visual

21. DADO a execução bem-sucedida de todas as etapas QUANDO o script finaliza ENTÃO deve retornar código de saída 0 indicando sucesso

22. DADO mensagens de erro de comandos Git QUANDO o script executa ENTÃO deve suprimir saída padrão e erros usando redirecionamento > /dev/null 2>&1

23. DADO um arquivo COBOL com versão anterior QUANDO o script injeta nova versão ENTÃO deve extrair descrição de tag Git usando 'git describe --tags --long' e calcular contagem total de commits usando 'git log --oneline | wc -l'

24. DADO o formato de timestamp QUANDO o script injeta versão ENTÃO deve usar formato 'YYYY-MM-DD HH:MM:SS TZ' (ex: 2024-01-15 14:30:45 UTC)
 
 


## Cenários de Teste

1. Verificar que a injeção de versão funciona corretamente quando um arquivo COBOL válido é processado pela primeira vez

2. Confirmar que a versão é atualizada corretamente quando o script é executado novamente no mesmo arquivo

3. Validar que arquivos em formato DOS são convertidos para Unix antes do processamento de versão

4. Verificar que a sintaxe de comentário correta é aplicada para cada tipo de arquivo (COBOL, JCL, BMS, Python)

5. Confirmar que o bloco de versão é adicionado com três linhas (vazio, versão, vazio) quando não existe versão prévia

6. Validar que apenas a linha de versão é substituída quando versão prévia existe

7. Verificar que código de erro 99 é retornado quando arquivo não é fornecido como parâmetro

8. Confirmar que código de erro 99 é retornado quando arquivo especificado não existe

9. Validar que código de erro 99 é retornado quando tipo de arquivo é desconhecido

10. Verificar que todas as tags Git exceto v2.0 são removidas durante execução

11. Confirmar que mensagem 'FTP Tunnel to Ensono not running.' é exibida quando túnel não está ativo

12. Validar que execução é interrompida quando túnel FTP não está disponível

13. Verificar que processo do túnel é detectado corretamente quando está em execução

14. Confirmar que mensagem 'Only files with cbl extension can be compiled on mainframe' é exibida para arquivos não-COBOL

15. Validar que arquivos .cbl são aceitos para compilação no mainframe

16. Verificar que template JCL substitui corretamente placeholder 'ZZZZZZZZ' pelo nome do arquivo

17. Confirmar que mensagem de erro é exibida quando substituição de template falha

18. Validar que arquivo JCL temporário é criado com nome correto (<arquivo_base>.tmp)

19. Verificar que conexão FTP é estabelecida com localhost porta 2121

20. Confirmar que comandos FTP são executados na sequência correta (pwd, quote site filetype=JES, put, bye)

21. Validar que arquivo temporário é removido após envio bem-sucedido para mainframe

22. Verificar que nome do módulo é extraído corretamente de caminhos completos

23. Confirmar que upload para PDS mainframe usa formato correto (AWS.M2.CARDDEMO.<tipo>(<nome>))

24. Validar que comando make sincroniza módulos com mainframe antes da compilação

25. Verificar que diferenças entre arquivo original e modificado são exibidas usando diff

26. Confirmar que código de saída 0 é retornado quando todas as etapas completam com sucesso

27. Validar que mensagens de erro de Git são suprimidas corretamente

28. Verificar que timestamp é formatado corretamente como 'YYYY-MM-DD HH:MM:SS TZ'

29. Confirmar que contagem de commits é calculada corretamente usando 'git log --oneline | wc -l'

30. Validar que descrição de tag Git é extraída corretamente usando 'git describe --tags --long'

31. Verificar que versão final é formatada como 'Ver: CardDemo_v2.0-<revisioncount> Date: <timestamp>'

32. Confirmar que arquivo COBOL com versão existente tem apenas a linha de versão substituída

33. Validar que expressão regular sed funciona corretamente para localizar e substituir versão

34. Verificar que arquivo temporário não é deixado no sistema de arquivos após falha de envio FTP

35. Confirmar que processo completo funciona end-to-end para arquivo COBOL válido

36. Validar que cada tipo de arquivo suportado (COBOL, JCL, BMS, Python) é processado corretamente

37. Verificar que validação de entrada rejeita parâmetros inválidos ou ausentes

38. Confirmar que Makefile é executado para sincronização antes de compilação

39. Validar que todas as dependências (bash, git, grep, sed, cat, cp, mv, date, wc, tr, basename) estão disponíveis
 
 

 


## Subtarefas

### Injeção de Informações de Versão em Arquivos Fonte

Este subtask implementa um mecanismo automatizado para inserir ou atualizar informações de versão e data de lançamento em arquivos de código fonte armazenados no repositório Git. O script executa as seguintes operações:

**Regras de Negócio Implementadas:**
- Nome da aplicação: CardDemo
- Versão da aplicação: v2.0
- Identificação única de cada versão através de tags Git
- Rastreamento automático de data e hora de atualização no formato 'YYYY-MM-DD HH:MM:SS TZ'

**Processamento de Versão:**
- Extrai a descrição de tag Git usando comando: `git describe --tags --long`
- Calcula a contagem total de commits no repositório usando: `git log --oneline | wc -l`
- Formata a versão final como: `Ver: CardDemo_<projectversion>-<revisioncount> Date: <timestamp>`
- Exemplo: `Ver: CardDemo_v2.0-g1a2b3c4-150 Date: 2024-01-15 14:30:45 UTC`

**Suporte a Múltiplos Tipos de Arquivo:**
- Arquivos COBOL (.cbl, .cob, .cpy): utiliza sintaxe de comentário `      *`
- Arquivos JCL/Procedimento (.jcl, .prc, .proc): utiliza sintaxe `//*`
- Arquivos BMS (.bms): utiliza sintaxe `*`
- Arquivos Python (.py): utiliza sintaxe `##`

**Validação de Entrada:**
- Verifica se o nome do arquivo foi fornecido como parâmetro obrigatório
- Valida se o arquivo especificado existe no sistema de arquivos
- Identifica o tipo de arquivo através da extensão (case-insensitive)
- Retorna código de erro 99 se arquivo não for fornecido ou não existir
- Retorna código de erro 99 se tipo de arquivo for desconhecido

**Tratamento de Conversão de Formato:**
- Detecta automaticamente se o arquivo está em formato DOS (com caracteres de retorno de carro \r)
- Converte arquivos DOS para formato Unix removendo caracteres \r antes do processamento
- Preserva a integridade do arquivo original durante conversão

**Lógica de Atualização de Versão:**
- Se informações de versão já existem no arquivo (detectadas por padrão `Ver: CardDemo_`), substitui a linha existente com novas informações
- Se informações de versão não existem, adiciona um bloco de comentário com três linhas:
  * Linha de comentário vazia
  * Linha com informações de versão completas
  * Linha de comentário vazia
- Utiliza expressão regular sed para localizar e substituir: `s/Ver:.*$/<version_info>/`

**Gerenciamento de Tags Git:**
- Remove todas as tags Git existentes exceto a versão atual (v2.0)
- Cria ou atualiza a tag Git com a versão especificada
- Garante que apenas uma tag de versão ativa existe no repositório

**Tratamento de Erros e Saída:**
- Suprime mensagens de erro padrão e saída de comandos Git usando redirecionamento `> /dev/null 2>&1`
- Exibe diferenças entre arquivo original e modificado usando comando `diff`
- Fornece feedback visual com separadores de linha e mensagens descritivas
- Retorna código de saída 0 em caso de sucesso

**Dependências:**
- Repositório Git configurado e acessível
- Comandos disponíveis: bash, git, grep, sed, cat, cp, mv, date, wc, tr, basename
- Acesso de escrita ao diretório de arquivos fonte
- Acesso de escrita ao diretório /tmp para criação de arquivo temporário
- Permissões adequadas para manipulação de tags Git
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/git-addSrcVersionInfo.sh" class="badge">git-addSrcVersionInfo.sh</a>
</div>
 

### Validação de Conectividade de Túnel FTP

Esta subtarefa verifica se o túnel FTP para o mainframe Ensono está ativo e em execução no sistema antes de prosseguir com qualquer operação de compilação. O script busca por processos que contenham a string '2121:' (porta do túnel) usando o comando 'ps f | grep'. A validação conta o número de ocorrências encontradas e compara com o valor 1. Se o resultado for exatamente 1, significa que apenas o comando grep encontrou a string em sua própria execução, indicando que o túnel não está ativo. Neste caso, o script exibe a mensagem 'FTP Tunnel to Ensono not running.' e encerra a execução com código de saída. Esta é uma validação crítica de dependência de infraestrutura, pois sem o túnel ativo, não é possível estabelecer comunicação com o mainframe para enviar arquivos JCL de compilação. A validação não possui tratamento de erro adicional além da verificação de presença do processo, assumindo que se o processo não estiver presente, a operação deve ser interrompida imediatamente.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Sincronização de Módulos com Mainframe

Esta subtarefa executa o comando 'make -f Makefile' para garantir que todos os módulos mais recentes sejam enviados para o mainframe antes da compilação. O Makefile é responsável por orquestrar o processo de upload dos arquivos-fonte e dependências necessárias. A execução do make é crítica para manter a sincronização entre o ambiente local de desenvolvimento e o ambiente mainframe, evitando compilações com código desatualizado. O script não implementa validação explícita do código de retorno do make, o que representa uma potencial fraqueza, pois falhas no upload não interromperiam o fluxo de compilação. A subtarefa depende da disponibilidade do Makefile no diretório atual e da conectividade FTP estabelecida na etapa anterior.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Validação de Tipo de Arquivo para Compilação

Esta subtarefa valida se o arquivo a ser compilado possui a extensão '.cbl' (COBOL), que é o único tipo de arquivo suportado para compilação no mainframe. O script recebe três parâmetros: nome completo do arquivo ($1), extensão do arquivo ($2) e nome base sem extensão ($3). A validação compara a variável $file_extension com a string literal '.cbl' usando operador de igualdade. Se a extensão não corresponder, o script exibe a mensagem 'Only files with cbl extension can be compiled on mainframe' e encerra a execução. Esta é uma validação de entrada crítica que previne tentativas de compilação de arquivos incompatíveis no ambiente mainframe. A regra de negócio implementada é: apenas arquivos COBOL (.cbl) podem ser compilados remotamente no mainframe, garantindo compatibilidade com o compilador mainframe e evitando erros de compilação desnecessários.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Geração de JCL a partir de Template

Esta subtarefa realiza a substituição de variáveis em um template JCL (Job Control Language) para criar um arquivo JCL específico para a compilação do arquivo COBOL. O script utiliza o comando 'sed' (stream editor) para realizar a substituição: 'sed -e "s/ZZZZZZZZ/$file_basename_no_extension/g" $template_jcl > $file_basename_no_extension.tmp'. A operação substitui todas as ocorrências (flag 'g' = global) da string literal 'ZZZZZZZZ' pelo nome base do arquivo sem extensão. Por exemplo, se o arquivo for 'CARDMAIN.cbl', a substituição resultará em 'CARDMAIN' no lugar de 'ZZZZZZZZ' no template JCL. O template padrão é './compile_batch.jcl.template'. Após a substituição, o código de retorno ($rc) é verificado: se não for zero, indica falha na substituição e o script exibe 'JCL template substition failed rc = $rc' e encerra. O arquivo temporário gerado recebe o nome '$file_basename_no_extension.tmp' (exemplo: 'CARDMAIN.tmp'). Esta subtarefa é crítica pois prepara o job JCL que será enviado ao mainframe para compilação, personalizando-o com o nome específico do programa a ser compilado.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Envio de JCL para Mainframe via FTP

Esta subtarefa estabelece uma conexão FTP com o mainframe através do túnel local (localhost na porta 2121) e envia o arquivo JCL gerado para o sistema mainframe. O script utiliza o comando 'tnftp' (Telnet FTP) com a sintaxe 'tnftp localhost 2121' seguido de um bloco de comandos FTP delimitado por 'EOF'. Os comandos FTP executados são: 'pwd' (exibe diretório atual no mainframe), 'quote site filetype=JES' (configura o tipo de arquivo como JES - Job Entry Subsystem, que é o subsistema de processamento de jobs no mainframe), 'put $file_basename_no_extension.tmp' (envia o arquivo JCL temporário para o mainframe), e 'bye' (encerra a conexão FTP). A configuração 'filetype=JES' é crítica pois instrui o mainframe a tratar o arquivo como um job a ser processado, não como um arquivo de dados comum. Por exemplo, se o arquivo temporário for 'CARDMAIN.tmp', o comando 'put CARDMAIN.tmp' o envia para o mainframe onde será processado como um job de compilação. O script não implementa validação explícita dos comandos FTP, assumindo sucesso na execução. Esta subtarefa depende da conectividade do túnel FTP e da configuração correta do servidor FTP no mainframe.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Limpeza de Arquivos Temporários

Esta subtarefa remove o arquivo JCL temporário criado durante o processo de compilação após seu envio bem-sucedido para o mainframe. O script executa 'rm $file_basename_no_extension.tmp' para deletar o arquivo temporário. Por exemplo, se o arquivo temporário for 'CARDMAIN.tmp', este comando o remove do sistema de arquivos local. A limpeza é importante para manter a higiene do sistema de arquivos e evitar acúmulo de arquivos temporários. O script não implementa validação do código de retorno do comando 'rm', o que significa que falhas na remoção (por exemplo, arquivo não encontrado ou permissões insuficientes) não interromperão a execução. A subtarefa é executada após o envio FTP bem-sucedido, assumindo que o arquivo temporário não será mais necessário. Esta é uma operação de limpeza de baixa criticidade que não afeta o resultado final da compilação no mainframe.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/remote_compile.sh" class="badge">remote_compile.sh</a>
</div>
 

### Validação de Conectividade do Túnel FTP

Esta subtarefa verifica se o túnel FTP para o servidor Ensono está ativo e em execução no sistema antes de permitir qualquer operação de upload. O script processa a saída do comando 'ps f' e conta ocorrências da string '2121:' (porta do túnel FTP). A validação implementa a seguinte lógica: se o contador de processos for igual a 1, significa que apenas o comando grep está em execução (sem o processo real do túnel), indicando que o túnel não está ativo. Neste caso, o script exibe a mensagem 'FTP Tunnel to Ensono not running.' e encerra a execução com código de saída. Esta validação é crítica para garantir que o módulo mainframe possa ser transmitido com sucesso. Dependência: requer que o túnel FTP esteja previamente configurado e em execução na porta 2121 do localhost.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/upld_module.sh" class="badge">upld_module.sh</a>
</div>
 

### Extração do Nome do Módulo

Esta subtarefa extrai o nome do módulo a partir do caminho completo fornecido usando expressão regular (regex). O script utiliza o comando 'sed' com a expressão regular: 's/^(.+\/)(.+)(\.[a-z]{3,4})$/\2/g'. Esta expressão funciona da seguinte forma: ^(.+\/) captura tudo até a última barra (diretório pai); (.+) captura o nome do arquivo sem extensão; (\.[a-z]{3,4})$ captura a extensão com 3 a 4 caracteres alfabéticos. O resultado é que apenas o grupo 2 (\2) é retornado, contendo o nome do módulo sem caminho e sem extensão. Exemplo: se module_path for '/home/user/scripts/COBOL_PROG.cbl', o resultado será 'COBOL_PROG'. Este nome é posteriormente utilizado para construir o nome do membro PDS no mainframe. Validação: a expressão regular garante que apenas nomes de arquivo válidos sejam extraídos, rejeitando implicitamente caminhos malformados.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/upld_module.sh" class="badge">upld_module.sh</a>
</div>
 

### Upload do Módulo para PDS Mainframe

Esta subtarefa realiza o upload do módulo formatado para o Partitioned Data Set (PDS) do mainframe através do protocolo FTP. O script utiliza o comando 'tnftp localhost 2121' para conectar ao servidor FTP na porta 2121 (túnel local) e executa os seguintes comandos FTP em sequência: (1) 'pwd' - verifica o diretório de trabalho atual no servidor; (2) 'put $module_path "'AWS.M2.CARDDEMO.$module_type($module_name)'"' - envia o arquivo local para o PDS mainframe com o caminho construído dinamicamente. O caminho PDS segue a convenção: AWS.M2.CARDDEMO é o dataset base, $module_type é o tipo de módulo (por exemplo, 'COBOL', 'JCL', 'REXX'), e $module_name é o nome do membro extraído anteriormente. Exemplo: se module_type='COBOL' e module_name='PROG001', o arquivo será enviado para 'AWS.M2.CARDDEMO.COBOL(PROG001)'. O comando 'bye' encerra a sessão FTP. Regra de negócio: o upload deve ser feito para o dataset correto baseado no tipo de módulo para manter a organização do repositório mainframe. Dependência: requer conectividade FTP ativa através do túnel na porta 2121 e que o arquivo tenha sido previamente formatado com 80 caracteres por linha.
 

#### Referências
<div class="badges">
  <a href="/SCRIPT/upld_module.sh" class="badge">upld_module.sh</a>
</div>
 
 
 