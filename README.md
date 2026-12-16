# GestionDeCine: API REST (Etapa 1: back-end y persistencia)

TPO de **Aplicaciones Interactivas (UADE, 2° cuatrimestre 2026)**. Back-end de un sistema de gestión de cine con funcionalidad de e-commerce: catálogo de películas, salas y butacas, programación de funciones, compra y cancelación de entradas, y programa de socios.

Stack: **Java 25 + Spring Boot 4.1 (Web MVC, Data JPA, Validation) + MySQL 8**, más Lombok.
Arquitectura cliente-servidor: `Front-end → HTTP/JSON → API Spring → JDBC → MySQL`.

## Documentación

| Documento | Contenido |
|---|---|
| [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) | Capas, recorrido de un request, responsabilidad de cada clase, MVC, patrones, cómo mover el servidor |
| [docs/MODELO_DATOS.md](docs/MODELO_DATOS.md) | Diagrama ER, PK, relaciones JPA, borrados, cascadas, fetch, `validate` vs `update` vs `create` |
| [docs/ENDPOINTS.md](docs/ENDPOINTS.md) | Cada endpoint con body, respuesta y códigos de estado |
| [docs/REGLAS_NEGOCIO.md](docs/REGLAS_NEGOCIO.md) | Cada regla, dónde está implementada y qué error devuelve |
| [docs/ANOTACIONES_Y_SINTAXIS.md](docs/ANOTACIONES_Y_SINTAXIS.md) | Glosario de anotaciones (Spring, JPA, Validation, Lombok) con ejemplos del código |
| [docs/PREGUNTAS_DEFENSA.md](docs/PREGUNTAS_DEFENSA.md) | Respuestas a las preguntas guía de la cátedra + 10 preguntas extra |
| [docs/CAMBIOS_API.md](docs/CAMBIOS_API.md) | Cambios de contrato respecto de la versión anterior (para el front) |
| [docs/AUDITORIA.md](docs/AUDITORIA.md) | Diagnóstico inicial y estado final de cada requisito de la rúbrica |
| [database/README.md](database/README.md) | Cómo crear la base con los scripts (Workbench o consola) |
| [docs/cine-api.postman_collection.json](docs/cine-api.postman_collection.json) | Colección Postman con 75 requests (variable `baseUrl`) |

## Requisitos

- **JDK 25** (`java -version`). Maven no hace falta: se usa el wrapper `mvnw` / `mvnw.cmd`.
- **MySQL Server 8** corriendo (por defecto en `localhost:3306`).

## 1. Crear la base de datos

La base **no la crea Spring**: se crea con los scripts de `database/` (la app usa `ddl-auto=validate`, que solo verifica). Ver [database/README.md](database/README.md).
1. En MySQL Workbench: **File → Open SQL Script → `database/01_schema.sql` → ejecutar ⚡**.
2. Lo mismo con **`database/02_datos.sql`**.

Correr `01` de nuevo **resetea** la base. Conviene correr 01 + 02 el día de la demo, porque las funciones de prueba tienen fechas relativas a "hoy".

## 2. Configurar las variables de entorno

Todo lo que cambia entre equipos se lee de variables de entorno (lista completa en `src/main/resources/application.properties.example`):

| Variable | Default | Para qué |
|---|---|---|
| `DB_PASSWORD` | *(vacía)* | Password de MySQL. **No está en el repo**: hay que definirla |
| `DB_USERNAME` | `root` | Usuario de MySQL |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `3306` / `gestioncine` | Dónde está la base |
| `PORT` | `8080` | Puerto de la API |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000,http://127.0.0.1:5500` | URLs del front que pueden llamar a la API |
| `SHOW_SQL` | `true` | Mostrar en consola el SQL que genera Hibernate |
| `MAIL_USERNAME` | *(vacía)* | Cuenta **remitente** del cine (desde dónde salen los mails). El comprobante le llega a **cada usuario en su propio mail** (`Usuario.mail`). Vacía: el mail no se envía, se escribe en la consola |
| `MAIL_PASSWORD` | *(vacía)* | **Contraseña de aplicación** de Google (cuenta con verificación en 2 pasos → Seguridad → Contraseñas de aplicaciones). No es la contraseña normal |
| `MAIL_HOST` / `MAIL_PORT` | `smtp.gmail.com` / `587` | Servidor SMTP, si no se usa Gmail |
| `CINE_NOMBRE` | `GestionDeCine` | Nombre del cine que ve el usuario como remitente del mail (`Nombre <cuenta>`), en el asunto y en la firma |

La cuenta de mail también se puede cargar sin variables de entorno: copiar `mail-local.properties.example` como `mail-local.properties` (en la raíz del proyecto, ignorado por git) y completarlo.

Windows (permanente): *Configuración → Sistema → Variables de entorno*, o en PowerShell `setx DB_PASSWORD "miPassword"` (y abrir una terminal nueva).

## 3. Ejecutar

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```
O desde el IDE, ejecutando `GestionDeCineApplication`. Cuando aparece `Started GestionDeCineApplication`, la API responde en **http://localhost:8080** (por ejemplo, `http://localhost:8080/api/peliculas`).

Errores comunes al arrancar:
- `Access denied for user 'root'`: falta `DB_PASSWORD` o es incorrecta.
- `Unknown database 'gestioncine'`: no se corrió `01_schema.sql`.
- `Schema-validation: missing column/table`: las tablas no coinciden con las entidades. Correr de nuevo los scripts de `database/`.
- `Communications link failure`: MySQL no está corriendo.

## 4. Probar

- **Tests automáticos:** `./mvnw clean test`. Son 45 tests: reglas de negocio con Mockito (incluido el mail del comprobante), validación del mail, controller con MockMvc y `contextLoads` contra la base MySQL ya creada (necesita MySQL y `DB_PASSWORD`).
- **Manual:** importar `docs/cine-api.postman_collection.json` en Postman. La carpeta **"1. Flujo de compra (demo)"** recorre el caso completo en orden.

### Demo en 5 pasos
1. Correr `database/01_schema.sql` y `database/02_datos.sql` en Workbench.
2. `./mvnw spring-boot:run` y esperar a que aparezca `Started GestionDeCineApplication`.
3. En Postman, importar la colección y abrir la carpeta "1. Flujo de compra (demo)".
4. Ejecutar en orden: cartelera → funciones de Interstellar → mapa de butacas → comprar A1 y A2 (**201**, total 9000) → otro cliente intenta A2 (**409**) → cancelar (**200**) → mapa de butacas (A1 y A2 libres otra vez) → el otro cliente compra A2 (**201**).
5. Mostrar algún error de validación (**400**), un id inexistente (**404**) y una función superpuesta (**409**) desde las otras carpetas. Con `SHOW_SQL=true` se ve en la consola el SQL que ejecuta Hibernate.

## 5. Estructura del proyecto

```
database/                 01_schema.sql (tablas), 02_datos.sql (datos de prueba), README
docs/                     documentación y colección Postman
src/main/java/com/example/GestionDeCine/
├── GestionDeCineApplication.java   punto de entrada (main)
├── config/        CorsConfig: CORS configurable por properties
├── controller/    capa HTTP (@RestController): recibe, valida con @Valid, delega, responde
├── dto/           *RequestDTO (entrada validada) y *ResponseDTO (salida); ErrorResponseDTO
├── exception/     excepciones propias + GlobalExceptionHandler (@RestControllerAdvice)
├── mapper/        conversión entidad <-> DTO escrita a mano
├── model/         entidades JPA (@Entity) y enums
├── repository/    DAO: interfaces JpaRepository
└── service/       reglas de negocio (@Service, @Transactional)
    └── interfaces/  contratos de los services
src/main/resources/application.properties   configuración (lee variables de entorno)
src/test/java/...                           tests (Mockito, MockMvc, contexto completo)
```

## 6. Anotaciones usadas y qué beneficio tienen

Una anotación (`@Algo`) es una marca sobre una clase, método, atributo o parámetro. No hace nada por sí sola: la lee una herramienta (Spring, Hibernate, Lombok, JUnit) y en base a ella genera o configura código. El beneficio general es **menos código repetitivo y configuración declarativa**: se dice *qué* se quiere y el framework resuelve *cómo*. El detalle con ejemplos está en [docs/ANOTACIONES_Y_SINTAXIS.md](docs/ANOTACIONES_Y_SINTAXIS.md).

### Spring Boot y configuración

| Anotación | Dónde se usa | Beneficio |
|---|---|---|
| `@SpringBootApplication` | `GestionDeCineApplication` | Arranca toda la aplicación con una sola anotación: configura Tomcat, la conexión a la base y JPA, y busca los componentes del proyecto |
| `@Configuration` | `CorsConfig` | Marca una clase de configuración. La configuración queda en código Java y no en archivos XML |
| `@Value` | `CorsConfig` | Lee un valor de `application.properties` (que a su vez lo toma de una variable de entorno). Cambiar la configuración no requiere tocar código |

### Capas (beans de Spring)

| Anotación | Dónde se usa | Beneficio |
|---|---|---|
| `@RestController` | `controller/*` | El objeto que devuelve cada método se convierte solo a JSON. No hay que armar la respuesta a mano |
| `@Service` | `service/*` | Registra la clase como bean de la capa de negocio. Spring crea una sola instancia y la inyecta donde haga falta |
| `@Repository` | `repository/*` | Marca la capa de acceso a datos y traduce los errores de la base a excepciones de Spring |
| `@Transactional` | Métodos de los services | Todo el método se ejecuta en una transacción: si algo falla, se deshace todo (por ejemplo, no queda un ticket sin sus entradas). `readOnly = true` en las consultas optimiza la lectura |
| `@Override` | Services que implementan su interfaz | El compilador avisa si el método no coincide con el de la interfaz |

### Endpoints HTTP

| Anotación | Dónde se usa | Beneficio |
|---|---|---|
| `@RequestMapping` | Sobre cada controller | Define la ruta base una sola vez (`/api/peliculas`) para todos los endpoints de la clase |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` | Métodos de los controllers | Asocian cada método a un verbo HTTP y una ruta de forma clara y legible |
| `@PathVariable` | `/{id}` | Toma un valor de la URL y lo convierte al tipo del parámetro (si no es un número, el handler responde 400) |
| `@RequestParam` | Filtros de `/api/funciones` | Lee parámetros opcionales de la URL (`?peliculaId=1&fecha=...`) |
| `@DateTimeFormat` | Filtro `fecha` | Indica el formato de la fecha (`yyyy-MM-dd`) para convertir el texto a `LocalDate` |
| `@RequestBody` | POST y PUT | Convierte el JSON del body en un objeto Java (DTO) automáticamente |
| `@Valid` | Junto a `@RequestBody` | Ejecuta las validaciones del DTO antes de entrar al método. Si algo está mal, responde 400 sin llegar al service |

### Manejo de errores

| Anotación | Dónde se usa | Beneficio |
|---|---|---|
| `@RestControllerAdvice` | `GlobalExceptionHandler` | Centraliza el manejo de errores de todos los controllers: no hace falta un `try/catch` en cada endpoint y todos los errores tienen el mismo formato JSON |
| `@ExceptionHandler` | Métodos del handler | Asocia cada tipo de excepción con su código HTTP (404, 409, 401, 400, 500) |

### Validación (Bean Validation, en los `*RequestDTO`)

| Anotación | Beneficio |
|---|---|
| `@NotNull`, `@NotBlank`, `@NotEmpty` | Campo obligatorio (`@NotBlank` además rechaza textos vacíos; `@NotEmpty`, listas vacías) |
| `@Size` | Limita el largo de un texto. Coincide con el largo de la columna en la base |
| `@Positive`, `@PositiveOrZero` | Números mayores a 0 (precio, capacidad) o no negativos (puntos) |
| `@Digits` | Limita enteros y decimales del precio (como `DECIMAL(10,2)`) |
| `@Email` | Verifica que el mail tenga un formato válido |
| `@Past`, `@FutureOrPresent` | Fecha de nacimiento en el pasado y fecha de función no pasada |

El beneficio es que la validación se escribe **una vez**, junto al dato, con su mensaje de error, y no se repite con `if` en cada service.

### JPA / Hibernate (entidades en `model/`)

| Anotación | Beneficio |
|---|---|
| `@Entity`, `@Table` | La clase representa una tabla. Se trabaja con objetos y Hibernate genera el SQL |
| `@Id`, `@GeneratedValue` | Clave primaria autoincremental: la base asigna el id |
| `@Column` | Nombre, largo y obligatoriedad de cada columna. Con `ddl-auto=validate` se compara con la tabla real al arrancar |
| `@UniqueConstraint` | Declara que fila + número + sala no se repite en `asiento` (igual que el `UNIQUE` del script SQL) |
| `@Enumerated(EnumType.STRING)` | Guarda el enum como texto (`CONFIRMADA`) y no como número: más legible y no se rompe si se reordena el enum |
| `@ManyToOne`, `@OneToMany`, `@OneToOne`, `@JoinColumn` | Definen las relaciones entre tablas y su clave foránea. Se navega `funcion.getSala()` sin escribir joins. Con `fetch = LAZY` los datos relacionados se cargan solo si se usan |

### Spring Data JPA (repositorios)

| Anotación | Beneficio |
|---|---|
| `@Query` | Consulta en JPQL para casos que no se resuelven con el nombre del método (filtros opcionales, cartelera) |
| `@EntityGraph` | Trae las relaciones necesarias en una sola consulta: evita el problema N+1 en el historial y el comprobante |
| `@Lock(PESSIMISTIC_WRITE)` | Bloquea la fila de la función durante la compra (`SELECT ... FOR UPDATE`): dos personas no pueden comprar la misma butaca al mismo tiempo |

### Lombok

| Anotación | Beneficio |
|---|---|
| `@Getter`, `@Setter` | Generan getters y setters de las entidades al compilar |
| `@Data` | En los DTOs: getters, setters, `toString`, `equals` y `hashCode` en una sola anotación |
| `@NoArgsConstructor`, `@AllArgsConstructor` | Constructor vacío (lo necesitan JPA y Jackson) y constructor con todos los campos (lo usan los mappers) |

En las entidades se usa `@Getter`/`@Setter` y no `@Data`, porque el `toString` y el `hashCode` de `@Data` recorrerían las relaciones y podrían entrar en un bucle infinito.

### Jackson (JSON)

| Anotación | Beneficio |
|---|---|
| `@JsonProperty("isSocio")` | Fija el nombre del campo en el JSON. Sin ella, Jackson lo llamaría `socio` |

### Tests (JUnit 5 y Mockito)

| Anotación | Beneficio |
|---|---|
| `@Test` | Marca un método como caso de prueba |
| `@BeforeEach` | Prepara datos antes de cada test, así no se repiten |
| `@ExtendWith(MockitoExtension.class)` | Activa Mockito en la clase de test |
| `@Mock` | Crea un repositorio falso: se prueba la lógica del service sin usar la base |
| `@InjectMocks` | Crea el service real y le inyecta los mocks |
| `@SpringBootTest` | Levanta la aplicación completa para verificar que todo arranca y que las entidades coinciden con las tablas |

## Fuera del alcance de la Etapa 1

- **Autenticación y autorización con Spring Security**: el login compara la password en texto plano y no emite token. Cualquiera puede llamar a cualquier endpoint.
- **Front-end**: es la Etapa 2. Va a consumir esta API por HTTP sin tocar la base.
