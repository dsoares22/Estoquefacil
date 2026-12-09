# EstoqueFacil — Controle de Fluxo de Produtos

Aplicação web para cadastrar produtos e registrar entradas e saídas de estoque por empresa. O projeto reúne uma API REST em Spring Boot, uma interface em Vue 3 e um banco PostgreSQL. Cada produto, categoria, usuário e movimentação pertence a uma empresa (tenant).

## Funcionalidades

- **Login** por e-mail e senha (BCrypt), com token JWT válido por 24 horas.
- **Produtos:** listar, buscar por nome ou código, filtrar por estoque baixo ou zerado, cadastrar, editar e excluir.
- **Categorias:** cadastrar, editar e excluir; cada produto pode pertencer a uma categoria.
- **Movimentações:** registrar entradas e saídas, consultar o histórico e excluir um registro (o saldo é estornado).
  - O saldo do produto é atualizado na mesma transação da movimentação.
  - Saídas maiores que o saldo disponível são bloqueadas.
- **Usuários** (somente administradores): cadastrar, editar, alterar senha e perfil, e excluir.
  - Perfis: `ADMIN` (acesso total) e `OPERADOR` (sem acesso à gestão de usuários).

## Como rodar com Docker Desktop

O Docker Desktop roda o projeto inteiro (banco de dados, API e tela) **sem instalar Java, Node.js ou PostgreSQL**. As tabelas e o usuário inicial são criados sozinhos.

### 1. Instale e abra o Docker Desktop

Baixe em **[docker.com/products/docker-desktop](https://www.docker.com/products/docker-desktop/)**, instale e **abra o programa**. Espere aparecer *"Engine running"* no canto inferior esquerdo da janela.

### 2. Baixe o projeto

No GitHub, clique em **Code → Download ZIP** e extraia o arquivo (a pasta vai se chamar `Estoquefacil-main`). Se preferir usar o Git:

```bash
git clone https://github.com/dsoares22/Estoquefacil.git
```

### 3. Abra um terminal na pasta do projeto

- **Windows:** abra a pasta do projeto, clique na barra de endereço, digite `cmd` e aperte Enter.
- **macOS:** abra o app **Terminal**, digite `cd ` (com um espaço no final), arraste a pasta do projeto para dentro da janela e aperte Enter.

Para conferir se está na pasta certa: ela precisa ter o arquivo `docker-compose.yml`.

### 4. Rode o comando

```bash
docker compose up --build
```

Na primeira vez leva alguns minutos, porque o Docker baixa tudo o que precisa. Está pronto quando aparecer a mensagem `Started ControleFluxoApplication`.

### 5. Acesse o sistema

Abra **http://localhost:3000** no navegador e entre com:

| E-mail | Senha |
| --- | --- |
| `admin@estoquefacil.com` | `admin123` |

O sistema avisa para trocar essa senha, porque ela é pública.

### Usando pelo Docker Desktop

Depois da primeira vez, dá para fazer tudo pela janela do Docker Desktop, na aba **Containers**:

| Para… | Faça… |
| --- | --- |
| Ver se está rodando | O grupo **estoquefacil** mostra 3 itens (`db`, `backend` e `frontend`) com bolinha verde |
| Abrir o sistema | Clique no link **3000:80** ao lado de `frontend` |
| Parar | Clique no botão **■ (Stop)** do grupo `estoquefacil`. Os dados ficam salvos |
| Ligar de novo | Clique no botão **▶ (Start)**. Não precisa do terminal |
| Ver erros | Clique em `backend` para ver os logs da API |
| Começar do zero | Apague o grupo `estoquefacil` (lixeira) e, na aba **Volumes**, apague `estoquefacil_db_data`. Isso **apaga todos os dados** |

Se você alterar o código, rode `docker compose up --build` de novo para atualizar.

### Problemas comuns

| Problema | Solução |
| --- | --- |
| `docker: command not found` ou `Cannot connect to the Docker daemon` | O Docker Desktop está fechado. Abra e espere o *"Engine running"* |
| `port is already allocated` | Outro programa está usando a porta 3000, 8080 ou 5433 (por exemplo, a API rodando na IDE). Feche esse programa e tente de novo |
| O login não funciona logo depois de subir | A API ainda está iniciando. Espere alguns segundos |

## Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Backend | Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA, Spring Security, Hibernate, Maven, Lombok |
| Autenticação | BCrypt e JWT (JJWT 0.11.5) |
| Banco de dados | PostgreSQL 16 |
| Frontend | Vue 3, Vue Router, Axios, Vite |
| Infraestrutura | Docker, Docker Compose, nginx |

## API REST

URL base: `http://localhost:8080/api/v1`. Todas as rotas, exceto `/auth/login`, exigem o cabeçalho `Authorization: Bearer <token>`.

A empresa e o usuário são lidos do token JWT, que é assinado pelo servidor. Não existem cabeçalhos de tenant: um usuário só acessa os dados da própria empresa.

| Método | Rota | Função |
| --- | --- | --- |
| `POST` | `/auth/login` | Autentica e devolve o token |
| `GET` · `POST` | `/produtos` | Lista · cadastra produtos |
| `PUT` · `DELETE` | `/produtos/{id}` | Edita · exclui um produto (bloqueado se houver movimentações) |
| `GET` · `POST` | `/categorias` | Lista · cadastra categorias |
| `PUT` · `DELETE` | `/categorias/{id}` | Edita · exclui uma categoria (bloqueado se houver produtos nela) |
| `GET` · `POST` | `/movimentacoes` | Histórico · registra entrada ou saída |
| `DELETE` | `/movimentacoes/{id}` | Exclui e estorna o saldo |
| `GET` · `POST` | `/usuarios` | Lista · cadastra usuários (**somente ADMIN**) |
| `PUT` · `DELETE` | `/usuarios/{id}` | Edita · exclui um usuário (**somente ADMIN**) |

### Exemplo: login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@estoquefacil.com","senha":"admin123"}'
```

```json
{
  "token": "<jwt>",
  "tipo": "Bearer",
  "usuarioId": 1,
  "tenantId": "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11",
  "nome": "Administrador",
  "perfil": "ADMIN",
  "senhaPadrao": true
}
```

`senhaPadrao` vale `true` quando o login usou uma senha pública conhecida, como a do usuário inicial. Nesse caso, a interface exibe um aviso para trocá-la.

### Exemplo: registrar uma saída

```bash
curl -X POST http://localhost:8080/api/v1/movimentacoes \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <jwt>' \
  -d '{"produtoId":1,"tipo":"SAIDA","quantidade":2,"precoUnitario":15.00,"observacao":"Venda no balcão"}'
```

`tipo` aceita `ENTRADA` ou `SAIDA`. O valor total é `quantidade × precoUnitario`.

### Respostas de erro

| Status | Quando |
| --- | --- |
| `400` | Dados inválidos ou regra de negócio violada (ex.: saldo insuficiente, nome vazio) |
| `401` | Token ausente, inválido ou expirado |
| `403` | Usuário sem permissão (ex.: operador acessando `/usuarios`) |
| `404` | Recurso não encontrado na empresa do usuário |
| `409` | Conflito com dados relacionados ou duplicados |

As respostas de erro trazem `timestamp`, `status`, `error`, `message` e `path`.

## Estrutura do projeto

```
Estoquefacil/
├── back/                        API Spring Boot (+ Dockerfile)
├── front/                       Interface Vue 3 (+ Dockerfile e nginx.conf)
├── database/                    Scripts SQL de criação e dados iniciais
├── docker-compose.yml           Sobe banco, API e front juntos
└── .env.example                 Modelo de variáveis para o Docker Compose
```

## Limitações conhecidas

- Mudança de perfil e exclusão de usuário só têm efeito completo no próximo login: um token já emitido continua válido até expirar (24 h).
- Os valores padrão do Docker (senha do banco `estoque123` e usuário `admin123`) servem para teste local. Para publicar o sistema, defina valores próprios no `.env` e troque a senha do administrador.
- Não há tela para cadastrar empresas: cada empresa nova precisa ser criada direto no banco.
- O front guarda a sessão em `localStorage`.

## Licença

Nenhuma licença foi definida no repositório até o momento.

## Desenvolvedor

Desenvolvido por **Davi Silva Soares**
