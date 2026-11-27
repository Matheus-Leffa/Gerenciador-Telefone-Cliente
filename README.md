📞 Customer Phone Manager

Projeto desenvolvido para estudo de Hexagonal Architecture (Ports and Adapters), aplicando separação entre domínio, casos de uso e infraestrutura utilizando Spring Boot e Spring Data JPA.

A aplicação permite gerenciar clientes e seus telefones, mantendo o domínio isolado da infraestrutura.

🎯 Objetivo do Projeto

O principal objetivo deste projeto é demonstrar na prática conceitos de arquitetura limpa, como:

Separação entre regras de negócio e infraestrutura

Uso de ports e adapters

Independência do domínio em relação ao banco de dados

Facilidade para substituir tecnologias externas

🧱 Arquitetura

O projeto segue o modelo da Arquitetura Hexagonal, onde:

O domínio contém apenas regras de negócio.

A comunicação com o mundo externo acontece através de interfaces (ports).

Implementações concretas ficam em adapters.

Isso permite trocar facilmente:

banco de dados

frameworks

APIs externas

sem alterar a lógica do sistema.

Responsabilidade das camadas
Camada	- Responsabilidade
Domain	- Entidades e regras de negócio
Application	- Casos de uso da aplicação
Adapters In	- Entrada da aplicação (REST Controllers)
Adapters Out	- Integração com infraestrutura (JPA, banco)

🗄 Banco de Dados

O projeto utiliza H2 Database Engine em memória para desenvolvimento e testes.

Graças à arquitetura adotada, o banco pode ser facilmente substituído por outros como:

PostgreSQL

MySQL

MariaDB

🔄 Substituindo o H2 por outro banco
1️⃣ Adicione a dependência do banco desejado

Exemplo PostgreSQL:

<dependency>
 <groupId>org.postgresql</groupId>
 <artifactId>postgresql</artifactId>
</dependency>
2️⃣ Configure o datasource
spring.datasource.url=jdbc:postgresql://localhost:5432/customerdb
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
3️⃣ Remova o H2 (opcional)

Remova a dependência do pom.xml.

🧪 Testes

Os testes unitários dos casos de uso utilizam JUnit 5 e Mockito para simular o
`CustomerRepository`, sem precisar acessar o banco de dados. Eles cobrem:

- Criação de cliente com CPF disponível e tentativa de criação com CPF já cadastrado.
- Adição de telefone e tentativa de adicionar telefone para cliente inexistente.
- Remoção de telefone e tentativa de remoção para cliente inexistente.

Para executar todos os testes pelo Maven, na raiz do projeto:

```bash
mvn test
```

Para executar somente os testes unitários dos casos de uso:

```bash
mvn -Dtest=CreateCustomerUseCaseTest,AddPhoneToCustomerUseCaseTest,RemovePhoneFromCustomerUseCaseTest test
```

📬 Exemplos de requisições no Postman

Inicie a aplicação e crie uma requisição no Postman para `http://localhost:8080`.
Nos exemplos com JSON, selecione **Body > raw > JSON**. O Postman enviará o
`Content-Type: application/json`.

**1. Criar cliente**

- Método: `POST`
- URL: `http://localhost:8080/customers`
- Body:

```json
{
  "name": "Maria Silva",
  "cpf": "12345678901"
}
```

Resposta esperada (`200 OK`), com o identificador gerado pelo sistema:

```json
{
  "id": "UUID_DO_CLIENTE",
  "name": "Maria Silva",
  "cpf": "12345678901"
}
```

**2. Adicionar telefone ao cliente**

- Método: `POST`
- URL: `http://localhost:8080/customers/UUID_DO_CLIENTE/phones`
- Substitua `UUID_DO_CLIENTE` pelo `id` retornado na criação do cliente.
- Body:

```json
{
  "countryCode": "55",
  "ddd": "11",
  "number": "912345678",
  "type": "MOBILE"
}
```

A requisição retorna `200 OK` sem corpo. Para telefones `MOBILE`, o número deve
conter 9 dígitos e começar com `9`; o campo `type` aceita `MOBILE` ou `LANDLINE`.

🚀 Tecnologias Utilizadas

Java

Spring Boot

Spring Data JPA

Hibernate

H2 Database Engine

JUnit 5

📌 Aprendizados

Durante o desenvolvimento deste projeto foram aplicados conceitos como:

Arquitetura Hexagonal

Separação de responsabilidades

Domain Driven Design (conceitos básicos)

Mapeamento entre domínio e persistência

Uso de ports e adapters

⭐ Projeto desenvolvido para estudo e prática de arquitetura de software.
