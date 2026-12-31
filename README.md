# 💰 Finanzas Personales API — Backend

API RESTful para la gestión de finanzas personales, control de presupuestos por categoría y análisis financiero asistido por Inteligencia Artificial. Desarrollada como proyecto Full Stack de portafolio.

## 🚀 Tecnologías Utilizadas

* **Lenguaje:** Java 25 (LTS)
* **Framework:** Spring Boot 4 (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
* **Seguridad:** Autenticación Stateless con **JWT (JSON Web Tokens)** y encriptación **BCrypt**
* **Base de Datos:** PostgreSQL
* **Integración IA:** Google Gemini API (`gemini-3.5-flash-lite`) mediante `RestClient`
* **Herramientas:** Maven, Lombok, Git

## 🏗️ Arquitectura del Proyecto

El proyecto sigue una arquitectura en capas limpia separando responsabilidades:

```
src/main/java/com/Altahona/finanzas_api/
├── controller/   # Endpoints REST (@RestController)
├── service/      # Lógica de negocio, transacciones atómicas (@Transactional) e integración IA
├── repository/   # Interfaces Spring Data JPA
├── model/        # Entidades JPA (Usuario, Cuenta, Categoria, Transaccion) y Enums
├── dto/          # Objetos de transferencia de datos (Request / Response)
├── security/     # Filtros JWT, UserDetailsService y configuración CORS/Security
└── exception/    # Manejo global de errores (@RestControllerAdvice)
```

🔌 Endpoints Principales

Autenticación (Públicos)
• POST /api/auth/register — Registro de nuevo usuario y generación de token JWT.
• POST /api/auth/login — Inicio de sesión y obtención de token JWT.

Gestión Financiera (Protegidos — Requieren Authorization: Bearer <token>)
• GET /api/cuentas | POST /api/cuentas | DELETE /api/cuentas/{id} — Gestión de cuentas y bolsillos.
• GET /api/categorias | POST /api/categorias | DELETE /api/categorias/{id} — Categorías de ingreso/egreso con límite de presupuesto mensual.
• GET /api/transacciones | POST /api/transacciones | DELETE /api/transacciones/{id} — Registro de movimientos con actualización automática de saldos.
• GET /api/transacciones/resumen?anio=2026&mes=12 — Resumen mensual consolidado y alertas de presupuesto superado.
• POST /api/ia/analizar — Diagnóstico financiero y recomendaciones de ahorro generadas por IA.

⚙️ Instalación y Ejecución Local

1. Clonar el repositorio:bash
git clone [https://github.com](https://github.com/alzx22/finanzas-api)
cd finanzas-api
Usa el código con precaución.
2. Crear la base de datos en PostgreSQL:sql
CREATE DATABASE finanzas_db;
Usa el código con precaución.
3. Configurar variables locales:
Copia src/main/resources/application-example.properties como application.properties y completa tus credenciales de PostgreSQL, clave secreta JWT y API Key de Google AI Studio.
4. Ejecutar la aplicación:bash
./mvnw spring-boot:run
Usa el código con precaución.
El servidor iniciará en http://localhost:8080.
