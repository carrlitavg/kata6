# Kata 6 - Ingeniería del Software 2

## Objetivo

Trabajar la persistencia en Java: traer personas aleatorias de la API
randomuser.me, guardarlas en una base de datos SQLite y volver a leerlas,
usando puertos y adaptadores.

## Requisitos

- JDK 27
- Maven (o el que trae IntelliJ)
- Conexión a internet, porque las personas se piden a una API
- Dependencias: sqlite-jdbc 3.54.1.0 y Gson 2.15.0

## Estructura del código

El código está en `src/main/java/software/ulpgc/katas`:

- `architecture/model/Person`: es un record con el id (`id`), el nombre
  (`name`) y la fecha de nacimiento (`birthday`).
- `architecture/ports/PersonStore`: es la interfaz para leer y guardar
  personas.
- `infrastructure/adapters/RandomPersonStore`: pide las personas a la API y lee
  el JSON con Gson. Solo sirve para leer.
- `infrastructure/adapters/SqlitePersonStore`: crea la tabla `people`, guarda
  las personas y las lee. Si el id ya existe, actualiza los datos.
- `Main`: trae 20 personas de la API, las guarda en `people.db` y las muestra
  por consola.

## Repeticiones

Hice la kata tres veces en días distintos, cada una en una rama:

- `develop`: primera repetición (01/12)
- `develop-2`: segunda repetición (02/12)
- `develop-3`: tercera repetición (03/12)

La rama principal es `master`, que tiene la versión final (la misma que
`develop-3`).

## Vídeo

Vídeo explicativo: https://youtu.be/jK0BN2CFCgE
