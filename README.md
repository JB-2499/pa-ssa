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
<br><br>

> **Observação:** na primeira inicialização, o Hibernate cria ou atualiza a estrutura das tabelas do banco. Para carregar dados de questões, o repositório também disponibiliza o script `banco-ssa/importar-lote-01.sql`, que pode ser executado no PostgreSQL para importar um lote inicial de questões.
