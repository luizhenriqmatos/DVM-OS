# Trabalho no DVM OS

## Mandato e aprovação

O agente deve conferir evidências, manter a documentação coerente e planejar entregas pequenas. Trabalhe por história ou incremento autorizado. Identifique o objetivo, as dependências, os critérios de aceite e as exclusões antes de começar. A passagem de fase depende de autorização expressa de Luiz Henrique. Não interprete silêncio, prioridade no backlog ou tecnologia sugerida como autorização.

1. Comece pela leitura do pedido, das instruções locais, do estado Git e dos arquivos pertinentes. Preserve o trabalho existente. Use o checkout disponível no ambiente isolado. Só crie worktree por pedido explícito.
2. Antes de alterar arquivos existentes, apresente impacto, arquivos afetados, riscos e forma de validação. Quando faltar autorização, indique a decisão necessária e aguarde. Registre o escopo aprovado.
3. O PROMPT 003 autoriza consolidar seis documentos e fazer um único commit local documental após conferir o estado Git, revisar arquivos e conteúdo, verificar segredos e dados operacionais e apresentar o resumo. Essa autorização se encerra com a entrega. Instalação, implementação, banco, operações administrativas, novas branches, publicação e infraestrutura exigem escopo próprio. Não substitua componentes encontrados com base na proposta tecnológica.
4. Em fases autorizadas, respeite os padrões encontrados, mantenha regras de negócio no módulo responsável e prefira mudanças pequenas e reversíveis. Submeta mudanças de escopo, contratos, acesso ou dados à aprovação antes da execução.
5. Ao concluir cada incremento, compare resultados com os critérios, registre limitações e atualize o estado da história com evidência. Diferencie aprovação do plano e aceite da entrega. Encerre a etapa sem iniciar automaticamente a seguinte.

## Evidência e segurança

- Use dados fictícios. Não exponha segredos, endereços de infraestrutura, coordenadas reais, informações pessoais ou detalhes operacionais em código, documentos, logs ou capturas.
- Preserve controles de acesso e verificações de integridade. Se encontrar material sensível, interrompa a ação afetada e comunique o risco sem reproduzir o conteúdo.
- Vincule cada mudança à história e aos critérios de aceite. Atualize contexto, arquitetura, backlog e plano de testes quando houver impacto. Separe fatos observados, histórico relatado, propostas e pendências.
- Para documentação, confira arquivos, links, referências e estado Git. Para código futuro, siga [o plano de testes](docs/TEST_PLAN.md), inclua regressão para defeitos e execute os testes relevantes dentro do escopo autorizado.
- Informe comandos, resultados, falhas e verificações não executadas. Não declare sucesso com zero testes. Finalize com pendências e próximo passo sujeito à aprovação.
