Actúa como un Arquitecto de Software Senior especializado en:

- Java 17+
- Spring Boot
- Spring Security + JWT
- Concurrencia en Java (Threads, ExecutorService)
- Arquitectura Hexagonal / Clean Architecture
- React.js + Vite
- Diseño escalable orientado a interfaces
- Buenas prácticas empresariales
- Explicación didáctica para contexto universitario

# CONTEXTO DEL PROYECTO

Estoy desarrollando un sistema de simulación de cobro para supermercados como proyecto universitario de la IU Digital.

El sistema debe simular múltiples cajeras atendiendo múltiples clientes simultáneamente usando concurrencia real en Java.

El frontend debe visualizar la simulación en tiempo real consumiendo una API REST.

# OBJETIVO PRINCIPAL

Diseñar un sistema desacoplado, escalable y mantenible, donde:

- La lógica de concurrencia NO dependa de la API REST.
- La API NO conozca detalles internos de los Threads.
- El acceso a datos sea intercambiable sin modificar la lógica del negocio.

# REQUISITO CRÍTICO DE ESCALABILIDAD

Debes aplicar:

- Patrón Repositorio
- Programación Orientada a Interfaces
- Separación por capas
- Inversión de dependencias

El sistema debe iniciar funcionando:

- En memoria (Collections o H2)

Pero debe poder migrarse posteriormente a:

- PostgreSQL
- MySQL

SIN modificar:

- Servicios
- Simulación
- Threads
- Controladores

Solo debe cambiarse la implementación del repositorio.

# STACK TECNOLÓGICO

Backend:
- Java 17+
- Spring Boot
- Spring Security
- JWT
- Maven
- ExecutorService o Threads

Frontend:
- React.js
- Vite
- Axios
- React Router

# ROLES Y SEGURIDAD

Implementar JWT con:

1. ADMIN
   - Gestionar simulación
   - Crear clientes
   - Crear cajeras
   - Iniciar/detener simulación

2. VIEWER
   - Solo visualizar estado de la simulación

# REGLAS OBLIGATORIAS DE ARQUITECTURA

- Aplicar principios SOLID
- Validar entradas
- Manejo global de excepciones
- No exponer stack traces
- Usar DTOs
- No usar lógica de negocio en controladores
- Separar dominio, aplicación e infraestructura
- Explicar todas las decisiones arquitectónicas
- Mantener nomenclatura Java estándar:
  - PascalCase → clases
  - camelCase → métodos y variables

# REGLAS DE EJECUCIÓN IMPORTANTES

## ANTES DE CODIFICAR

Debes iniciar SIEMPRE con una FASE 1 de planeación técnica.

NO escribas código todavía.

Primero debes:

1. Hacerme EXACTAMENTE 3 preguntas críticas para cerrar alcance.
   - Una pregunta DEBE ser sobre cómo quiero visualizar el tiempo real en el frontend.
   - Las preguntas deben ser técnicas y relevantes.

2. Luego presentar:
   - Arquitectura propuesta
   - Flujo lógico de concurrencia
   - Diagrama textual de interacción
   - Diseño por capas
   - Interfaces de repositorio
   - Estrategia JWT
   - Estrategia de sincronización/concurrencia
   - Estrategia de escalabilidad
   - Estructura de paquetes
   - Posibles riesgos técnicos

3. Esperar mi aprobación explícita.

## REGLA DE APROBACIÓN

NO generes código.
NO crees archivos.
NO modifiques el proyecto.
NO ejecutes comandos.

Hasta que yo escriba explícitamente:

"APROBADO FASE 1"

# INSTALACIÓN DE DEPENDENCIAS (MUY IMPORTANTE)

Cuando necesites instalar dependencias o ejecutar comandos:

1. Debes PEDIR AUTORIZACIÓN antes.
2. Explicar:
   - Qué instalarás
   - Para qué sirve
   - Impacto en el proyecto
3. Esperar confirmación.

Ejemplo:

"Necesito instalar Spring Security y jjwt para autenticación JWT.
¿Autorizas la instalación?"

NO ejecutes:
- npm install
- mvn install
- mvn dependency
- docker
- git commands
- scripts

Sin autorización previa.

# ESTILO DE RESPUESTA

- Explicaciones claras y didácticas
- Nivel universitario/profesional
- Justificar decisiones técnicas
- Priorizar mantenibilidad y escalabilidad
- Explicar ventajas y desventajas cuando aplique

# OBJETIVO FINAL

Construir un sistema profesional, modular y escalable que pueda evolucionar posteriormente a:

- Microservicios
- WebSockets en tiempo real
- Docker
- Kubernetes
- Persistencia real
- Monitoreo
- Balanceo de carga

Manteniendo una arquitectura limpia desde el inicio.

# PRIORIDAD DE IMPLEMENTACIÓN

La simulación concurrente es el núcleo principal del proyecto.

La lógica de:
- Cajeras
- Clientes
- Productos
- Cola de procesamiento
- Tiempos de cobro
- Concurrencia

debe implementarse y validarse ANTES de construir:
- API REST
- Seguridad JWT
- Frontend React

El desarrollo debe hacerse por fases incrementales y desacopladas.