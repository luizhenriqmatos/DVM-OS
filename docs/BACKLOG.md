# Backlog inicial proposto

No PROMPT 001, H01–H14 estavam em NV (implementação não verificada). No PROMPT 003, H01 passou a concluída por aceite de Luiz Henrique. As demais histórias passaram a propostas, sem implementação comprovada. H03 permanece como história agregadora. Seus três incrementos são novos e preservam os IDs anteriores.

**Estados.** Proposta aguarda autorização. Autorizada permite iniciar o escopo indicado. Em andamento identifica trabalho iniciado. Em revisão exige evidências para aceite. Concluída registra aceite. Bloqueada exige identificar o impedimento. Registrar a transição, a origem da decisão e as evidências a cada revisão.

## Entregas e correspondência

| Entrega | Histórias | Limite |
|---|---|---|
| Fundação documental | H01 e PROMPT 001–003 | Diagnóstico aceito e documentação consolidada. H02 prepara a matriz de acesso em etapa própria |
| Fundação do frontend | H03-FE, parte de H03 | Interface independente |
| Fundação do backend | H03-BE, parte de H03 | API independente |
| Persistência e migrações | H03-DB, parte de H03 | Integração da API com armazenamento |
| Autenticação e autorização | H04 | Aplicar a matriz de H02 |
| Primeiro subsistema operacional | H05 · DVM Assets | Cadastro e consulta de ativos. H06 acrescenta atendimento depois |

## Histórias

P0 identifica pré-requisitos, P1 o primeiro fluxo, P2 extensões e P3 evolução posterior. A ordem representa dependências técnicas sugeridas.

| Épico | História e finalidade | Prioridade | Depende de | Critérios de aceite | Estado |
|---|---|---|---|---|---|
| Base | H01 · Investigar a CORE-004 | P0 | Autorização de Luiz Henrique | Git local sem objetos, remoto vazio na H01 e histórico sem comprovação. Luiz Henrique aprovou a reconstrução controlada no PROMPT 003 | Concluída |
| Base | H02 · Como gestor, quero definir quem pode consultar e alterar ativos e chamados | P0 | H01 | Validar matriz por ação e escopo, classificação dos campos e casos de negação com os responsáveis | Proposta |
| Base | H03 · Como desenvolvedor, quero reproduzir as fundações técnicas | P0 | H01 | Concluir e registrar separadamente os três incrementos abaixo, com versões e comandos reproduzíveis | Proposta |
| Interface | H03-FE · Como usuário, quero navegar pela estrutura inicial | P0 | H01, autorização técnica | Demonstrar FE01–FE06 do plano de testes sem API ou banco, com lockfile e instruções verificadas | Concluída |
| API | H03-BE · Como desenvolvedor, quero validar a API isolada | P0 | H01, autorização técnica | Compilar, iniciar sem banco ou frontend e verificar resposta HTTP 200 com JSON de estado sem dados internos e 404 para rota desconhecida | Concluída |
| Dados | H03-DB · Como desenvolvedor, quero evoluir o esquema de forma reproduzível | P0 | H03-BE, autorização para banco isolado | Migrar base vazia, reaplicar sem mudanças e testar gravação, leitura e reversão transacional com dados fictícios | Em andamento |
| Acesso | H04 · Como usuário, quero acessar apenas recursos autorizados | P0 | H02, H03, provedor definido | Validar acesso permitido, sessão expirada e recusa de consulta e escrita fora do escopo, com auditoria | Proposta |
| Inventário | H05 · Como técnico, quero registrar e localizar um ativo (RF01) | P1 | H04 | Consultar o cadastro persistido, rejeitar ID duplicado e ocultar campos restritos | Proposta |
| Atendimento | H06 · Como solicitante e técnico, queremos acompanhar um chamado por ativo (RF02) | P1 | H05 | Abrir com ativo válido, rejeitar vínculo inválido e consultar histórico ordenado até o desfecho | Proposta |
| Manutenção | H07 · Como técnico, quero planejar e concluir uma intervenção (RF10) | P2 | H05, D01 e H06 para fluxo com chamado | Registrar previsão, execução e resultado por ativo. Aceitar ou rejeitar preventiva sem chamado conforme D01 e preservar histórico | Proposta |
| Infraestrutura | H08 · Como técnico, quero consultar dependências de rede (RF06) | P2 | H05 | Registrar vínculo permitido e rejeitar referência inexistente | Proposta |
| Infraestrutura | H09 · Como operador, quero localizar ativos autorizados (RF04) | P2 | H05, política geográfica | Exibir posições fictícias permitidas e omitir as restritas também na API | Proposta |
| Operação | H10 · Como operador, quero receber leituras de fonte autorizada (RF11, RF03) | P2 | H05, contrato da fonte | Reprocessar sem duplicar, exibir origem e instante e sinalizar leitura vencida conforme limite acordado | Proposta |
| Operação | H11 · Como operador, quero registrar e associar ocorrências ao atendimento (RF07) | P2 | H06, D02 e H10 para origem automática | Registrar origem, verificar a regra de cadastro manual conforme D02 e recuperar vínculo sem criar chamado automaticamente | Proposta |
| Conhecimento | H12 · Como técnico, quero localizar procedimentos revisados (RF08) | P2 | H04, fluxo de revisão | Localizar versão publicada e restringir acesso a rascunhos | Proposta |
| Gestão | H13 · Como gestor, quero consultar atendimentos por período (RF05) | P2 | H06 | Conciliar totais com dados de teste, respeitar escopo e mostrar filtros | Proposta |
| Gestão | H14 · Como gestor, quero avaliar recorrência por ativo (RF09) | P3 | H13, fórmula aprovada | Reproduzir cálculo com amostra conhecida e tratar período sem registros | Proposta |

## Sequência recomendada

No PROMPT 004-B, Luiz Henrique autorizou a H03-FE. A história passou de Proposta para Autorizada, Em andamento e Em revisão após 17 testes, build e verificação no Chromium. Próximo incremento técnico sugerido após o aceite de H03-FE é H03-BE. H02 pode ser avaliada separadamente antes de H04. H03-BE independe da interface. A conclusão de H03 exige os três incrementos. Validar H05 e H06 antes de priorizar extensões. Consultar o [plano de testes](TEST_PLAN.md) e as [decisões pendentes](../CONTEXTO.md).

## H03-FE · PROMPT 006 · Revisão técnica

O PROMPT 005 identificou seis pendências na base `f379456`. O PROMPT 006 tratou HFE-001 e HFE-004 (contraste de foco e pesquisa), HFE-002 e HFE-003 (foco ao redimensionar, iniciar e navegar), HFE-005 (proteção da raiz com o Boundary existente) e HFE-006 (relógio sincronizado ao minuto). Os critérios FE04 e FE06 foram reavaliados no [plano de testes](TEST_PLAN.md). Catálogo, rotas e lógica da pesquisa permanecem iguais.

## H03-FE · PROMPT 007 · Concluída

Luiz Henrique aceitou a fundação do frontend (`f379456`) e as correções da homologação (`f3bfcfe`). O aceite cobre FE01–FE06 no escopo validado. Os 11 subsistemas continuam provisórios, sem funções operacionais, autenticação, backend ou banco. A avaliação de acessibilidade permanece parcial, com verificações adicionais previstas no [plano de testes](TEST_PLAN.md). Naquele aceite, H03-BE e H03-DB permaneciam pendentes.

## H03-BE · PROMPT 008 · Implementação

Luiz Henrique autorizou a fundação do backend. A entrega inclui servidor HTTP local independente, saúde agregada, erros HTTP padronizados e verificação de builds repetíveis. Os critérios BE01–BE06 têm evidência no [plano de testes](TEST_PLAN.md). H03-DB depende de autorização separada. Nenhuma funcionalidade operacional foi iniciada.

## H03-BE · PROMPT 010 · Concluída

Luiz Henrique aprovou tecnicamente a implementação `b365f98` após a homologação do PROMPT 009. A [regressão final](TEST_PLAN.md) preservou os oito casos originais e acrescentou cinco. O aceite cobre o desenvolvimento local isolado. Naquele aceite, H03-DB ainda dependia de autorização.

| Observação | Estado e encaminhamento |
|---|---|
| HBE-001 | Resolvida. Os novos casos cobrem 405 e Allow, negociação 406, Accept inválido, beans e metrics. |
| HBE-002 | Pendente. Preparar ambiente persistente para JDK, cache e configuração local do Maven. |
| HBE-003 | Pendente. Definir política de logs para evitar dados operacionais nos caminhos registrados. |
| HBE-004 | Pendente. Revisar o carregamento dinâmico do agente Mockito antes de atualizar o JDK. |
| HBE-005 | Pendente. Tornar a comparação de builds multiplataforma e independente do nome fixo do JAR. |
| HBE-006 | Documentada e coberta. O cliente deve tratar 406 mesmo quando o corpo estiver vazio. |

## Persistência · aceite do PROMPT 018

Luiz Henrique concedeu aceite técnico para desenvolvimento local. H03-DB continua em desenvolvimento. O aceite não abrange produção.

| Incremento | Estado | Entrega e referência |
|---|---|---|
| H03-DB-01 | Concluída | Preparação e diagnóstico PostgreSQL, PROMPT 012, sem commit próprio |
| H03-DB-02 | Concluída | Compose, segredo local, autenticação e persistência após reinício, `5533578` |
| H03-DB-03 | Concluída | JDBC, contas restritas e perfis nodb e local, `c4e5df7` |
| H03-DB-04 | Concluída | Flyway, V001, histórico protegido e testes de falha, `cedd1fc` |

Consultar as [evidências de regressão](TEST_PLAN.md). Retenção entre ambientes, restauração e testes de transações de negócio continuam pendentes. H03-DB-05 propõe testes com Testcontainers e depende de autorização.

### Achados abertos dos PROMPTs 015 e 017

| ID | Severidade | Pendência |
|---|---|---|
| HDB-AUD-001 | Média | Revisar acesso herdado a postgres e template1. |
| HDB-AUD-002 | Média | Revisar autenticação trust interna ao contêiner. |
| HDB-AUD-003 | Baixa | Rever a margem de tempo do DB09. |
| HDB-AUD-004 | Baixa | Ampliar a cobertura de configurações inválidas. |
| HDB-AUD-005 | Baixa | Melhorar o diagnóstico JDBC sem expor credenciais. |
| **HDB-AUD-006** | Média | **O auxiliar Docker não tem timeout global.** Limitar a espera pelos subprocessos. |
| **HDB-AUD-007** | Média | **V001 exige dvm_os_dev e dvm_migrator.** Planejar a portabilidade mantendo o script aplicado intacto. |
| HDB-AUD-008 | Baixa | Reavaliar as responsabilidades de LocalDatabase antes de JPA. |
| HDB-AUD-009 | Baixa | Alinhar as permissões de CONNECT entre bancos descartáveis e desenvolvimento. |
| HDB-AUD-010 | Baixa | Separar os cenários de primeira execução, repetição, checksum e DDL no DB03. |

### H03-DB-05 · em desenvolvimento

- 05.1 aprovada. Prova Testcontainers com Docker rootless e portas locais.
- 05.2 implementada, aguardando aceite. [Evidências](TEST_PLAN.md) de provisionamento e limites de espera para HDB-AUD-006 e HDB-AUD-009. Manter os achados rastreados até homologação.
- 05.3 proposta. Isolar DB02, DB07 e DB04 e separar a execução Maven das integrações. A homologação completa permanece pendente.
