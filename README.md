# MS-SysTech — Sistema de Gestão de Vendas (ERP)

Fase 0 (modelagem de dados) + Fase 1 (núcleo de autenticação JWT/RBAC), completas e testadas.

Stack: PHP 8.1+ · MySQL 8.0 / MariaDB 10.6+ · PDO · JWT (HS256, implementação própria) · sem frameworks.

---

## 1. Instalação

### Requisitos
- PHP 8.1 ou superior (testado com 8.3), com as extensões `pdo_mysql`, `mbstring`, `json`
- MySQL 8.0+ ou MariaDB 10.6+
- Composer (opcional na Fase 1 — não há dependências de runtime, só de dev/testes)
- Apache com `mod_rewrite` **ou** Nginx + PHP-FPM

### Passos

```bash
# 1. Base de dados
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql

# 2. Define uma password real para o utilizador de aplicação
#    (o schema.sql cria-o com uma password de exemplo — troca-a)
mysql -u root -p -e "ALTER USER 'ms_systech_app'@'localhost' IDENTIFIED BY 'a-tua-password-forte';"

# 3. Configuração
cp .env.example .env
# edita o .env: DB_PASS (a password que definiste acima) e gera um
# JWT_SECRET novo com:
php -r "echo bin2hex(random_bytes(32));"

# 4. (opcional, sem dependências de runtime ainda) 
composer install

# 5. Verifica que tudo está a funcionar
php scripts/verificar_instalacao.php

# 6. Aponta o teu servidor web para /public, ou usa o servidor
#    embutido do PHP para testar já:
php -S 127.0.0.1:8000 -t public
```

Abre `frontend/login.html` num browser (ajusta `API_BASE` no `<script>` se o backend não estiver em `/api` relativo).

**Primeiro acesso:** `admin@mssystech.local` / `TrocarAgora123!` — muda esta senha imediatamente; a troca de senha pelo próprio utilizador fica para o módulo de Usuários (Fase 2), já que a tabela `redefinicoes_senha` já existe no schema.

---

## 2. O que foi revisto nos teus ficheiros originais

### Base de dados (`Control.sql` → `database/schema.sql`)

| Encontrado | Correcção |
|---|---|
| `perfil` era `ENUM('Administrador','Gerente','Caixa','Estoquista')` | Faltavam **Vendedor** e **Financeiro**, que o novo pedido exige. Trocado por tabela `perfis` — também evita um `ALTER TABLE` sempre que surgir um perfil novo. |
| Sem tabela de refresh tokens | JWT sozinho não pode ser revogado antes de expirar. Adicionada `tokens_atualizacao` (hash, nunca o token em claro) para logout real. |
| Sem tabelas financeiras | O pedido lista "contas a pagar/receber e fluxo de caixa" — não existia nenhuma tabela para isso. Adicionadas `contas_pagar`, `contas_receber`, `movimentacoes_financeiras`. |
| Sem auditoria/notificações | Pedidas explicitamente ("Auditoria de ações... notificações"). Adicionadas `auditoria` e `notificacoes`. |
| `subtotal` e `valor_total` eram colunas soltas | Podiam dessincronizar de `quantidade × preço`. `subtotal` agora é `GENERATED ALWAYS AS`; `valor_total` é mantido por trigger (não pode ser coluna gerada — soma linhas de outra tabela). |
| Sem soft-delete | Apagar um cliente/produto/fornecedor referenciado num histórico de vendas quebraria o histórico. Adicionado `ativo BOOLEAN` em vez de `DELETE`. |
| Charset não declarado | Sem `utf8mb4` explícito, nomes com acentos (praticamente todos, em PT) arriscam corromper dependendo do charset por omissão do servidor. Declarado explicitamente. |
| Sem dados do emissor da fatura | Não dá para emitir uma fatura/recibo legal sem o NUIT/nome legal de quem emite. Adicionada `configuracoes_empresa`, e `nuit` em `clientes`/`fornecedores`. |
| `pagamentos` só modelava sucesso | O teu próprio diagrama de sequência mostra "Pagamento recusado" como resultado possível. Adicionado `status` e `referencia_transacao` (para reconciliar com M-Pesa/e-Mola). |
| `movimentacao_estoque` sem rastreabilidade | Adicionado `usuario_id` + `referencia_tipo`/`referencia_id`, para responder "porque é que este stock baixou?". |

Os nomes `Dinheiro/Cartão/Transferência/M-Pesa/e-Mola` do enum de pagamentos foram **mantidos tal e qual** — já estavam correctos para o mercado moçambicano, não havia nada a corrigir aí.

**7 triggers** (rollup de totais + estoque) e **5 views** (`vw_estoque_baixo`, `vw_vendas_diarias`, `vw_top_produtos`, `vw_contas_a_vencer`, `vw_fluxo_caixa`) — todos testados com dados reais nesta sessão (ver secção 4).

> Já tens um visualizador de DER interactivo próprio — basta apontá-lo a este `schema.sql`. Se preferires que eu gere uma imagem do DER a partir daqui, digo já como.

### Segurança (`login.html`)

- **O formulário "Criar conta" era auto-registo público sem restrição de perfil.** Para um ERP interno (não um SaaS de acesso livre), isto é uma falha de controlo de acesso — qualquer pessoa podia, em teoria, criar-se como utilizador do sistema. Mantive o formulário (já está bem feito), mas agora cria a conta **inactiva**, com perfil "Vendedor" por omissão; só um Administrador a activa.
- Validação de senha alinhada entre frontend (6 → 8 caracteres) e backend, para o utilizador nunca ver "válido" no formulário e "inválido" no servidor.
- `<label>` adicionados (visualmente ocultos, mas presentes) — os campos só tinham `placeholder`, que desaparece ao escrever e não é substituto de `<label>` para leitores de ecrã.
- Comparação de assinatura JWT com `hash_equals()`, não `===` — uma comparação normal de strings é vulnerável a *timing attack* (o tempo de resposta varia byte a byte e pode ser usado para adivinhar a assinatura).
- Refresh tokens: opacos, guardados só como hash SHA-256, com **rotação** (cada `refresh` invalida o token anterior) — testado no ponto 4.
- Erros inesperados (bugs, falhas de ligação) nunca chegam ao cliente da API em texto — só um "Erro interno do servidor" genérico; os detalhes vão para o log do servidor. Sem isto, uma excepção não tratada podia expor caminhos de ficheiros ou queries SQL.
- Corrigido no `.htaccess`: o Apache/mod_php **descarta o cabeçalho `Authorization` por omissão** — é um problema clássico e conhecido, não um bug do projecto. Sem a regra de rewrite incluída, todos os pedidos autenticados falhariam com 401 mesmo com um token válido.
- `schema.sql` cria um utilizador de base de dados dedicado (`ms_systech_app`) com apenas `SELECT/INSERT/UPDATE/DELETE` — nunca uses a conta `root` no `.env` da aplicação.

### Stack (Bootstrap 5)

O teu `login.html` já tem um design próprio (dark theme, animações, bom acabamento) que **não** usa Bootstrap — e está bem assim, não faz sentido reescrevê-lo só para "cumprir a lista". A abordagem que proponho: manter este ecrã como está, e usar **Bootstrap 5 a partir da Fase 2**, onde há muitas telas de CRUD (tabelas, formulários, modais) que se beneficiam mesmo da velocidade/consistência do Bootstrap. Se preferires Bootstrap já no login, digo e refaço.

---

## 3. Estrutura entregue

```
ms-systech-erp/
├── app/
│   ├── Core/          Database, Router, Request, Response, JWT, Env
│   ├── Middleware/     AuthMiddleware, RoleMiddleware
│   ├── Models/          Usuario, RefreshToken
│   ├── Controllers/    AuthController
│   └── Validation/     Validator
├── database/
│   ├── schema.sql       21 tabelas, 7 triggers, 5 views
│   └── seed.sql         6 perfis + administrador inicial
├── public/
│   ├── index.php        front controller (rotas + CORS + tratamento de erros)
│   └── .htaccess
├── frontend/
│   └── login.html        ligado à API real
├── scripts/
│   └── verificar_instalacao.php   confirma DB+JWT+refresh tokens sem precisar do PHPUnit
├── tests/
│   ├── JWTTest.php
│   └── ValidatorTest.php
├── composer.json
├── .env.example
└── .gitignore
```

## 4. O que foi testado nesta sessão (não só "deve funcionar")

Montei um MySQL 8-compatível (MariaDB 10.11) e PHP 8.3 reais para validar tudo antes de te entregar:

- **Schema**: importa sem erros; 21 tabelas, 7 triggers, 5 views confirmados via `SHOW TABLES` / `SHOW TRIGGERS`.
- **Colunas geradas**: `subtotal` e `valor_liquido` calculam correctamente em `INSERT`.
- **Triggers de rollup**: `vendas.valor_total`/`compras.valor_total` recalculam correctamente em `INSERT`, `UPDATE` e `DELETE` de itens.
- **Trigger de estoque**: `Entrada`/`Saída`/`Ajuste` actualizam `produtos.estoque` correctamente (testado com valores positivos e negativos).
- **CHECK constraints**: rejeitam preço negativo e `Ajuste` com quantidade zero; aceitam `Ajuste` negativo (correcção de inventário).
- **JWT**: round-trip correcto; rejeita segredo errado, token expirado e assinatura adulterada.
- **Fluxo HTTP completo** (servidor PHP embutido + `curl`, ponta a ponta):
  login errado → 401 · login certo → 200 com tokens · `/me` sem token → 401 · `/me` com token → 200 · registo → 201 (pendente) · login imediato da conta pendente → 403 · refresh → 200 com tokens novos · reutilizar o refresh antigo → 401 (rotação a funcionar) · rota protegida por perfil → 200 para Administrador.
- **20/20** verificações do `scripts/verificar_instalacao.php` a passar.

## 5. Referência da API (Fase 1)

| Método | Rota | Auth | Corpo | Descrição |
|---|---|---|---|---|
| POST | `/api/auth/registar` | — | `{nome, email, senha, confirmar}` | Cria conta **inactiva** (perfil Vendedor) |
| POST | `/api/auth/login` | — | `{email, senha}` | Devolve `token` (1h) + `refresh_token` (14 dias) |
| POST | `/api/auth/refresh` | — | `{refresh_token}` | Roda o refresh token, devolve par novo |
| POST | `/api/auth/logout` | — | `{refresh_token}` | Revoga o refresh token (idempotente) |
| GET | `/api/auth/me` | Bearer | — | Dados do utilizador autenticado |

Formato de resposta uniforme: `{"sucesso": bool, "mensagem": string, "dados": any}` em sucesso, `{"sucesso": false, "mensagem": string, "erros": {}}` em erro.

## 6. Backlog de segurança (próximos incrementos, fora do escopo desta fase)

- Rate-limiting de tentativas de login (por conta e/ou por IP)
- Fluxo completo de "esqueceu a senha" (a tabela já existe, falta o endpoint + envio de e-mail)
- 2FA opcional para perfis Administrador/Financeiro
- Cabeçalhos de segurança (HSTS, CSP) a nível do servidor web
- Migração opcional para cookies `httpOnly` em vez de token no `localStorage`, se decidires ir por aí

## 7. Roteiro das próximas fases

| Fase | Conteúdo |
|---|---|
| ~~0~~ | ~~Modelagem de dados (schema, triggers, views)~~ ✅ |
| ~~1~~ | ~~Núcleo REST + JWT + RBAC + login integrado~~ ✅ |
| 2 | Cadastros — Clientes, Fornecedores, Categorias, Produtos (CRUD completo, Bootstrap 5) |
| 3 | Compras + Estoque (entradas, ajustes, alertas de estoque mínimo) |
| 4 | Vendas (PDV) + Pagamentos + Caixa — implementa o fluxo exacto do teu diagrama de sequência |
| 5 | Financeiro — Contas a Pagar/Receber, Fluxo de Caixa |
| 6 | Dashboard (Chart.js) + Relatórios (PDF/Excel/CSV) |
| 7 | Auditoria, Notificações, Backup/Restore |
| 8 | Testes automatizados completos, hardening de segurança, guia de deployment |

Também falta o diagrama de classes UML — é o único que faltava dos três que tinhas planeado (casos de uso e sequência já estão feitos). Como já tens as entidades reais agora, é rápido de gerar quando quiseres.
