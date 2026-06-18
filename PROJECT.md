# Obsidian — описание проекта

Этот файл описывает архитектуру проекта и точное расположение файлов.
**Правило: при добавлении новой сущности/фичи — обновляй этот файл (новая строка с путем и кратким описанием).**

## Стек
- Java 25, Spring Boot 4.1.0
- Spring Data JPA + PostgreSQL
- Spring Security 6/7 + JWT (stateless)
- springdoc-openapi (Swagger UI) — `/swagger-ui.html`, спецификация — `/v3/api-docs`
- Lombok

## Конфигурация
| Файл | Назначение |
|---|---|
| `src/main/resources/application.yaml` | datasource, порт сервера, секрет/TTL JWT (`security.jwt.*`), пути swagger |
| `build.gradle.kts` | зависимости проекта |

Переменные окружения: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`.

## Common / базовый слой (для переиспользования при добавлении новых сущностей)
Путь: `src/main/java/e6isu/obsidian/common/`

| Файл | Назначение |
|---|---|
| `BaseEntity.java` | `@MappedSuperclass` с полем `id` (IDENTITY). Любая новая JPA-сущность должна наследовать его. |
| `BaseRepository.java` | `interface BaseRepository<T extends BaseEntity> extends JpaRepository<T, Long>`. Новый репозиторий — просто `extends BaseRepository<MyEntity>`. |
| `BaseService.java` | Контракт: `T get(Long id)`, `T saveOrUpdate(T entity)`, `List<T> saveOrUpdate(List<T> entities)`. |
| `BaseServiceImpl.java` | Реализация контракта поверх `BaseRepository`. Новый сервис: `extends BaseServiceImpl<MyEntity>`, вызвать `super(repository, MyEntity.class)`. |

**Как добавить новую сущность по этому шаблону:**
1. `Entity extends BaseEntity` (+ `@Entity @Table`).
2. `EntityRepository extends BaseRepository<Entity>` (+ свои `findBy...` при необходимости).
3. `EntityService extends BaseService<Entity>` (+ свои методы).
4. `EntityServiceImpl extends BaseServiceImpl<Entity> implements EntityService` — в конструкторе `super(repository, Entity.class)`.

## Пользователи и аутентификация

### Domain
Путь: `src/main/java/e6isu/obsidian/user/`

| Файл | Назначение |
|---|---|
| `User.java` | JPA-сущность пользователя (`users`): username, email, password (bcrypt-хэш), role, enabled, accountNonLocked, credentialsNonExpired, createdAt. |
| `Role.java` | Enum ролей: `USER`, `ADMIN`. |
| `UserRepository.java` | `extends BaseRepository<User>`: `findByUsername`, `existsByUsername`, `existsByEmail`. |
| `UserService.java` / `UserServiceImpl.java` | `extends BaseService<User>` + `getByUsername`, `existsByUsername`, `existsByEmail`. |
| `UserPrincipal.java` | Адаптер `User` → `UserDetails` (Spring Security не знает про JPA-сущность напрямую). |

### Security
Путь: `src/main/java/e6isu/obsidian/security/`

| Файл | Назначение |
|---|---|
| `SecurityConfig.java` | `SecurityFilterChain`, `PasswordEncoder` (BCrypt), `DaoAuthenticationProvider`, `AuthenticationManager`, stateless-сессии, публичные пути (`/api/auth/**`, swagger). |
| `CustomUserDetailsService.java` | `UserDetailsService` — загружает `User` по username и оборачивает в `UserPrincipal`. |
| `jwt/JwtService.java` | Генерация и валидация JWT (HMAC-SHA, секрет/TTL из `application.yaml`). |
| `jwt/JwtAuthenticationFilter.java` | `OncePerRequestFilter`: читает `Authorization: Bearer ...`, кладет `Authentication` в `SecurityContextHolder`. |

### Auth API
Путь: `src/main/java/e6isu/obsidian/auth/`

| Файл | Назначение |
|---|---|
| `AuthController.java` | `POST /api/auth/register`, `POST /api/auth/login`. Аннотирован Swagger (`@Tag`, `@Operation`, `@ApiResponse`). |
| `AuthService.java` / `AuthServiceImpl.java` | Логика регистрации (проверка уникальности username/email, хэширование пароля, выдача JWT) и логина (через `AuthenticationManager`). |
| `dto/RegisterRequest.java` | username, email, password (+ bean-validation, `@Schema` для Swagger). |
| `dto/LoginRequest.java` | username, password. |
| `dto/AuthResponse.java` | token, tokenType ("Bearer"), username. |

### OpenAPI / Swagger
Путь: `src/main/java/e6isu/obsidian/config/OpenApiConfig.java` — описывает security scheme `bearerAuth` (JWT) для Swagger UI, чтобы фронт мог авторизовываться прямо из документации.

## Точки входа
- `src/main/java/e6isu/obsidian/ObsidianApplication.java` — main-класс Spring Boot.
- Swagger UI: `http://localhost:8090/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8090/v3/api-docs`

## Журнал изменений (кратко, для контекста)
- Добавлен generic-слой `common` (BaseEntity/BaseRepository/BaseService/BaseServiceImpl).
- Добавлена сущность `User` + регистрация/логин через `UserDetailsService` и JWT.
- Подключен Swagger (springdoc-openapi) с поддержкой Bearer-авторизации.