# 🚀 Instrucciones Rápidas - JWT Books Client

## ⚡ Inicio Rápido

### 1. Verificar Java (ya instalado)

```bash
# Verificar instalación
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" -version
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\javac.exe" -version
```

### 2. Compilar y Ejecutar

**Opción A: Scripts automáticos**

```bash
# Windows
compile.bat
run.bat

# Linux/macOS
./compile.sh
./run.sh
```

**Opción B: Comandos manuales**

```bash
cd src
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\javac.exe" JwtBooksClient.java
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" JwtBooksClient
```

**Opción C: Con Maven**

```bash
mvn clean package
java -cp target/classes JwtBooksClient
```

## 🔧 Configuración Inicial

1. **Asegúrate que tu backend Flask esté corriendo en `127.0.0.1:5000`**
2. **Abre la aplicación Java**
3. **Ve a la pestaña "Config"** y verifica:
   - Host: `127.0.0.1`
   - Puerto: `5000`
   - Endpoints: `/auth`, `/api/books`, `/health`
4. **Haz clic en "Save Config"**

## 🧪 Prueba Básica

1. **Pestaña "Auth"**:

   - Registra un usuario nuevo
   - Haz login
   - Verifica que el token aparece en "Token Info"

2. **Pestaña "Books"**:

   - Haz clic en "Get All Books"
   - Verifica que la tabla se llena con datos XML

3. **Pestaña "Log"**:
   - Revisa los requests/responses
   - Verifica que no hay errores 401

## 🚨 Solución de Problemas

### "Java no se reconoce"

- Instala Java 17+ desde https://adoptium.net/
- Agrega JAVA_HOME al PATH del sistema
- Reinicia la terminal

### "Backend: Error (Red)"

- Verifica que Flask esté corriendo en puerto 5000
- Revisa que Redis y MariaDB estén activos
- Prueba `curl http://127.0.0.1:5000/ping`

### "401 Unauthorized"

- Haz login nuevamente
- Verifica que el token se guardó correctamente
- Revisa que el backend tenga el JWT configurado

### "No parsea XML"

- Verifica que el backend devuelva XML válido
- Revisa la estructura del XML en el log
- Asegúrate que tenga elementos `<book>` con subelementos

## 📋 Checklist de Aceptación

- [ ] ✅ Aplicación inicia sin errores
- [ ] ✅ Semaforo muestra "Backend: OK (Green)"
- [ ] ✅ Login/Register funcionan
- [ ] ✅ GET /api/books llena la tabla
- [ ] ✅ CRUD operations funcionan
- [ ] ✅ Log muestra requests/responses
- [ ] ✅ Tokens se persisten entre sesiones

## 🎯 Funcionalidades Principales

- **🔐 Auth**: Register, Login, Refresh, Logout
- **📚 Books**: GET (all/by ISBN/by format/by author), CRUD
- **⚙️ Config**: Host, puerto, endpoints, tokens manuales
- **📊 Log**: Requests, responses, semaforo de salud
- **💾 Persistencia**: Configuración guardada en preferencias

¡Listo para usar! 🎉
