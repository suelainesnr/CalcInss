Skill: Gerar novos CRUDs no projeto CalcInss

Objetivo
--------
Documento prático (guia) que descreve um fluxo de trabalho repetível para criar novos recursos CRUD neste projeto Java Spring Boot (mesma estrutura do recurso `Worker`). O foco é rapidez, consistência e testes mínimos para garantir qualidade.

Visão geral (resumo rápido)
---------------------------
1. Criar entidade JPA em `com.And.CalcInss.infraEstructure.Entity`.
2. Criar DTOs em `com.And.CalcInss.dtos` (Request/Response).
3. Criar um Mapper simples em `com.And.CalcInss.mapper` (toEntity/toDto/toDtoList).
4. Criar repositório estendendo `JpaRepository` em `com.And.CalcInss.infraEstructure.Repository`.
5. Implementar regras no `Service` em `com.And.CalcInss.business` (salvar, buscar, atualizar, deletar, listar).
6. Criar `Controller` em `com.And.CalcInss.controller` (endpoints REST, usar DTOs, mapear respostas).
7. Tratar exceções customizadas em `com.And.CalcInss.exceptions` e garantir que `ExceptionHandlerController` as converta em `ErrorResponse`.
8. Testes unitários mínimos e testes de integração rápidos.
9. Atualizar `Spec.md` para documentar o novo recurso.
10. Commit, PR e verificações (mvn test).

Checklist antes de começar
--------------------------
- [ ] Escolher o nome do recurso no singular (ex.: `Product`, `Customer`). Use UpperCamelCase para classes.
- [ ] Confirmar os campos e tipos (evitar usar tipos primitivos para nullable DB fields; preferir `Long`, `Double`, `String`).
- [ ] Definir validações de negócio (not null, ranges) e responsabilidades (o que cabe ao back vs front).

Naming & Pasta (convenições do projeto)
---------------------------------------
- Entidade: `com.And.CalcInss.infraEstructure.Entity` — ex.: `Product.java`.
- DTOs: `com.And.CalcInss.dtos` — `ProductRequest.java`, `ProductResponse.java` (note: neste projeto há um typo `WorkerResquest`; mantenha consistência se preferir ou corrija quando fizer refactor).
- Mapper: `com.And.CalcInss.mapper` — `ProductMapper.java` com métodos `toEntity(ProductRequest)` e `toDto(Product)` e `toDtoList(List<Product>)`.
- Repositório: `com.And.CalcInss.infraEstructure.Repository` — `ProductRepository.java` extends `JpaRepository<Product, Long>`.
- Service: `com.And.CalcInss.business` — `ProductService.java` com métodos públicos: `salvarProduto`, `buscarPorId`, `listarTodos`, `atualizarPorId`, `deletarPorId`.
- Controller: `com.And.CalcInss.controller` — `ProductController.java` com `@RequestMapping("/api/v1/products")` e endpoints REST.

Passo a passo detalhado (modelo de trabalho)
--------------------------------------------
Use o recurso `Worker` como referência; aqui está a sequência ideal:

1) Entidade JPA
- Criar a classe com anotações `@Entity`, `@Table(name = "tb_<plural>")`, `@Id @GeneratedValue`.
- Usar Lombok (`@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`) para reduzir boilerplate.
- Implementar validações de domínio que devem estar no modelo (ex.: `verifiqueSalarioNegativo()` no `Worker`).

2) DTOs (Request/Response)
- Criar `ProductRequest` com campos usados na entrada (ex.: `nome`, `preco`).
- Criar `ProductResponse` com os campos expostos ao cliente (ex.: `id`, `nome`, `preco`).
- Preferir nomes consistentes (pt-br vs en): este projeto usa `nome`/`salario`, documente no Spec.
- Adicionar anotações de validação JSR-380 (`@NotBlank`, `@NotNull`, `@PositiveOrZero`) se desejar; lembre de usar `@Valid` no controller.

3) Mapper
- Criar um mapper simples estático (sem dependências externas) com:
  - `toEntity(ProductRequest req)` — converte campos e retorna entidade construída.
  - `toDto(Product entity)` — monta `ProductResponse`.
  - `toDtoList(List<Product>)` — transforma listas.
- Exemplo: seguir modelo `WorkerMapper` que mapeia `nome <-> name`.

4) Repositório
- Interface que estende `JpaRepository<Product, Long>`.
- Não é necessário declarar `findById` (já existe em `JpaRepository`), mas se quiser explicitá-lo para clareza, mantenha assinatura `Optional<Product> findById(Long id)`.

5) Service
- Injetar o repositório e implementar métodos de orquestração:
  - `salvarProduct(Product p)` — aplicar validações de domínio e `saveAndFlush`.
  - `buscarProductPorId(Long id)` — `findById.orElseThrow(new ResourceNotFound)`.
  - `listarTodos` — `findAll()`.
  - `atualizarProductPorId(Long id, Product p)` — buscar entidade, aplicar atualização parcial (preservar valores existentes), validar e `saveAndFlush`.
  - `deletarProductPorId` — buscar entidade (para devolver no corpo se necessário) e `deleteById` com tratamento de exceção. Evitar chamadas duplicadas ao `deleteById`.
- Tratar exceções do repositório e lançar exceções customizadas quando fizer sentido.

6) Controller
- Endpoints REST com DTOs:
  - GET /api/v1/products
  - GET /api/v1/products/{id}
  - POST /api/v1/products  (RequestBody `ProductRequest`, `@Valid` se usar JSR-380)
  - PUT /api/v1/products/{id} (RequestBody `ProductRequest`)
  - DELETE /api/v1/products/{id}
  - Se houver operação específica (ex.: calcular), adicionar endpoint dedicado `/products/{id}/calc`.
- Usar `ProductMapper` para converter request -> entity -> service and entity -> response.
- Responder adequadamente: POST retorna 201 Created com body `ProductResponse` e idealmente Location header preenchido.

7) Exceptions & Error Handling
- Criar exceções customizadas em `com.And.CalcInss.exceptions` (ex.: `ProductNotFoundException`, `BusinessException`).
- Reutilizar `ExceptionHandlerController` adicionando handlers específicos quando necessário para mapear para `ErrorResponse`.

8) Testes
- Unit tests (Junit 5) para a regra de negócio da entidade (ex.: `calcular...`) e para o `Service` com repositório mockado.
- Teste de integração simples (opcional): usar H2 e `@SpringBootTest` para validar ciclo completo do controller ao repositório.
- Atualizar/Adicionar testes semelhantes a `src/test/java/.../infraEstructure/Entity/WorkerTest.java`.

9) Documentação (Spec.md)
- Atualizar `Spec.md` com a nova rota, contratos request/response, exemplos cURL e checklist de aceitação.
- Mencionar validações, formatos de erro (`ErrorResponse`) e exemplos de payloads.

10) Commit / PR
- Commit pequeno e lógico (por ex.: "feat(product): add Product entity, dto, mapper, repository and service").
- Incluir testes no commit.
- PR checklist: build verde, testes verdes, Spec atualizado, README (se necessário), documentar breaking changes.

Exemplo mínimo (copy-paste adaptável)
------------------------------------
- DTO request JSON:
  { "nome": "Produto X", "preco": 12.5 }
- DTO response JSON:
  { "id": 10, "nome": "Produto X", "preco": 12.5 }

Comandos úteis (desenvolvimento local)
--------------------------------------
- Rodar testes:
```
mvn -q test
```
- Rodar aplicação localmente:
```
mvn -q spring-boot:run
```
- Acessar console H2: `/h2-console` (ver `application.properties` para URL jdbc)

Boas práticas / recomendações
----------------------------
- Prefira DTOs; evite expor entidades diretamente.
- Centralize tratamento de erros em `ExceptionHandlerController`.
- Adote validações JSR-380 nos DTOs e `@Valid` no controller para validação automática.
- Preencha Location no POST e retorne recurso criado como body.
- Garanta que `deleteById` seja chamado apenas uma vez e trate exceções específicas.
- Considere gerar OpenAPI/Swagger para manter contrato sincronizado com o front.

PR Checklist (quick)
--------------------
- [ ] Build e testes locais passando
- [ ] Spec.md atualizado com endpoint(s) e exemplos
- [ ] Novos DTOs, Mapper e testes adicionados
- [ ] Mensagem de commit clara e pequena

Fim do Skill.md
