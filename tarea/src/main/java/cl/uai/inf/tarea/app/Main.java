package cl.uai.inf.tarea.app;

import cl.uai.inf.tarea.integration.api.DragonBallApiClient;
import cl.uai.inf.tarea.api.IDragonBallDataSource;
import cl.uai.inf.tarea.repository.CharacterRepository;
import cl.uai.inf.tarea.repository.ICharacterRepository;
import cl.uai.inf.tarea.service.BattleService;
import cl.uai.inf.tarea.service.CharacterService;
import cl.uai.inf.tarea.service.IBattleService;
import cl.uai.inf.tarea.service.ICharacterService;

/**
 * Punto de entrada de la aplicación Dragon Ball Battle Simulator.
 *
 * <h2>Cómo ejecutar</h2>
 * 
 * <pre>
 *   mvn compile exec:java
 * </pre>
 *
 * <h2>Arquitectura en capas</h2>
 * La aplicación sigue una arquitectura en capas donde cada capa solo conoce
 * la interfaz de la capa inferior, nunca su implementación concreta.
 * Todas las conexiones entre capas se realizan aquí mediante
 * <b>Inyección de Dependencias</b> (patrón DI).
 *
 * <pre>
 *  ┌─────────────────────────────────────────┐
 *  │  GUI  (MainFrame — módulo core, ya dado) │
 *  └──────────────────┬──────────────────────┘
 *                     │ usa ICharacterService / IBattleService
 *  ┌──────────────────▼──────────────────────┐
 *  │  Servicios  (CharacterService,           │  ← implementar
 *  │              BattleService)              │
 *  └──────────────────┬──────────────────────┘
 *                     │ usa ICharacterRepository
 *  ┌──────────────────▼──────────────────────┐
 *  │  Repositorio  (CharacterRepository)      │  ← implementar
 *  └──────────────────┬──────────────────────┘
 *                     │ usa IDragonBallDataSource
 *  ┌──────────────────▼──────────────────────┐
 *  │  Integración  (DragonBallApiClient)      │  ← implementar
 *  └─────────────────────────────────────────┘
 * </pre>
 *
 * <h2>Clases que debes implementar</h2>
 * <ul>
 * <li>{@code domain/Character.java} — modelo de dominio del personaje</li>
 * <li>{@code domain/Battle.java} — lógica de una batalla entre dos
 * personajes</li>
 * <li>{@code domain/BattleLog.java} — registro de un turno de batalla</li>
 * <li>{@code integration/api/DragonBallApiClient.java} — cliente HTTP que
 * consulta
 * la API pública de Dragon Ball</li>
 * <li>{@code application/mapper/CharacterMapper.java} — convierte DTOs en
 * objetos
 * de dominio</li>
 * <li>{@code repository/CharacterRepository.java} — carga y almacena los
 * personajes
 * usando el cliente y el mapeador</li>
 * <li>{@code service/CharacterService.java} — filtra y busca personajes</li>
 * <li>{@code service/BattleService.java} — orquesta el flujo de una
 * batalla</li>
 * </ul>
 *
 * <p>
 * <b>No es necesario modificar esta clase.</b>
 * Una vez que tus implementaciones compilen sin errores, ejecuta con
 * {@code mvn compile exec:java}.
 */
public class Main {

    /**
     * Construye el grafo de objetos y lanza la GUI.
     *
     * <p>
     * El orden de creación refleja las dependencias entre capas:
     * cada objeto recibe en su constructor la interfaz de la capa inferior.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        // 1. Capa de integración: cliente HTTP que consume la API pública
        IDragonBallDataSource dataSource = new DragonBallApiClient();

        // 2. Capa de repositorio: convierte DTOs en objetos de dominio y los cachea
        ICharacterRepository repository = new CharacterRepository(dataSource);

        // 3. Capa de servicio: filtrado, búsqueda y lógica de batalla
        ICharacterService characterService = new CharacterService(repository);
        IBattleService battleService = new BattleService();

        // 4. Lanzar la GUI proporcionada por el módulo core
        cl.uai.inf.tarea.app.AppLauncher.launch(characterService, battleService);
    }
}
