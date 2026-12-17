# DVM OS

Plataforma em planejamento para apoiar a Diretoria de Videomonitoramento da Bahia na gestão de equipamentos, atendimento técnico e planejamento operacional. O primeiro fluxo proposto liga a identificação de um equipamento ao histórico de atendimento e manutenção.

## Estado atual

**Decisão aprovada no PROMPT 003.** Luiz Henrique aprovou a investigação H01 e a reconstrução controlada da fundação técnica. Esta entrega abrange documentação e seu primeiro versionamento local. A implementação depende de autorização por etapa.

Na H01, o GitHub confirmou a existência de `luizhenriqmatos/DVM-OS` com `main` configurada como padrão, sem branches, commits ou conteúdo disponíveis. A consulta a `core-001` retornou 404. A cópia local em `work` tinha zero objetos Git. A CORE-004 pode existir fora dos locais investigados. Se surgir uma cópia, conferir a origem antes de decidir sobre reaproveitamento.

**Histórico sem confirmação.** O relato CORE-004 mencionava React 19, TypeScript estrito, Vite 8, Tailwind CSS 4, React Router, ESLint 9, layout responsivo com navegação lateral, páginas provisórias e 19 testes aprovados. Segundo o mesmo relato, backend, banco e autenticação ainda não existiam. Não foi possível conferir código, versões ou resultados. A ausência de referências visíveis não esclarece o destino dessa implementação.

## Estrutura e tecnologias propostas

- Interface web em React, TypeScript, Vite, Tailwind CSS e React Router.
- API em Java e Spring Boot, organizada como monólito modular, com Spring Data JPA e possível uso de Spring Security.
- PostgreSQL com migrações Flyway. Git para versionamento e Docker com Docker Compose para reprodução local, sujeitos à validação de compatibilidade.

## Como começar

1. Leia [CONTEXTO.md](CONTEXTO.md) para revisar usuários, requisitos e os 11 subsistemas candidatos.
2. Consulte [AGENTS.md](AGENTS.md) antes de qualquer intervenção.
3. Consulte a [matriz técnica proposta](docs/ARCHITECTURE.md) para a H03-FE. Ainda não há aplicação, dependências instaladas pelo projeto ou comandos de execução validados.
4. Revise o [backlog](docs/BACKLOG.md) e o [plano de testes](docs/TEST_PLAN.md) com Luiz Henrique. A próxima fase exige autorização expressa.

Use somente exemplos fictícios. Não inclua informações operacionais nos documentos, testes ou registros de execução.
