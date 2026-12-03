# Correção parcial PA-SSA

Copie as pastas deste pacote para a raiz do projeto existente. Não substitua o projeto inteiro. Não há credenciais nem node_modules neste pacote.

1. Faça backup: `pg_dump -h localhost -U passa -d passa -Fc -f backup-passa.dump`.
2. Pare o backend durante a limpeza. Execute `psql -h localhost -U passa -d passa -v ON_ERROR_STOP=1 -f banco-ssa/limpar-carga-antiga.sql`. A transação exige correspondência exata das 470 questões e 10 provas e bloqueia exclusão se houver histórico associado. Não usa CASCADE. Áreas, disciplinas e tópicos permanecem, pois podem ser compartilhados.
3. O JSON de revisão contém as 470 questões da carga anterior, não todas as questões existentes nos cadernos. Em 258 foi possível separar automaticamente blocos textuais de alternativas na página; 59 imagens candidatas foram extraídas de figuras incorporadas. Não são revisão humana concluída. Confira cada registro contra os PDFs originais. Complete textos-base, fórmulas, alternativas gráficas, disciplina e gabarito. `null` significa ausência ou informação não extraída; confirme se realmente não existe imagem. Marque `revisada: true` e limpe `pendencias` só após conferência. O modelo atual não permite imagens individuais de alternativas; essas questões exigem extensão do DTO/entidade/frontend ou transcrição fiel quando possível. Não invente dados.
4. `python3 banco-ssa/gerar-importacao.py` bloqueia qualquer registro não revisado e gera o SQL somente após validação. Execute o SQL gerado com psql. O limite de 500 caracteres por alternativa é o do backend atual. O tópico ainda é 'Provas anteriores' no modelo SQL; classificação detalhada de tópicos não foi concluída.
5. O LoginPage.tsx remove a opção visitante. ProtectedRoute e SecurityConfig já exigem autenticação para conteúdo da API. Arquivos estáticos em public continuam acessíveis diretamente; não há alteração nessa política.

A execução contra o PostgreSQL do usuário e o build do frontend não foram realizados. Os PDFs originais permanecem no projeto existente.
