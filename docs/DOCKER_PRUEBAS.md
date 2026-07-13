# Docker — Revisión y pruebas de EventProject

Guía para verificar que la dockerización del backend funciona correctamente.

---

## Revisión de la configuración

### Correcto

| Archivo | Estado | Notas |
|---------|--------|-------|
| [`docker-compose.yml`](../docker-compose.yml) | OK | Orquesta `mysql` + `app`, healthcheck, volumen persistente y `depends_on` |
| [`Dockerfile`](../Dockerfile) | OK | Build multi-etapa (JDK compila, JRE ejecuta) |
| [`.dockerignore`](../.dockerignore) | OK | Excluye `target/`, `.git`, `.env`, etc. |
| [`application-docker.properties`](../src/main/resources/application-docker.properties) | OK | Apunta a `mysql:3306` (nombre del servicio en la red Docker) |
| [`.env.example`](../.env.example) | OK | Plantilla de variables sin secretos reales |
| [`.gitignore`](../.gitignore) | OK | Ignora `.env` |

### Corregido durante la revisión

- **`Dockerfile` faltaba** en el repositorio. Sin él, `docker compose up --build` falla. Se ha recreado según el plan.

### Requisitos previos

1. **Docker Desktop** instalado y **en ejecución** (icono de ballena en la barra de macOS).
2. Archivo **`.env`** en la raíz del proyecto (copia desde `.env.example` y rellena valores reales).
3. **MySQL de XAMPP detenido** si usas el puerto `3306` (conflicto con el contenedor MySQL).

### Verificación rápida de Docker

```bash
docker --version
docker compose version
docker ps
```

Si `docker ps` devuelve error de conexión al socket, abre Docker Desktop y espera a que arranque.

### Validar configuración sin levantar contenedores

```bash
cd /ruta/a/EventProject
docker compose config
```

Debe mostrar los servicios `mysql` y `app` con las variables del `.env` resueltas (sin errores).

---

## Prueba 1 — Construir y levantar el stack

**Objetivo:** Comprobar que la imagen se construye y ambos contenedores arrancan.

```bash
cd /ruta/a/EventProject
docker compose up --build -d
```

**Resultado esperado:**

- Build de Maven dentro de Docker termina sin errores.
- Contenedor `mysql` pasa a estado `healthy`.
- Contenedor `app` queda en ejecución.

**Verificar estado:**

```bash
docker compose ps
```

Salida esperada (ejemplo):

```text
NAME                  STATUS                   PORTS
eventproject-app-1    Up                       0.0.0.0:8080->8080/tcp
eventproject-mysql-1  Up (healthy)             0.0.0.0:3306->3306/tcp
```

**Ver logs de la aplicación:**

```bash
docker compose logs -f app
```

Busca la línea:

```text
Started EventProjectApplication
```

Para salir de los logs: `Ctrl+C`.

---

## Prueba 2 — Conectividad MySQL

**Objetivo:** Confirmar que MySQL responde y la base `EventProject` existe.

```bash
docker compose exec mysql mysql -uroot -p"${MYSQL_ROOT_PASSWORD:-root}" -e "SHOW DATABASES;"
```

(O introduce la contraseña manualmente si no exportas la variable.)

**Resultado esperado:** Lista de bases de datos que incluye `EventProject`.

**Probar conexión desde el host (opcional):**

```bash
mysql -h 127.0.0.1 -P 3306 -uroot -p -e "SELECT 1;"
```

---

## Prueba 3 — API HTTP (endpoint público)

**Objetivo:** Verificar que Spring Boot responde en el puerto 8080.

`/actuator/health` requiere autenticación en este proyecto. Usa un endpoint público:

```bash
curl -i http://localhost:8080/reset-password.html
```

**Resultado esperado:** `HTTP/1.1 200` y contenido HTML del formulario de reset.

---

## Prueba 4 — Crear usuario (integración app + BD)

**Objetivo:** Comprobar que la app escribe en MySQL dentro de Docker.

```bash
curl -i -X POST http://localhost:8080/createUser \
  -H "Content-Type: application/json" \
  -d '{
    "username": "docker_test",
    "email": "docker@test.com",
    "password": "Test1234!",
    "role": "USER"
  }'
```

**Resultado esperado:** `HTTP/1.1 200` o `201` (según implementación del controlador).

**Comprobar en MySQL:**

```bash
docker compose exec mysql mysql -uroot -p"${MYSQL_ROOT_PASSWORD:-root}" \
  -e "USE EventProject; SELECT username, email FROM \`user\` WHERE username='docker_test';"
```

**Nota:** El endpoint `/createUser` tiene rate limit (5 peticiones/hora por IP). No repitas la prueba muchas veces seguidas.

---

## Prueba 5 — Login con el usuario creado

**Objetivo:** Verificar autenticación JWT end-to-end.

```bash
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "docker_test",
    "password": "Test1234!"
  }'
```

**Resultado esperado:** `HTTP/1.1 200` con un token JWT en el cuerpo de la respuesta.

---

## Prueba 6 — Persistencia del volumen

**Objetivo:** Confirmar que los datos de MySQL sobreviven al reinicio de contenedores.

1. Crea un usuario (Prueba 4) o verifica que `docker_test` existe.
2. Para los contenedores sin borrar el volumen:

```bash
docker compose down
docker compose up -d
```

3. Espera a que la app arranque (`docker compose logs -f app`).
4. Repite la Prueba 5 (login). Si el usuario sigue existiendo, el volumen `mysql_data` funciona.

**Para empezar de cero (borra datos):**

```bash
docker compose down -v
```

---

## Prueba 7 — Variables de entorno

**Objetivo:** Confirmar que el perfil `docker` y las variables del `.env` se aplican.

```bash
docker compose exec app printenv | grep -E 'SPRING_PROFILES_ACTIVE|SPRING_DATASOURCE'
```

**Resultado esperado:**

```text
SPRING_PROFILES_ACTIVE=docker
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=root
```

(La contraseña debe coincidir con `MYSQL_ROOT_PASSWORD` de tu `.env`.)

---

## Prueba 8 — Volúmenes Docker

**Objetivo:** Verificar que el volumen de datos existe.

```bash
docker volume ls | grep eventproject
docker volume inspect eventproject_mysql_data
```

---

## Comandos útiles de mantenimiento

```bash
# Parar sin eliminar contenedores
docker compose stop

# Parar y eliminar contenedores (datos persisten)
docker compose down

# Reconstruir solo la app tras cambios de código
docker compose up --build app -d

# Ver logs de MySQL
docker compose logs -f mysql

# Entrar al shell del contenedor de la app
docker compose exec app sh
```

---

## Errores frecuentes

| Error | Causa probable | Solución |
|-------|----------------|----------|
| `failed to connect to the docker API` | Docker Desktop no está corriendo | Abrir Docker Desktop |
| `port is already allocated` en 3306 | XAMPP MySQL activo | Parar MySQL en XAMPP o cambiar en `docker-compose.yml` a `"3307:3306"` |
| `port is already allocated` en 8080 | App local o otro servicio en 8080 | Parar `./mvnw spring-boot:run` u otro proceso |
| App reinicia en bucle | MySQL no listo o credenciales incorrectas | Revisar logs: `docker compose logs app` y `.env` |
| Build falla en Maven | Sin red o dependencias | Comprobar conexión a internet y reintentar `docker compose build --no-cache` |
| `429 Too Many Requests` en pruebas | Rate limit | Esperar o usar otro endpoint público (`/reset-password.html`) |

---

## Checklist resumido

- [ ] Docker Desktop en ejecución
- [ ] `.env` configurado en la raíz
- [ ] XAMPP MySQL detenido (si aplica)
- [ ] `docker compose up --build -d` sin errores
- [ ] `docker compose ps` muestra `mysql` healthy y `app` up
- [ ] Logs muestran `Started EventProjectApplication`
- [ ] `curl` a `/reset-password.html` devuelve 200
- [ ] `POST /createUser` crea usuario en BD
- [ ] `POST /login` devuelve JWT
- [ ] Tras `docker compose down` + `up`, los datos persisten

---

## Notas de seguridad

- No subas `.env` al repositorio (ya está en `.gitignore`).
- Los secretos de `application.properties` local no se copian a la imagen gracias a `.dockerignore` y al uso de variables de entorno en compose.
- En producción, no expongas el puerto `3306` al host y usa un gestor de secretos.
