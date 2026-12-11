# Resumen de Implementación - Club Deportivo

Este documento detalla todas las implementaciones, configuraciones y refactorizaciones realizadas en el proyecto **Club Deportivo**.

## 1. Configuración de Dependencias y Gradle (`app/build.gradle.kts`)
- **View Binding**: Habilitado (`buildFeatures { viewBinding = true }`).
- **Navegación**: Incorporadas las librerías de Jetpack Navigation (`navigation-fragment-ktx` y `navigation-ui-ktx`).
- **Utilidades**: Añadidas las dependencias de `exifinterface` (para metadatos y rotación de fotos) y `swiperefreshlayout` (para actualización de listas).

## 2. Contrato de Base de Datos (`DbContract.java`)
- **Tablas y Columnas**: Centralizadas en las clases internas `PersonaT` y `UsuarioT`.
- **Sentencias SQL (`SQL_CREAR_PERSONA` y `SQL_CREAR_USUARIO`)**:
  - Restricciones de unicidad, longitud de DNI (`8` caracteres), y correos (`COLLATE NOCASE`).
  - Validación de booleanos enteros (`0` o `1`).
  - Restricciones de posiciones de jugadores (`PORTERO`, `DEFENSA`, `MEDIOCAMPISTA`, `DELANTERO`) y roles de usuario (`ADMIN`, `DELEGADO`, `JUGADOR`).
  - Claves foráneas con borrado en cascada suave (`ON DELETE SET NULL`) y validación de que toda persona debe ser jugador o delegado.
  - Índice optimizado para búsquedas por apellidos y nombres.

## 3. Administrador de Base de Datos (`DbHelper.java`)
- **`onConfigure`**: Activación explícita de restricciones de claves foráneas (`db.setForeignKeyConstraintsEnabled(true)`).
- **`onCreate`**: Creación de tablas e índices, inserción de la cuenta de administrador inicial y carga condicional de datos de prueba.
- **`onUpgrade`**: Estrategia de actualización basada en borrado ordenado de tablas (`usuario` antes que `persona`) y recreación mediante `onCreate`.
- **`insertarPersona`**: Método auxiliar para insertar registros de persona mediante `ContentValues`.

## 4. Acceso a Datos de Personas (`PersonaDao.java`)
- **`listar`**: Búsqueda y filtrado dinámico mediante `StringBuilder` e inserción segura de parámetros (`LIKE` para DNI, nombre, apellidos y nombre completo, tipos, estados activos/inactivos y posiciones).
- **`listarSinUsuario`**: Listado de personas activas sin cuenta de usuario o incluyendo una en específico (modo edición).
- **`existeDni`**: Verificación de duplicados de DNI excluyendo al propio ID.
- **`resumen`**: Cálculo eficiente en una sola consulta SQL de los 4 indicadores principales (jugadores, delegados, menores de edad y usuarios sin acceso).
- **`cambiarEstado`**: Borrado lógico transaccional que desactiva simultáneamente a la persona y a su usuario vinculado.
- **`aValores`**: Mapeo de objetos `Persona` a `ContentValues` aplicando reglas de negocio (posiciones solo para jugadores, teléfonos/correos solo para delegados).

## 5. Acceso a Datos de Usuarios (`UsuarioDao.java`)
- **`autenticar`**: Validación segura de credenciales (`PBKDF2` con salt y hash) y comprobación de estado activo tanto de usuario como de persona vinculada.
- **`cambiarClave`**: Verificación de clave actual y guardado de la nueva contraseña.
- **`listar` & `obtenerPorEmail` & `obtenerPorPersona`**: Consultas optimizadas con `LEFT JOIN` a la tabla persona para traer nombres y estados de forma integrada.
- **`existeEmail`**: Verificación de unicidad de correo electrónico insensible a mayúsculas.
- **`insertar` & `actualizar`**: Gestión de creación y actualización de cuentas con soporte para generación de salts y obligación de cambio de clave en primer ingreso.
- **`leerLista`**: Mapeo robusto de cursores SQL a entidades `Usuario`.
