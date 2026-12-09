# Back-end (Spring Boot) – o que foi feito e por quê

Front-end (Angular): https://github.com/MiguelSouza0/controle-gastos

## Minha parte
1. Inicialização e configuração do Spring Boot
2. Persistência com JPA + H2 (entidade `Gasto` e `GastoRepository`)
3. Módulo de listagem: `GET /gastos` e `GET /gastos/{id}`

4. Módulo de cadastro/remoção: `POST /gastos`, `PUT /gastos/{id}` e `DELETE /gastos/{id}`
5. Angular trocado do Supabase para esta API (`gasto.service.ts` + `environment.ts`)

## Como rodar
Precisa de Java 17 ou mais. Abrir a pasta no IntelliJ (ele reconhece o `pom.xml`
e baixa as dependências) e rodar a classe `ApiApplication`.
Ou no terminal, com Maven instalado: `mvn spring-boot:run`.

- API: http://localhost:8080/gastos
- Painel do banco: http://localhost:8080/h2-console
  (JDBC URL: `jdbc:h2:file:./data/gastos`, usuário `sa`, senha vazia)

## Arquivo por arquivo

### pom.xml
Arquivo do Maven: diz quais bibliotecas o projeto usa. Igual ao que o
Spring Initializr (start.spring.io) gera, com 3 dependências:
- `spring-boot-starter-web`: cria a API REST, converte objetos Java em JSON e
  sobe um servidor Tomcat embutido.
- `spring-boot-starter-data-jpa`: JPA com Hibernate, faz a ponte entre classes
  Java e tabelas do banco.
- `h2`: banco de dados em Java que roda junto com a aplicação, sem instalar nada.

### application.properties
Configurações:
- `server.port=8080`: porta da API.
- `spring.datasource.url=jdbc:h2:file:./data/gastos`: o banco é salvo num arquivo
  na pasta `data/`, então os dados continuam depois de reiniciar.
  (Se fosse `jdbc:h2:mem:...`, ficaria só na memória e sumiria.)
- `spring.jpa.hibernate.ddl-auto=update`: o Hibernate cria a tabela sozinho
  olhando a classe `Gasto`. Não precisa escrever `CREATE TABLE`.
- `spring.jpa.show-sql=true`: mostra no console os SQL executados.
- `spring.h2.console.enabled=true`: liga o painel web pra ver a tabela.

### ApiApplication.java
Classe principal. `@SpringBootApplication` liga a configuração automática e faz o
Spring procurar as outras classes (controllers, repositories) dentro do pacote
`com.controlegastos.api`. O `main` sobe a aplicação.

### config/CorsConfig.java
CORS é uma proteção do navegador: uma página em `localhost:4200` (Angular) não
pode chamar outra origem (`localhost:8080`) a menos que o servidor libere. Essa
classe libera o Angular para fazer GET, POST, PUT e DELETE. Sem isso, o
navegador bloqueia e dá erro de CORS no console.

### model/Gasto.java
A entidade, com os mesmos campos da interface `Gasto` do Angular
(id, descricao, valor, categoria, data).
- `@Entity`: essa classe vira a tabela `gasto`.
- `@Id`: chave primária.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)`: o banco gera o id
  sozinho (1, 2, 3...).
- `BigDecimal` pro valor: guarda dinheiro exato (o `Double` pode errar
  centavos). No banco vira `NUMERIC(38,2)`, com duas casas decimais.
- `LocalDate` pra data: o Angular manda `"2026-12-08"` e o Spring converte
  automaticamente.
- Getters e setters: o Spring/Jackson usa eles pra montar o JSON e pra ler o
  JSON que chega.

### repository/GastoRepository.java
Interface que estende `JpaRepository<Gasto, Long>` (Gasto = entidade,
Long = tipo do id). Não tem código: o Spring Data gera a implementação com
`findAll()`, `findById()`, `save()`, `deleteById()` etc.
Quem fizer o cadastro/remoção usa o mesmo repository (`save` e `deleteById`).

### controller/ListagemController.java
Módulo de listagem.
- `@RestController`: classe que responde requisições HTTP e devolve JSON.
- `@RequestMapping("/gastos")`: todos os endpoints começam com `/gastos`.
- O repository chega pelo construtor (injeção de dependência: o Spring cria e
  entrega o objeto, a gente não dá `new`).
- `@GetMapping` → `GET /gastos`: devolve a lista com todos os gastos.
- `@GetMapping("/{id}")` → `GET /gastos/5`: `@PathVariable` pega o 5 da URL.
  `ResponseEntity.of(...)` devolve **200** com o gasto se achar, ou **404**
  se não existir.

### controller/CadastroController.java
Módulo de cadastro/remoção. Usa o mesmo `GastoRepository`.
- `@PostMapping` → `POST /gastos`: `@RequestBody` transforma o JSON em `Gasto`,
  `save()` grava e devolve **201** com o id gerado. O `setId(null)` garante que
  sempre cria um novo (se mandarem um id, não sobrescreve nada).
- `@PutMapping("/{id}")` → `PUT /gastos/5`: usado pelo botão "Editar" do Angular.
  **404** se o id não existe, senão `save()` atualiza e devolve **200**.
- `@DeleteMapping("/{id}")` → `DELETE /gastos/5`: `deleteById()` e devolve
  **204** (sucesso, sem corpo).
- `@Valid` + as anotações em `Gasto` (`@NotBlank`, `@NotNull`, `@Positive`,
  da dependência `spring-boot-starter-validation`): se faltar campo ou o valor
  for ≤ 0, responde **400** sem gravar nada.

### Angular (`gasto.service.ts` + `environment.ts`)
`environment.apiUrl` aponta para `http://localhost:8080` e o service usa o
`HttpClient` com `get`, `post`, `put` e `delete` em `/gastos`.

## Testando sem o front
Com a API rodando, no navegador: http://localhost:8080/gastos → `[]` no começo.
No terminal:
```bash
curl -X POST localhost:8080/gastos -H 'Content-Type: application/json' \
  -d '{"descricao":"Mercado","valor":150.5,"categoria":"Alimentação","data":"2026-12-01"}'
curl -X DELETE localhost:8080/gastos/1
```

## Perguntas que o professor pode fazer
- **Onde está a persistência?** Entidade `Gasto` (@Entity) + `GastoRepository`
  (JpaRepository), banco H2 configurado no `application.properties`.
- **Quem cria a tabela?** O Hibernate, por causa do `ddl-auto=update`.
- **O que é JPA?** Especificação do Java pra mapear objetos em tabelas.
  O Hibernate é a implementação que o Spring usa.
- **Por que H2?** Não precisa instalar nada, roda junto com a aplicação. Um dos
  bancos permitidos no trabalho.
- **O que acontece se buscar um id que não existe?** Retorna 404.
- **Quais são os dois módulos?** `ListagemController` (GET) e
  `CadastroController` (POST/PUT/DELETE), os dois usando o mesmo repository.
- **E se mandar um gasto sem descrição?** Retorna 400 por causa do `@Valid`.
- **Por que precisa de CORS?** Front e back rodam em portas diferentes, e o
  navegador bloqueia isso por padrão.
