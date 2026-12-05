# learn-java-advanced-26-q4-hw4

Multi-module Maven project for the Java Advanced homework series. The reactor
(`pom.xml`) aggregates two independent Spring Boot applications:

| Module | Tasks | What it is |
|---|---|---|
| [`security-app`](security-app) | 1–11 | User authentication/authorization app: JPA-backed users, role-based access control, login throttling/lockout, Postgres dev setup. |
| [`secret-provider`](secret-provider) | 12–14 | One-time "secret" message sharing app secured by form login. |

Build everything from the root:

```bash
mvn clean install
```

Build/test a single module (with its dependencies):

```bash
mvn -pl security-app -am test
mvn -pl secret-provider -am test
```

---

## Tasks 1–11 — `security-app` module

Package root: `indira.yessimova.learn.securityapp` ([source](security-app/src/main/java/indira/yessimova/learn/securityapp)).

1. **Spring Boot bootstrap** — `HomeTask4` ([HomeTask4.java](security-app/src/main/java/indira/yessimova/learn/securityapp/HomeTask4.java)) is the `@SpringBootApplication` entry point.

2. **User persistence (JPA entity)** — `User` ([User.java](security-app/src/main/java/indira/yessimova/learn/securityapp/db/entity/User.java)) is a `users` table entity with `id`, unique `email`, BCrypt-hashed `password`, failed-login `attempts` counter, and a `blockUntil` timestamp.

3. **Roles/permissions model** — `Permissions` enum ([Permissions.java](security-app/src/main/java/indira/yessimova/learn/securityapp/db/enums/Permissions.java)) defines `VIEW_INFO` and `VIEW_ADMIN`. Permissions are stored as an `@ElementCollection` (separate `permissions` join table) on `User` and mapped to Spring Security authorities as `ROLE_<name>`.

4. **Repository layer** — `UserRepository` ([UserRepository.java](security-app/src/main/java/indira/yessimova/learn/securityapp/db/repo/UserRepository.java)) extends `JpaRepository<User, Integer>` with `findByEmail` and a query to list currently-locked users (`findAllByBlockUntilIsNotNullAndBlockUntilIsAfter`).

5. **Request DTOs with validation** — `CreateUserDto` ([CreateUserDto.java](security-app/src/main/java/indira/yessimova/learn/securityapp/model/CreateUserDto.java)) uses `@NotNull`/`@NotEmpty` on email, password and permissions; `LoginDto` ([LoginDto.java](security-app/src/main/java/indira/yessimova/learn/securityapp/model/LoginDto.java)) is a simple login record.

6. **Service layer** — `UserService` / `UserServiceImpl` ([UserServiceImpl.java](security-app/src/main/java/indira/yessimova/learn/securityapp/service/UserServiceImpl.java)) encapsulates registration (BCrypt-encodes the password, strength 12), login-success/login-failure bookkeeping, and locked-user lookup.

7. **Startup data seeding (event-driven, not `CommandLineRunner`)** — `ApplicationGenericEventListener` ([ApplicationGenericEventListener.java](security-app/src/main/java/indira/yessimova/learn/securityapp/hooks/ApplicationGenericEventListener.java)) listens for `ApplicationReadyEvent` and registers three demo users once the app is accepting traffic: `first@example.com` / `first` (`VIEW_INFO`), `second@example.com` / `second` (both roles), `third@example.com` / `third` (`VIEW_ADMIN`).

8. **Spring Security configuration** — `SecurityConfig` ([SecurityConfig.java](security-app/src/main/java/indira/yessimova/learn/securityapp/security/SecurityConfig.java)) wires:
   - a custom `UserDetailsService` backed by `UserRepository`, marking an account non-locked only while `blockUntil` is empty/in the past;
   - URL-based authorization: `/about`, `/login`, `/error`, `/css/**`, `/js/**` are public; `GET /info` requires `VIEW_INFO`; `GET /admin` and `GET /locklist` require `VIEW_ADMIN`; everything else just needs authentication;
   - form login with custom success/failure handlers (redirects to `/admin` or `/info` depending on role on success; sets a custom error message in the session on failure);
   - `BCryptPasswordEncoder` (strength 12) as the password encoder.

9. **Brute-force login throttling / account lockout** — `UserServiceImpl.loginFailed` increments `attempts` on each bad login and locks the account for 5 minutes (`blockUntil = now + 5m`) after 3 consecutive failures; `loggedIn` clears `attempts`/`blockUntil` on a successful login. The custom `AuthenticationFailureHandler` surfaces a "User is temporary blocked" message when this trips.

10. **Web/REST endpoints** — `GenericController` ([GenericController.java](security-app/src/main/java/indira/yessimova/learn/securityapp/controllers/GenericController.java)):
    - `GET /login` — renders the login form (Thymeleaf).
    - `GET /about` — public JSON endpoint with app metadata.
    - `GET /info` — JSON endpoint gated behind `VIEW_INFO`.
    - `GET /admin` — JSON endpoint gated behind `VIEW_ADMIN`.
    - `GET /locklist` — Thymeleaf page (gated behind `VIEW_ADMIN`) listing currently locked-out users ([locklist.html](security-app/src/main/resources/templates/locklist.html)).
    - Model attributes `hasViewAdmin` / `hasViewInfo` are exposed to every view so templates can conditionally render admin-only links.

11. **Local Postgres dev environment, profile config and tests** — [`development/docker-compose.yaml`](security-app/development/docker-compose.yaml) + `development/initdb/*.sql` spin up a local Postgres 17 for the `dev` profile; [`application.yml`](security-app/src/main/resources/application.yml) configures the `dev` datasource/Hikari pool/JPA dialect from environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). `GenericControllerInfoTest` ([GenericControllerInfoTest.java](security-app/src/test/java/indira/yessimova/learn/securityapp/controllers/GenericControllerInfoTest.java)) is a `@WebMvcTest` security slice test verifying `/info` returns 200 for a `VIEW_INFO` user, 403 for a `VIEW_ADMIN`-only user, and a redirect for an anonymous request.

> Note: the module's Maven `<description>` also mentions OAuth2/JWT, Flyway and Actuator — these are not currently present as dependencies/code in this module (see [`security-app/pom.xml`](security-app/pom.xml)) and are not covered above, which only documents what is actually implemented today.

---

## Tasks 12–14 — `secret-provider` module

Package root: `indira.yessimova.learn.secretprovider` ([source](secret-provider/src/main/java/indira/yessimova/learn/secretprovider)). See also the module's own [README](secret-provider/README.md) for a user-facing walkthrough.

12. **Form-login security with in-memory users** — `SecurityConfig` ([SecurityConfig.java](secret-provider/src/main/java/indira/yessimova/learn/secretprovider/SecurityConfig.java)) defines two in-memory accounts, `sender` and `receiver` (both password `admin`, role `STANDARD`), via `InMemoryUserDetailsManager`, with `BCryptPasswordEncoder` (strength 12). `/login`, `/error`, `/css/**`, `/js/**` are public; everything else requires authentication; successful login redirects to `/home`.

13. **One-time secret message send/read flow** — `GenericController` ([GenericController.java](secret-provider/src/main/java/indira/yessimova/learn/secretprovider/GenericController.java)):
    - `POST /send` — accepts a `message` + `appUrl`, stores the message in memory keyed by a random UUID, and logs the generated one-time read link (`log.info("Sending message [{}] to receiver", url)`).
    - `GET /read/{id}` — validates `id` as a UUIDv4 (regex `@Pattern`), removes and returns the message from the in-memory store (or `"404 Message Not Found"` if already read/unknown), so each link can only be consumed once.
    - `GET /home` — renders the send/read form page.
    - **Caveat (documented in the module README):** the read URL is only ever surfaced via application logs — anyone with log access can read it, so logs must be treated as sensitive for this app.

14. **Containerization** — [`Dockerfile`](secret-provider/Dockerfile) packages the built jar on `eclipse-temurin:17-jre`, exposing port `8080`:
    ```bash
    mvn clean package -DskipTests
    docker build -t secret-provider .
    docker run -p 8080:8080 secret-provider
    ```

---

## Repository layout

```
.
├── pom.xml                 # reactor/aggregator POM (packaging=pom)
├── security-app/           # tasks 1-11
│   ├── pom.xml
│   ├── development/        # docker-compose + initdb SQL for local Postgres
│   └── src/
└── secret-provider/        # tasks 12-14
    ├── pom.xml
    ├── Dockerfile
    └── src/
```
