# Plano de testes proposto

## Estratégia

Validar primeiro as regras isoladas, depois os contratos entre componentes e, por fim, o fluxo completo de atendimento. Usar dados sintéticos determinísticos, usuários de teste com escopos distintos e relógio controlado para leituras e períodos. A [matriz do frontend](ARCHITECTURE.md) foi validada na H03-FE. Este plano não autoriza instalação, criação de banco ou execução de serviços.

## Aceite independente de H03-FE

Executar sem API ou banco após autorização. Registrar versão do Node, lockfile, comandos, resultados e evidências de navegador.

| ID | Procedimento | Resultado obrigatório |
|---|---|---|
| FE01 | Reproduzir a instalação pelo lockfile e iniciar o servidor local | A página inicial renderiza cabeçalho, navegação e conteúdo sem falhas nem chamadas à API |
| FE02 | Navegar entre duas rotas provisórias, voltar, avançar e recarregar uma URL interna | URL, conteúdo e indicação de página ativa permanecem coerentes |
| FE03 | Acessar caminho desconhecido | Exibir página não encontrada com retorno funcional ao início |
| FE04 | Conferir em navegador a 360 e 1280 px e operar o menu por teclado | Sem sobreposição ou rolagem horizontal. Menu lateral acessível, foco visível, Escape fecha o menu móvel e devolve foco ao controle |
| FE05 | Verificar TypeScript estrito, ESLint e build de produção separadamente | Todos concluem sem erros. A versão compilada abre com estilos Tailwind e navegação funcional |
| FE06 | Executar em modo não interativo testes de renderização, navegação, rota inválida e menu | Todos os cenários automatizados passam. Complementar com inspeção em navegador para dimensões e foco |

A contagem histórica de 19 testes não define a meta. Uma simulação de DOM não comprova o layout em navegador.

## Cenários mínimos por história

| Nível | Cobertura | Ação e resultado esperado |
|---|---|---|
| Documental | H01–H02 | Confrontar cada afirmação histórica com sua fonte, marcar lacunas e revisar decisões e matriz com os responsáveis |
| Unitário | H05–H07 | Exercitar transições previstas e inválidas, conferindo que uma recusa preserva o estado anterior |
| API | H03-BE | Iniciar sem persistência, conferir 200 e esquema JSON de estado, ausência de detalhes internos e 404 para rota desconhecida |
| Persistência | H03-DB | Gravar e ler registro fictício, provocar reversão de transação e confirmar ausência de gravação parcial |
| Integração | H03-DB, H05–H08 | Em PostgreSQL descartável autorizado, aplicar Flyway do zero e da revisão anterior quando houver, repetir sem alterações e validar unicidade sob gravações simultâneas |
| Integração | H06 | Simular falha ao gravar histórico e confirmar que nenhum chamado parcial permanece |
| API | H04–H06 | Criar e consultar ativo e chamado, validar formato e códigos acordados, rejeitar entrada inválida e duplicidade sem gravação adicional |
| Interface | H05–H07 | Em tela estreita e ampla, navegar por teclado, localizar ativo, abrir chamado, concluir e recarregar. Conferir histórico, foco, estado vazio e mensagem de erro |
| Segurança | H04–H09, H12–H14 | Em ambiente de teste autorizado, verificar a matriz com identidades sintéticas. Confirmar recusa sem sessão, fora de escopo e após expiração, ausência de campos restritos e auditoria sem segredos |
| Integração | H10–H11 | Repetir uma leitura, entregar outra atrasada e verificar deduplicação, indicação de atraso e vínculo correto da ocorrência |
| Interface e API | H08–H09, H12 | Conferir vínculo de rede, mapa filtrado e visibilidade de rascunho segundo o perfil |
| Regras | H07, H11 | Após D01 e D02, testar preventiva sem chamado e evento manual sem monitoramento. Conferir aceite ou recusa conforme a decisão e ausência de gravação em caso de recusa |
| Relatórios | H13–H14 | Comparar totais e recorrência com cálculo independente, incluindo limites do período, dados fora do escopo e intervalo vazio |

## Critérios mínimos de aprovação

1. Relacionar cada critério da [história](BACKLOG.md) a uma evidência. Para H01 e H02, exigir revisão registrada. Para software, exigir build, análise de tipos quando aplicável e execução dos testes pertinentes.
2. Todos os cenários obrigatórios devem passar. Zero testes, cenários obrigatórios ignorados e falhas sem diagnóstico impedem aprovação. Registrar verificações opcionais separadamente.
3. Para alterações persistentes, verificar migração, integridade e recuperação. Para mudanças de acesso, comprovar decisões de permissão e recusa no servidor. Bloquear entrega com exposição de dados ou perda de histórico.
4. Registrar revisão, ambiente, comandos, quantidades aprovadas, falhas, casos ignorados e não executados, além de evidências sanitizadas. Repetir casos afetados após correções.

## Histórico do PROMPT 003

Sem suíte disponível na inspeção. Os 19 testes citados na CORE-004 permanecem sem comprovação. A H01 foi aceita por Luiz Henrique. Nesta etapa, conferir links, IDs, dependências, arquivos preparados, ausência de segredos e dados operacionais e estado Git. Nenhum teste de aplicação foi executado.

## Evidências do PROMPT 004-B

Em `frontend/`, com Node 24.22.3 e npm 11.19.1, executar os [comandos do README](../README.md).

- FE01 · `npm ci --cache /tmp/dvm-cache` reinstalou 191 pacotes. Vite iniciou a central sem backend.
- FE02 e FE03 · A suíte verificou os 11 destinos, indicação de rota ativa e retorno da rota inválida. No Chromium, abrir Assets, recarregar, voltar e avançar preservou a navegação. A versão compilada também retornou da página 404.
- FE04 · Em Chromium a 360 × 800 e 1280 × 800, a central não apresentou rolagem horizontal. Em tela pequena, Enter abriu o menu e Escape devolveu o foco ao botão. Em tela larga, o menu recolheu e reabriu. Repetir em desenvolvimento e no preview. Não houve requisições externas observadas nesse fluxo.
- FE05 · `npm run typecheck`, `npm run lint` e `npm run build` terminaram com sucesso. A versão compilada abriu com estilos no preview.
- FE06 · `npm test` executou 17 testes com Vitest e Testing Library, todos aprovados. Inclui busca, estado vazio e erro recuperável. O jsdom simula os métodos de diálogo. A verificação complementar com Playwright e Chromium do ambiente foi realizada separadamente, fora da suíte npm.

## Regressão da homologação · PROMPT 006

Em `frontend/`, executar `npm run typecheck`, `npm run lint`, `npm test` e `npm run build`. Todos passaram. Foram preservados os 17 testes e adicionados quatro, totalizando 21 aprovados. Os novos casos cobrem foco inicial e troca de rota, limpeza da busca, falha na estrutura principal e sincronização e limpeza do temporizador na virada do minuto.

Para reproduzir a verificação complementar, servir o build com `npm run preview -- --port 4173 --strictPort`. Com Python, Playwright e Chromium do ambiente Linux disponíveis, executar em outro terminal em `frontend/` o comando `python3 src/test/browser_focus.py`. Um argumento opcional indica uma pasta existente para as capturas. O script é separado do Vitest porque depende de diálogo, layout, foco e estilos reais do navegador.

| Achado | Evidência na revisão |
|---|---|
| HFE-001 | Contorno de 3 px com contraste de 6,76:1 no branco, 6,29:1 no fundo principal junto aos cartões e 11,41:1 no menu escuro |
| HFE-002 | Com diálogo aberto, ao passar de 360 ou 768 para 1440 px o botão visível de desktop recebe o foco |
| HFE-003 | Primeiro Tab alcança o salto, Enter foca o conteúdo, mudança de rota foca main e Escape restaura o acionador móvel |
| HFE-004 | Borda da busca com 3,42:1 sobre o fundo e 3,68:1 sobre branco. Foco com 6,29:1 e placeholder com 6,39:1 |
| HFE-005 | Falha simulada em Shell exibe recuperação na raiz sem expor a exceção |
| HFE-006 | Relógio avança na virada do minuto e não deixa temporizador após desmontagem |

Chromium 156 passou em 1440 × 900, 768 × 1024 e 360 × 800 com início, pesquisa, Assets e retorno da página 404 sem rolagem horizontal nos estados capturados. Os contrastes usam cores computadas e luminância relativa. A validação não abrange outros navegadores, leitores de tela, zoom ou auditoria integral da WCAG 2.2 AA.

## Aceite da H03-FE · PROMPT 007

Luiz Henrique aprovou a entrega corrigida em `f3bfcfe`. Em `frontend/`, a revalidação usou o cache temporário `/tmp/dvm-cache` porque o cache padrão não permitia gravação no ambiente. O comando `npm ci` instalou 191 pacotes. Passaram `npm run typecheck`, `npm run lint`, `npm test` (21 de 21 testes em dois arquivos) e `npm run build`.

O comando `python3 src/test/browser_focus.py` passou no Chromium 156 com o build recompilado em 1440 × 900, 768 × 1024 e 360 × 800. A regressão cobriu foco, contraste, menu, redimensionamento, pesquisa, navegação para Assets e retorno da página 404.

O aceite não certifica conformidade integral com WCAG 2.2 AA. Permanecem pendentes leitores de tela, Firefox e Safari, zoom de 200%, refluxo a 320 px, alto contraste e auditoria completa de acessibilidade.

## H03-BE · PROMPT 008

Em `backend/`, execute `./mvnw clean verify` para a suíte JUnit em `src/test/java/example/dvm/DvmApplicationTests.java`. Execute `./verify-build.sh` em Linux com JDK 21 e sha256sum para incluir BE05. O script executa a suíte duas vezes, na segunda com Maven offline, e falha se os hashes divergirem. A distribuição Maven e as dependências precisam estar em cache para a segunda passagem.

| Critério | Evidência |
|---|---|
| BE01 | Contexto ativo e servidor em porta aleatória no loopback |
| BE02 | GET /actuator/health retornou 200 |
| BE03 | Tipo JSON e corpo contendo somente status UP |
| BE04 | Inicialização sem DataSource, sem banco e sem frontend como dependência |
| BE05 | Dois builds limpos do mesmo código e ambiente geraram SHA-256 idêntico, com timestamp fixado no POM |
| BE06 | Quatro respostas 404 em /ausente, /actuator, /actuator/env e /actuator/configprops, com application/problem+json e somente status e título, mesmo solicitando trace e message |

Os dois ciclos passaram com oito casos cada, zero falhas, erros ou omissões. O JAR executado com Java 21 respondeu em 127.0.0.1:8080 com 200 na saúde e 404 em /ausente e /actuator/env. O teste de repetibilidade cobre o mesmo ambiente Linux. Não foram validados Windows, infraestrutura de produção ou falhas de serviços externos.

Na instância de homologação, o sistema fornecia apenas o runtime Java. O JDK foi extraído localmente de um pacote Debian verificado. O Maven precisou do proxy do ambiente e de diretórios graváveis. Para repetir nesta instância enquanto os arquivos temporários existirem, use as variáveis abaixo antes dos comandos. Em outra máquina, configure seu próprio JDK e, se necessário, o proxy autorizado do Maven.

```sh
export JAVA_HOME=/tmp/dvm8/jdk
export MAVEN_USER_HOME=/tmp/dvm8/m2
export MAVEN_OPTS=-Dmaven.repo.local=/tmp/dvm8/repository
export MAVEN_ARGS="-s /tmp/dvm8/settings.xml -B -ntp"
```

## H03-BE · Aceite e regressão do PROMPT 010

Na homologação do PROMPT 009, o JAR iniciou sem banco e escutou em 127.0.0.1:8080. A saúde retornou 200 com apenas o estado UP. A regressão automatizada após o aceite técnico de Luiz Henrique repetiu a inicialização em porta aleatória sem DataSource e ampliou BE06.

| Novo caso | Contrato verificado |
|---|---|
| POST /actuator/health | 405, Allow igual a GET e Problem Details |
| GET /actuator/health com Accept text/plain | 406 com Problem Details |
| GET /actuator/health com Accept invalido | 406. Na homologação, a negociação impediu a serialização. Aceitar corpo vazio ou validar Problem Details quando houver corpo. |
| GET /actuator/beans | 404 com Problem Details |
| GET /actuator/metrics | 404 com Problem Details |

Os corpos de erro verificados usam `application/problem+json` e apenas status e título. Em Linux com JDK 21, `./mvnw clean verify` e os dois builds limpos de `./verify-build.sh` passaram. Cada ciclo executou os mesmos 13 casos (8 anteriores e 5 novos), sem falhas, erros ou omissões. O segundo build do script usou Maven offline. Ambos os JARs tiveram SHA-256 `48a76bf9c5748f1e9398803d98534a4726fe36837d1ff161154cf5a803634602`.

O resultado vale para o ambiente testado. Não comprova execução no Windows, reprodutibilidade entre plataformas ou segurança em produção. Ver HBE-001 a HBE-006 no [backlog](BACKLOG.md).

## H03-DB-02 · Evidência local do PROMPT 013

Docker rootless 29.9.2 e Compose v2.40.3 em Linux amd64. Após verificar exclusões com `git check-ignore -v` e `git add -n .`, geramos 32 bytes aleatórios em hexadecimal. Diretório 700, arquivo 600. Validamos `docker compose config -q` e a configuração resolvida antes de `docker compose up -d --pull never postgres`.

- `docker compose ps`, `docker inspect`, `docker network inspect dvm_data` e `ss -lnt` confirmaram saúde, montagem do segredo somente leitura, ausência de modo privilegiado e de capacidades adicionadas, um único contêiner na rede e publicação apenas em 127.0.0.1:5432.
- No host, Python com libpq e `require_auth=scram-sha-256` confirmou recusa sem senha e sucesso com a senha lida do arquivo antes e depois do reinício. PostgreSQL 17.12, banco dvm_os_dev e único login dvm_provisioner. O teste cobre TCP publicado, sem avaliar autenticação por socket interno.
- Em base nova, executamos os comandos abaixo em autocommit. A tabela comum descartável permite verificar dados entre sessões. Repetir apenas em base de teste autorizada, parando em qualquer erro e removendo apenas a tabela criada na execução.

```sql
CREATE TABLE public.h03_probe_013 (id integer PRIMARY KEY);
INSERT INTO public.h03_probe_013 VALUES (13);
SELECT id FROM public.h03_probe_013;
-- No host, docker compose restart postgres
-- Depois, docker compose up -d --wait --wait-timeout 60 --pull never postgres
-- Reconectar por TCP
SELECT id FROM public.h03_probe_013;
DROP TABLE public.h03_probe_013;
SELECT current_database(), to_regclass('public.h03_probe_013') IS NULL, count(*) FROM pg_stat_user_tables;
```

Ambas as leituras retornaram 13. A consulta final retornou dvm_os_dev, verdadeiro e zero tabelas de usuário. Volume preservado. O teste cobre reinício no mesmo daemon. Não cobre substituição do workspace, backup, restauração ou integração Spring.

## H03-DB-03 · PROMPT 014

Com JDK 21.0.13, Maven 3.9.11 via Wrapper e PostgreSQL 17.12, executar o [bloco JDBC](../README.md) com DVM_TEST_POSTGRES=true. O comando `./mvnw clean verify` aprovou os 13 testes HTTP anteriores e os quatro casos de DatabaseTests, sem falhas, erros ou omissões.

| Caso | Evidência |
|---|---|
| DB02 | Spring local abriu conexão real como dvm_app em dvm_os_dev e SELECT 1 retornou 1 |
| DB07 | Catálogo confirmou CONNECT, USAGE, ausência de administração, associação a papéis, CREATE, TEMP e propriedade de relações |
| DB08 | Contexto padrão nodb sem DataSource |
| DB09 | Porta efêmera de loopback sem resposta PostgreSQL e credencial sintética provocaram falha de inicialização esperada dentro de 15 s. Contêiner preservado |

Em execução separada sem variáveis JDBC, `./mvnw -o test` aprovou 15 e ignorou DB02 e DB07. O modo offline refere-se ao Maven. O PostgreSQL permaneceu ativo. O JAR local na porta 18014 retornou apenas `{"status":"UP"}` em /actuator/health e 404 em /actuator/env, /actuator/configprops, /actuator/beans e /actuator/health/db. Consulta administrativa confirmou CREATE em dvm apenas para o migrador entre os dois novos logins, nenhum CREATE em public e zero tabelas de usuário. Não foram executadas migrações nem testes de DDL.

## H03-DB-04 · PROMPT 016

Executar o [bloco completo do README](../README.md) com DVM_TEST_POSTGRES=true e as duas identidades. A integração requer Docker CLI, imagem PostgreSQL 17.12 do Compose em cache e portas efêmeras locais. O auxiliar DisposablePostgres inicia duas instâncias sucessivas com tmpfs, credenciais aleatórias e remoção automática ao parar. Se a execução for interrompida externamente, conferir se sobraram contêineres. Não reutilizar o volume compartilhado para falhas.

Resultado de `./mvnw clean verify` com Java 21.0.13 e Maven 3.9.11 em 40,109 s. Passaram 13 testes de aplicação/HTTP, 4 de JDBC e 4 de Flyway. Zero falhas, erros ou omissões. Não há suíte unitária pura separada.

| Teste Flyway | Evidência |
|---|---|
| nodbHasNoMigrationInfrastructure | Contexto sem DataSource nem Flyway |
| db03FirstRunAndRepeat | Base descartável vazia recebeu V001 pelo migrador. Segunda execução aplicou zero. Cópia divergente detectada como CHECKSUM_MISMATCH. DDL da aplicação recusado com SQLSTATE 42501 |
| db04ValidatesChecksumsAndProtectsHistory | Validação real sem pendências. Aplicação sem CREATE em dvm ou privilégios de tabela no histórico do migrador |
| invalidMigrationStopsLocalStartup | Migração Java exclusiva do teste isolado chamou função inexistente. SQLSTATE 42883, rollback e inicialização cancelada |

No banco compartilhado, uma linha bem-sucedida para V001, checksum `-1716768693`, instalada por dvm_migrator. Única tabela de usuário, dvm.flyway_schema_history. O JAR em local confirmou histórico atualizado. Nos dois perfis, /actuator/health retornou HTTP 200 apenas com status UP. Os caminhos de Actuator health/db, env, beans, configprops e flyway retornaram 404. Não houve teste de restauração ou concessão de DML operacional.

## PROMPT 018 · regressão de encerramento

Luiz Henrique aceitou H03-DB-01, H03-DB-02, H03-DB-03 e H03-DB-04 como concluídas para desenvolvimento local. H03-DB continua em desenvolvimento, sem homologação de produção. Os [dez achados de auditoria](BACKLOG.md) seguem abertos.

- Backend com integração habilitada e Maven offline. `./mvnw clean verify` concluiu em 37,134 s com BUILD SUCCESS. Passaram 13 testes HTTP/aplicação, 4 JDBC e 4 Flyway, totalizando 21 sem falhas, erros ou omissões. A exceção autorizada para criação de bancos e ajustes de permissões se limitou às duas instâncias descartáveis da suíte.
- Frontend em cópia temporária com dependências existentes. Passaram `npm run typecheck`, `npm run lint`, os 21 testes de `npm test` e `npm run build`. O script `python3 src/test/browser_focus.py` passou em Chromium 156 nas larguras 1440, 768 e 360 px, usando o preview local com HTML idêntico ao build.

## H03-DB-05.1 e 05.2 · validação local parcial

Em backend, executar `./verify-isolation.sh` com JDK 21, Maven Wrapper, GNU timeout e Docker local confiável. O script descarta as variáveis da aplicação e do migrador e seleciona somente quatro testes isolados. Não habilitar DVM_TEST_POSTGRES globalmente. DB02, DB07 e DB04 ainda usam a configuração compartilhada quando habilitados.

- A prova 05.1 confirmou Testcontainers 2.0.5 e Ryuk 0.14.0 sem modo privilegiado no Docker rootless. O modificador SPI LoopbackPorts restringe as portas dinâmicas de todos os contêineres de teste. Ryuk tem acesso sensível ao socket. Usar executor confiável. A prova explícita fica fora da seleção padrão do Surefire.
- A 05.2 preserva a interface de DisposablePostgres e substitui os subprocessos por Testcontainers. Cada instância recebe PostgreSQL 17.12 pelo digest do Compose, tmpfs, porta dinâmica de loopback diferente de 5432 e senhas aleatórias. Provisionamento transacional com SCRAM. CONNECT e TEMP revogados de PUBLIC no banco alvo, CONNECT explícito para ambos os papéis. Apenas o migrador recebe CREATE em dvm. Nos descartáveis também revogamos CONNECT público em postgres e template1. Essa proteção adicional não se aplica ao cluster compartilhado.
- Limites de espera de 90 s para início e 30 s por provisionamento, verificação de permissões e parada. JDBC de provisionamento usa 3 s para conexão e 5 s para leitura. O script limita a consulta ao daemon a 15 s e o Maven a 510 s com tolerância de 10 s. Cancelar uma tarefa Java não garante que uma operação remota já tenha cessado. Esses limites externos exigem o script.
- Resultado com cache offline em Linux, 4/4 em 40,159 s, zero falhas, erros ou omissões. Verificados autenticação positiva e negativa, identidade, permissões, bloqueio de DDL, proteção do histórico, V001, repetição, divergência de checksum, falha de migração e interrupção de espera bloqueada. Socket inexistente simulado retornou código 1 antes do Maven. Em execução separada interrompemos apenas o grupo de processos de teste com SIGKILL. PostgreSQL descartável e Ryuk desapareceram em cerca de 11 s. Inventário final sem recursos adicionais.
- Regressão rápida com `./mvnw -o test` em 15,620 s, 16 aprovados e 5 ignorados. Dois dos cinco foram executados na validação isolada. Os três restantes aguardam migração na 05.3. Persistem os avisos do agente Mockito. A suíte completa, travamento real do daemon, CI e Windows não foram validados. PostgreSQL compartilhado permaneceu parado.
