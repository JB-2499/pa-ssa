 <p align="center">
  <img src="https://img.shields.io/badge/React-20232A?style=flat&logo=react&logoColor=61DAFB" />
  <img src="https://img.shields.io/badge/TypeScript-3178C6?style=flat&logo=typescript&logoColor=white" />
  <img src="https://img.shields.io/badge/Vite-646CFF?style=flat&logo=vite&logoColor=white" />
  <img src="https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=flat&logo=tailwindcss&logoColor=white" />
  <img src="https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white" />
</p>

# Passa

Plataforma de apoio aos estudantes que estão se preparando para o **Sistema Seriado de Avaliação (SSA)**, reunindo questões, simulados e acompanhamento de desempenho em um só lugar.
<br><br>

## 🛠️ Tutorial de instalação e execução
### 1. Baixar o projeto do GitHub

Clone o repositório e entre na pasta do projeto:

```bash
git clone -b development https://github.com/joaobcs/pa-ssa.git

cd pa-ssa
```

### 2. Instalar as dependências necessárias

Antes de executar o projeto, instale as seguintes ferramentas:

| Ferramenta | Versão necessária |
|---|---|
| Java | JDK 25 |
| Node.js | 22 ou superior compatível |
| NVM | Gerenciador de versões do Node.js |
| PostgreSQL | Banco de dados |
| Apache Maven | Gerenciador de dependências do backend |
| Git | Controle de versão |

**Java JDK 25**

Baixe e instale o [JDK 25](https://www.oracle.com/java/technologies/downloads/).

Verifique a instalação:

```bash
java -version
```

**NVM e Node.js**

Instale o NVM utilizando o script oficial:

```bash
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.41.0/install.sh | bash
```

Reabra o terminal ou carregue as configurações do shell. Em seguida, instale o Node.js:

```bash
nvm install 22
nvm use 22
```

Verifique as instalações:

```bash
node -v
npm -v
```

O frontend utiliza Vite 8, que requer Node.js 20.19+ ou 22.12+. 

**PostgreSQL**

Instale o PostgreSQL seguindo as instruções para seu sistema operacional:

[Documentação oficial de instalação do PostgreSQL](https://www.postgresql.org/download/).

**Apache Maven**

O projeto possui um arquivo `mvnw`, mas a configuração do Maven Wrapper não está presente no repositório atualmente. Portanto, instale o Maven no sistema.

Em distribuições Ubuntu/Debian:

```bash
sudo apt update
sudo apt install maven
```

Verifique:

```bash
mvn -v
```

Para outros sistemas operacionais, consulte o [guia oficial do Maven](https://maven.apache.org/install.html).

### 3. Configurar o banco de dados

Com o PostgreSQL instalado, crie o usuário e o banco de dados utilizados pela aplicação.

No Linux, abra o terminal do PostgreSQL:

```bash
sudo -u postgres psql
```

Execute os comandos:

```sql
CREATE USER passa WITH PASSWORD 'sua_senha';
CREATE DATABASE passa OWNER passa;
```

Depois, saia do terminal:

```sql
\q
```

### 4. Configurar as variáveis de ambiente (.env)

O backend utiliza um arquivo `.env` na raiz do projeto para armazenar as credenciais do banco de dados e a chave de autenticação JWT.

Crie o arquivo `.env` na raiz do repositório:

```env
DB_URL=jdbc:postgresql://localhost:5432/passa
DB_USERNAME=passa
DB_PASSWORD=sua_senha

JWT_SECRET=coloque_uma_chave_aleatoria_com_pelo_menos_32_caracteres

ADMIN_EMAIL=admin@exemplo.com
ADMIN_SENHA=uma_senha_forte
```

**Sobre as variáveis:**

- `DB_URL`: endereço de conexão com o PostgreSQL.
- `DB_USERNAME`: usuário do banco de dados.
- `DB_PASSWORD`: senha do usuário do banco.
- `JWT_SECRET`: chave utilizada na geração e validação dos tokens de autenticação. Deve possuir pelo menos 32 caracteres.
- `ADMIN_EMAIL` e `ADMIN_SENHA`: opcionais. Quando definidas, permitem criar ou promover um usuário administrador na inicialização do backend.

Não compartilhe o arquivo `.env` nem envie suas credenciais ao GitHub.

**Configuração do frontend**

O frontend possui um arquivo de exemplo em `frontend/.env.example`.

Copie-o para criar seu próprio arquivo de ambiente:

```bash
cp frontend/.env.example frontend/.env
```

O conteúdo deve ser:

```env
VITE_API_URL=http://localhost:8080
```

Essa variável define o endereço da API utilizada pelo frontend.

### 5. Instalar as dependências do frontend

Entre na pasta `frontend` e instale as dependências:

```bash
cd frontend

npm ci
```

O comando utiliza o `package-lock.json` para instalar as versões previstas pelo projeto.

### 6. Executar o projeto

A aplicação é dividida em duas partes: backend e frontend. Cada uma deve ser executada em um terminal separado.

**Backend**

Na raiz do projeto, execute:

```bash
mvn spring-boot:run
```

O servidor será iniciado em:

`http://localhost:8080`

**Frontend**

Abra outro terminal e entre na pasta do frontend:

```bash
cd pa-ssa/frontend

npm run dev
```

O Vite disponibilizará a aplicação em:

`http://localhost:5173`

Acesse esse endereço no navegador para utilizar o Passa.

> **Observação:** na primeira inicialização, o Hibernate cria ou atualiza a estrutura das tabelas do banco. Para carregar dados de questões, o repositório também disponibiliza o script `banco-ssa/importar-lote-01.sql`, que pode ser executado no PostgreSQL para importar um lote inicial de questões.
<br><br>

## ✨ Funcionalidades

### 📚 Banco de questões

- Questões de edições anteriores do SSA.
- Organização por ano, série, área de conhecimento, disciplina e tópico.
- Filtros para localizar questões respondidas, não respondidas, acertadas ou erradas.
- Resolução interativa com seleção de alternativas.
- Feedback imediato, indicando se a resposta está correta e apresentando o gabarito.

### 📝 Simulados personalizados

- Criação de simulados com seleção de ano, série, área de conhecimento e disciplina.
- Escolha entre quantidade padrão de questões ou quantidade personalizada.
- Seleção aleatória de questões conforme os filtros definidos.
- Configuração de tempo padrão do SSA (4 horas), tempo personalizado ou sem limite.
- Possibilidade de nomear e gerenciar simulados criados.

### 📋 Provas anteriores

- Acesso às provas anteriores cadastradas na plataforma.
- Identificação por ano, série, quantidade de questões e tempo disponível.
- Possibilidade de salvar provas para acessá-las posteriormente.
- Continuação de provas interrompidas.
- Consulta aos resultados de provas já realizadas.

### ⏱️ Execução e correção

- Resolução de simulados e provas em ambiente próprio.
- Cronômetro durante as tentativas com limite de tempo.
- Salvamento das respostas durante a execução.
- Finalização automática quando o tempo se esgota.
- Apresentação do resultado com quantidade de acertos, erros ou questões em branco.
- Consulta ao gabarito de cada questão após a conclusão.

### 📊 Acompanhamento de desempenho

- Painel com total de questões respondidas, acertos, erros e taxa de aproveitamento.
- Gráficos de desempenho por área de conhecimento.
- Análise de resultados por disciplina e tópico.
- Histórico de evolução semanal nas últimas oito semanas.
- Identificação de pontos fortes e conteúdos que precisam de maior atenção.
- Histórico de atividades recentes na página inicial.

### 👤 Conta e perfil

- Cadastro e autenticação de estudantes.
- Acesso protegido às funcionalidades da plataforma.
- Visualização e edição de dados pessoais, escola e série.
- Alteração de senha.
- Exclusão de conta e respectivos dados.

> **Em desenvolvimento:** a interface de recuperação de senha já existe, mas a integração com o servidor ainda não está disponível.
<br><br>

## 🗂️ Estrutura do projeto

O Passa está organizado em três partes principais: **frontend**, **backend** e **banco de dados**. Essa separação facilita a manutenção, o desenvolvimento e a evolução da aplicação.

```text
pa-ssa/
│
├── banco-ssa/                  # Scripts e arquivos relacionados ao banco de dados
│   ├── importar-lote-01.sql    # Script SQL de importação de questões
│   ├── lote-01.json            # Dados do primeiro lote de questões
│   └── questoes-para-revisao.json
│
├── frontend/                   # Aplicação web (React + TypeScript)
│   ├── public/                 # Arquivos estáticos, provas e imagens
│   │   ├── provas-upe/
│   │   ├── provas-upe-corrigidas/
│   │   └── provas-upe-lote-01/
│   │
│   ├── src/
│   │   ├── components/         # Componentes reutilizáveis da interface
│   │   ├── hooks/              # Hooks personalizados do React
│   │   ├── pages/              # Páginas da aplicação
│   │   │   └── simulados/      # Telas relacionadas aos simulados
│   │   ├── services/           # Comunicação com a API e serviços da aplicação
│   │   ├── types/              # Tipagens e interfaces TypeScript
│   │   ├── App.tsx             # Rotas e estrutura principal da aplicação
│   │   ├── main.tsx            # Ponto de entrada do frontend
│   │   └── utils.ts            # Funções utilitárias
│   │
│   ├── .env.example            # Exemplo de variáveis de ambiente
│   ├── package.json            # Dependências e scripts do frontend
│   └── vite.config.ts          # Configurações do Vite
│
├── src/                        # Backend (Java + Spring Boot)
│   ├── main/
│   │   ├── java/br/edu/upe/passa/
│   │   │   ├── controller/     # Controladores e endpoints da API
│   │   │   ├── entity/         # Entidades do banco de dados
│   │   │   │   ├── Enum/       # Enumerações
│   │   │   │   └── dto/        # Objetos de transferência de dados
│   │   │   ├── exception/      # Tratamento de exceções
│   │   │   ├── repository/     # Acesso e operações no banco de dados
│   │   │   ├── security/       # Autenticação, autorização e JWT
│   │   │   └── service/        # Regras de negócio da aplicação
│   │   │       └── impl/       # Implementações dos serviços
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/                   # Testes automatizados do backend
│
├── pom.xml                     # Dependências e configurações do Maven
├── mvnw                        # Script do Maven Wrapper (Linux/macOS)
├── mvnw.cmd                    # Script do Maven Wrapper (Windows)
├── testar-api.sh               # Script auxiliar para testes da API
├── .gitignore                  # Arquivos e pastas ignorados pelo Git
└── README.md                   # Documentação do projeto
```

<br><br>

## 👤 Equipe do projeto
A plataforma foi desenvolvida durante a realização de um projeto da disciplina de Programação para Web, no quarto período de Engenharia de Software (2026). O objetivo foi criar uma API Rest completamente funcional com o framework Spring Boot, com a implementação das camadas de excessão e segurança completas, alén da estrutura básica. A equipe responsável pelo projeto foi composta por:

* **[João Barreto](https://github.com/joaobcs)** -> scrum master
  
* **[Felipe Feliciano](https://github.com/felipefelicianolopes)** -> Idealizador e engenheiro de requisitos
  
* **[Elisson Rocha](https://github.com/elissonrochaa)** -> Discente responsável de Prog. Web e orientador geral
