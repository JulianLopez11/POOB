package src.presentation;

import src.domain.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
//import javax.swing.Timer;


public class POOBkemonGUI extends JFrame {

    //==========================================================================
    // 1. DECLARACIÓN DE VARIABLES Y CONSTANTES
    //==========================================================================

    // Interfaz principal
    public JPanel contentPanel;
    public CardLayout cardLayout;

    // Paneles de la aplicación
    private HomeScreenPanel homePanel;
    private PlayScreenPanel playPanel;
    private PokedexPanel pokedexPanel;
    private OptionsPvsPPanel optionsPvsPPanel;
    public FightsPanel fightsPanel;
    public PokemonSelectionPanel pokemonSelectionPanel;
    private TrainersPanel trainersPanel;
    public MovementsSelectionPanel movementsPanel;
    public ItemsPanel itemsPanel;

    // Paneles de acciones de batalla
    private JPanel movesPanel;
    private JPanel bagPanel;
    private JPanel pokemonTeamPanel;

    // Datos del juego
    private POOBkemon pooBkemon;
    public TreeMap<String, Pokemon> pokedex;
    private List<String> availablePlayerPokemons;
    private List<String> availableOpponentPokemons;
    private Map<String, List<String>> pokemonMovementSelections = new HashMap<>();

    // Estado de batalla
    private boolean inBattle = false;
    private boolean isPaused = false;
    //private Timer turnTimer;
    private int currentTurn = 1;
    private static final int TURN_DURATION = 20 * 1000; // 20 segundos en milisegundos
    private Pokemon playerActivePokemon;
    private Pokemon opponentActivePokemon;

    //==========================================================================
    // 2. CONSTRUCTOR E INICIALIZACIÓN
    //==========================================================================

    public POOBkemonGUI() {
        pooBkemon = new POOBkemon();
        pooBkemon.deserializateGame();
        prepareElements();
        prepareActions();
    }

    public void prepareElements() {
        setTitle("POOBkemon");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        add(contentPanel);

        // Inicializar paneles
        homePanel = new HomeScreenPanel();
        contentPanel.add(homePanel, "INICIO");

        playPanel = new PlayScreenPanel();
        contentPanel.add(playPanel, "JUGAR");

        optionsPvsPPanel = new OptionsPvsPPanel();
        contentPanel.add(optionsPvsPPanel, "OPCIONES");

        fightsPanel = new FightsPanel();
        fightsPanel.setLayout(null);
        contentPanel.add(fightsPanel, "BATALLA");

        pokedex = createPokedex();
        Map<String, Movement> defaultMovementsMap = createDefaultMovements();

        trainersPanel = new TrainersPanel();
        contentPanel.add(trainersPanel, "ENTRENADORES");

        pokemonSelectionPanel = new PokemonSelectionPanel();
        contentPanel.add(pokemonSelectionPanel, "POKEMON SELECTION");

        movementsPanel = new MovementsSelectionPanel();
        contentPanel.add(movementsPanel, "MOVIMIENTOS");

        // Initialize battle action panels
        movesPanel = new JPanel();
        movesPanel.setLayout(new GridLayout(0, 2, 10, 10));
        contentPanel.add(movesPanel, "MOVES");

        bagPanel = new JPanel();
        bagPanel.setLayout(new GridLayout(0, 2, 10, 10));
        contentPanel.add(bagPanel, "BAG");

        pokemonTeamPanel = new JPanel();
        pokemonTeamPanel.setLayout(new GridLayout(0, 2, 10, 10));
        contentPanel.add(pokemonTeamPanel, "POKEMON_TEAM");

        List<String> pokedexImages = new ArrayList<>(pokedex.keySet());
        pokedexPanel = new PokedexPanel(pokedexImages);
        contentPanel.add(pokedexPanel, "POKEDEX");

        itemsPanel = new ItemsPanel();
        contentPanel.add(itemsPanel, "ITEMS");

        availablePlayerPokemons = new ArrayList<>();
        availableOpponentPokemons = new ArrayList<>();
    }

    //==========================================================================
    // 3. CONFIGURACIÓN DE ACCIONES Y EVENTOS
    //==========================================================================

    public void prepareActions() {
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                closeWindow();
            }
        });

        // Acciones de pantalla inicial y navegación
        homePanel.getExitButton().addActionListener(e -> exit());
        homePanel.getPlayButton().addActionListener(e -> cardLayout.show(contentPanel, "JUGAR"));
        playPanel.getBackButton().addActionListener(e -> cardLayout.show(contentPanel, "INICIO"));
        playPanel.getPokedexButton().addActionListener(e -> cardLayout.show(contentPanel, "POKEDEX"));
        playPanel.getPVsPButton().addActionListener(e -> cardLayout.show(contentPanel, "OPCIONES"));
        playPanel.getMVsMButton().addActionListener(e -> cardLayout.show(contentPanel, "BATALLA"));
        pokedexPanel.getBackButton().addActionListener(e -> cardLayout.show(contentPanel, "JUGAR"));

        // Acciones de opciones de juego
        optionsPvsPPanel.getBackButton().addActionListener(e -> cardLayout.show(contentPanel, "JUGAR"));
        optionsPvsPPanel.getSurvivalMode().addActionListener(e -> cardLayout.show(contentPanel, "BATALLA"));
        optionsPvsPPanel.getNormalMode().addActionListener(e -> {
            cardLayout.show(contentPanel, "ENTRENADORES");
        });

        // Acciones de selección de entrenadores
        trainersPanel.getBackButton().addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(this,
                    "¿Estás seguro de que deseas volver?",
                    "Confirmar Volver", JOptionPane.YES_NO_OPTION);

            if (response == JOptionPane.YES_OPTION) {
                trainersPanel.resetSelectionPanel();
                cardLayout.show(contentPanel, "OPCIONES");
            }
        });

        trainersPanel.getConfirmButton().addActionListener(e -> {
            if (trainersPanel.isSelectionComplete()) {
                String player1Name = trainersPanel.getPlayer1Name();
                String player2Name = trainersPanel.getPlayer2Name();

                getTrainer1().setNombre(player1Name);
                getTrainer2().setNombre(player2Name);

                JOptionPane.showMessageDialog(this,
                        "¡Entrenadores registrados con éxito!\n\n" +
                                "Jugador 1: " + player1Name + "\n" +
                                "Jugador 2: " + player2Name + "\n\n" +
                                "¡Comienza tu aventura Pokémon! Elige tus Pokémon.",
                        "Entrenadores registrados", JOptionPane.INFORMATION_MESSAGE);

                pokemonSelectionPanel.updateTrainerNames(player1Name, player2Name);
                cardLayout.show(contentPanel, "POKEMON SELECTION");
                pokemonSelectionPanel.forceRepaint();
            }
        });

        // Acciones de selección de Pokémon
        pokemonSelectionPanel.getCancelButton().addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(this,
                    "¿Estás seguro de que deseas cancelar la selección?",
                    "Confirmar cancelación", JOptionPane.YES_NO_OPTION);

            if (response == JOptionPane.YES_OPTION) {
                pokemonSelectionPanel.resetSelectionPanel();
                trainersPanel.resetSelectionPanel();
                cardLayout.show(contentPanel, "OPCIONES");
            }
        });

        pokemonSelectionPanel.getGoToMovementsButton().addActionListener(e -> {
            List<String> playerPokemonList = pokemonSelectionPanel.getPlayerPokemons();
            List<String> opponentPokemonList = pokemonSelectionPanel.getOpponentPokemons();

            if (playerPokemonList.isEmpty() || opponentPokemonList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ambos jugadores deben seleccionar al menos un Pokémon.",
                        "Error de selección",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            movementsPanel.initialize(this, playerPokemonList, opponentPokemonList);
            cardLayout.show(contentPanel, "MOVIMIENTOS");
        });

        // Acciones de selección de movimientos
        movementsPanel.getGoBackButton().addActionListener(e -> {
            movementsPanel.goBack();
            cardLayout.show(contentPanel, "TRAINERS");
        });

        movementsPanel.getPrevButton().addActionListener(e -> {
            movementsPanel.showPreviousPokemon();
        });

        movementsPanel.getNextPokemonButton().addActionListener(e -> {
            movementsPanel.showNextPokemon();
        });

        movementsPanel.getAssignRandomMovementsButton().addActionListener(e -> {
            movementsPanel.assignRandomMovements();
        });

        movementsPanel.getSelectItemsButton().addActionListener(e -> {
            List<String> playerPokemonList = pokemonSelectionPanel.getPlayerPokemons();
            List<String> opponentPokemonList = pokemonSelectionPanel.getOpponentPokemons();

            if (playerPokemonList.isEmpty() || opponentPokemonList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ambos jugadores deben seleccionar al menos un Pokémon.",
                        "Error de selección",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            itemsPanel.initialize(this);
            cardLayout.show(contentPanel, "ITEMS");
        });

        // Acciones de selección de ítems
        itemsPanel.getCancelButton().addActionListener(e -> {
            itemsPanel.handleCancel();
        });

        itemsPanel.getSwitchTrainerButton().addActionListener(e -> {
            itemsPanel.switchTrainer();
        });

        itemsPanel.getConfirmButton().addActionListener(e -> {
            itemsPanel.confirmSelection();
            prepareForBattle();

            // Iniciamos la batalla multijugador usando los nombres de los entrenadores
            String player1Name = getTrainer1().getNombre();
            String player2Name = getTrainer2().getNombre();

            // Configurar los nombres en el panel de batalla
            fightsPanel.setPlayerNames(player1Name, player2Name);

            // Cambiar a la pantalla de batalla
            cardLayout.show(contentPanel, "BATALLA");

            // Iniciar la batalla multijugador
            fightsPanel.startBattle(player1Name, player2Name);
        });

        // Acciones del panel de batallas
        fightsPanel.getRunButton().addActionListener(e -> {
            trainersPanel.resetSelectionPanel();
            pokemonSelectionPanel.resetSelectionPanel();
            cardLayout.show(contentPanel, "INICIO");
        });

        fightsPanel.getPauseButton().addActionListener(e -> pause());
        fightsPanel.getPokemonButton().addActionListener(e -> handlePokemonSelection());
        //fightsPanel.getBagButton().addActionListener(e -> showBagItems());
        fightsPanel.getAtackButton().addActionListener(e -> {
            try {
                // Usar reflection para invocar el método handleFightAction privado de FightsPanel
                java.lang.reflect.Method method = FightsPanel.class.getDeclaredMethod("handleFightAction");
                method.setAccessible(true);
                method.invoke(fightsPanel);
            } catch (Exception ex) {
                System.err.println("Error al manejar acción de combate: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    //==========================================================================
    // 4. GESTIÓN DE TURNOS Y BATALLA
    //==========================================================================

    /**
     * Inicia la batalla entre los dos entrenadores
     */
    public void startBattle() {
        inBattle = true;
        currentTurn = 1;

        Trainer trainer1 = getTrainer1();
        Trainer trainer2 = getTrainer2();

        if (!trainer1.getTeam().isEmpty() && !trainer2.getTeam().isEmpty()) {
            playerActivePokemon = trainer1.getActivePokemon();
            opponentActivePokemon = trainer2.getActivePokemon();

            if (playerActivePokemon == null) {
                playerActivePokemon = trainer1.getTeam().get(0);
                trainer1.switchPokemon(playerActivePokemon);
            }

            if (opponentActivePokemon == null) {
                opponentActivePokemon = trainer2.getTeam().get(0);
                trainer2.switchPokemon(opponentActivePokemon);
            }

            updateBattleUI();
            //startTurnTimer();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No hay Pokémon disponibles para la batalla.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            cardLayout.show(contentPanel, "INICIO");
        }
    }

    /**
     * Inicia el temporizador para el turno actual
     */
//    private void startTurnTimer() {
//        if (turnTimer != null) {
//            turnTimer.stop();
//        }
//
//        turnTimer = new Timer(TURN_DURATION, e -> {
//            JOptionPane.showMessageDialog(this,
//                    "¡Se acabó el tiempo! Turno perdido.",
//                    "Tiempo Agotado",
//                    JOptionPane.INFORMATION_MESSAGE);
//            switchTurn();
//        });
//
//        turnTimer.setRepeats(false);
//        turnTimer.start();
//    }

    /**
     * Cambia al siguiente turno
     */
    private void switchTurn() {
        currentTurn = (currentTurn == 1) ? 2 : 1;
        //startTurnTimer();
        if (currentTurn == 2) {
            //simulateOpponentTurn();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Es tu turno. Tienes 20 segundos para realizar un movimiento.",
                    "Turno del Jugador",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Simula el turno del oponente controlado por la CPU
     */
//    private void simulateOpponentTurn() {
//        Timer delayTimer = new Timer(1000, e -> {
//            if (opponentActivePokemon != null && !opponentActivePokemon.getMovements().isEmpty()) {
//                Movement randomMove = opponentActivePokemon.aleatoryMovement(playerActivePokemon);
//                executeMove(randomMove);
//            } else {
//                JOptionPane.showMessageDialog(this,
//                        "El oponente no tiene movimientos disponibles.",
//                        "Error",
//                        JOptionPane.ERROR_MESSAGE);
//                switchTurn();
//            }
//        });
//        delayTimer.setRepeats(false);
//        delayTimer.start();
//    }

    /**
     * Finaliza la batalla declarando un ganador
     *
     * @param winner Nombre del ganador
     */
    private void endBattle(String winner) {
        inBattle = false;
//        if (turnTimer != null) {
//            turnTimer.stop();
//        }
        JOptionPane.showMessageDialog(this,
                "¡La batalla ha terminado! El ganador es: " + winner,
                "Fin de la Batalla",
                JOptionPane.INFORMATION_MESSAGE);
        cardLayout.show(contentPanel, "INICIO");
    }

    /**
     * Pausa o reanuda la batalla
     */
    public void pause() {
        isPaused = !isPaused;

        fightsPanel.getAtackButton().setEnabled(!isPaused);
        fightsPanel.getBagButton().setEnabled(!isPaused);
        fightsPanel.getPokemonButton().setEnabled(!isPaused);
        fightsPanel.getRunButton().setEnabled(!isPaused);

        if (isPaused) {
            fightsPanel.getPauseButton().setText("RESUME");
            JOptionPane.showMessageDialog(this, "La batalla está pausada.", "Pausa", JOptionPane.INFORMATION_MESSAGE);
//            if (turnTimer != null) {
//                turnTimer.stop();
//            }
        } else {
            fightsPanel.getPauseButton().setText("PAUSE");
            JOptionPane.showMessageDialog(this, "La batalla se ha reanudado.", "Reanudar", JOptionPane.INFORMATION_MESSAGE);
            if (inBattle) {
                //startTurnTimer();
            }
        }
    }


    /**
     * Actualiza la información de los Pokémon en la interfaz de batalla
     */
    private void updateBattleUI() {
        if (playerActivePokemon == null || opponentActivePokemon == null) {
            Trainer trainer1 = getTrainer1();
            Trainer trainer2 = getTrainer2();

            if (!trainer1.getTeam().isEmpty() && !trainer2.getTeam().isEmpty()) {
                playerActivePokemon = trainer1.getActivePokemon();
                if (playerActivePokemon == null || playerActivePokemon.isFainted()) {
                    for (Pokemon p : trainer1.getTeam()) {
                        if (!p.isFainted()) {
                            playerActivePokemon = p;
                            trainer1.switchPokemon(p);
                            break;
                        }
                    }
                }

                opponentActivePokemon = trainer2.getActivePokemon();
                if (opponentActivePokemon == null || opponentActivePokemon.isFainted()) {
                    for (Pokemon p : trainer2.getTeam()) {
                        if (!p.isFainted()) {
                            opponentActivePokemon = p;
                            trainer2.switchPokemon(p);
                            break;
                        }
                    }
                }
            }
        }

        if (playerActivePokemon != null && opponentActivePokemon != null) {
            // Calcular porcentajes de salud
            int playerHealthPercent = (int) ((playerActivePokemon.getCurrentPs() / (double) playerActivePokemon.getMaxPs()) * 100);
            int opponentHealthPercent = (int) ((opponentActivePokemon.getCurrentPs() / (double) opponentActivePokemon.getMaxPs()) * 100);

            // Actualizar el panel de batalla con datos primitivos, sin pasar objetos de dominio
            fightsPanel.updatePokemonInfo(
                    playerActivePokemon.getName(), playerActivePokemon.getLevel(), playerHealthPercent,
                    opponentActivePokemon.getName(), opponentActivePokemon.getLevel(), opponentHealthPercent
            );
        }
    }
    /**
     * Ejecuta un movimiento en el sistema de combate
     * @param movementName Nombre del movimiento a ejecutar
     * @param isPlayerAttacking True si ataca el jugador 1, false si ataca el jugador 2
     * @param playerPokemonIndex Índice del Pokémon del jugador 1
     * @param opponentPokemonIndex Índice del Pokémon del jugador 2
     * @return Daño causado por el ataque
     */
    /**
     * Ejecuta un movimiento en el sistema de combate
     *
     * @param movementName         Nombre del movimiento a ejecutar
     * @param isPlayerAttacking    True si ataca el jugador 1, false si ataca el jugador 2
     * @param playerPokemonIndex   Índice del Pokémon del jugador 1
     * @param opponentPokemonIndex Índice del Pokémon del jugador 2
     * @return Daño causado por el ataque
     */
    public int executeMovement(String movementName, boolean isPlayerAttacking, int playerPokemonIndex, int opponentPokemonIndex) {
        try {
            // Obtener los Pokémon involucrados en el combate
            Pokemon attackerPokemon;
            Pokemon targetPokemon;

            if (isPlayerAttacking) {
                attackerPokemon = getTrainer1().getTeam().get(playerPokemonIndex);
                targetPokemon = getTrainer2().getTeam().get(opponentPokemonIndex);
            } else {
                attackerPokemon = getTrainer2().getTeam().get(opponentPokemonIndex);
                targetPokemon = getTrainer1().getTeam().get(playerPokemonIndex);
            }

            // Buscar el movimiento solicitado
            Movement selectedMove = null;
            for (Movement move : attackerPokemon.getMovements()) {
                if (move.getName().equals(movementName)) {
                    selectedMove = move;
                    break;
                }
            }

            if (selectedMove == null) {
                // Si el movimiento no existe en el Pokémon, búscalo en los movimientos predeterminados
                HashMap<String, Movement> defaultMovements = createDefaultMovements();
                selectedMove = defaultMovements.get(movementName);

                if (selectedMove != null) {
                    // Copia el movimiento antes de usarlo
                    selectedMove = selectedMove.copy();

                    // Añadirlo al Pokémon para futuros usos
                    attackerPokemon.addMovement(selectedMove);
                    System.out.println("Movimiento añadido dinámicamente al Pokémon: " + movementName);
                } else {
                    throw new RuntimeException("No se encontró el movimiento: " + movementName);
                }
            }

            // Validación adicional para evitar valores nulos
            if (selectedMove.getType() == null) {
                throw new POOBkemonException(POOBkemonException.INVALID_MOVEMENT);
            }

            // Ejecutar el ataque
            int damage = attackerPokemon.useMovement(selectedMove, targetPokemon);

            System.out.println("Ataque ejecutado: " + movementName +
                    " de " + attackerPokemon.getName() +
                    " contra " + targetPokemon.getName() +
                    " | Daño: " + damage);

            return damage;
        } catch (POOBkemonException e) {
            System.err.println("Error de dominio al ejecutar el movimiento: " + e.getMessage());
            throw new RuntimeException("Error al ejecutar el movimiento: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene el porcentaje de salud actual de un Pokémon
     *
     * @param isPlayerPokemon True si es un Pokémon del jugador 1, false si es del jugador 2
     * @param pokemonIndex    Índice del Pokémon en el equipo correspondiente
     * @return Porcentaje de salud (0-100)
     */
    public int getPokemonHealthPercentage(boolean isPlayerPokemon, int pokemonIndex) {
        try {
            Pokemon pokemon;

            if (isPlayerPokemon) {
                pokemon = getTrainer1().getTeam().get(pokemonIndex);
            } else {
                pokemon = getTrainer2().getTeam().get(pokemonIndex);
            }

            int maxHP = pokemon.getMaxPs();
            int currentHP = pokemon.getCurrentPs();

            // Calcular porcentaje, asegurando que esté entre 0 y 100
            int percentage = (int) (((double) currentHP / maxHP) * 100);
            return Math.max(0, Math.min(100, percentage));
        } catch (Exception e) {
            System.err.println("Error al obtener salud del Pokémon: " + e.getMessage());
            return 0; // Valor por defecto en caso de error
        }
    }


    //==========================================================================
    // 5. GESTIÓN DE ATAQUES Y MOVIMIENTOS
    //==========================================================================

    /**
     * Muestra las opciones de movimientos disponibles según el turno actual
     */
    private void showMoveOptions() {
        Pokemon activePokemon = (currentTurn == 1) ? playerActivePokemon : opponentActivePokemon;
        String trainerName = (currentTurn == 1) ? getTrainer1().getNombre() : getTrainer2().getNombre();

        // Verificación detallada del Pokémon activo
        if (activePokemon == null) {
            System.err.println("[ERROR] No hay Pokémon activo para el entrenador: " + trainerName);
            JOptionPane.showMessageDialog(this,
                    "No hay un Pokémon activo seleccionado para " + trainerName,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        System.out.println("Pokémon activo: " + activePokemon.getName() + " | Entrenador: " + trainerName);
        ArrayList<Movement> movements = activePokemon.getMovements();

        // Verificación detallada de los movimientos
        if (movements == null) {
            System.err.println("[ERROR] El objeto movements es null para " + activePokemon.getName());
            JOptionPane.showMessageDialog(this,
                    "Error interno: No se pueden obtener los movimientos de " + activePokemon.getName(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        System.out.println("Movimientos disponibles: " + movements.size());
        movesPanel.removeAll();
    }

    /**
     * Ejecuta el movimiento seleccionado y aplica el daño al Pokémon rival
     *
     * @param selectedMovement Movimiento seleccionado para ejecutar
     */
    private void executeMove(Movement selectedMovement) {
        Pokemon attacker = (currentTurn == 1) ? playerActivePokemon : opponentActivePokemon;
        Pokemon target = (currentTurn == 1) ? opponentActivePokemon : playerActivePokemon;
        String attackerTrainer = (currentTurn == 1) ? getTrainer1().getNombre() : getTrainer2().getNombre();

        if (selectedMovement != null) {
//            if (turnTimer != null) {
//                turnTimer.stop();
//            }

            // Use the movement
            int damageDealt = attacker.useMovement(selectedMovement, target);

            // Crear un mensaje más descriptivo según el resultado
            StringBuilder message = new StringBuilder();
            message.append(attackerTrainer).append(" ordena a ").append(attacker.getName()).append(" usar ").append(selectedMovement.getName()).append("!\n\n");

            // Mensaje según efectividad (esto requeriría acceso al multiplicador de tipo)
            if (damageDealt <= 0) {
                message.append("El movimiento no tuvo efecto...");
            } else if (target.isAlive()) {
                message.append("¡").append(target.getName()).append(" ha recibido ").append(damageDealt).append(" puntos de daño!\n");
                message.append("PS restantes: ").append(target.getCurrentPs()).append("/").append(target.getMaxPs());
            } else {
                message.append("¡Es super efectivo!\n");
                message.append("¡").append(target.getName()).append(" se ha debilitado!");
            }

            JOptionPane.showMessageDialog(this,
                    message.toString(),
                    "Resultado del ataque",
                    JOptionPane.INFORMATION_MESSAGE);

            // Actualizar interfaz de batalla
            updateBattleUI();

            // Verificar si el Pokémon objetivo fue debilitado
            if (!target.isAlive()) {
                JOptionPane.showMessageDialog(this,
                        target.getName() + " se ha debilitado!",
                        "Pokémon Debilitado",
                        JOptionPane.INFORMATION_MESSAGE);
                if (currentTurn == 2) {
                    handlePlayerDefeat();
                } else {
                    handleOpponentDefeat();
                }
            } else {
                switchTurn();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se encontró el movimiento seleccionado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * Obtiene un color según el tipo de Pokémon/movimiento
     */
    private Color getColorForType(PokemonType type) {
        switch (type) {
            case FUEGO:
                return new Color(240, 128, 48);
            case AGUA:
                return new Color(104, 144, 240);
            case PLANTA:
                return new Color(120, 200, 80);
            case ELECTRICO:
                return new Color(248, 208, 48);
            case VENENO:
                return new Color(160, 64, 160);
            case VOLADOR:
                return new Color(168, 144, 240);
            case HIELO:
                return new Color(152, 216, 216);
            case TIERRA:
                return new Color(224, 192, 104);
            case LUCHA:
                return new Color(192, 48, 40);
            case PSIQUICO:
                return new Color(248, 88, 136);
            case FANTASMA:
                return new Color(112, 88, 152);
            case DRAGON:
                return new Color(112, 56, 248);
            case HADA:
                return new Color(238, 153, 172);
            case ACERO:
                return new Color(184, 184, 208);
            case ROCA:
                return new Color(184, 160, 56);
            case NORMAL:
            default:
                return new Color(168, 168, 120);
        }
    }


    //==========================================================================
    // 6. GESTIÓN DE POKÉMON Y EQUIPOS
    //==========================================================================

    /**
     * Prepara la batalla con los entrenadores y Pokémon seleccionados
     */
    public void prepareForBattle() {
        // Pasar las listas de Pokémon seleccionados al panel de batalla
        List<String> playerPokemonsList = pokemonSelectionPanel.getPlayerPokemons();
        List<String> opponentPokemonsList = pokemonSelectionPanel.getOpponentPokemons();

        // Verificar que hayan Pokémon seleccionados
        if (playerPokemonsList.isEmpty() || opponentPokemonsList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ambos jugadores deben seleccionar al menos un Pokémon.",
                    "Error de selección",
                    JOptionPane.ERROR_MESSAGE);
            cardLayout.show(contentPanel, "POKEMON SELECTION");
            return;
        }

        // IMPORTANTE: Asegurar que los movimientos se hayan aplicado a los Pokémon
        System.out.println("\n=== PREPARANDO BATALLA ===");
        movementsPanel.finishMovementSelection();

        // Obtener referencias a los entrenadores
        Trainer trainer1 = getTrainer1();
        Trainer trainer2 = getTrainer2();

        // IMPORTANTE: Limpiar equipos anteriores para evitar duplicados
        trainer1.getTeam().clear();
        trainer2.getTeam().clear();

        // PASO CRUCIAL: Crear y agregar objetos Pokémon a los equipos de los entrenadores
        System.out.println("=== CONFIGURANDO EQUIPOS DE BATALLA ===");
        System.out.println("Configurando equipo del jugador:");
        for (String pokemonName : playerPokemonsList) {
            Pokemon template = pokedex.get(pokemonName);
            if (template != null) {
                // Crear un nuevo Pokémon basado en la plantilla del Pokédex
                Pokemon newPokemon = new Pokemon(
                        template.getName(),
                        template.getPrincipalType(),
                        template.getSecondaryType()
                );
                trainer1.addPokemon(newPokemon);
                System.out.println("- Añadido " + pokemonName + " al equipo del jugador");
            }
        }

        System.out.println("Configurando equipo del oponente:");
        for (String pokemonName : opponentPokemonsList) {
            Pokemon template = pokedex.get(pokemonName);
            if (template != null) {
                // Crear un nuevo Pokémon basado en la plantilla del Pokédex
                Pokemon newPokemon = new Pokemon(
                        template.getName(),
                        template.getPrincipalType(),
                        template.getSecondaryType()
                );
                trainer2.addPokemon(newPokemon);
                System.out.println("- Añadido " + pokemonName + " al equipo del oponente");
            }
        }

        // CRUCIAL: Aplicar movimientos a los Pokémon DESPUÉS de crearlos
        System.out.println("\n=== VERIFICANDO Y APLICANDO MOVIMIENTOS ===");
        Map<String, List<MovementsSelectionPanel.MovementInfo>> selectedMoves = movementsPanel.getAllSelectedMovements();

        // Verificar los Pokémon del jugador 1
        for (Pokemon pokemon : trainer1.getTeam()) {
            if (pokemon.getMovements() == null || pokemon.getMovements().isEmpty()) {
                System.out.println("⚠️ " + pokemon.getName() + " no tiene movimientos. Re-aplicando...");

                // Buscar los movimientos seleccionados o asignar aleatorios
                String mapKey = "player:" + pokemon.getName();
                List<String> moveNames = new ArrayList<>();

                if (selectedMoves.containsKey(mapKey) && !selectedMoves.get(mapKey).isEmpty()) {
                    for (MovementsSelectionPanel.MovementInfo move : selectedMoves.get(mapKey)) {
                        moveNames.add(move.getName());
                    }
                } else {
                    moveNames = assignRandomMovements(pokemon.getName());
                }

                // Re-aplicar los movimientos
                applyMovementsToTeam(pokemon.getName(), moveNames, true);
            }
        }

        // Verificar los Pokémon del jugador 2
        for (Pokemon pokemon : trainer2.getTeam()) {
            if (pokemon.getMovements() == null || pokemon.getMovements().isEmpty()) {
                System.out.println("⚠️ " + pokemon.getName() + " no tiene movimientos. Re-aplicando...");

                // Buscar los movimientos seleccionados o asignar aleatorios
                String mapKey = "opponent:" + pokemon.getName();
                List<String> moveNames = new ArrayList<>();

                if (selectedMoves.containsKey(mapKey) && !selectedMoves.get(mapKey).isEmpty()) {
                    for (MovementsSelectionPanel.MovementInfo move : selectedMoves.get(mapKey)) {
                        moveNames.add(move.getName());
                    }
                } else {
                    moveNames = assignRandomMovements(pokemon.getName());
                }

                // Re-aplicar los movimientos
                applyMovementsToTeam(pokemon.getName(), moveNames, false);
            }
        }

        // Configurar el FightsPanel con la referencia a la GUI principal
        fightsPanel.setMainGUI(this);

        // Establecer los equipos en el panel de batalla
        fightsPanel.setPlayerTeam(playerPokemonsList);
        fightsPanel.setOpponentTeam(opponentPokemonsList);

        // VERIFICACIÓN FINAL: Imprimir detalles de los equipos
        System.out.println("\n=== EQUIPOS DE BATALLA FINALES ===");
        verifyAndPrintTeams();
        System.out.println("=======================================");

        // Iniciar la batalla después de configurar todo correctamente
        startBattle();
    }

    /**
     * Verifica y muestra información detallada de los equipos
     */
    private void verifyAndPrintTeams() {
        Trainer trainer1 = getTrainer1();
        Trainer trainer2 = getTrainer2();

        System.out.println("Equipo del " + trainer1.getNombre() + ": " + trainer1.getTeam().size() + " Pokémon");
        for (Pokemon p : trainer1.getTeam()) {
            System.out.println("- " + p.getName() + ": " +
                    (p.getMovements() == null ? "Sin movimientos" :
                            p.getMovements().size() + " movimientos"));
            if (p.getMovements() != null) {
                for (Movement m : p.getMovements()) {
                    System.out.println("  * " + m.getName());
                }
            }
        }

        System.out.println("Equipo del " + trainer2.getNombre() + ": " + trainer2.getTeam().size() + " Pokémon");
        for (Pokemon p : trainer2.getTeam()) {
            System.out.println("- " + p.getName() + ": " +
                    (p.getMovements() == null ? "Sin movimientos" :
                            p.getMovements().size() + " movimientos"));
            if (p.getMovements() != null) {
                for (Movement m : p.getMovements()) {
                    System.out.println("  * " + m.getName());
                }
            }
        }
    }

    /**
     * Maneja la derrota del Pokémon del jugador
     */
    private void handlePlayerDefeat() {
        Trainer trainer1 = getTrainer1();
        ArrayList<Pokemon> alivePokemons = trainer1.getAlivePokemons();

        if (!alivePokemons.isEmpty()) {
            int option = JOptionPane.showConfirmDialog(this,
                    "Tu Pokémon ha sido derrotado. ¿Deseas cambiar a otro Pokémon?",
                    "Cambio de Pokémon",
                    JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                showPokemonTeam(trainer1);
            } else {
                endBattle(getTrainer2().getNombre());
            }
        } else {
            endBattle(getTrainer2().getNombre());
        }
    }

    /**
     * Maneja la derrota del Pokémon del oponente
     */
    private void handleOpponentDefeat() {
        Trainer trainer2 = getTrainer2();
        ArrayList<Pokemon> alivePokemons = trainer2.getAlivePokemons();

        if (!alivePokemons.isEmpty()) {
            // Si hay más Pokémon vivos, muestra la pantalla de selección para el oponente
            showPokemonTeam(trainer2);
        } else {
            endBattle(getTrainer1().getNombre());
        }
    }

    /**
     * Método para manejar la selección de Pokémon
     */
    public void handlePokemonSelection() {
        Object[] options = {"Jugador", "Oponente"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "¿Quién cambiará su Pokémon?",
                "Cambio de Pokémon",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        // Show the appropriate trainer's team
        if (choice == JOptionPane.YES_OPTION) {
            fightsPanel.changePlayerPokemon();
        } else if (choice == JOptionPane.NO_OPTION) {
            // Opponent's team
            fightsPanel.changeOpponentPokemon();
        }
    }

    /**
     * Muestra el equipo de Pokémon de un entrenador
     *
     * @param trainer Entrenador cuyo equipo se mostrará
     */
    private void showPokemonTeam(Trainer trainer) {
        // Clear previous content
        pokemonTeamPanel.removeAll();

        // Add a header
        JLabel titleLabel = new JLabel("Equipo de " + trainer.getNombre(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        pokemonTeamPanel.add(titleLabel);
        pokemonTeamPanel.add(new JLabel()); // Empty space for alignment

        List<Pokemon> team = trainer.getTeam();
        for (Pokemon pokemon : team) {
            // Create a panel for each Pokémon with image and info
            JPanel pokemonEntryPanel = new JPanel(new BorderLayout());

            // Add Pokémon image
            try {
                ImageIcon icon = new ImageIcon(getClass().getResource("/images/pokemon/" + pokemon.getName().toLowerCase() + ".png"));
                Image image = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(image));
                pokemonEntryPanel.add(imageLabel, BorderLayout.WEST);
            } catch (Exception e) {
                // If image can't be loaded, show text instead
                pokemonEntryPanel.add(new JLabel("[" + pokemon.getName() + "]"), BorderLayout.WEST);
            }

            // Add Pokémon info
            String status = pokemon.isFainted() ? "Debilitado" : "PS: " + pokemon.getCurrentPs() + "/" + pokemon.getMaxPs();
            JLabel infoLabel = new JLabel(pokemon.getName() + " - " + status);
            pokemonEntryPanel.add(infoLabel, BorderLayout.CENTER);

            // Add select button (disabled if fainted)
            JButton selectButton = new JButton("Seleccionar");
            selectButton.setEnabled(!pokemon.isFainted());
            selectButton.addActionListener(e -> {
                switchPokemon(trainer, pokemon);
                cardLayout.show(contentPanel, "BATALLA");
            });
            pokemonEntryPanel.add(selectButton, BorderLayout.EAST);

            pokemonTeamPanel.add(pokemonEntryPanel);
        }

        // Add a back button
        JButton backButton = new JButton("Volver");
        backButton.addActionListener(e -> cardLayout.show(contentPanel, "BATALLA"));
        pokemonTeamPanel.add(backButton);

        pokemonTeamPanel.revalidate();
        pokemonTeamPanel.repaint();

        // Show the Pokémon team panel
        cardLayout.show(contentPanel, "POKEMON_TEAM");
    }

    /**
     * Cambia el Pokémon activo de un entrenador
     *
     * @param trainer    Entrenador que cambia su Pokémon
     * @param newPokemon Nuevo Pokémon activo
     */
    private void switchPokemon(Trainer trainer, Pokemon newPokemon) {
        boolean isPlayer = trainer == getTrainer1();

        // Check if it's already the active Pokémon
        if ((isPlayer && playerActivePokemon == newPokemon) ||
                (!isPlayer && opponentActivePokemon == newPokemon)) {
            JOptionPane.showMessageDialog(this,
                    newPokemon.getName() + " ya está en combate!",
                    "Cambio de Pokémon",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Switch the Pokémon
        if (trainer.switchPokemon(newPokemon)) {
            if (isPlayer) {
                playerActivePokemon = newPokemon;
            } else {
                opponentActivePokemon = newPokemon;
            }

            JOptionPane.showMessageDialog(this,
                    trainer.getNombre() + " envía a " + newPokemon.getName() + "!",
                    "Cambio de Pokémon",
                    JOptionPane.INFORMATION_MESSAGE);

            // Update battle UI
            updateBattleUI();

            // If it's the player's turn, switch turns after changing Pokémon
            if (currentTurn == 1 && isPlayer || currentTurn == 2 && !isPlayer) {
                switchTurn();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cambiar a " + newPokemon.getName(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Maneja el cambio de Pokémon del jugador durante la batalla
     */
    public void handlePlayerPokemonChange(String pokemonName, int index) {
        Trainer trainer1 = getTrainer1();
        if (index < trainer1.getTeam().size()) {
            Pokemon newPokemon = trainer1.getTeam().get(index);
            if (trainer1.switchPokemon(newPokemon)) {
                playerActivePokemon = newPokemon;
                updateBattleUI();
            }
        }
    }

    /**
     * Maneja el cambio de Pokémon del oponente durante la batalla
     */
    public void handleOpponentPokemonChange(String pokemonName, int index) {
        Trainer trainer2 = getTrainer2();
        if (index < trainer2.getTeam().size()) {
            Pokemon newPokemon = trainer2.getTeam().get(index);
            if (trainer2.switchPokemon(newPokemon)) {
                opponentActivePokemon = newPokemon;
                updateBattleUI();
            }
        }
    }

    //==========================================================================
    // 7. GESTIÓN DE MOVIMIENTOS Y HABILIDADES
    //==========================================================================

    /**
     * Obtiene la información de los movimientos disponibles
     */
    public Map<String, MovementsSelectionPanel.MovementInfo> getMovementInfos() {
        Map<String, MovementsSelectionPanel.MovementInfo> movements = new HashMap<>();
        HashMap<String, Movement> domainMovements = createDefaultMovements();

        for (Map.Entry<String, Movement> entry : domainMovements.entrySet()) {
            Movement movement = entry.getValue();
            movements.put(entry.getKey(), new MovementsSelectionPanel.MovementInfo(
                    movement.getName(),
                    movement.getDescription(),
                    movement.getType().toString(),
                    movement.getPower(),
                    movement.getPP(),
                    movement.getPrecision()
            ));
        }

        return movements;
    }

    /**
     * Asigna movimientos aleatorios a un Pokémon
     */
    public List<String> assignRandomMovements(String pokemonName) {
        List<String> selectedMoves = new ArrayList<>();
        Pokemon pokemon = pokedex.get(pokemonName);

        if (pokemon != null) {
            HashMap<String, Movement> availableMovements = createDefaultMovements();
            List<Movement> compatibleMovements = new ArrayList<>();

            // Encontrar los movimientos compatibles
            for (Movement movement : availableMovements.values()) {
                compatibleMovements.add(movement);
            }

            // Seleccionar hasta 4 movimientos aleatorios
            Random random = new Random();
            int numToSelect = Math.min(4, compatibleMovements.size());

            for (int i = 0; i < numToSelect; i++) {
                int index = random.nextInt(compatibleMovements.size());
                selectedMoves.add(compatibleMovements.get(index).getName());
                compatibleMovements.remove(index);
            }
        }

        return selectedMoves;
    }

    /**
     * Guarda la selección de movimientos para un Pokémon
     */
    private void saveMovementSelection(String pokemonName, List<String> moveNames) {
        pokemonMovementSelections.put(pokemonName, new ArrayList<>(moveNames));
    }

    /**
     * Aplica los movimientos seleccionados a un Pokémon en el equipo
     */
    public void applyMovementsToTeam(String pokemonName, List<String> moveNames) {
        // Buscar en ambos equipos
        System.out.println("Aplicando movimientos a: " + pokemonName + " -> " + String.join(", ", moveNames));

        boolean applied1 = applyMovementsToPokemonInTeam(getTrainer1(), pokemonName, moveNames);
        boolean applied2 = applyMovementsToPokemonInTeam(getTrainer2(), pokemonName, moveNames);

        if (!applied1 && !applied2) {
            System.out.println("⚠️ ADVERTENCIA: No se encontró " + pokemonName + " en ningún equipo.");
        }

        // También guardar la selección en una variable global para referencia futura
        saveMovementSelection(pokemonName, moveNames);
    }

    /**
     * Aplica los movimientos directamente a un Pokémon
     */
    // Modificar el método applyMovementsDirectlyToPokemon en POOBkemonGUI
    private void applyMovementsDirectlyToPokemon(Pokemon pokemon, List<String> moveNames) {
        if (pokemon == null) {
            System.err.println("ERROR: Pokemon es null en applyMovementsDirectlyToPokemon");
            return;
        }

        if (moveNames == null || moveNames.isEmpty()) {
            System.err.println("ADVERTENCIA: No hay movimientos para aplicar a " + pokemon.getName());
            return;
        }

        System.out.println("\nAplicando " + moveNames.size() + " movimientos a " + pokemon.getName() + ":");

        // Limpiar movimientos actuales
        pokemon.clearMovements();

        // Añadir los movimientos seleccionados
        HashMap<String, Movement> availableMovements = createDefaultMovements();
        int count = 0;

        for (String moveName : moveNames) {
            Movement movement = availableMovements.get(moveName);
            if (movement != null) {
                pokemon.addMovement(movement);
                count++;
                System.out.println(" + Aplicado: " + moveName);
            } else {
                System.err.println(" - ERROR: No se encontró el movimiento " + moveName);
            }
        }

        if (count == 0) {
            System.err.println("ERROR: No se pudo aplicar ningún movimiento a " + pokemon.getName());
        } else {
            System.out.println("Aplicados " + count + " movimientos a " + pokemon.getName());
        }

        // Verificar que se aplicaron correctamente
        if (pokemon.getMovements() != null) {
            System.out.println("Movimientos finales en " + pokemon.getName() + ": " +
                    pokemon.getMovements().size());
        } else {
            System.err.println("ERROR: La lista de movimientos es NULL después de aplicarlos");
        }
    }

    /**
     * Busca un Pokémon en el equipo de un entrenador y le aplica los movimientos
     */
    private boolean applyMovementsToPokemonInTeam(Trainer trainer, String pokemonName, List<String> moveNames) {
        for (Pokemon pokemon : trainer.getTeam()) {
            if (pokemon.getName().equals(pokemonName)) {
                // Limpiar movimientos actuales
                pokemon.clearMovements();

                System.out.println("📋 Aplicando " + moveNames.size() + " movimientos a " + pokemonName + " del equipo de " + trainer.getNombre());

                // Añadir los seleccionados
                HashMap<String, Movement> availableMovements = createDefaultMovements();
                for (String moveName : moveNames) {
                    Movement movement = availableMovements.get(moveName);
                    if (movement != null) {
                        pokemon.addMovement(movement);
                        System.out.println("  ✓ Añadido: " + moveName);
                    } else {
                        System.out.println("  ✗ Movimiento no encontrado: " + moveName);
                    }
                }

                // Verificar que se hayan aplicado los movimientos
                if (pokemon.getMovements().isEmpty()) {
                    System.out.println("  ⚠️ ADVERTENCIA: No se aplicó ningún movimiento");
                } else {
                    System.out.println("  ✅ Total movimientos aplicados: " + pokemon.getMovements().size());
                }

                return true; // Se encontró el Pokémon y se aplicaron los movimientos
            }
        }
        return false; // No se encontró el Pokémon en el equipo
    }


    /**
     * Aplica los movimientos seleccionados a un Pokémon en el equipo
     *
     * @param pokemonName  Nombre del Pokémon
     * @param moveNames    Lista de nombres de movimientos
     * @param isPlayerTeam True si es el equipo del jugador, false si es del oponente
     * @return True si se aplicaron los movimientos correctamente
     */
    public boolean applyMovementsToTeam(String pokemonName, List<String> moveNames, boolean isPlayerTeam) {
        if (moveNames == null || moveNames.isEmpty()) {
            System.out.println("ADVERTENCIA: Lista de movimientos vacía para " + pokemonName);
            // Asignar al menos un movimiento por defecto como "Placaje"
            moveNames = new ArrayList<>();
        }

        Trainer targetTrainer = isPlayerTeam ? getTrainer1() : getTrainer2();

        if (targetTrainer == null) {
            System.err.println("ERROR: Entrenador nulo para " + (isPlayerTeam ? "jugador" : "oponente"));
            return false;
        }

        System.out.println("Aplicando " + moveNames.size() + " movimientos a: " + pokemonName +
                " del equipo de " + targetTrainer.getNombre());

        Pokemon targetPokemon = null;

        // Buscar el Pokémon en el equipo
        for (Pokemon pokemon : targetTrainer.getTeam()) {
            if (pokemon.getName().equals(pokemonName)) {
                targetPokemon = pokemon;
                break;
            }
        }

        if (targetPokemon == null) {
            System.err.println("ERROR: No se encontró " + pokemonName + " en el equipo de " +
                    targetTrainer.getNombre());
            return false;
        }

        // Limpiar movimientos existentes
        targetPokemon.clearMovements();

        // Obtener movimientos disponibles
        HashMap<String, Movement> availableMovements = createDefaultMovements();
        int movesAdded = 0;

        // Añadir los movimientos seleccionados
        for (String moveName : moveNames) {
            Movement movement = availableMovements.get(moveName);
            if (movement != null) {
                // IMPORTANTE: Usar una copia del movimiento original para evitar compartir referencias
                Movement movementCopy = movement.copy();
                if (movementCopy != null) {
                    targetPokemon.addMovement(movementCopy);
                    movesAdded++;
                    System.out.println("  ✓ Añadido: " + moveName + " a " + pokemonName);
                } else {
                    System.out.println("  ✗ Error al copiar el movimiento: " + moveName);
                }
            } else {
                System.out.println("  ✗ Movimiento no encontrado: " + moveName);
            }
        }

        // Verificar que se hayan aplicado movimientos
        if (movesAdded == 0) {
            System.out.println("  ⚠️ No se aplicó ningún movimiento a " + pokemonName + ". Añadiendo un movimiento básico.");

            // Añadir un movimiento básico como fallback
            Movement basicMove = availableMovements.get("Placaje");
            if (basicMove != null) {
                // IMPORTANTE: Usar una copia del movimiento
                Movement basicMoveCopy = basicMove.copy();
                targetPokemon.addMovement(basicMoveCopy);
                movesAdded++;
                System.out.println("  ✓ Añadido por defecto: Placaje a " + pokemonName);
            }
        }

        System.out.println("  ✅ Total movimientos aplicados a " + pokemonName + ": " + movesAdded);

        // Verificación final
        if (targetPokemon.getMovements() == null || targetPokemon.getMovements().isEmpty()) {
            System.err.println("ERROR: ¡Aún no hay movimientos para " + pokemonName + " después de la asignación!");
            return false;
        }

        return true;
    }

    /**
     * Método llamado cuando se selecciona un movimiento para un Pokémon
     */
    public void onMovementSelected(String pokemonName, String movementName) {
        // Este método puede ser usado para actualizar el modelo del dominio si es necesario
        System.out.println("Movimiento " + movementName + " seleccionado para " + pokemonName);
    }

    /**
     * Obtiene la información de un Pokémon para la selección de movimientos
     */
    public MovementsSelectionPanel.PokemonInfo getPokemonInfo(String pokemonName) {
        Pokemon pokemon = pokedex.get(pokemonName);
        if (pokemon == null) return null;

        String primaryType = pokemon.getPrincipalType() != null ? pokemon.getPrincipalType().toString() : "NORMAL";
        String secondaryType = pokemon.getSecondaryType() != null ? pokemon.getSecondaryType().toString() : null;

        return new MovementsSelectionPanel.PokemonInfo(pokemon.getName(), primaryType, secondaryType);
    }

    //==========================================================================
    // 8. GESTIÓN DE ÍTEMS Y OBJETOS
    //==========================================================================

    /**
     * Usa un ítem de la mochila
     */
//    private void useItem(Item item) {
//        Trainer currentTrainer = (currentTurn == 1) ? getTrainer1() : getTrainer2();
//        Pokemon targetPokemon = (currentTurn == 1) ? playerActivePokemon : opponentActivePokemon;
//
//        if (currentTrainer.useItem(item, targetPokemon)) {
//            JOptionPane.showMessageDialog(this,
//                    currentTrainer.getNombre() + " usó " + item.getName() + " en " + targetPokemon.getName(),
//                    "Item Usado",
//                    JOptionPane.INFORMATION_MESSAGE);
//        } else {
//            JOptionPane.showMessageDialog(this,
//                    "No se pudo usar el item.",
//                    "Error",
//                    JOptionPane.ERROR_MESSAGE);
//        }
//
//        // Update UI
//        updateBattleUI();
//
//        // Switch turn after using item
//        switchTurn();
//    }

    /**
     * Obtiene la información de los ítems disponibles
     */
    public Map<String, ItemsPanel.ItemInfo> getItemInfos() {
        Map<String, ItemsPanel.ItemInfo> items = new HashMap<>();
        HashMap<String, Item> domainItems = createDefaultItems();

        for (Map.Entry<String, Item> entry : domainItems.entrySet()) {
            Item item = entry.getValue();
            String itemType = item.getClass().getSimpleName(); // Obtener el tipo de clase
            items.put(entry.getKey(), new ItemsPanel.ItemInfo(
                    item.getName(),
                    item.getDescription(),
                    itemType  // Usar el nombre de la clase como tipo
            ));
        }

        return items;
    }

    /**
     * Elimina todos los ítems de un entrenador
     */
    public void clearTrainerItems(int trainerNumber) {
        Trainer trainer = (trainerNumber == 1) ? getTrainer1() : getTrainer2();
        if (trainer.getInventory() != null) {
            HashMap<String, Item> currentItems = trainer.getInventory().getItems();
            if (currentItems != null) {
                HashMap<String, Item> itemsCopy = new HashMap<>(currentItems);
                for (Item item : itemsCopy.values()) {
                    try {
                        trainer.getInventory().removeItem(item);
                    }catch(POOBkemonException e){
                        System.out.println("Error al eliminar el item: " + e.getMessage());
                    }
                }
            }
        } else {
            trainer.setInventory(new Inventory());
        }
    }

    /**
     * Añade un ítem a un entrenador por su nombre
     */
    public boolean addItemToTrainer(int trainerNumber, String itemName) {
        Trainer trainer = (trainerNumber == 1) ? getTrainer1() : getTrainer2();
        HashMap<String, Item> itemsMap = createDefaultItems();
        Item item = itemsMap.get(itemName);

        if (item != null) {
            if (trainer.getInventory() == null) {
                // Si el inventario es nulo, crear un nuevo inventario para el entrenador
                trainer.setInventory(new Inventory());
            }
            // Añadir el ítem directamente al inventario del entrenador
            trainer.addItem(item);
            return true;
        }
        return false;
    }

    /**
     * Crea los ítems predeterminados del juego
     */
    public HashMap<String, Item> createDefaultItems() {
        HashMap<String, Item> items = new HashMap<>();

        // Pociones
        NormalPotion potion = new NormalPotion();
        SuperPotion superPotion = new SuperPotion();
        HyperPotion hyperPotion = new HyperPotion();

        // Revive
        Revive revive = new Revive();
        Revive maxRevive = new Revive(true);

        // Añadir los items al mapa usando su nombre como clave
        items.put(potion.getName(), potion);
        items.put(superPotion.getName(), superPotion);
        items.put(hyperPotion.getName(), hyperPotion);
        items.put(revive.getName(), revive);
        items.put(maxRevive.getName(), maxRevive);

        return items;
    }

    //==========================================================================
    // 9. ACCESO A DATOS Y CREACIÓN DE RECURSOS
    //==========================================================================

    /**
     * Crea el Pokédex con todos los Pokémon disponibles
     */
    private TreeMap<String, Pokemon> createPokedex() {
        TreeMap<String, Pokemon> finalPokedex = new TreeMap<>();
        TreeMap<String, Pokemon> arrayPokedex = pooBkemon.getPokedex();
        for (Map.Entry<String, Pokemon> entry : arrayPokedex.entrySet()) {
            String key = entry.getKey();
            Pokemon value = entry.getValue();
            finalPokedex.put(key, value);
        }
        return finalPokedex;
    }

    /**
     * Crea los movimientos predeterminados del juego
     */
    public HashMap<String, Movement> createDefaultMovements() {
        HashMap<String, Movement> finalMovements = new HashMap<>();
        TreeMap<String, Movement> arrayMovements = pooBkemon.getDefaultMovementsMap();
        for (Map.Entry<String, Movement> entry : arrayMovements.entrySet()) {
            String key = entry.getKey();
            Movement value = entry.getValue();
            finalMovements.put(key, value);
        }
        return finalMovements;
    }

    /**
     * Obtiene el entrenador del jugador 1
     */
    public Trainer getTrainer1() {
        Trainer trainer1 = pooBkemon.getTrainers().get("Player 1");
        return trainer1;
    }

    /**
     * Obtiene el entrenador del jugador 2
     */
    public Trainer getTrainer2() {
        Trainer trainer2 = pooBkemon.getTrainers().get("Player 2");
        return trainer2;
    }

    /**
     * Obtiene el equipo del entrenador 1
     */
    public List<Pokemon> getTrainerTeam() {
        Trainer trainer1 = getTrainer1();
        List<Pokemon> team1 = trainer1.getTeam();
        return team1;
    }

    /**
     * Obtiene el equipo del entrenador 2
     */
    public List<Pokemon> getOpponentTeam() {
        Trainer trainer2 = getTrainer2();
        List<Pokemon> team2 = trainer2.getTeam();
        return team2;
    }

    /**
     * Obtiene el número de Pokémon en el equipo de un entrenador
     */
    public int getTrainerPokemonCount(int trainerNumber) {
        Trainer trainer = (trainerNumber == 1) ? getTrainer1() : getTrainer2();
        return trainer.getTeam() == null ? 0 : trainer.getTeam().size();
    }

    //==========================================================================
    // 10. UTILIDADES Y MÉTODOS DE CIERRE
    //==========================================================================

    /**
     * Maneja el cierre de la ventana
     */
    public void closeWindow() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que quieres salir?",
                "Confirmar Salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Maneja la acción de salir del juego
     */
    public void exit() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que quieres salir?",
                "Confirmar Salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Método principal para iniciar la aplicación
     */
    public static void main(String[] args) {
        POOBkemonGUI pooBkemonGUI = new POOBkemonGUI();
        pooBkemonGUI.setLocationRelativeTo(null);
        pooBkemonGUI.setVisible(true);
    }
}
