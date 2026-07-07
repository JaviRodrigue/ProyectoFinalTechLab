# TechLab E-commerce API

Backend RESTful para sistema de e-commerce desarrollado con **Spring Boot 3 + Spring Security + JWT + MySQL**.

## Requisitos

- **Java 17** o superior
- **MySQL** 8+
- **Maven** (o usar `mvnw.cmd` incluido)

## Configuración

### 1. Crear base de datos en MySQL

```sql
CREATE DATABASE techlab_db;
```

### 2. Configurar credenciales

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

## Ejecución

```bash
cd backend

# Con Maven
mvn spring-boot:run

# O con el JAR compilado
java -jar target/techlab-backend-1.0.0.jar
```

La API arranca en `http://localhost:8080`.

## Estructura del proyecto

```
com.techlab
├── config/          Seguridad, JWT, CORS
├── model/           Entidades JPA
├── dto/             Objetos de entrada/salida
├── repository/      Repositorios JPA
├── service/         Lógica de negocio
├── controller/      Endpoints REST
├── exception/       Excepciones y manejador global
└── enums/           Enumeraciones (EstadoPedido, Role)
```

## Endpoints

### Autenticación (`/api/auth`)

| Método | Endpoint | Descripción | Token |
|--------|----------|-------------|-------|
| POST | `/api/auth/register` | Registrar usuario (rol USER) | No |
| POST | `/api/auth/login` | Iniciar sesión, devuelve JWT | No |

**Register:**
```json
{ "nombre": "Juan", "email": "juan@mail.com", "password": "123456" }
```

**Login:**
```json
{ "email": "juan@mail.com", "password": "123456" }
```

**Respuesta:**
```json
{ "token": "eyJ...", "email": "juan@mail.com", "role": "USER", "nombre": "Juan" }
```

### Productos (`/api/productos`)

| Método | Endpoint | Descripción | Auth | Rol |
|--------|----------|-------------|------|-----|
| GET | `/api/productos` | Listar productos activos | No | - |
| GET | `/api/productos/{id}` | Obtener detalle | No | - |
| GET | `/api/productos/buscar?nombre=` | Buscar por nombre | No | - |
| POST | `/api/productos` | Crear producto | Sí | ADMIN |
| PUT | `/api/productos/{id}` | Actualizar producto | Sí | ADMIN |
| DELETE | `/api/productos/{id}` | Eliminar (lógica) | Sí | ADMIN |
| GET | `/api/productos/stock-bajo?limite=5` | Alertas stock mínimo | Sí | ADMIN |

**Crear/Actualizar producto:**
```json
{
  "nombre": "Laptop Gamer",
  "descripcion": "Laptop de alta gama",
  "precio": 1499.99,
  "stock": 10,
  "imagenUrl": "https://ejemplo.com/laptop.jpg",
  "categoriaId": 1
}
```

### Categorías (`/api/categorias`)

| Método | Endpoint | Descripción | Auth | Rol |
|--------|----------|-------------|------|-----|
| GET | `/api/categorias` | Listar categorías | No | - |
| GET | `/api/categorias/{id}` | Obtener categoría | No | - |
| POST | `/api/categorias` | Crear categoría | Sí | ADMIN |
| DELETE | `/api/categorias/{id}` | Eliminar (solo sin productos) | Sí | ADMIN |

### Pedidos (`/api/pedidos`)

| Método | Endpoint | Descripción | Auth | Rol |
|--------|----------|-------------|------|-----|
| POST | `/api/pedidos` | Crear pedido | Sí | USER |
| GET | `/api/pedidos/mis-pedidos` | Historial propio | Sí | USER |
| GET | `/api/pedidos` | Listar todos | Sí | ADMIN |
| GET | `/api/pedidos/{id}` | Detalle (propio o ADMIN) | Sí | Cualquiera |
| POST | `/api/pedidos/{id}/confirmar` | Confirmar (dueño) | Sí | USER |
| PUT | `/api/pedidos/{id}/estado` | Cambiar estado | Sí | ADMIN |

**Crear pedido:**
```json
{
  "productos": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

**Estados (máquina de estados):**
```
PENDIENTE → CONFIRMADO → ENVIADO → ENTREGADO
PENDIENTE → CANCELADO
CONFIRMADO → CANCELADO  (restaura stock)
```

Al confirmar un pedido se descuenta el stock automáticamente.

### Usuarios (`/api/usuarios`)

| Método | Endpoint | Descripción | Auth | Rol |
|--------|----------|-------------|------|-----|
| GET | `/api/usuarios` | Listar usuarios | Sí | ADMIN |
| GET | `/api/usuarios/{id}` | Detalle usuario | Sí | ADMIN |
| GET | `/api/usuarios/{id}/pedidos` | Historial de pedidos | Sí | ADMIN |

## Flujo de uso típico

```bash
# 1. Registrar usuario
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Juan","email":"juan@mail.com","password":"123456"}'

# 2. Login (guardar token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"juan@mail.com","password":"123456"}'
# → { "token": "eyJ...", "role": "USER", ... }

# 3. Listar productos
curl http://localhost:8080/api/productos

# 4. Crear un pedido (con token)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Authorization: Bearer eyJ..." \
  -H "Content-Type: application/json" \
  -d '{"productos":[{"productoId":1,"cantidad":2}]}'

# 5. Confirmar el pedido (descuenta stock)
curl -X POST http://localhost:8080/api/pedidos/1/confirmar \
  -H "Authorization: Bearer eyJ..."

# 6. Ver mis pedidos
curl http://localhost:8080/api/pedidos/mis-pedidos \
  -H "Authorization: Bearer eyJ..."
```
