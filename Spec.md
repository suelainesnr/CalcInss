# Spec: Front-end Angular 19+ para o backend CalcInss

Última atualização: 2026-02-19
Linguagem: Português (PT-BR)
Objetivo: Documento técnico para que a equipe front-end implemente um aplicativo Angular 19+ que consuma o backend Java Spring Boot presente no repositório.

Resumo das melhorias detectadas (estado atual do código)
-------------------------------------------------------
- Controllers agora usam DTOs de entrada/saída: `WorkerResquest` (request) e `WorkerResponse` (response). Mapeamento é feito por `WorkerMapper`.
- `WorkerService` valida `salario` tanto no `salvarWorker(...)` quanto no `atualizarWorkerPorId(...)` chamando `verifiqueSalarioNegativo()` — logo POST e PUT rejeitam salários negativos.
- `POST /api/v1/workers` retorna o `WorkerResponse` no body (controller usa `ResponseEntity.created(null).body(workerResponse)`).
- `PUT /api/v1/workers/{id}` retorna o `WorkerResponse` atualizado no body.
- Existe uma observação no serviço de deleção: `WorkerService.deletarWorkerPorId` chama `workerRepository.deleteById(id)` dentro de um try/catch e posteriormente chama `deleteById(id)` novamente — possivelmente redundante/bug.

Visão geral do backend
----------------------
- Base: Spring Boot, Spring Data JPA (H2 em memória para desenvolvimento), entidades em `com.And.CalcInss.infraEstructure.Entity`.
- Recurso principal: `Worker` (entidade) com campos: `id: Long`, `name: String`, `salario: Double`.
- Contratos HTTP agora expõem DTOs em português: campos `nome` e `salario` no request/response.
- Tratamento de erros: `ExceptionHandlerController` padroniza respostas de erro no formato `ErrorResponse`.

Arquivos principais relacionados (mapeamento rápido)
---------------------------------------------------
- Controller e rotas: `src/main/java/com/And/CalcInss/controller/WorkerController.java`
- Lógica de negócio / validações: `src/main/java/com/And/CalcInss/business/WorkerService.java`
- Entidade: `src/main/java/com/And/CalcInss/infraEstructure/Entity/Worker.java`
- DTOs: `src/main/java/com/And/CalcInss/dtos/WorkerResquest.java` e `.../WorkerResponse.java`
- Mapper: `src/main/java/com/And/CalcInss/mapper/WorkerMapper.java`
- Repositório JPA: `src/main/java/com/And/CalcInss/infraEstructure/Repository/WorkerRepository.java`
- Tratamento de exceções: `src/main/java/com/And/CalcInss/controller/ExceptionHandlerController.java`

Contrato dos Endpoints (detalhado)
----------------------------------
Base URL (ex.: desenvolvimento): http://{HOST}:{PORT}/api/v1/workers
Content-Type: application/json

1) Listar todos os workers
- Método: GET
- Rota: /api/v1/workers
- Sucesso: 200 OK
  Exemplo resposta (JSON):
  [
    { "id": 1, "nome": "João", "salario": 3000.0 },
    { "id": 2, "nome": "Maria", "salario": 1200.0 }
  ]
- Implementação: `WorkerController.listarTodosOsWorkers()` -> `WorkerService.listarTodosOsWorkers()` -> `WorkerRepository.findAll()`; o controller converte entidades para `WorkerResponse` via `WorkerMapper.toDtoList()`.

2) Buscar worker por id
- Método: GET
- Rota: /api/v1/workers/{id}
- Path params: id (Long) obrigatório
- Sucesso: 200 OK
  Exemplo resposta (JSON):
  { "id": 1, "nome": "João", "salario": 3000.0 }
- Erros:
  - 404 Not Found: quando `WorkerNotFoundException` é lançado. Exemplo de `ErrorResponse` (JSON):
    {
      "message": "Worker não encontrado",
      "errorCode": 404,
      "timestamp": "2026-02-11T12:34:56.789"
    }
- Implementação: `WorkerController.buscarWorkerPorId(id)` usa `WorkerMapper.toDto` para resposta.

3) Criar worker
- Método: POST
- Rota: /api/v1/workers
- Request body (JSON):
  { "nome": "Nome", "salario": 2500.0 }
  (DTO: `WorkerResquest` com campos `nome: String`, `salario: Double`)
- Sucesso: 201 Created — controller atual retorna `ResponseEntity.created(null).body(workerResponse)`; ou seja, o Location header está `null` (recomendado preencher com URI do recurso criado) e o body contém o `WorkerResponse`.
- Resposta de sucesso (JSON):
  { "id": 5, "nome": "Ana", "salario": 2500.0 }
- Erros:
  - 400 Bad Request: se `salario < 0.0` -> `SalarioNegatigoException` transformada para `ErrorResponse`.
  - 500 Internal Server Error: erros imprevistos.
- Implementação: `WorkerController.salvarWorker(WorkerResquest)` usa `WorkerMapper.toEntity()` para criar entidade, chama `workerService.salvarWorker(...)` e mapeia o retorno para `WorkerResponse`.

4) Atualizar worker por id (atualização parcial)
- Método: PUT
- Rota: /api/v1/workers/{id}
- Request body (JSON): campos opcionais `nome` e `salario` (DTO `WorkerResquest`).
- Observação: `WorkerService.atualizarWorkerPorId` chama `worker.verifiqueSalarioNegativo()`, portanto se `salario` estiver presente e for negativo o backend retornará 400.
- Sucesso: 200 OK — body contém `WorkerResponse` atualizado.
- Implementação: `WorkerController.atualizarWorkerPorId(id, WorkerResquest)` -> converte para entidade via `WorkerMapper.toEntity()` e chama `workerService.atualizarWorkerPorId(...)` retornando o `WorkerResponse`.

5) Deletar worker por id
- Método: DELETE
- Rota: /api/v1/workers/{id}
- Sucesso: 200 OK, body vazio.
- Erros: 404 Not Found (se id não existir), 500 Internal Server Error.
- Observação importante: `WorkerService.deletarWorkerPorId` executa `deleteById(id)` dentro de um try/catch e depois chama `deleteById(id)` novamente (duas chamadas) — isso parece redundante; revisar e remover a segunda chamada é recomendado.

6) Calcular INSS para um worker (endpoint dedicado)
- Método: GET
- Rota: /api/v1/workers/{id}/inss
- Path params: id
- Sucesso: 200 OK — corpo é um número JSON (Double), por exemplo: 320.5
- Erros:
  - 404 Not Found: se worker não existir.
  - 400 Bad Request: se `calcularINSS()` lançar `WorkerException` (ex.: salário == 0.0) ou `SalarioNegatigoException`.
- Implementação: `WorkerController.calcularInss(id)` recupera entidade via `workerService.buscarWorkerPorId(id)` e invoca `worker.calcularINSS()`.

Formato de Erro: `ErrorResponse`
-------------------------------
Classe: `com.And.CalcInss.controller.dto.ErrorResponse`
Campos (JSON):
{
  "message": "mensagem amigável de erro",
  "errorCode": 400,
  "timestamp": "2026-02-11T12:34:56.789"
}

Observações sobre DTOs e naming
------------------------------
- DTOs atuais usam nomes em português: `WorkerResquest` (note a grafia atual: "Resquest" - possivelmente um typo em relação a "Request") e `WorkerResponse`.
- Campos expostos ao front: `nome` e `salario` (não `name`). O `WorkerMapper` faz a conversão entre `nome` <-> `name`.
- O front deve usar `WorkerResquest` ao enviar POST/PUT e esperar `WorkerResponse` como resposta do GET/POST/PUT.

Regras de negócio (INSS) e validações
------------------------------------
- `Worker.calcularINSS()` implementa as faixas:
  - salário <= 1621.00: alíquota 7.5%
  - 1621.01 .. 2902.84: parcela fixa + 9% sobre o excedente
  - 2902.85 .. 4354.27: parcelas acumuladas 7.5% + 9% + 12%
  - 4354.28 .. 8475.55: parcelas acumuladas 7.5% + 9% + 12% + 14%
  - > 8475.55: valor fixo 988.07 (teto)
- Validações no backend:
  - `verifiqueSalarioNegativo()` lança `SalarioNegatigoException` se `salario < 0.0`.
  - `calcularINSS()` lança `WorkerException` se `salario == 0.0`.
- Observação: tanto `salvarWorker` quanto `atualizarWorkerPorId` chamam `verifiqueSalarioNegativo()`, portanto POST e PUT rejeitam salários negativos.

Exemplos de chamadas cURL (atualizados para DTOs)
-----------------------------------------------
- Listar:
  curl -sS http://localhost:8080/api/v1/workers

- Buscar por id:
  curl -sS http://localhost:8080/api/v1/workers/1

- Criar (payload usando `nome`):
  curl -i -X POST http://localhost:8080/api/v1/workers -H "Content-Type: application/json" -d '{"nome":"Ana","salario":2500.0}'
  Exemplo resposta (201):
  {
    "id": 5,
    "nome": "Ana",
    "salario": 2500.0
  }

- Criar (exemplo de erro 400 para salário negativo):
  curl -i -X POST http://localhost:8080/api/v1/workers -H "Content-Type: application/json" -d '{"nome":"Ana","salario":-100}'
  Exemplo resposta (400):
  {
    "message": "Salário não pode ser negativo",
    "errorCode": 400,
    "timestamp": "2026-02-11T12:34:56.789"
  }

- Atualizar (parcial):
  curl -i -X PUT http://localhost:8080/api/v1/workers/1 -H "Content-Type: application/json" -d '{"salario":3300.0}'
  Exemplo resposta (200):
  {
    "id": 1,
    "nome": "João",
    "salario": 3300.0
  }

- Calcular INSS via backend (novo):
  curl -sS http://localhost:8080/api/v1/workers/1/inss
  Exemplo resposta (200):
  320.5

Sugestões de melhorias (baixa complexidade, alto impacto)
---------------------------------------------------------
1. Preencher o Location header em `ResponseEntity.created(...)` no POST com a URI do recurso criado (ex.: `/api/v1/workers/{id}`).
2. Corrigir `WorkerService.deletarWorkerPorId` para remover a segunda chamada redundante a `deleteById`.
3. Renomear `WorkerResquest` para `WorkerRequest` se desejar seguir convenção e evitar confusão (atual código usa `WorkerResquest`).
4. Considerar adicionar validações JSR-380 (javax.validation) nos DTOs (`@NotBlank` em `nome`, `@NotNull` e `@PositiveOrZero` em `salario`) e ativar `@Valid` nos controllers.
5. Documentar a API automaticamente com OpenAPI/Swagger para sincronizar contratos com o front.

Checklist final (aceitação)
---------------------------
- [ ] Front consume/realiza chamadas usando DTOs com campos `nome` e `salario`.
- [ ] POST retorna `WorkerResponse` no body; Location header preenchido (recomendado).
- [ ] PUT valida salário negativo (backend já faz essa validação).
- [ ] DELETE não realiza chamadas duplicadas ao repositório (corrigir service se necessário).
- [ ] Erros são mapeados para `ErrorResponse` e o front exibe `message` para o usuário.

Fim do Spec.md

Glossário: INSS = Instituto Nacional do Seguro Social (cálculo conforme implementação em `Worker.calcularINSS()`).
