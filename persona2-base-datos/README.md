# Persistencia SQLite — Adivina Quién

Módulo de base de datos de Persona 2. El esquema guarda los personajes y sus características físicas, y deja preparado el historial para que Persona 6 pueda registrar partidas y consultar estadísticas.

## Archivos

- `src/main/resources/db/schema.sql`: tablas, claves, restricciones e índices base.
- `src/main/resources/db/migration-v2.sql` y `migration-v3.sql`: migraciones para historial por usuario y el atributo `genero` en personajes.
- `src/main/resources/db/seed.sql`: 24 personajes iniciales y sus accesorios.
- `docs/modelo_entidad_relacion.md`: diagrama ER y cardinalidades de las relaciones.
- `docs/elenco_personajes.md`: listado acordado con rasgos y nombre/ruta exactos de cada imagen para Persona 4.
- `data/adivina-quien.db`: base de datos SQLite lista para abrir.
- `src/main/java/persistencia/ConexionSQLite.java`: conexión JDBC; activa claves foráneas, inicializa el esquema y migra bases anteriores a v2 sin borrar partidas.
- `src/main/java/persistencia/PersonajeDAO.java`: operaciones CRUD y consultas de personajes.
- `src/main/java/persistencia/PartidaDAO.java`: inicio/finalización de partidas e historial/estadísticas por ID de usuario.

## Uso desde Java

El proyecto usa Java 21 y Maven. La dependencia `org.xerial:sqlite-jdbc` está declarada en `pom.xml`. El DAO utiliza `modelo.Personaje`; el DTO incluido conserva el constructor anterior y añade un constructor con `genero` como último parámetro, además de `getGenero()`. Al integrarlo en el repositorio principal, agrega el campo, ese constructor y el getter a la clase compartida `modelo.Personaje` sin quitar los métodos de lógica del juego; copia también el paquete `persistencia` y los recursos `db`.

```java
PersonajeDAO dao = new PersonajeDAO();
List<Personaje> tablero = dao.obtener24Aleatorios();
Personaje personaje = dao.buscarPorId(1);
```

La ruta predeterminada es `data/adivina-quien.db`, relativa al directorio de ejecución. Se puede cambiar con `-Dadivina.db.path=ruta/archivo.db`. La lógica inicia y finaliza partidas mediante `PartidaDAO`; Persona 6 puede consultar el historial y las estadísticas con el mismo DAO o con la vista `vista_estadisticas_jugador`, que agrupa por `id_usuario`.

### Historial vinculado a SesionActual

Persona 5 proporciona el `idUsuario` de `SesionActual`; la lógica lo pasa a `PartidaDAO` (no se consulta la sesión directamente desde la capa de persistencia):

```java
PartidaDAO dao = new PartidaDAO();
int idPartida = dao.registrarInicio(idUsuario, nombreMostrado,
        idPersonajeHumano, idPersonajeComputadora);
dao.finalizar(idPartida, idUsuario, turnos, "VICTORIA");
List<PartidaHistorial> historial = dao.consultarHistorialPorUsuario(idUsuario);
EstadisticasUsuario estadisticas = dao.consultarEstadisticasPorUsuario(idUsuario);
```

`id_usuario` se guarda en la fila `HUMANO`; la fila `COMPUTADORA` lleva `NULL`. No se define FK a usuarios porque Persona 5 administra las cuentas fuera de SQLite. La migración añade el campo conservando partidas antiguas, pero no puede asignarles una cuenta retroactivamente: esos registros previos quedan con `id_usuario = NULL` y no aparecen en consultas por usuario.

## Imágenes de personajes

Persona 4 debe colocar los archivos PNG con los nombres de `docs/elenco_personajes.md` en `src/main/resources/images/personajes/`. Las rutas guardadas en la base comienzan con `/images/personajes/` y se pueden cargar desde Java con `Personaje.class.getResource(rutaImagen)`.

## Modelo

`personajes` almacena los rasgos de cardinalidad uno (género, ojos, cabello, piel, lentes, sonrisa, barba e imagen). `accesorios` y `personaje_accesorio` normalizan el rasgo de cardinalidad múltiple. Las relaciones usan FK con borrado en cascada para los accesorios del personaje. Las partidas guardan fecha, estado y turnos; sus participantes conservan rol, nombre mostrado, personaje secreto, resultado y el `id_usuario` del jugador humano.

Todas las conexiones activan `PRAGMA foreign_keys=ON`. Los booleanos se almacenan como `0/1`. El DAO representa los accesorios en `Personaje.accesorios` como texto separado por coma al mapearlos; en la base se mantienen en filas independientes. `genero` usa `FEMENINO`, `MASCULINO` o `NO_ESPECIFICADO`; las partidas migradas conservan los personajes y el seed asigna género al elenco oficial.
