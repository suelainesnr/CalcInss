# 🚀 Nome do Projeto

API REST desenvolvida com **Java 17 + Spring Boot**, seguindo boas práticas de arquitetura em camadas, com integração a um front-end em **Angular**.

---

## 📌 Sobre o projeto

Este projeto tem como objetivo mostrar o calculo do Inss sobre o salario de um funcionario de acordo com a tabela progressiva.

A aplicação foi construída utilizando uma arquitetura em camadas (Controller, Service, Repository), com uso de DTOs, mapeamento de objetos e tratamento global de exceções.

---

## 🛠️ Tecnologias utilizadas

### Backend

* Java 17+
* Spring Boot
* Spring Web
* Spring Data JPA
* Lombok
* MapStruct (ou ModelMapper, se estiver usando)

### Frontend

* Angular
* TypeScript
* HTML/CSS
## 🧱 Arquitetura

O projeto segue uma estrutura em camadas:

* **Controller** → Responsável pelas requisições HTTP
* **Service** → Contém as regras de negócio
* **Repository** → Acesso aos dados
* **DTO** → Transferência de dados entre camadas
* **Mapper** → Conversão entre entidades e DTOs
* **Exception Handler** → Tratamento global de erros

---

## 🔄 Fluxo da aplicação

1. O cliente (Angular) faz uma requisição HTTP
2. O Controller recebe a requisição
3. O Service processa a regra de negócio
4. O Repository acessa o banco de dados
5. O Mapper converte os dados
6. A resposta é retornada ao cliente

---

## 📡 Endpoints principais

| Método | Endpoint       | Descrição                |
| ------ | -------------- | ------------------------ |
| GET    | /api/xxxx      | Lista todos os registros |
| GET    | /api/xxxx/{id} | Busca por ID             |
| POST   | /api/xxxx      | Cria novo registro       |
| PUT    | /api/xxxx/{id} | Atualiza registro        |
| DELETE | /api/xxxx/{id} | Remove registro          |

---

## ⚠️ Tratamento de exceções

A aplicação possui um handler global para tratamento de erros, garantindo respostas padronizadas como:

* 400 - Bad Request
* 404 - Not Found
* 500 - Internal Server Error

---

## ▶️ Como executar o projeto

### Backend

```bash
# Clonar o repositório
git clone https://github.com/seu-usuario/seu-projeto.git

# Entrar na pasta
cd backend

# Rodar aplicação
./mvnw spring-boot:run
```

### Frontend

```bash
cd frontend

npm install

ng serve
```

---
## 📈 Melhorias futuras

Implementação total do Front-End

---

## 👨‍💻 Autor

Desenvolvido por Suelaine Nunes Ramos


