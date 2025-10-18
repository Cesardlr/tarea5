# JWT Books Client - GUI Java

GUI Java (Swing) que consume el microservicio Flask con JWT/Redis y catálogo XML.

## Estructura del proyecto

```
jgui-books/
├── src/
│   └── JwtBooksClient.java        # GUI Java (Swing) + cliente HTTP
├── README.md
└── pom.xml                        # (opcional, si usas Maven)
```

## Requisitos

- **JDK 17+** (Temurin recomendado)
  - Windows: `winget install EclipseAdoptium.Temurin.17.JDK`
  - Verifica: `"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" -version`
- **Backend** ya corriendo en `http://127.0.0.1:5000` (Flask + JWT + Redis + MariaDB)
- Redis/MariaDB locales como en las tareas previas

## Compilar y ejecutar

### Opción 1: Compilación directa (recomendado)

En la carpeta `src`:

```bash
# Compilación (genera JwtBooksClient.class en src)
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\javac.exe" JwtBooksClient.java

# Ejecución
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" JwtBooksClient
```

### Opción 2: Con Maven

```bash
# Compilar
mvn -q -DskipTests=true package

# Ejecutar
java -cp target/classes JwtBooksClient
```

## Funcionalidades

### 🔐 Autenticación (Tab Auth)

- **Register**: Registro de nuevos usuarios
- **Login**: Inicio de sesión con JWT
- **Refresh Token**: Renovación automática de tokens
- **Logout**: Cierre de sesión
- **Token Info**: Visualización del payload JWT decodificado

### 📚 Gestión de Libros (Tab Books)

- **GET Operations**:
  - Obtener todos los libros
  - Buscar por ISBN
  - Filtrar por formato
  - Filtrar por autor
- **CRUD Operations**:
  - Crear nuevo libro
  - Actualizar libro existente
  - Eliminar libro
- **Tabla XML**: Parseo automático de respuestas XML a tabla

### ⚙️ Configuración (Tab Config)

- **Host/Puerto**: Configuración del backend
- **Endpoints**: Personalización de rutas API
- **Tokens Manuales**: Pegado de tokens para testing
- **Persistencia**: Configuración guardada en preferencias del sistema

### 📊 Monitoreo (Tab Log)

- **Semaforo de Salud**: Estado del backend (Verde/Amarillo/Rojo)
- **Log de Requests**: Headers, body, respuestas
- **Guardar Log**: Exportar logs a archivo

## Variables de configuración

En la pestaña **Config**:

- **IP/Puerto**: `127.0.0.1:5000` (por defecto)
- **Endpoints**:
  - Auth: `/auth`
  - Books: `/api/books`
  - Health: `/health`
- **Tokens**: Pegado manual para testing parcial

## Flujo de prueba (paso a paso)

1. **Verificar Backend**: El semáforo debe estar en verde
2. **Register** → **Login** (tokens se guardan automáticamente)
3. **GET /api/books** (tabla se llena con datos XML)
4. **CRUD Operations**: Crear, actualizar, eliminar libros
5. **Token Refresh**: Automático en caso de 401
6. **Logs**: Revisar requests/responses en tiempo real

## Checklist de aceptación

- [ ] ✅ GUI muestra **semaforo** y responde con **verde** cuando `/ping` OK
- [ ] ✅ **Login/Refresh/Logout** funcionales, tokens persistidos en preferencias
- [ ] ✅ **GET** de libros en **XML** → **parseo DOM** → tabla (ISBN, título, autores, año, género, precio, stock, formato)
- [ ] ✅ **CRUD** protegido con **JWT** (Bearer) y manejo de 401 con **auto-refresh**
- [ ] ✅ **Log** con headers/body y opción para **Guardar log**

## Errores típicos y soluciones

### 401 recurrente

- Confirma que el backend registra `jti` en allowlist (Redis)
- Verifica que la GUI manda `Authorization: Bearer <access>`
- Revisa que el token no haya expirado

### No parsea XML

- La estructura debe traer `<book ...>` con subetiquetas (`title`, `author`, etc.)
- Ajusta `parseBooksXml()` si cambió la estructura del XML

### No conecta

- Revisa IP/puerto en Config
- Backend debe estar en `127.0.0.1:5000`
- Verifica que Redis y MariaDB estén corriendo

### Java no arranca

- Compila primero: `javac JwtBooksClient.java`
- Ejecuta desde el mismo directorio si no usas paquetes
- Verifica que tengas JDK 17+

## Características técnicas

- **HTTP Client**: `java.net.http.HttpClient` (JDK 11+)
- **XML Parser**: `javax.xml.parsers.DocumentBuilder` (JDK estándar)
- **JWT Decoding**: `java.util.Base64` (JDK estándar)
- **Preferences**: `java.util.prefs.Preferences` (persistencia local)
- **GUI**: `javax.swing` (Swing estándar)

## Opcionales útiles (mejoras futuras)

- **Maven/Gradle** + **Jacoco** para test coverage y empaquetado
- Reemplazar parser JSON casero por **Jackson** (com.fasterxml.jackson)
- Cachear último XML en archivo para modo "offline"
- Añadir botón **"Copiar cURL"** del último request
- Implementar **WebSocket** para updates en tiempo real
- Añadir **validación de formularios** más robusta

## Troubleshooting

### Logs detallados

Todos los requests/responses se muestran en el tab **Log**. Revisa:

- Status codes
- Headers de autorización
- Body de requests/responses
- Errores de conexión

### Tokens JWT

- Los tokens se decodifican automáticamente para mostrar el payload
- Refresh automático en caso de 401
- Persistencia en preferencias del sistema

### Backend Health

- Ping automático cada vez que se hace una operación
- Semaforo visual: Verde (OK), Rojo (Error)
- Timeout de 5 segundos para ping
