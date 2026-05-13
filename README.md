# Dragon Ball Battle Simulator — Tarea 2

**Integrantes:** Complete nombres de los integrantes
**Asignatura:** Lenguajes y Paradigmas de Programacion  
**Universidad:** UAI  



---

## Objetivo

Implementar un simulador de batallas del universo Dragon Ball aplicando los principios de
**Programacion Orientada a Objetos**: encapsulamiento, herencia (a traves de interfaces),
polimorfismo e inyeccion de dependencias.

---

## Que debes hacer

Se te entrega:

- `dragonball-core-1.0-SNAPSHOT.jar` — JAR con la GUI, interfaces y utilidades. **No lo modifiques.**
- `src/cl/uai/inf/tarea/app/Main.java` — punto de entrada ya implementado. **No lo modifiques.**
- `javadoc/` — documentacion HTML de todas las interfaces y clases.

Debes crear la carpeta `tarea/` con su `pom.xml` (o usar la estructura provista) e implementar
las siguientes clases dentro del paquete `cl.uai.inf.tarea`:

| Clase                      | Paquete              | Implementa              |
| -------------------------- | -------------------- | ----------------------- |
| `Character.java`           | `domain`             | `ICharacter`            |
| `Battle.java`              | `domain`             | `IBattle`               |
| `BattleLog.java`           | `domain`             | `IBattleLog`            |
| `CharacterService.java`    | `service`            | `ICharacterService`     |
| `BattleService.java`       | `service`            | `IBattleService`        |
| `CharacterRepository.java` | `repository`         | `ICharacterRepository`  |
| `DragonBallApiClient.java` | `integration.api`    | `IDragonBallDataSource` |
| `CharacterMapper.java`     | `application.mapper` | — (clase de conversion) |

La estructura de paquetes debe quedar asi:

```
src/main/java/cl/uai/inf/tarea/
    app/
        Main.java                        (provisto)
    domain/
        Character.java                   (implementar)
        Battle.java                      (implementar)
        BattleLog.java                   (implementar)
    service/
        CharacterService.java            (implementar)
        BattleService.java               (implementar)
    repository/
        CharacterRepository.java         (implementar)
    integration/api/
        DragonBallApiClient.java         (implementar)
    application/mapper/
        CharacterMapper.java             (implementar)
```

---

## Arquitectura en capas

```
GUI  (MainFrame — provisto en el JAR del core)
 |
 | ICharacterService / IBattleService
 |
Servicios  (CharacterService, BattleService)       <-- tu implementacion
 |
 | ICharacterRepository
 |
Repositorio  (CharacterRepository)                 <-- tu implementacion
 |
 | IDragonBallDataSource
 |
Integracion  (DragonBallApiClient)                 <-- tu implementacion
 |
API externa: https://dragonball-api.com/api
```

Las capas se conectan en `Main.java` mediante inyeccion de dependencias.
Cada capa solo conoce la interfaz de la capa inferior, nunca la clase concreta.

---

## Clases a implementar

### 1. `domain/Character.java` — Personaje de Dragon Ball

Implementa la interfaz `ICharacter`. Representa el estado mutable de un personaje durante la batalla.

| Metodo                                   | Descripcion                                                                                           |
| ---------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| `kiToHp(long)`                           | Convierte Ki en HP. Formula: `500 * log10(ki+1)^1.5` (minimo 100)                                     |
| `getId()`, `getName()`, `getRace()`, ... | Getters simples de los campos                                                                         |
| `getFullName()`                          | Nombre + "(Transformacion activa)" cuando esta transformado                                           |
| `getCurrentKi()`                         | Ki efectivo (aumenta con transformaciones)                                                            |
| `isDefeated()`                           | `true` cuando `currentHp <= 0`                                                                        |
| `takeDamage(long)`                       | Resta HP (minimo 0)                                                                                   |
| `heal(long)`                             | Suma HP (maximo `maxHp`)                                                                              |
| `transformToNext()`                      | Sube al siguiente nivel: actualiza Ki, recalcula `maxHp`, conserva % HP + 20% bonus, actualiza imagen |
| `resetToBase()`                          | Vuelve al estado inicial (HP lleno, forma base)                                                       |
| `addTransformation(Transformation)`      | Agrega una transformacion a la lista                                                                  |
| `canTransform()`                         | `true` si existe una siguiente transformacion disponible                                              |

---

### 2. `domain/BattleLog.java` — Registro de evento de batalla

Implementa la interfaz `IBattleLog`. Los constructores ya estan provistos en el Javadoc;
solo debes implementar los **7 getters**: `getType()`, `getTurn()`, `getMessage()`,
`getAttacker()`, `getDefender()`, `getDamage()`, `getAttackType()`.

---

### 3. `domain/Battle.java` — Maquina de estados de una batalla

Implementa la interfaz `IBattle`.

| Metodo                                                                    | Descripcion                                                             |
| ------------------------------------------------------------------------- | ----------------------------------------------------------------------- |
| Getters (`getFighter1`, `getFighter2`, `getStatus`, `getTurn`, `getLogs`) | Retornan los campos correspondientes                                    |
| `start()`                                                                 | Cambia estado a `IN_PROGRESS`, agrega log inicial                       |
| `executeAttack(attacker, defender, attack)`                               | Aplica danio al defensor, crea el `BattleLog`, comprueba fin de batalla |
| `executeDodge(attacker, defender, dodgeChance)`                           | Registra la esquiva, incrementa turno                                   |
| `addPublicLog(String)`                                                    | Agrega log de tipo INFO o TRANSFORM segun el mensaje                    |
| `finish(winner)`                                                          | Cambia estado a `FINISHED`, registra al ganador                         |

---

### 4. `service/BattleService.java` — Logica de un turno de batalla

Implementa la interfaz `IBattleService`. Es la clase mas compleja de la tarea.

| Metodo                                           | Descripcion                                                                                           |
| ------------------------------------------------ | ----------------------------------------------------------------------------------------------------- |
| `createBattle(f1, f2)`                           | Retorna `new Battle(f1, f2)`                                                                          |
| `executeTurn(IBattle)`                           | Selecciona atacante por Ki, genera ataque, calcula esquiva, aplica resultado, verifica transformacion |
| `simulateFullBattle(f1, f2)`                     | Crea y ejecuta turnos hasta que la batalla termine                                                    |
| `calculateDodgeChance(attacker, defender)`       | Probabilidad basada en ratio de Ki logaritmico (maximo 40%)                                           |
| `checkAndApplyTransformation(character, battle)` | Tabla de probabilidad: HP<=30% -> 70%, <=50% -> 50%, <=70% -> 30%, >70% -> 0%                         |

Formulas clave:
```
danoBase = maxHp / 10
danoReal = (long)(danoBase * (0.5 + random.nextDouble()))

ki_atk = log10(attacker.getCurrentKi() + 1)
ki_def = log10(defender.getCurrentKi() + 1)
dodgeChance = min((ki_def / (ki_atk + ki_def)) * 0.6, 0.4)
```

---

### 5. `service/CharacterService.java` — Fachada de personajes

Implementa `ICharacterService`. Todos los metodos delegan en el `ICharacterRepository` inyectado.
El metodo `getFighterCharacters()` filtra los personajes cuyo `baseKi > 0`.

---

### 6. `repository/CharacterRepository.java` — Repositorio de personajes

Implementa `ICharacterRepository`. Llama al `IDragonBallDataSource` para obtener `CharacterDTO`s
y usa `CharacterMapper` para convertirlos en objetos `ICharacter`.

---

### 7. `integration/api/DragonBallApiClient.java` — Cliente de la API

Implementa `IDragonBallDataSource`. Usa `HttpClient` (provisto en el core) y Gson para
comunicarse con `https://dragonball-api.com/api`.

| Metodo                        | Endpoint                                                                      |
| ----------------------------- | ----------------------------------------------------------------------------- |
| `getAllCharacters()`          | `GET /characters` (paginacion completa) + `GET /characters/{id}` por cada uno |
| `getCharacterById(int)`       | `GET /characters/{id}`                                                        |
| `getCharactersByRace(String)` | `GET /characters?race={race}`                                                 |

---

### 8. `application/mapper/CharacterMapper.java` — Conversion DTO a dominio

| Metodo                        | Descripcion                                                       |
| ----------------------------- | ----------------------------------------------------------------- |
| `toDomain(CharacterDTO)`      | Crea `Character` con Ki parseado, planeta y transformaciones      |
| `toDomain(PlanetDTO)`         | Crea `Planet` desde DTO                                           |
| `toDomain(TransformationDTO)` | Crea `Transformation` con Ki parseado                             |
| `parseKi(String)`             | Convierte texto como `"1.5 Billion"` o `"150,000,000"` a `double` |

Multiplicadores para `parseKi`:

| Sufijo             | Factor             |
| ------------------ | ------------------ |
| Million            | 1e6                |
| Billion            | 1e9                |
| Trillion           | 1e12               |
| Quadrillion        | 1e15               |
| Quintillion        | 1e18               |
| Sextillion         | 1e21               |
| Septillion         | 1e24               |
| Googolplex         | `Double.MAX_VALUE` |
| Sufijo desconocido | `0.0`              |

La API usa distintos formatos numericos sin sufijo: europeo (`"60.000.000"`) y americano (`"280,000,000"`).
En el caso sin sufijo, elimina todos los puntos y comas antes de parsear como entero (`Long.parseLong`).

---

## Interfaces disponibles en el core

Consulta el `javadoc/` incluido en la entrega para ver todos los metodos con su documentacion completa.

| Interfaz                | Descripcion                                                                                                     |
| ----------------------- | --------------------------------------------------------------------------------------------------------------- |
| `ICharacter`            | Contrato del personaje: getters de identidad, Ki/HP, transformaciones y mutadores de combate                    |
| `IBattle`               | Maquina de estados de la batalla                                                                                |
| `IBattleLog`            | Registro de un evento de un turno                                                                               |
| `ICharacterService`     | `getAllCharacters()`, `getFighterCharacters()`, `getCharacterById()`, `getCharactersByRace()`, `searchByName()` |
| `IBattleService`        | `createBattle()`, `executeTurn()`, `simulateFullBattle()`                                                       |
| `ICharacterRepository`  | `findAll()`, `findById()`, `findByRace()`, `findByName()`                                                       |
| `IDragonBallDataSource` | `getAllCharacters()`, `getCharacterById()`, `getCharactersByRace()`                                             |

---

## Configuracion del proyecto Maven

El `pom.xml` de tu carpeta `tarea/` debe declarar como dependencia el JAR del core.
Primero instalalo en tu repositorio Maven local (solo la primera vez):

```bash
mvn install:install-file -Dfile=dragonball-core-1.0-SNAPSHOT.jar \
    -DgroupId=cl.uai.inf \
    -DartifactId=dragonball-core \
    -Dversion=1.0-SNAPSHOT \
    -Dpackaging=jar
```

Luego, desde la carpeta `tarea/`, compila y ejecuta:

```bash
mvn compile exec:java
```

### Requisitos
- Java 21+
- Maven 3.8+
- Conexion a internet (para la API de Dragon Ball)

---

## Criterios de evaluacion

| Criterio                                                         | Puntaje     |
| ---------------------------------------------------------------- | ----------- |
| `Character`: getters simples (TODO #1-#14)                       | 15 pts      |
| `Character`: logica de transformaciones y combate (TODO #18-#23) | 20 pts      |
| `BattleLog`: todos los getters (TODO #1-#7)                      | 5 pts       |
| `Battle`: getters y `start()` (TODO #1-#7)                       | 10 pts      |
| `Battle`: acciones de turno y `finish()` (TODO #8-#11)           | 15 pts      |
| `BattleService`: `executeTurn()` completo (TODO #2)              | 20 pts      |
| `CharacterRepository` + `CharacterService`                       | 5 pts       |
| `DragonBallApiClient` + `CharacterMapper.parseKi()`              | 10 pts      |
| **Total**                                                        | **100 pts** |

---

## Restricciones

1. No modifiques el JAR del core ni la clase `Main.java`.
2. No modifiques los campos ni los constructores provistos en las clases del modulo `tarea`.
3. Puedes agregar metodos privados auxiliares.
4. No uses librerias externas adicionales (solo las del `pom.xml`).
5. El codigo debe compilar sin errores con `mvn compile`.

---

## Consejos

- Comienza por `BattleLog` (solo getters triviales) para ganar confianza.
- Sigue con los getters de `Character`, luego `Battle` y `CharacterService`.
- Implementa `CharacterMapper.parseKi()` y verifícalo con valores como `"1.5 Billion"`.
- Deja `BattleService.executeTurn()` para el final; lee bien el Javadoc antes de comenzar.
- La GUI se actualiza automaticamente cuando tus implementaciones esten correctas.


# Importante

Recuerda agregar los archivos correspondientes
- bitacora_prompt.md
- contribuciones.md

Tambien recuerda que todos los integrantes del grupo deben estar en el repositorio y todos deben contribuir y realizar, a lo menos, un commit en la tarea. 
