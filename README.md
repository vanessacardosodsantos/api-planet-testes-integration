# 🪐 Planet API

API REST desenvolvida com **Spring Boot 3** para gerenciamento de planetas, inspirada no universo Star Wars. Permite criar, consultar e remover planetas com persistência em banco de dados MySQL.

---

## 🛠️ Tecnologias

| Tecnologia | Versão |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.13 |
| Spring Data JPA | — |
| Spring Validation | — |
| MySQL | 8.0 |
| Docker / Docker Compose | — |
| JUnit 5 | — |
| Mockito | — |
| Instancio | 4.4.0 |
| JaCoCo | — |

---

## 📋 Pré-requisitos

- Java 21+
- Docker e Docker Compose
- Gradle

---

## 🚀 Como executar

### 1. Suba o banco de dados com Docker

```bash
docker-compose up -d
```

Isso irá subir um container MySQL na porta `3307` com:
- **Database:** `planet`
- **Usuário:** `root`
- **Senha:** `root`

### 2. Execute a aplicação

```bash
./gradlew bootRun
```

A API estará disponível em: `http://localhost:8080`

---

## 🔗 Endpoints

### Criar planeta
```http
POST /planets
Content-Type: application/json

{
  "name": "Tatooine",
  "climate": "arid",
  "terrain": "desert"
}
```

### Buscar planeta por ID
```http
GET /planets/{id}
```

### Buscar planeta por nome
```http
GET /planets/name/{name}
```

### Remover planeta
```http
DELETE /planets/{id}
```

---

## 🧪 Testes

O projeto possui quatro camadas de testes, cada uma com responsabilidade e ferramentas específicas.

---

### 📚 Bibliotecas e conceitos

#### JUnit 5
Framework principal de testes. Fornece as anotações `@Test`, `@ParameterizedTest` e `@MethodSource`, que permitem executar o mesmo teste com múltiplos cenários de entrada — como no `PlanetRepositoryTest`, onde todos os casos de dados inválidos são cobertos por uma única fonte de dados:
```java
@ParameterizedTest
@MethodSource("providesInvalidPlanets")
public void createPlanet_WithInvalidData_ThrowsException(Planet planet) {
    assertThatThrownBy(() -> planetRepository.save(planet))
        .isInstanceOf(RuntimeException.class);
}
```

#### Mockito
Biblioteca de mocking que permite simular o comportamento de dependências sem instanciá-las de verdade. Usada nos testes de serviço para isolar a unidade testada:
- `@Mock` — cria um mock da dependência
- `@InjectMocks` — injeta os mocks na classe sendo testada
- `when(...).thenReturn(...)` — define o comportamento esperado
- `doThrow(...)` — simula exceções

#### @MockitoBean
Variante do `@Mock` usada dentro do contexto Spring. Necessária nos testes com `@WebMvcTest`, onde o Spring gerencia a injeção de dependências — nesse caso o `@Mock` simples não funcionaria pois o contexto Spring não o reconheceria:
```java
@WebMvcTest(PlanetController.class)
public class PlanetaControllerTest {

    @MockitoBean
    private PlanetService planetService;
}
```

#### Instancio
Biblioteca de geração automática de objetos de teste. Elimina a necessidade de construir manualmente objetos com dados fictícios, tornando os testes mais resilientes e menos verbosos:
```java
Planet planet = Instancio.create(Planet.class);
```
Gera uma instância de `Planet` com valores aleatórios válidos para todos os campos.

#### @DataJpaTest
Anotação do Spring Boot que sobe apenas o contexto JPA — repositórios, `EntityManager` e banco em memória (H2) — sem carregar controllers ou services. Ideal para testar a camada de persistência de forma isolada e rápida.

#### TestEntityManager
Utilitário do Spring para testes JPA. Permite manipular entidades diretamente no banco sem passar pelo repositório, útil para preparar o estado antes de cada teste:
- `persistFlushFind()` — persiste, sincroniza imediatamente com o banco e retorna o objeto atualizado
- `detach()` — remove o objeto do contexto de persistência, forçando um novo `INSERT` ao salvar novamente

#### @WebMvcTest
Anotação que sobe apenas a camada web — controllers, filtros e serialização JSON — sem o contexto completo da aplicação. Permite testar endpoints HTTP sem iniciar um servidor real nem conectar ao banco de dados.

#### MockMvc
Utilitário do Spring usado em conjunto com `@WebMvcTest` para simular requisições HTTP e verificar respostas de forma fluente:
```java
mockMvc.perform(post("/planets")
        .content(objectMapper.writeValueAsString(planet))
        .contentType(MediaType.APPLICATION_JSON))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.name").value("Tatooine"));
```

#### @SpringBootTest
Anotação que sobe o contexto completo da aplicação em uma porta aleatória. Usada nos testes de integração (`PlanetIT`) para testar o comportamento real da API de ponta a ponta, incluindo banco de dados MySQL via Docker.

#### TestRestTemplate
Cliente HTTP do Spring Boot para testes de integração. Diferente do `MockMvc`, faz requisições HTTP reais contra o servidor. Por padrão não lança exceções em respostas de erro (4xx/5xx), permitindo que as asserções sejam feitas normalmente sobre o status retornado:
```java
ResponseEntity<Planet> sut = restTemplate.postForEntity("/planets", PLANET, Planet.class);
assertThat(sut.getStatusCode()).isEqualTo(HttpStatus.CREATED);
```

#### @Sql
Anotação que executa scripts SQL antes ou após cada teste de integração, garantindo isolamento entre os testes — o banco é populado antes e limpo depois de cada método:
```java
@Sql(scripts = { "/import_planets.sql" }, executionPhase = BEFORE_TEST_METHOD)
@Sql(scripts = { "/remove_planets.sql" }, executionPhase = AFTER_TEST_METHOD)
```

#### JaCoCo
Plugin de cobertura de código que gera relatórios HTML e XML após a execução dos testes, mostrando quais linhas e branches foram exercitados.

---

### 🗂️ Estrutura dos testes

| Camada | Classe | Anotação | Banco |
|---|---|---|---|
| Service | `PlanetServiceTest` | `@ExtendWith(MockitoExtension)` | Nenhum (mock) |
| Controller | `PlanetaControllerTest` | `@WebMvcTest` | Nenhum (mock) |
| Repository | `PlanetRepositoryTest` | `@DataJpaTest` | H2 (em memória) |
| Integração | `PlanetIT` | `@SpringBootTest` | MySQL (Docker) |

---

### ▶️ Executar os testes

```bash
# Roda os testes unitários e gera relatório de cobertura
./gradlew test

# Roda os testes de integração (requer Docker rodando)
./gradlew integrationTest

# Relatório de cobertura disponível em:
# build/reports/jacoco/test/html/index.html
```

---