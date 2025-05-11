package src.presentation;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel para gestionar y mostrar la batalla de Pokémon entre dos jugadores.
 */
public class FightsPanel extends JPanel {
    private boolean inBattle = false;
    private Timer turnTimer;
    private POOBkemonGUI mainGUI;
    private ImageIcon background;
    private ImageIcon playerPokemon;
    private ImageIcon opponentPokemon;
    private JButton fightButton;
    private JButton bagButton;
    private JButton pokemonButton;
    private JButton runButton;
    private JButton pauseButton;
    private JLabel turnLabel; // Etiqueta para mostrar de quién es el turno
    private ArrayList<JButton> buttons = new ArrayList<>();

    private List<String> playerTeam;
    private List<String> opponentTeam;

    private int currentPlayerPokemonIndex = 0;
    private int currentOpponentPokemonIndex = 0;

    private boolean canChangePlayerPokemon = true;
    private boolean canChangeOpponentPokemon = true;

    private int playerHealth = 100;
    private int opponentHealth = 100;
    private String playerName = "";
    private String opponentName = "";
    private int playerLevel = 100;
    private int opponentLevel = 100;

    // Control del turno de jugadores
    private boolean isPlayer1Turn = true; // true = turno del jugador 1, false = turno del jugador 2
    private String player1Name = "Jugador 1";
    private String player2Name = "Jugador 2";

    private final double PLAYER_X_RATIO = 0.167;
    private final double PLAYER_Y_RATIO = 0.6;
    private final double PLAYER_SIZE_RATIO = 0.2;

    private final double OPPONENT_X_RATIO = 0.65;
    private final double OPPONENT_Y_RATIO = 0.15;
    private final double OPPONENT_SIZE_RATIO = 0.25;

    private final double TEXT_BOX_HEIGHT_RATIO = 0.083;
    private final double OPTIONS_BOX_WIDTH_RATIO = 0.5;

    /**
     * Constructor del panel de batalla.
     * Inicializa los componentes y configura el diseño.
     */
    public FightsPanel() {
        setLayout(null);

        try {
            background = new ImageIcon(getClass().getResource("/resources/escenas/batalla.png"));
        } catch (NullPointerException e) {
            System.err.println("Error: No se pudieron cargar las imágenes. Verifica las rutas.");
        }

        fightButton = createOptionButton("FIGHT");
        bagButton = createOptionButton("BAG");
        pokemonButton = createOptionButton("POKÉMON");
        runButton = createOptionButton("RUN");
        pauseButton = createOptionButton("PAUSE");

        // Crear etiqueta de turno con estilo destacado
        turnLabel = new JLabel("Turno: " + player1Name);
        turnLabel.setFont(new Font("Arial", Font.BOLD, 18));
        turnLabel.setForeground(Color.WHITE);
        turnLabel.setBackground(new Color(0, 0, 0, 150));
        turnLabel.setOpaque(true);
        turnLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.YELLOW, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        turnLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(turnLabel);

        add(fightButton);
        add(bagButton);
        add(pokemonButton);
        add(runButton);
        add(pauseButton);
        buttons.add(fightButton);
        buttons.add(bagButton);
        buttons.add(pokemonButton);
        buttons.add(runButton);
        buttons.add(pauseButton);

        setButtons();


        // Inicializar los equipos vacíos
        playerTeam = new ArrayList<>();
        opponentTeam = new ArrayList<>();
    }


    /**
     * Maneja la acción de ataque según el jugador actual
     */
    private void handleFightAction() {
        if (inBattle) {
            // Obtener el Pokémon actual según el turno
            String currentPokemonName = isPlayer1Turn ? playerName : opponentName;
            String currentPlayer = isPlayer1Turn ? player1Name : player2Name;

            // Este es el cambio clave: obtener los movimientos específicos asignados al Pokémon
            // a través de la referencia a la GUI principal
            if (mainGUI == null) {
                JOptionPane.showMessageDialog(this,
                        "Error: No se pudo acceder a los movimientos seleccionados.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Aquí recuperamos los movimientos que fueron seleccionados previamente
            List<String> moveOptions = new ArrayList<>();

            try {
                if (isPlayer1Turn) {
                    // Obtener movimientos para el Pokémon del jugador 1 (actual)
                    moveOptions = getMoveNamesForPokemon(mainGUI.getTrainer1(), currentPlayerPokemonIndex);

                    // Debug log para ver qué movimientos se encontraron
                    System.out.println("Movimientos para " + currentPokemonName + " (Jugador 1): " +
                            String.join(", ", moveOptions));
                } else {
                    // Obtener movimientos para el Pokémon del jugador 2 (oponente)
                    moveOptions = getMoveNamesForPokemon(mainGUI.getTrainer2(), currentOpponentPokemonIndex);

                    // Debug log para ver qué movimientos se encontraron
                    System.out.println("Movimientos para " + currentPokemonName + " (Jugador 2): " +
                            String.join(", ", moveOptions));
                }

                // Verificar si tenemos movimientos
                if (moveOptions == null || moveOptions.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "No hay movimientos disponibles para " + currentPokemonName,
                            "Sin movimientos", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Convertir la lista a array para mostrarla en el diálogo
                String[] movesArray = moveOptions.toArray(new String[0]);

                // Mostrar el diálogo para seleccionar el movimiento
                int moveChoice = JOptionPane.showOptionDialog(
                        this,
                        currentPlayer + ", elige un movimiento para " + currentPokemonName,
                        "Selección de Movimiento",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        movesArray,
                        movesArray[0]
                );

                // Procesar la selección si se eligió un movimiento
                if (moveChoice != JOptionPane.CLOSED_OPTION) {
                    String moveName = movesArray[moveChoice];
                    executeAttack(moveName);
                    switchTurn(); // Cambiar al turno del otro jugador después del ataque
                }

            } catch (Exception e) {
                // Manejo de errores más robusto
                System.err.println("Error al mostrar movimientos: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Ha ocurrido un error al mostrar los movimientos: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "La batalla aún no ha comenzado.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Obtiene los nombres de los movimientos de un Pokémon específico
     * @param trainer El entrenador que posee al Pokémon
     * @param pokemonIndex El índice del Pokémon en el equipo del entrenador
     * @return Lista con los nombres de los movimientos
     */
    private List<String> getMoveNamesForPokemon(src.domain.Trainer trainer, int pokemonIndex) {
        List<String> moveNames = new ArrayList<>();

        if (trainer != null && trainer.getTeam() != null && pokemonIndex < trainer.getTeam().size()) {
            src.domain.Pokemon pokemon = trainer.getTeam().get(pokemonIndex);

            // Debug del Pokémon actual
            System.out.println("Obteniendo movimientos para: " + pokemon.getName() +
                    " (índice " + pokemonIndex + ")");

            if (pokemon != null && pokemon.getMovements() != null) {
                // Debug de cuántos movimientos tiene el Pokémon
                System.out.println("El Pokémon tiene " + pokemon.getMovements().size() + " movimientos");

                for (src.domain.Movement movement : pokemon.getMovements()) {
                    moveNames.add(movement.getName());
                    // Debug de cada movimiento encontrado
                    System.out.println(" - Movimiento encontrado: " + movement.getName());
                }
            } else {
                System.out.println("ERROR: El Pokémon o sus movimientos son nulos");
            }
        } else {
            System.out.println("ERROR: El entrenador, su equipo, o el índice del Pokémon son inválidos");
        }

        return moveNames;
    }
    /**
     * Ejecuta el ataque seleccionado por el jugador actual, utilizando el sistema de combate real
     * @param moveName El nombre del movimiento seleccionado
     */
    /**
     * Ejecuta el ataque seleccionado delegando en la GUI principal
     * @param moveName El nombre del movimiento seleccionado
     */
    private void executeAttack(String moveName) {
        if (mainGUI == null) {
            JOptionPane.showMessageDialog(this,
                    "Error: No se pudo acceder a la GUI principal.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Determinar atacante y objetivo según el turno
            boolean isPlayerAttacking = isPlayer1Turn;

            // Ejecutar el ataque delegando en la GUI principal
            int damage = mainGUI.executeMovement(
                    moveName,
                    isPlayerAttacking,
                    currentPlayerPokemonIndex,
                    currentOpponentPokemonIndex
            );

            // Actualizar nombres para el mensaje
            String attackerName = isPlayerAttacking ? playerName : opponentName;
            String targetName = isPlayerAttacking ? opponentName : playerName;

            // Mostrar mensaje de ataque con el daño calculado
            JOptionPane.showMessageDialog(
                    this,
                    attackerName + " usa " + moveName + "!\n" +
                            "¡" + targetName + " recibe " + damage + " puntos de daño!",
                    "Ataque",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Actualizar barras de salud en la interfaz
            int playerHealthPercent = mainGUI.getPokemonHealthPercentage(true, currentPlayerPokemonIndex);
            int opponentHealthPercent = mainGUI.getPokemonHealthPercentage(false, currentOpponentPokemonIndex);

            playerHealth = playerHealthPercent;
            opponentHealth = opponentHealthPercent;

            // Verificar si algún Pokémon se debilitó
            boolean targetDefeated = isPlayerAttacking ?
                    (opponentHealthPercent <= 0) : (playerHealthPercent <= 0);

            if (targetDefeated) {
                handlePokemonFainted(!isPlayerAttacking);
            }

            // Actualizar la interfaz
            repaint();

        } catch (Exception e) {
            // Manejo de excepciones generales
            System.err.println("Error al ejecutar el ataque: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al ejecutar el ataque: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Maneja el caso cuando un Pokémon se debilita
     * @param isPlayerPokemon true si es el Pokémon del jugador, false si es del oponente
     */
    private void handlePokemonFainted(boolean isPlayerPokemon) {
        String faintedName = isPlayerPokemon ? playerName : opponentName;
        if (isPlayerPokemon) {
            playerHealth = 0;
        } else {
            opponentHealth = 0;
        }
        repaint();
        JOptionPane.showMessageDialog(
                this,
                "¡" + faintedName + " se ha debilitado!",
                "Pokémon debilitado",
                JOptionPane.INFORMATION_MESSAGE
        );

        // Verificar si hay más Pokémon disponibles
        if (isPlayerPokemon) {
            if (currentPlayerPokemonIndex < playerTeam.size() - 1) {
                // Forzar cambio de Pokémon
                forceChangePokemon(true);
            } else {
                endBattle(false); // Jugador 1 pierde
            }
        } else {
            if (currentOpponentPokemonIndex < opponentTeam.size() - 1) {
                // Forzar cambio de Pokémon
                forceChangePokemon(false);
            } else {
                endBattle(true); // Jugador 1 gana
            }
        }
    }

    /**
     * Fuerza el cambio de Pokémon cuando uno se debilita
     * @param isPlayer true para cambiar el Pokémon del jugador, false para el del oponente
     */
    private void forceChangePokemon(boolean isPlayer) {
        String ownerName = isPlayer ? player1Name : player2Name;
        List<String> team = isPlayer ? playerTeam : opponentTeam;
        int currentIndex = isPlayer ? currentPlayerPokemonIndex : currentOpponentPokemonIndex;

        // Crear un panel para seleccionar el siguiente Pokémon
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel message = new JLabel(ownerName + ", tu Pokémon se ha debilitado. Elige otro:");
        panel.add(message);

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[team.size() - (currentIndex + 1)];

        for (int i = 0; i < buttons.length; i++) {
            int pokemonIndex = currentIndex + 1 + i;
            buttons[i] = new JRadioButton(team.get(pokemonIndex));
            group.add(buttons[i]);
            panel.add(buttons[i]);

            // Seleccionar el primero por defecto
            if (i == 0) buttons[i].setSelected(true);
        }

        JOptionPane.showMessageDialog(this, panel, "Cambio de Pokémon", JOptionPane.PLAIN_MESSAGE);

        // Encontrar cuál fue seleccionado
        int selectedIndex = currentIndex + 1; // Default al siguiente
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].isSelected()) {
                selectedIndex = currentIndex + 1 + i;
                break;
            }
        }

        // Realizar el cambio
        if (isPlayer) {
            currentPlayerPokemonIndex = selectedIndex;
            String newPokemon = playerTeam.get(selectedIndex);
            loadPlayerPokemonImage(newPokemon);
            setPlayerInfo(newPokemon, playerLevel);
            playerHealth = 100; // Restaurar salud al nuevo Pokémon

            // Notificar a la GUI principal sobre el cambio
            if (mainGUI != null) {
                mainGUI.handlePlayerPokemonChange(newPokemon, selectedIndex);
            }
        } else {
            currentOpponentPokemonIndex = selectedIndex;
            String newPokemon = opponentTeam.get(selectedIndex);
            loadOpponentPokemonImage(newPokemon);
            setOpponentInfo(newPokemon, opponentLevel);
            opponentHealth = 100; // Restaurar salud al nuevo Pokémon

            // Notificar a la GUI principal sobre el cambio
            if (mainGUI != null) {
                mainGUI.handleOpponentPokemonChange(newPokemon, selectedIndex);
            }
        }

        repaint();
    }

    /**
     * Finaliza la batalla cuando un jugador gana
     * @param player1Wins true si ganó el jugador 1, false si ganó el jugador 2
     */
    private void endBattle(boolean player1Wins) {
        String winnerName = player1Wins ? player1Name : player2Name;

        JOptionPane.showMessageDialog(
                this,
                "¡" + winnerName + " ha ganado la batalla!",
                "Fin del Combate",
                JOptionPane.INFORMATION_MESSAGE
        );

        inBattle = false;
        if (mainGUI != null) {
            mainGUI.cardLayout.show(mainGUI.contentPanel, "INICIO");
        }
    }

    /**
     * Cambia el turno al otro jugador y actualiza la UI
     */
    private void switchTurn() {
        isPlayer1Turn = !isPlayer1Turn;
        String currentPlayer = isPlayer1Turn ? player1Name : player2Name;
        turnLabel.setText("Turno: " + currentPlayer);

        // Cambiar color según el jugador
        if (isPlayer1Turn) {
            turnLabel.setForeground(Color.WHITE);
            turnLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.YELLOW, 2),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        } else {
            turnLabel.setForeground(Color.WHITE);
            turnLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.CYAN, 2),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        }

        JOptionPane.showMessageDialog(
                this,
                "¡Ahora es el turno de " + currentPlayer + "!",
                "Cambio de Turno",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Crea un botón de opción con un texto específico.
     *
     * @param text El texto que se mostrará en el botón.
     * @return El botón creado.
     */
    private JButton createOptionButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(new Color(50, 50, 50));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));

        // Efecto al pasar el cursor
        button.setRolloverEnabled(true);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setBackground(new Color(70, 70, 70));

        return button;
    }

    /**
     * Configura el tamaño y la posición de los botones de opciones.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        if (background != null) {
            g.drawImage(background.getImage(), 0, 0, panelWidth, panelHeight, this);
        }

        int playerPokemonSize = (int) (panelWidth * PLAYER_SIZE_RATIO);
        int playerX = (int) (panelWidth * PLAYER_X_RATIO);
        int playerY = (int) (panelHeight * PLAYER_Y_RATIO);

        int opponentPokemonSize = (int) (panelWidth * OPPONENT_SIZE_RATIO);
        int opponentX = (int) (panelWidth * OPPONENT_X_RATIO);
        int opponentY = (int) (panelHeight * OPPONENT_Y_RATIO);

        if (playerPokemon != null) {
            g.drawImage(playerPokemon.getImage(), playerX, playerY, playerPokemonSize, playerPokemonSize, this);
        }

        if (opponentPokemon != null) {
            g.drawImage(opponentPokemon.getImage(), opponentX, opponentY, opponentPokemonSize, opponentPokemonSize, this);
        }

        // Dibujar barras de salud y nombres
        drawHealthBarWithInfo(g, playerX, playerY - 20, playerPokemonSize, playerHealth,
                playerName + " (" + player1Name + ")", playerLevel, Color.GREEN);
        drawHealthBarWithInfo(g, opponentX, opponentY - 20, opponentPokemonSize, opponentHealth,
                opponentName + " (" + player2Name + ")", opponentLevel, Color.RED);

        int rawTextBoxHeight = (int) (panelHeight * TEXT_BOX_HEIGHT_RATIO);
        int textBoxHeight = Math.max(rawTextBoxHeight, 60);
        int textBoxY = panelHeight - textBoxHeight;

        // Fondo de la barra de texto
        g.setColor(new Color(0, 128, 128));
        g.fillRoundRect(0, textBoxY, panelWidth, textBoxHeight, 15, 15); // Bordes redondeados

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, Math.max(12, panelWidth / 80)));

        // Mostrar mensaje basado en el turno actual
        String currentPlayerName = isPlayer1Turn ? player1Name : player2Name;
        String currentPokemonName = isPlayer1Turn ? playerName : opponentName;
        g.drawString("¿Qué hará " + currentPlayerName + " con " + currentPokemonName + "?",
                10, textBoxY + (textBoxHeight / 2) + 5);

        int optionsBoxWidth = (int) (panelWidth * OPTIONS_BOX_WIDTH_RATIO);
        int optionsBoxHeight = textBoxHeight;
        int optionsBoxX = panelWidth - optionsBoxWidth;
        int optionsBoxY = textBoxY;

        // Caja de opciones con borde redondeado
        g.setColor(new Color(50, 50, 50));
        g.fillRoundRect(optionsBoxX, optionsBoxY, optionsBoxWidth, optionsBoxHeight, 15, 15);

        // Posicionar etiqueta de turno
        turnLabel.setBounds(panelWidth/2 - 100, 10, 200, 40);

        repositionButtons();
    }

    /**
     * Dibuja una barra de salud con información adicional.
     */
    private void drawHealthBarWithInfo(Graphics g, int x, int y, int width, int health, String name, int level, Color color) {
        int barWidth = (int) (width * 0.8);
        int barHeight = 10;
        int filledWidth = (int) (barWidth * (health / 100.0));

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString(name + " Lv" + level, x, y - 10);

        g.setColor(Color.GRAY);
        g.fillRect(x, y, barWidth, barHeight);

        g.setColor(color);
        g.fillRect(x, y, filledWidth, barHeight);

        g.setColor(Color.BLACK);
        g.drawRect(x, y, barWidth, barHeight);
    }

    /**
     * Reposiciona los botones de opciones en la interfaz.
     */
    private void repositionButtons() {
        int panelWidth = getWidth();
        int panelHeight = getHeight();

        int rawTextBoxHeight = (int) (panelHeight * TEXT_BOX_HEIGHT_RATIO);
        int textBoxHeight = Math.max(rawTextBoxHeight, 60); // altura mínima

        int optionsBoxWidth = (int) (panelWidth * OPTIONS_BOX_WIDTH_RATIO);
        int optionsBoxHeight = textBoxHeight;
        int optionsBoxX = panelWidth - optionsBoxWidth;
        int optionsBoxY = panelHeight - textBoxHeight;

        int buttonWidth = optionsBoxWidth / 2 - 10;
        int buttonHeight = optionsBoxHeight / 2 - 5;
        int buttonMarginX = 5;
        int buttonMarginY = 5;

        fightButton.setBounds(optionsBoxX + buttonMarginX, optionsBoxY + buttonMarginY, buttonWidth, buttonHeight);
        bagButton.setBounds(optionsBoxX + buttonWidth + 2 * buttonMarginX, optionsBoxY + buttonMarginY, buttonWidth, buttonHeight);
        pokemonButton.setBounds(optionsBoxX + buttonMarginX, optionsBoxY + buttonHeight + 2 * buttonMarginY, buttonWidth, buttonHeight);
        runButton.setBounds(optionsBoxX + buttonWidth + 2 * buttonMarginX, optionsBoxY + buttonHeight + 2 * buttonMarginY, buttonWidth, buttonHeight);
        int pauseButtonWidth = 100;
        int pauseButtonHeight = 40;
        int pauseButtonX = 10;
        int pauseButtonY = 10;
        pauseButton.setBounds(pauseButtonX, pauseButtonY, pauseButtonWidth, pauseButtonHeight);
    }

    /**
     * Inicia una batalla entre dos jugadores
     * @param player1Name Nombre del jugador 1
     * @param player2Name Nombre del jugador 2
     */
    public void startBattle(String player1Name, String player2Name) {
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.isPlayer1Turn = true; // Comienza el jugador 1
        this.inBattle = true;

        // Actualizar etiqueta de turno
        turnLabel.setText("Turno: " + player1Name);

        JOptionPane.showMessageDialog(
                this,
                "¡Comienza la batalla Pokémon!\n" +
                        player1Name + " vs " + player2Name + "\n\n" +
                        "El primer turno es para " + player1Name,
                "¡Batalla iniciada!",
                JOptionPane.INFORMATION_MESSAGE
        );

        repaint();
    }

    /**
     * Configura los Pokémon seleccionados del jugador en la batalla.
     * Este método se conecta con el PokemonSelectionPanel.
     */
    public void setPlayerTeam(List<String> playerTeam) {
        this.playerTeam = playerTeam;
        if (playerTeam != null && !playerTeam.isEmpty()) {
            currentPlayerPokemonIndex = 0;
            String firstPokemon = playerTeam.get(0);

            // Intentar cargar imagen desde diferentes rutas
            loadPlayerPokemonImage(firstPokemon);

            // Establecer información
            setPlayerInfo(firstPokemon, 100);
        }
    }

    /**
     * Configura los Pokémon seleccionados del oponente en la batalla.
     * Este método se conecta con el PokemonSelectionPanel.
     */
    public void setOpponentTeam(List<String> opponentTeam) {
        this.opponentTeam = opponentTeam;
        if (opponentTeam != null && !opponentTeam.isEmpty()) {
            currentOpponentPokemonIndex = 0;
            String firstPokemon = opponentTeam.get(0);

            // Intentar cargar imagen desde diferentes rutas
            loadOpponentPokemonImage(firstPokemon);

            // Establecer información
            setOpponentInfo(firstPokemon, 100);
        }
    }

    /**
     * Intenta cargar la imagen del Pokémon del jugador únicamente desde la ruta especificada
     */
    private void loadPlayerPokemonImage(String pokemonName) {
        boolean imageLoaded = false;

        // Única ruta permitida para el jugador
        try {
            File file = new File("resources/pokedex/" + pokemonName + "Back.png");
            if (file.exists()) {
                playerPokemon = new ImageIcon(file.getAbsolutePath());
                imageLoaded = true;
                System.out.println("Imagen del jugador cargada desde: " + file.getAbsolutePath());
            } else {
                System.out.println("No se encontró la imagen del jugador en la ruta: " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error intentando cargar imagen del jugador: " + e.getMessage());
        }


        repaint();
    }

    /**
     * Intenta cargar la imagen del Pokémon del oponente únicamente desde la ruta especificada
     */
    private void loadOpponentPokemonImage(String pokemonName) {
        boolean imageLoaded = false;

        // Única ruta permitida para el oponente
        try {
            File file = new File("resources/pokedex/" + pokemonName + "Front.png");
            if (file.exists()) {
                opponentPokemon = new ImageIcon(file.getAbsolutePath());
                imageLoaded = true;
                System.out.println("Imagen del oponente cargada desde: " + file.getAbsolutePath());
            } else {
                System.out.println("No se encontró la imagen del oponente en la ruta: " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error intentando cargar imagen del oponente: " + e.getMessage());
        }

        repaint();
    }

    /**
     * Cambia el Pokémon del jugador con un diálogo mejorado.
     */
    public void changePlayerPokemon() {
        if (playerTeam == null || playerTeam.isEmpty() || !canChangePlayerPokemon) {
            JOptionPane.showMessageDialog(this,
                    "No hay Pokémon disponibles para cambiar.",
                    "Equipo vacío",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Si solo hay un Pokémon, no se puede cambiar
        if (playerTeam.size() == 1) {
            JOptionPane.showMessageDialog(this,
                    "Solo tienes un Pokémon en tu equipo.",
                    "No se puede cambiar",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Crear un panel personalizado para mostrar los Pokémon
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Selecciona un Pokémon:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));

        // Grupo de botones para la selección
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[playerTeam.size()];

        for (int i = 0; i < playerTeam.size(); i++) {
            String pokemon = playerTeam.get(i);
            buttons[i] = new JRadioButton(pokemon);
            if (i == currentPlayerPokemonIndex) {
                buttons[i].setText(pokemon + " (Activo)");
                buttons[i].setEnabled(false);
            }
            group.add(buttons[i]);
            panel.add(buttons[i]);
            panel.add(Box.createVerticalStrut(5));
        }

        // Mostrar el diálogo
        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Cambiar Pokémon del Jugador",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        // Procesar la selección
        if (result == JOptionPane.OK_OPTION) {
            boolean pokemonSelected = false;
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i].isSelected()) {
                    String selectedPokemon = playerTeam.get(i);
                    currentPlayerPokemonIndex = i;
                    loadPlayerPokemonImage(selectedPokemon);
                    setPlayerInfo(selectedPokemon, playerLevel);
                    playerHealth = 100; // Restaurar salud al nuevo Pokémon

                    // ELIMINAMOS ESTA SECCIÓN PROBLEMÁTICA que estaba redirigiéndote
                    // a la pantalla de selección:
                /*
                if (mainGUI != null) {
                    mainGUI.handlePlayerPokemonChange(selectedPokemon, i);
                }
                */

                    JOptionPane.showMessageDialog(this,
                            "¡Adelante, " + selectedPokemon + "!",
                            "Cambio de Pokémon",
                            JOptionPane.INFORMATION_MESSAGE);

                    pokemonSelected = true;
                    break;
                }
            }

            // Si no se seleccionó ningún Pokémon, mostrar un mensaje
            if (!pokemonSelected) {
                JOptionPane.showMessageDialog(this,
                        "Debes seleccionar un Pokémon para continuar.",
                        "Sin selección",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Cambia el Pokémon del oponente con un diálogo mejorado.
     */
    public void changeOpponentPokemon() {
        if (opponentTeam == null || opponentTeam.isEmpty() || !canChangeOpponentPokemon) {
            JOptionPane.showMessageDialog(this,
                    "No hay Pokémon disponibles para cambiar.",
                    "Equipo vacío",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Si solo hay un Pokémon, no se puede cambiar
        if (opponentTeam.size() == 1) {
            JOptionPane.showMessageDialog(this,
                    "Solo hay un Pokémon en el equipo del oponente.",
                    "No se puede cambiar",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Crear un panel personalizado para mostrar los Pokémon
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Selecciona un Pokémon para el oponente:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));

        // Grupo de botones para la selección
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[opponentTeam.size()];

        for (int i = 0; i < opponentTeam.size(); i++) {
            String pokemon = opponentTeam.get(i);
            buttons[i] = new JRadioButton(pokemon);
            if (i == currentOpponentPokemonIndex) {
                buttons[i].setText(pokemon + " (Activo)");
                buttons[i].setEnabled(false);
            }
            group.add(buttons[i]);
            panel.add(buttons[i]);
            panel.add(Box.createVerticalStrut(5));
        }

        // Mostrar el diálogo
        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Cambiar Pokémon del Oponente",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        // Procesar la selección
        if (result == JOptionPane.OK_OPTION) {
            boolean pokemonSelected = false;
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i].isSelected()) {
                    String selectedPokemon = opponentTeam.get(i);
                    currentOpponentPokemonIndex = i;
                    loadOpponentPokemonImage(selectedPokemon);
                    setOpponentInfo(selectedPokemon, opponentLevel);
                    opponentHealth = 100;

                    JOptionPane.showMessageDialog(this,
                            "¡El oponente envía a " + selectedPokemon + "!",
                            "Cambio de Pokémon",
                            JOptionPane.INFORMATION_MESSAGE);

                    pokemonSelected = true;
                    break;
                }
            }

            // Si no se seleccionó ningún Pokémon, mostrar un mensaje
            if (!pokemonSelected) {
                JOptionPane.showMessageDialog(this,
                        "Debes seleccionar un Pokémon para continuar.",
                        "Sin selección",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Establece la información del Pokémon del jugador.
     */
    public void setPlayerInfo(String name, int level) {
        this.playerName = name;
        this.playerLevel = level;
        repaint();
    }

    /**
     * Obtiene el botón de pausa.
     */
    public JButton getPauseButton() {
        return pauseButton;
    }

    /**
     * Establece la información del Pokémon del oponente.
     */
    public void setOpponentInfo(String name, int level) {
        this.opponentName = name;
        this.opponentLevel = level;
        repaint();
    }

    public void setPlayerPokemonImage(String imagePath) {
        try {
            playerPokemon = new ImageIcon(getClass().getResource(imagePath));
            if (playerPokemon.getIconWidth() <= 0) {
                loadPlayerPokemonImage(playerName);
            }
        } catch (Exception e) {
            System.err.println("Error cargando imagen del jugador: " + e.getMessage());
            loadPlayerPokemonImage(playerName);
        }
        repaint();
    }

    public void setOpponentPokemonImage(String imagePath) {
        try {
            opponentPokemon = new ImageIcon(getClass().getResource(imagePath));
            if (opponentPokemon.getIconWidth() <= 0) {
                loadOpponentPokemonImage(opponentName);
            }
        } catch (Exception e) {
            System.err.println("Error cargando imagen del oponente: " + e.getMessage());
            loadOpponentPokemonImage(opponentName);
        }
        repaint();
    }

    public void run() {
        JOptionPane.showMessageDialog(this, "El jugador ha decidido huir.", "Fin del Combate", JOptionPane.INFORMATION_MESSAGE);
        if (turnTimer != null) {
            turnTimer.stop();
        }
        inBattle = false;
        if (mainGUI != null) {
            mainGUI.cardLayout.show(mainGUI.contentPanel, "INICIO");
        }
    }

    public void updatePokemonInfo(String playerPokemonName, int playerPokemonLevel, int playerHealthPercent,
                                  String opponentPokemonName, int opponentPokemonLevel, int opponentHealthPercent) {
        // Actualizar información del jugador
        this.playerName = playerPokemonName;
        this.playerLevel = playerPokemonLevel;
        this.playerHealth = playerHealthPercent;

        // Actualizar información del oponente
        this.opponentName = opponentPokemonName;
        this.opponentLevel = opponentPokemonLevel;
        this.opponentHealth = opponentHealthPercent;

        // Cargar imágenes
        loadPlayerPokemonImage(playerPokemonName);
        loadOpponentPokemonImage(opponentPokemonName);

        repaint();
    }


    /**
     * Obtiene el botón de "PELEA".
     */
    public JButton getFightButton() {
        return fightButton;
    }

    /**
     * Obtiene el botón de "BOLSA".
     */
    public JButton getBagButton() {
        return bagButton;
    }

    /**
     * Obtiene el botón de "POKÉMON".
     */
    public JButton getPokemonButton() {
        return pokemonButton;
    }

    /**
     * Obtiene el botón de "CORRER".
     */
    public JButton getRunButton() {
        return runButton;
    }

    // El resto de los métodos se mantienen igual...

    /**
     * Configura el color y el cursor de los botones.
     */
    private void setButtons() {
        for (JButton button : buttons) {
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    public void setMainGUI(POOBkemonGUI gui) {
        this.mainGUI = gui;
    }

    public void setPlayerNames(String player1Name, String player2Name) {
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        turnLabel.setText("Turno: " + (isPlayer1Turn ? player1Name : player2Name));
        repaint();
    }
}