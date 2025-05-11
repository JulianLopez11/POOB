package src.presentation;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * Panel para seleccionar los movimientos para cada Pokémon
 * @author Julian López, Juan Puentes
 * @version 2.1
 */
public class MovementsSelectionPanel extends JPanel {

    //==========================================================================
    // 1. DECLARACIÓN DE VARIABLES Y CONSTANTES
    //==========================================================================

    private POOBkemonGUI parentGUI;

    // UI Components
    private JLabel titleLabel;
    private JLabel trainerLabel;
    private JLabel pokemonNameLabel;
    private JLabel pokemonImageLabel;
    private JLabel pokemonTypeLabel;
    private JLabel currentPokemonLabel;
    private JLabel selectedMovesLabel;

    private JPanel pokemonPanel;
    private JPanel movementsPanel;
    private JPanel selectedMovesPanel;
    private JScrollPane movementsScrollPane;
    private JPanel navigationPanel;

    private JButton prevButton;
    private JButton nextButton;
    private JButton chooseItemsButton;
    private JButton backButton;
    private JButton randomButton;

    // Data
    private List<String> playerPokemons;
    private List<String> opponentPokemons;
    private Map<String, List<MovementInfo>> selectedMovements; // Map with composite keys
    private Map<String, MovementInfo> availableMovements;
    private int currentPokemonIndex;
    private boolean isPlayerPokemon;

    // Constants
    private static final int MAX_MOVEMENTS = 4;
    private static final Color PANEL_BG = new Color(40, 44, 52);
    private static final Color HEADER_BG = new Color(33, 37, 43);
    private static final Color CARD_BG = new Color(44, 49, 58);
    private static final Color PLAYER_COLOR = new Color(52, 152, 219);
    private static final Color OPPONENT_COLOR = new Color(231, 76, 60);
    private static final Color BUTTON_COLOR = new Color(52, 73, 94);
    private static final Color SELECTED_COLOR = new Color(46, 204, 113, 200);

    //==========================================================================
    // 2. CLASES INTERNAS
    //==========================================================================

    /**
     * Clase interna para almacenar la información de los movimientos sin depender del dominio
     */
    public static class MovementInfo {
        private String name;
        private String description;
        private String type;
        private int power;
        private int pp;
        private int precision;

        public MovementInfo(String name, String description, String type, int power, int pp, int precision) {
            this.name = name;
            this.description = description;
            this.type = type;
            this.power = power;
            this.pp = pp;
            this.precision = precision;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getType() { return type; }
        public int getPower() { return power; }
        public int getPp() { return pp; }
        public int getPrecision() { return precision; }
    }

    /**
     * Clase interna para almacenar la información de un Pokémon sin depender del dominio
     */
    public static class PokemonInfo {
        private String name;
        private String principalType;
        private String secondaryType;

        public PokemonInfo(String name, String principalType, String secondaryType) {
            this.name = name;
            this.principalType = principalType;
            this.secondaryType = secondaryType;
        }

        public String getName() { return name; }
        public String getPrincipalType() { return principalType; }
        public String getSecondaryType() { return secondaryType; }
    }

    //==========================================================================
    // 3. CONSTRUCTOR E INICIALIZACIÓN
    //==========================================================================

    /**
     * Constructor
     */
    public MovementsSelectionPanel() {
        selectedMovements = new HashMap<>();
        availableMovements = new HashMap<>();
        prepareElements();
    }

    /**
     * Initialize the panel with data from the parent GUI
     */
    public void initialize(POOBkemonGUI parent, List<String> playerPokemonList, List<String> opponentPokemonList) {
        this.parentGUI = parent;

        if (parent == null) return;

        // Store the Pokemon lists
        this.playerPokemons = new ArrayList<>(playerPokemonList);
        this.opponentPokemons = new ArrayList<>(opponentPokemonList);

        // Get available movements from the GUI
        this.availableMovements = parent.getMovementInfos();

        // Reset selection state
        this.currentPokemonIndex = 0;
        this.isPlayerPokemon = true;
        this.selectedMovements.clear();

        // Debug output
        System.out.println("MovementsPanel received: " +
                this.playerPokemons.size() + " player Pokemon, " +
                this.opponentPokemons.size() + " opponent Pokemon");

        // Check if we have Pokemon to work with
        if (!this.playerPokemons.isEmpty() || !this.opponentPokemons.isEmpty()) {
            // Update UI with first Pokemon
            updatePokemonInfo();
            updateMovementOptions();
            updateNavigationButtons();
        } else {
            JOptionPane.showMessageDialog(parent,
                    "No hay Pokémon seleccionados. Regrese a la pantalla de selección.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            parent.cardLayout.show(parent.contentPanel, "POKEMON SELECTION");
        }
    }

    public void initialize(POOBkemonGUI parent) {
        if (parent == null) return;

        // Get the lists directly from the selection panel
        List<String> playerPokemonList = parent.pokemonSelectionPanel.getPlayerPokemons();
        List<String> opponentPokemonList = parent.pokemonSelectionPanel.getOpponentPokemons();

        // Call the new initialize method
        initialize(parent, playerPokemonList, opponentPokemonList);
    }

    //==========================================================================
    // 4. PREPARACIÓN DE LA INTERFAZ DE USUARIO
    //==========================================================================

    /**
     * Prepare UI elements
     */
    private void prepareElements() {
        setLayout(new BorderLayout(0, 10));
        setBackground(PANEL_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        titleLabel = new JLabel("Selección de Movimientos", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        trainerLabel = new JLabel("Entrenador: Jugador 1", JLabel.LEFT);
        trainerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        trainerLabel.setForeground(PLAYER_COLOR);

        currentPokemonLabel = new JLabel("Pokémon 1 de X", JLabel.RIGHT);
        currentPokemonLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        currentPokemonLabel.setForeground(Color.LIGHT_GRAY);

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);
        infoPanel.add(trainerLabel, BorderLayout.WEST);
        infoPanel.add(currentPokemonLabel, BorderLayout.EAST);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(infoPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Content Panel (split into two columns)
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        contentPanel.setBackground(PANEL_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Left side - Pokemon info
        pokemonPanel = new JPanel();
        pokemonPanel.setLayout(new BoxLayout(pokemonPanel, BoxLayout.Y_AXIS));
        pokemonPanel.setBackground(CARD_BG);
        pokemonPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        pokemonNameLabel = new JLabel("Selecciona un Pokémon", JLabel.CENTER);
        pokemonNameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        pokemonNameLabel.setForeground(Color.WHITE);
        pokemonNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel imageContainerPanel = new JPanel(new BorderLayout());
        imageContainerPanel.setOpaque(false);
        imageContainerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imageContainerPanel.add(Box.createHorizontalStrut(30), BorderLayout.WEST);
        // IMPORTANTE: Este será el JLabel que muestra la imagen del Pokémon
        pokemonImageLabel = new JLabel();
        pokemonImageLabel.setPreferredSize(new Dimension(150, 150));
        pokemonImageLabel.setMinimumSize(new Dimension(150, 150));
        pokemonImageLabel.setMaximumSize(new Dimension(150, 150));
        pokemonImageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        pokemonImageLabel.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));
        pokemonImageLabel.setHorizontalAlignment(JLabel.CENTER);
        JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        imagePanel.setOpaque(false);
        imagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imagePanel.add(pokemonImageLabel);
        pokemonPanel.add(imagePanel);

        pokemonTypeLabel = new JLabel("Tipo: -", JLabel.CENTER);
        pokemonTypeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        pokemonTypeLabel.setForeground(Color.WHITE);
        pokemonTypeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedMovesLabel = new JLabel("Movimientos seleccionados (0/4):", JLabel.CENTER);
        selectedMovesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        selectedMovesLabel.setForeground(Color.WHITE);
        selectedMovesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedMovesPanel = new JPanel();
        selectedMovesPanel.setLayout(new BoxLayout(selectedMovesPanel, BoxLayout.Y_AXIS));
        selectedMovesPanel.setBackground(new Color(50, 55, 65));
        selectedMovesPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        selectedMovesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectedMovesPanel.setPreferredSize(new Dimension(200, 120));

        JScrollPane selectedMovesScrollPane = new JScrollPane(selectedMovesPanel);
        selectedMovesScrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));
        selectedMovesScrollPane.setPreferredSize(new Dimension(200, 120));
        selectedMovesScrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        randomButton = createStyledButton("Movimientos Aleatorios", new Color(155, 89, 182));
        randomButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        pokemonPanel.add(pokemonNameLabel);
        pokemonPanel.add(Box.createVerticalStrut(10));
        pokemonPanel.add(pokemonImageLabel);
        pokemonPanel.add(Box.createVerticalStrut(10));
        pokemonPanel.add(pokemonTypeLabel);
        pokemonPanel.add(Box.createVerticalStrut(20));
        pokemonPanel.add(selectedMovesLabel);
        pokemonPanel.add(Box.createVerticalStrut(5));
        pokemonPanel.add(selectedMovesScrollPane);
        pokemonPanel.add(Box.createVerticalStrut(15));
        pokemonPanel.add(randomButton);

        // Right side - Movements selection
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(CARD_BG);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel movementsTitle = new JLabel("Movimientos Disponibles", JLabel.CENTER);
        movementsTitle.setFont(new Font("Arial", Font.BOLD, 16));
        movementsTitle.setForeground(Color.WHITE);

        movementsPanel = new JPanel();
        movementsPanel.setLayout(new BoxLayout(movementsPanel, BoxLayout.Y_AXIS));
        movementsPanel.setBackground(new Color(50, 55, 65));

        movementsScrollPane = new JScrollPane(movementsPanel);
        movementsScrollPane.setBorder(BorderFactory.createEmptyBorder());

        rightPanel.add(movementsTitle, BorderLayout.NORTH);
        rightPanel.add(movementsScrollPane, BorderLayout.CENTER);

        contentPanel.add(pokemonPanel);
        contentPanel.add(rightPanel);

        add(contentPanel, BorderLayout.CENTER);

        // Footer panel with navigation buttons
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(HEADER_BG);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        navigationPanel.setOpaque(false);

        prevButton = createStyledButton("<- Anterior", BUTTON_COLOR);
        nextButton = createStyledButton("Siguiente ->", BUTTON_COLOR);

        navigationPanel.add(prevButton);
        navigationPanel.add(nextButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        backButton = createStyledButton("Volver", new Color(231, 76, 60));
        chooseItemsButton = createStyledButton("Elegir Items", new Color(46, 204, 113));

        buttonPanel.add(backButton);
        buttonPanel.add(chooseItemsButton);

        footerPanel.add(navigationPanel, BorderLayout.NORTH);
        footerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(footerPanel, BorderLayout.SOUTH);
    }

    //==========================================================================
    // 5. GESTIÓN DE RECURSOS Y DATOS
    //==========================================================================

    /**
     * Intenta cargar la imagen del Pokémon desde varias rutas posibles con mejor manejo de errores
     */
    private void loadPokemonImage(String pokemonName) {
        boolean imageLoaded = false;
        System.out.println("Intentando cargar imagen para: " + pokemonName);

        // Lista de posibles rutas para intentar con más variaciones y formatos
        String[] filePaths = {
                // Rutas originales
                "resources/ataques/" + pokemonName + ".gif",
                "./resources/ataques/" + pokemonName + ".gif",
                "POOBkemon/resources/ataques/" + pokemonName + ".gif",
                "resources/pokemon/" + pokemonName + ".gif",
                // Formato PNG (común para sprites)
                "resources/ataques/" + pokemonName + ".png",
                "./resources/ataques/" + pokemonName + ".png",
                "resources/pokemon/" + pokemonName + ".png",
                // Formato PNG/GIF con minúsculas
                "resources/ataques/" + pokemonName.toLowerCase() + ".png",
                "resources/ataques/" + pokemonName.toLowerCase() + ".gif",
                // Rutas alternativas
                "resources/pokedex/" + pokemonName + ".png",
                "./resources/pokedex/" + pokemonName + ".png",
                "resources/pokedex/" + pokemonName.toLowerCase() + ".png",
                // Formatos adicionales
                "resources/ataques/" + pokemonName + ".jpg",
                "resources/pokemon/" + pokemonName + ".jpg"
        };

        for (String path : filePaths) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    System.out.println("Imagen encontrada en: " + path);
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());

                    // Verificar que la imagen se cargó correctamente
                    if (icon.getIconWidth() > 0) {
                        pokemonImageLabel.setIcon(icon);
                        pokemonImageLabel.setText("");
                        imageLoaded = true;
                        break;
                    } else {
                        System.out.println("Imagen inválida en: " + path);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error al intentar cargar: " + path + " - " + e.getMessage());
            }
        }

        // Si no se encuentra imagen, mostrar el nombre del Pokémon con una imagen genérica
        if (!imageLoaded) {
            System.out.println("No se encontró imagen para: " + pokemonName + " - Usando placeholder");
            pokemonImageLabel.setIcon(null);

            // Crear una imagen genérica para el Pokémon
            int width = 150;
            int height = 150;
            BufferedImage placeholderImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = placeholderImage.createGraphics();

            // Dibujar un fondo con el color del tipo del Pokémon (si está disponible)
            PokemonInfo pokemonInfo = parentGUI.getPokemonInfo(pokemonName);
            if (pokemonInfo != null && pokemonInfo.getPrincipalType() != null) {
                g2d.setColor(getColorForType(pokemonInfo.getPrincipalType()));
            } else {
                g2d.setColor(new Color(200, 200, 200)); // Color gris por defecto
            }
            g2d.fillRoundRect(0, 0, width, height, 20, 20);

            // Dibujar el nombre del Pokémon
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(pokemonName);
            g2d.drawString(pokemonName, (width - textWidth) / 2, height / 2);

            g2d.dispose();

            pokemonImageLabel.setIcon(new ImageIcon(placeholderImage));
        }
    }

    /**
     * Genera una clave única para el mapa de movimientos, combinando el nombre del Pokémon
     * con el entrenador al que pertenece para evitar colisiones cuando ambos entrenadores
     * seleccionan el mismo Pokémon.
     */
    private String generateMapKey(String pokemonName) {
        // La clave será: "playerName:pokemonName" o "opponentName:pokemonName"
        String prefix = isPlayerPokemon ? "player:" : "opponent:";
        return prefix + pokemonName;
    }

    /**
     * Find a movement by name (mejorado para evitar NPE)
     */
    private MovementInfo getMovementByName(String name) {
        if (availableMovements == null) return null;

        // Primero buscar coincidencia exacta
        for (MovementInfo movement : availableMovements.values()) {
            if (movement.getName().equals(name)) {
                return movement;
            }
        }

        // Si no hay coincidencia exacta, buscar ignorando mayúsculas/minúsculas
        for (MovementInfo movement : availableMovements.values()) {
            if (movement.getName().equalsIgnoreCase(name)) {
                return movement;
            }
        }

        return null;
    }

    /**
     * Get color for a Pokemon type
     */
    private Color getColorForType(String type) {
        switch (type) {
            case "FUEGO": return new Color(240, 128, 48);
            case "AGUA": return new Color(104, 144, 240);
            case "PLANTA": return new Color(120, 200, 80);
            case "ELECTRICO": return new Color(248, 208, 48);
            case "VENENO": return new Color(160, 64, 160);
            case "VOLADOR": return new Color(168, 144, 240);
            case "HIELO": return new Color(152, 216, 216);
            case "TIERRA": return new Color(224, 192, 104);
            case "LUCHA": return new Color(192, 48, 40);
            case "PSIQUICO": return new Color(248, 88, 136);
            case "FANTASMA": return new Color(112, 88, 152);
            case "DRAGON": return new Color(112, 56, 248);
            case "HADA": return new Color(238, 153, 172);
            case "ACERO": return new Color(184, 184, 208);
            case "ROCA": return new Color(184, 160, 56);
            case "NORMAL":
            default:
                return new Color(168, 168, 120);
        }
    }

    //==========================================================================
    // 6. NAVEGACIÓN Y ACTUALIZACIÓN DE INFORMACIÓN DEL POKÉMON
    //==========================================================================

    /**
     * Update the Pokemon information display
     */
    private void updatePokemonInfo() {
        if (playerPokemons.isEmpty() && opponentPokemons.isEmpty()) {
            pokemonNameLabel.setText("No hay Pokémon seleccionados");
            pokemonImageLabel.setIcon(null);
            return;
        }

        List<String> currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;

        if (currentList.isEmpty()) {
            // Switch to the other list if this one is empty
            isPlayerPokemon = !isPlayerPokemon;
            currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;
            currentPokemonIndex = 0;
        }

        // Update trainer label
        String trainerName = isPlayerPokemon ?
                parentGUI.getTrainer1().getNombre() :
                parentGUI.getTrainer2().getNombre();
        trainerLabel.setText("Entrenador: " + trainerName);
        trainerLabel.setForeground(isPlayerPokemon ? PLAYER_COLOR : OPPONENT_COLOR);

        // Update current Pokemon counter
        currentPokemonLabel.setText("Pokémon " + (currentPokemonIndex + 1) + " de " + currentList.size());

        // Get current Pokemon
        String pokemonName = currentList.get(currentPokemonIndex);

        // Get Pokemon info from GUI
        PokemonInfo pokemonInfo = parentGUI.getPokemonInfo(pokemonName);

        if (pokemonInfo != null) {
            pokemonNameLabel.setText(pokemonInfo.getName());

            // Cargar la imagen del Pokémon
            loadPokemonImage(pokemonInfo.getName());

            // Set Pokemon type
            StringBuilder typeText = new StringBuilder("Tipo: " + pokemonInfo.getPrincipalType());
            if (pokemonInfo.getSecondaryType() != null) {
                typeText.append(" / ").append(pokemonInfo.getSecondaryType());
            }
            pokemonTypeLabel.setText(typeText.toString());

            // Update selected movements
            updateSelectedMovements(pokemonInfo.getName());
        }
    }

    /**
     * Show previous Pokemon
     */
    public void showPreviousPokemon() {
        // Save current selection
        saveCurrentPokemonMovements();

        currentPokemonIndex--;
        List<String> currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;

        // Handle boundary cases
        if (currentPokemonIndex < 0) {
            // If at the beginning of the player list and opponent list exists, go to end of opponent list
            if (isPlayerPokemon && !opponentPokemons.isEmpty()) {
                isPlayerPokemon = false;
                currentPokemonIndex = opponentPokemons.size() - 1;
            } else {
                // Otherwise, stay at beginning
                currentPokemonIndex = 0;
            }
        }

        updatePokemonInfo();
        updateMovementOptions();
        updateNavigationButtons();
    }

    /**
     * Show next Pokemon
     */
    public void showNextPokemon() {
        // Save current selection
        saveCurrentPokemonMovements();

        currentPokemonIndex++;
        List<String> currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;

        // Handle boundary cases
        if (currentPokemonIndex >= currentList.size()) {
            // If at end of player list and opponent list exists, go to beginning of opponent list
            if (isPlayerPokemon && !opponentPokemons.isEmpty()) {
                isPlayerPokemon = false;
                currentPokemonIndex = 0;
            }
            // If at end of opponent list and player list exists, go to beginning of player list
            else if (!isPlayerPokemon && !playerPokemons.isEmpty()) {
                isPlayerPokemon = true;
                currentPokemonIndex = 0;
            }
            // Otherwise, stay at end
            else {
                currentPokemonIndex = currentList.size() - 1;
            }
        }

        updatePokemonInfo();
        updateMovementOptions();
        updateNavigationButtons();
    }

    /**
     * Update navigation button states
     */
    private void updateNavigationButtons() {
        boolean hasPrevious = true;
        boolean hasNext = true;

        // If at first Pokemon of player list and no opponent list
        if (isPlayerPokemon && currentPokemonIndex == 0 && opponentPokemons.isEmpty()) {
            hasPrevious = false;
        }

        // If at last Pokemon of opponent list and no player list
        if (!isPlayerPokemon && currentPokemonIndex == opponentPokemons.size() - 1 && playerPokemons.isEmpty()) {
            hasNext = false;
        }

        prevButton.setEnabled(hasPrevious);
        nextButton.setEnabled(hasNext);
    }

    /**
     * Save current Pokemon's movement selections
     */
    private void saveCurrentPokemonMovements() {
        // The movements are already saved in the map when toggled
    }

    //==========================================================================
    // 7. GESTIÓN DE MOVIMIENTOS
    //==========================================================================

    /**
     * Check if a movement is compatible with a Pokemon - simplified version
     */
    private boolean isMovementCompatible(PokemonInfo pokemon, MovementInfo movement) {
        // For simplicity, we'll assume all movements are compatible
        return true;
    }

    /**
     * Get the selected movements for a Pokemon with proper isolation between trainers
     */
    public List<MovementInfo> getSelectedMovements(String pokemonName) {
        // Generar clave única que incluye el entrenador
        String mapKey = generateMapKey(pokemonName);

        // Si no existe una entrada para este Pokémon, crear una nueva lista
        if (!selectedMovements.containsKey(mapKey)) {
            selectedMovements.put(mapKey, new ArrayList<>());
        }
        // Devolver la lista (existente o recién creada)
        return selectedMovements.get(mapKey);
    }

    /**
     * Toggle a movement's selection status
     */
    private void toggleMovementSelection(MovementInfo movement, String pokemonName) {
        // Obtener la lista de movimientos (y asegurar que existe en el mapa)
        List<MovementInfo> moves = getSelectedMovements(pokemonName);

        System.out.println("Toggle movement: " + movement.getName() + " for " + pokemonName +
                (isPlayerPokemon ? " (player)" : " (opponent)"));
        System.out.println("Current selected: " + moves.size() + " movements");

        // Check if already selected
        for (int i = 0; i < moves.size(); i++) {
            if (moves.get(i).getName().equals(movement.getName())) {
                // Remove if already selected
                moves.remove(i);
                System.out.println("Removed movement: " + movement.getName());

                // Actualizar la UI
                updateSelectedMovements(pokemonName);
                updateMovementOptions();
                return;
            }
        }

        // Add if not selected and there's room
        if (moves.size() < MAX_MOVEMENTS) {
            moves.add(movement);
            System.out.println("Added movement: " + movement.getName());
            System.out.println("Now selected: " + moves.size() + " movements");

            // Actualizar la UI
            updateSelectedMovements(pokemonName);
            updateMovementOptions();

            // Notify parent GUI about movement selection
            if (parentGUI != null) {
                parentGUI.onMovementSelected(pokemonName, movement.getName());
            }
        } else {
            // Show error if already at max
            JOptionPane.showMessageDialog(this,
                    "Un Pokémon solo puede tener " + MAX_MOVEMENTS + " movimientos.",
                    "Límite alcanzado",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Check if a movement is in the selected list
     */
    private boolean isMovementSelected(MovementInfo movement, List<MovementInfo> selectedMoves) {
        for (MovementInfo selected : selectedMoves) {
            if (selected.getName().equals(movement.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene un mapa con todos los movimientos seleccionados
     * @return Mapa de nombre de Pokémon a lista de movimientos
     */
    public Map<String, List<MovementInfo>> getAllSelectedMovements() {
        // Asegura que todos los Pokémon tengan una entrada en el mapa
        for (String pokemonName : playerPokemons) {
            String playerKey = "player:" + pokemonName;
            if (!selectedMovements.containsKey(playerKey)) {
                selectedMovements.put(playerKey, new ArrayList<>());
            }
        }

        for (String pokemonName : opponentPokemons) {
            String opponentKey = "opponent:" + pokemonName;
            if (!selectedMovements.containsKey(opponentKey)) {
                selectedMovements.put(opponentKey, new ArrayList<>());
            }
        }

        // Imprimir contenido del mapa para depuración
        System.out.println("=== CONTENIDO DEL MAPA DE MOVIMIENTOS ===");
        for (Map.Entry<String, List<MovementInfo>> entry : selectedMovements.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue().size() + " movimientos");
        }

        return this.selectedMovements;
    }

    /**
     * Assign random compatible movements to current Pokemon
     */
    public void assignRandomMovements() {
        List<String> currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;
        if (currentList.isEmpty() || currentPokemonIndex >= currentList.size()) return;

        String pokemonName = currentList.get(currentPokemonIndex);

        if (parentGUI != null) {
            // Let the GUI handle the random assignment and get back the selected moves
            List<String> randomMoves = parentGUI.assignRandomMovements(pokemonName);

            // Clear current selections
            List<MovementInfo> selected = getSelectedMovements(pokemonName);
            selected.clear();

            // Add the new selections
            for (String moveName : randomMoves) {
                MovementInfo movement = getMovementByName(moveName);
                if (movement != null) {
                    selected.add(movement);
                }
            }

            // Update UI
            updateSelectedMovements(pokemonName);
            updateMovementOptions();
        }
    }

    //==========================================================================
    // 8. VISUALIZACIÓN Y ACTUALIZACIÓN DE MOVIMIENTOS EN LA UI
    //==========================================================================

    /**
     * Update the available movements display con mejor manejo cuando no hay movimientos disponibles
     */
    private void updateMovementOptions() {
        movementsPanel.removeAll();

        if (playerPokemons.isEmpty() && opponentPokemons.isEmpty()) {
            showNoMovementsMessage("No hay Pokémon seleccionados");
            return;
        }

        List<String> currentList = isPlayerPokemon ? playerPokemons : opponentPokemons;
        if (currentList.isEmpty() || currentPokemonIndex >= currentList.size()) {
            showNoMovementsMessage("Índice de Pokémon fuera de rango");
            return;
        }

        String pokemonName = currentList.get(currentPokemonIndex);
        PokemonInfo pokemonInfo = parentGUI.getPokemonInfo(pokemonName);

        if (pokemonInfo == null) {
            showNoMovementsMessage("No se encontró información para " + pokemonName);
            return;
        }

        if (availableMovements == null || availableMovements.isEmpty()) {
            showNoMovementsMessage("No hay movimientos disponibles en el sistema");
            System.err.println("ERROR: availableMovements es null o vacío");
            return;
        }

        System.out.println("Movimientos disponibles en el sistema: " + availableMovements.size());

        // Group movements by type
        Map<String, List<MovementInfo>> movementsByType = new HashMap<>();

        // First, filter compatible movements
        for (MovementInfo movement : availableMovements.values()) {
            if (isMovementCompatible(pokemonInfo, movement)) {
                String type = movement.getType();
                if (!movementsByType.containsKey(type)) {
                    movementsByType.put(type, new ArrayList<>());
                }
                movementsByType.get(type).add(movement);
            }
        }

        // Check if we have any compatible movements
        boolean anyMovementsAdded = false;

        // Priority order: Pokemon's types first, then NORMAL, then others
        anyMovementsAdded |= displayMovementsByType(movementsByType, pokemonInfo.getPrincipalType(), pokemonName);

        if (pokemonInfo.getSecondaryType() != null) {
            anyMovementsAdded |= displayMovementsByType(movementsByType, pokemonInfo.getSecondaryType(), pokemonName);
        }

        // Normal type moves are generally available to most Pokemon
        anyMovementsAdded |= displayMovementsByType(movementsByType, "NORMAL", pokemonName);

        // Display remaining types
        for (String type : movementsByType.keySet()) {
            if (!type.equals(pokemonInfo.getPrincipalType()) &&
                    !type.equals(pokemonInfo.getSecondaryType()) &&
                    !type.equals("NORMAL")) {
                anyMovementsAdded |= displayMovementsByType(movementsByType, type, pokemonName);
            }
        }

        // If no movements were added, show a message
        if (!anyMovementsAdded) {
            showNoMovementsMessage("No hay movimientos compatibles para " + pokemonName);

            // Mostrar movimientos genéricos que cualquier Pokémon puede aprender
            addGenericMovements(pokemonName);
        }

        movementsPanel.revalidate();
        movementsPanel.repaint();
    }

    /**
     * Display movements of a specific type
     * @return boolean - true if any movements were added
     */
    private boolean displayMovementsByType(Map<String, List<MovementInfo>> movementsByType,
                                           String type, String pokemonName) {
        if (!movementsByType.containsKey(type) || movementsByType.get(type).isEmpty()) {
            return false;
        }

        // Type header
        JPanel typeHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typeHeader.setOpaque(false);

        JPanel typeIndicator = new JPanel();
        typeIndicator.setBackground(getColorForType(type));
        typeIndicator.setPreferredSize(new Dimension(16, 16));

        JLabel typeLabel = new JLabel(" " + type);
        typeLabel.setForeground(Color.WHITE);
        typeLabel.setFont(new Font("Arial", Font.BOLD, 14));

        typeHeader.add(typeIndicator);
        typeHeader.add(typeLabel);

        movementsPanel.add(typeHeader);

        // Add each movement button
        List<MovementInfo> selectedMoves = getSelectedMovements(pokemonName);

        for (MovementInfo movement : movementsByType.get(type)) {
            JPanel movePanel = createMovementPanel(movement, pokemonName, selectedMoves);
            movementsPanel.add(movePanel);
            movementsPanel.add(Box.createVerticalStrut(5));
        }

        movementsPanel.add(Box.createVerticalStrut(15));
        return true;
    }

    /**
     * Muestra un mensaje cuando no hay movimientos disponibles
     */
    private void showNoMovementsMessage(String message) {
        JPanel messagePanel = new JPanel();
        messagePanel.setBackground(new Color(60, 65, 75));
        messagePanel.setLayout(new BorderLayout());
        messagePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel msgLabel = new JLabel(message);
        msgLabel.setForeground(Color.WHITE);
        msgLabel.setFont(new Font("Arial", Font.BOLD, 14));
        msgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton addGenericButton = new JButton("Añadir Movimientos Genéricos");
        addGenericButton.setBackground(new Color(52, 152, 219));
        addGenericButton.setForeground(Color.WHITE);
        addGenericButton.addActionListener(e -> {
            String pokemonName = (isPlayerPokemon ? playerPokemons : opponentPokemons).get(currentPokemonIndex);
            addGenericMovements(pokemonName);
            updateSelectedMovements(pokemonName);
        });

        messagePanel.add(msgLabel, BorderLayout.CENTER);
        messagePanel.add(addGenericButton, BorderLayout.SOUTH);

        movementsPanel.add(messagePanel);
    }

    /**
     * Agrega movimientos genéricos básicos que cualquier Pokémon puede aprender
     */
    private void addGenericMovements(String pokemonName) {
        System.out.println("Agregando movimientos genéricos para " + pokemonName);

        // Lista de nombres de movimientos genéricos
        String[] genericMoveNames = {"Placaje", "Arañazo", "Ataque Rápido", "Malicioso", "Gruñido"};

        // Mostrar panel con movimientos genéricos
        JPanel genericPanel = new JPanel();
        genericPanel.setLayout(new BoxLayout(genericPanel, BoxLayout.Y_AXIS));
        genericPanel.setBackground(new Color(70, 75, 85));
        genericPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                "Movimientos Genéricos",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                Color.WHITE));

        for (String moveName : genericMoveNames) {
            // Buscar el movimiento en el sistema
            MovementInfo move = getMovementByName(moveName);

            // Si no existe, crear uno básico
            if (move == null) {
                move = new MovementInfo(
                        moveName,
                        "Movimiento básico que cualquier Pokémon puede aprender.",
                        "NORMAL",
                        40,
                        30,
                        100
                );
            }

            // Agregar el movimiento al panel
            JPanel moveRow = new JPanel(new BorderLayout(5, 0));
            moveRow.setBackground(new Color(60, 65, 75));
            moveRow.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)));

            JPanel typeIndicator = new JPanel();
            typeIndicator.setBackground(getColorForType(move.getType()));
            typeIndicator.setPreferredSize(new Dimension(16, 16));

            JLabel nameLabel = new JLabel(move.getName());
            nameLabel.setForeground(Color.WHITE);

            final MovementInfo finalMove = move;
            JButton addButton = new JButton("+");
            addButton.setFont(new Font("Arial", Font.BOLD, 14));
            addButton.setForeground(Color.WHITE);
            addButton.setBackground(new Color(46, 204, 113));
            addButton.setBorderPainted(false);
            addButton.setFocusPainted(false);
            addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            addButton.addActionListener(e -> {
                toggleMovementSelection(finalMove, pokemonName);
            });

            moveRow.add(typeIndicator, BorderLayout.WEST);
            moveRow.add(nameLabel, BorderLayout.CENTER);
            moveRow.add(addButton, BorderLayout.EAST);

            genericPanel.add(moveRow);
            genericPanel.add(Box.createVerticalStrut(5));
        }

        movementsPanel.add(genericPanel);
        movementsPanel.revalidate();
        movementsPanel.repaint();
    }

    /**
     * Create a panel for a movement
     */
    private JPanel createMovementPanel(MovementInfo movement, String pokemonName, List<MovementInfo> selectedMoves) {
        boolean isSelected = isMovementSelected(movement, selectedMoves);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(isSelected ? SELECTED_COLOR : new Color(60, 65, 75));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        // Left: Type indicator
        JPanel typeIndicator = new JPanel();
        typeIndicator.setBackground(getColorForType(movement.getType()));
        typeIndicator.setPreferredSize(new Dimension(16, 16));
        panel.add(typeIndicator, BorderLayout.WEST);

        // Center: Movement info
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(movement.getName());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(nameLabel, BorderLayout.NORTH);

        JLabel descLabel = new JLabel(limitString(movement.getDescription(), 40));
        descLabel.setForeground(Color.LIGHT_GRAY);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoPanel.add(descLabel, BorderLayout.CENTER);

        JLabel statsLabel = new JLabel("Poder: " + movement.getPower() + " | PP: " + movement.getPp());
        statsLabel.setForeground(Color.LIGHT_GRAY);
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoPanel.add(statsLabel, BorderLayout.SOUTH);

        panel.add(infoPanel, BorderLayout.CENTER);

        // Add action on click
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleMovementSelection(movement, pokemonName);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isMovementSelected(movement, getSelectedMovements(pokemonName))) {
                    panel.setBackground(new Color(70, 75, 85));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isMovementSelected(movement, getSelectedMovements(pokemonName))) {
                    panel.setBackground(SELECTED_COLOR);
                } else {
                    panel.setBackground(new Color(60, 65, 75));
                }
            }
        });

        // Set tooltip with detailed info
        panel.setToolTipText("<html><b>" + movement.getName() + "</b><br>" +
                movement.getDescription() + "<br>" +
                "Tipo: " + movement.getType() + "<br>" +
                "Poder: " + movement.getPower() + "<br>" +
                "PP: " + movement.getPp() + "<br>" +
                "Precisión: " + movement.getPrecision() + "%</html>");

        return panel;
    }

    /**
     * Update the selected movements display
     */
    private void updateSelectedMovements(String pokemonName) {
        selectedMovesPanel.removeAll();

        List<MovementInfo> moves = getSelectedMovements(pokemonName);
        selectedMovesLabel.setText("Movimientos seleccionados (" + moves.size() + "/4):");

        if (moves.isEmpty()) {
            JLabel emptyLabel = new JLabel("No hay movimientos seleccionados", JLabel.CENTER);
            emptyLabel.setForeground(Color.LIGHT_GRAY);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            selectedMovesPanel.add(emptyLabel);
        } else {
            for (MovementInfo movement : moves) {
                JPanel moveRow = new JPanel(new BorderLayout(5, 0));
                moveRow.setBackground(new Color(60, 65, 75));
                moveRow.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)));

                // Type indicator
                JPanel typeIndicator = new JPanel();
                typeIndicator.setBackground(getColorForType(movement.getType()));
                typeIndicator.setPreferredSize(new Dimension(16, 16));

                // Movement name
                JLabel nameLabel = new JLabel(movement.getName());
                nameLabel.setForeground(Color.WHITE);

                JButton removeButton = new JButton("×");
                removeButton.setFont(new Font("Arial", Font.BOLD, 14));
                removeButton.setForeground(Color.WHITE);
                removeButton.setBackground(new Color(231, 76, 60));
                removeButton.setBorderPainted(false);
                removeButton.setFocusPainted(false);
                removeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                removeButton.addActionListener(e -> {
                    moves.remove(movement);
                    updateSelectedMovements(pokemonName);
                    updateMovementOptions(); // Refresh movement selection panel
                });

                moveRow.add(typeIndicator, BorderLayout.WEST);
                moveRow.add(nameLabel, BorderLayout.CENTER);
                moveRow.add(removeButton, BorderLayout.EAST);

                selectedMovesPanel.add(moveRow);
                selectedMovesPanel.add(Box.createVerticalStrut(5));
            }
        }

        selectedMovesPanel.revalidate();
        selectedMovesPanel.repaint();
    }

    //==========================================================================
    // 9. ACCIONES Y CONTROLADORES
    //==========================================================================

    /**
     * Método para volver a la pantalla de selección de Pokémon
     */
    public void goBack() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de volver? Se perderán los movimientos seleccionados.",
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION && parentGUI != null) {
            parentGUI.cardLayout.show(parentGUI.contentPanel, "POKEMON SELECTION");
        }
    }

    /**
     * Finalizar la selección de movimientos
     */
    public void finishMovementSelection() {
        if (parentGUI != null) {
            System.out.println("=== VERIFICANDO MOVIMIENTOS SELECCIONADOS ===");

            // Recorre cada Pokémon y aplica sus movimientos
            for (Map.Entry<String, List<MovementInfo>> entry : selectedMovements.entrySet()) {
                String mapKey = entry.getKey();
                List<MovementInfo> moves = entry.getValue();

                // Extraer el nombre del Pokémon y el tipo de entrenador de la clave
                String[] parts = mapKey.split(":", 2);
                if (parts.length != 2) {
                    System.out.println("ADVERTENCIA: Clave inválida: " + mapKey);
                    continue;
                }

                String trainerType = parts[0]; // "player" o "opponent"
                String pokemonName = parts[1];

                // Imprime información de depuración
                System.out.println("Pokémon: " + pokemonName + " (" + trainerType + ") | Movimientos: " + moves.size());

                // Convierte MovementInfo a nombres de movimientos
                List<String> moveNames = new ArrayList<>();
                for (MovementInfo move : moves) {
                    moveNames.add(move.getName());
                    System.out.println(" - " + move.getName());
                }

                // Aplica los movimientos al Pokémon específico en el modelo
                if (trainerType.equals("player")) {
                    parentGUI.applyMovementsToTeam(pokemonName, moveNames, true);
                } else {
                    parentGUI.applyMovementsToTeam(pokemonName, moveNames, false);
                }
            }
            System.out.println("==========================================");
        }
    }

    //==========================================================================
    // 10. ACCESORES Y MÉTODOS UTILITARIOS
    //==========================================================================

    /**
     * Create a styled button
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(
                        Math.min(255, color.getRed() + 20),
                        Math.min(255, color.getGreen() + 20),
                        Math.min(255, color.getBlue() + 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    /**
     * Limit a string's length
     */
    private String limitString(String input, int maxLength) {
        if (input == null) return "";
        if (input.length() <= maxLength) return input;
        return input.substring(0, maxLength - 3) + "...";
    }

    // Getters para los botones
    public JButton getPrevButton() {
        return prevButton;
    }

    public JButton getNextPokemonButton() {
        return nextButton;
    }

    public JButton getGoBackButton() {
        return backButton;
    }

    public JButton getSelectItemsButton() {
        return chooseItemsButton;
    }

    public JButton getAssignRandomMovementsButton() {
        return randomButton;
    }
}