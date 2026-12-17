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
