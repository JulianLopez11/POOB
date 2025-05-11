package src.presentation;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * Panel para la selección de ítems para los entrenadores
 * @author Julian Lopez, Juan Puentes
 * @version 1.4 (2025-05-11)
 */
public class ItemsPanel extends JPanel {

    //==========================================================================
    // 1. DECLARACIÓN DE VARIABLES Y CONSTANTES
    //==========================================================================

    private POOBkemonGUI parentGUI;

    // UI Components
    private JLabel titleLabel;
    private JLabel currentTrainerLabel;
    private JLabel instructionLabel;
    private JLabel capacityLabel;
    private JPanel itemsGridPanel;
    private JPanel selectedItemsPanel;
    private JButton confirmButton;
    private JButton cancelButton;
    private JButton switchTrainerButton;
    private JProgressBar inventoryBar;

    // Data
    private Map<String, ItemInfo> availableItems;
    private Map<String, List<ItemInfo>> selectedItems; // Mapa de entrenador -> lista de ítems seleccionados
    private boolean isPlayer1Turn;
    private String player1Name;
    private String player2Name;
    private boolean player2Ready = false; // Indica si el jugador 2 ya ha seleccionado sus ítems
    private Map<String, ImageIcon> potionImages; // Mapa para almacenar las imágenes precargadas

    // Constants
    private static final int GRID_ROWS = 3;
    private static final int GRID_COLS = 3;
    private static final int MAX_ITEMS = 10; // Capacidad máxima del inventario
    private static final Color PANEL_BG = new Color(36, 40, 48);
    private static final Color HEADER_BG = new Color(30, 34, 40);
    private static final Color ITEM_PANEL_BG = new Color(45, 50, 60);
    private static final Color ITEM_HOVER_BG = new Color(55, 60, 70);
    private static final Color PLAYER1_COLOR = new Color(52, 152, 219);
    private static final Color PLAYER2_COLOR = new Color(231, 76, 60);
    private static final Color SELECTED_COLOR = new Color(46, 204, 113, 180);
    private static final Color ACCENT_COLOR = new Color(155, 89, 182);

    //==========================================================================
    // 2. CLASES INTERNAS
    //==========================================================================

    /**
     * Clase para representar la información de un ítem sin depender del dominio
     */
    public static class ItemInfo {
        private String name;
        private String description;
        private String type;
        private int value;

        public ItemInfo(String name, String description, String type) {
            this.name = name;
            this.description = description;
            this.type = type;
            this.value = 0; // Valor por defecto
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getType() { return type; }
        public int getValue() { return value; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            ItemInfo other = (ItemInfo) obj;
            return name.equals(other.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    //==========================================================================
    // 3. CONSTRUCTOR E INICIALIZACIÓN
    //==========================================================================

    /**
     * Constructor
     */
    public ItemsPanel() {
        selectedItems = new HashMap<>();
        prepareElements();
    }

    /**
     * Inicializa el panel con datos del GUI padre
     */
    public void initialize(POOBkemonGUI parent) {
        this.parentGUI = parent;
        player2Ready = false;

        if (parent == null) return;

        // Precargar las imágenes de pociones
        preloadPotionImages();

        // Obtener los ítems disponibles
        this.availableItems = parent.getItemInfos();

        // Obtener nombres de los entrenadores
        this.player1Name = parent.getTrainer1().getNombre();
        this.player2Name = parent.getTrainer2().getNombre();

        // Configuración inicial
        this.isPlayer1Turn = true;
        selectedItems.put(player1Name, new ArrayList<>());
        selectedItems.put(player2Name, new ArrayList<>());

        // Actualizar la interfaz
        updateTrainerInfo();
        updateItemsGrid();
        updateSelectedItems();
        updateButtonStates();
    }

    /**
     * Precarga todas las imágenes de pociones disponibles
     */
    private void preloadPotionImages() {
        potionImages = new HashMap<>();

        // Nombres exactos de archivos según la imagen compartida
        String[] fileNames = {"HyperPotion.png", "NormalPotion.png", "SuperPotion.png", "Revive.png"};

        System.out.println("Precargando imágenes de pociones...");

        for (String fileName : fileNames) {
            try {
                File file = new File("resources/pociones/" + fileName);
                if (file.exists()) {
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    String itemName = fileName.substring(0, fileName.lastIndexOf('.'));
                    potionImages.put(itemName, icon);

                    // También guardar variantes para búsqueda flexible
                    potionImages.put(itemName.toLowerCase(), icon);

                    // Guardar por tipo/nombre común
                    if (itemName.equalsIgnoreCase("HyperPotion")) {
                        potionImages.put("hyper", icon);
                        potionImages.put("hyper_potion", icon);
                    } else if (itemName.equalsIgnoreCase("NormalPotion")) {
                        potionImages.put("normal", icon);
                        potionImages.put("potion", icon);
                        potionImages.put("poción", icon);
                    } else if (itemName.equalsIgnoreCase("SuperPotion")) {
                        potionImages.put("super", icon);
                        potionImages.put("super_potion", icon);
                    } else if (itemName.equalsIgnoreCase("Revive")) {
                        potionImages.put("revivir", icon);
                    }

                    System.out.println("✅ Imagen cargada: " + fileName);
                } else {
                    System.out.println("❌ No se encontró: " + fileName);
                }
            } catch (Exception e) {
                System.out.println("Error al precargar " + fileName + ": " + e.getMessage());
            }
        }

        System.out.println("Imágenes disponibles: " + potionImages.keySet());
    }

    //==========================================================================
    // 4. PREPARACIÓN DE INTERFAZ DE USUARIO
    //==========================================================================

    /**
     * Configura los elementos de la UI
     */
    private void prepareElements() {
        setLayout(new BorderLayout(0, 10));
        setBackground(PANEL_BG);

        // Panel superior con título y barra de estado
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 60, 70)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        titleLabel = new JLabel("Selección de Ítems", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Panel de instrucciones
        instructionLabel = new JLabel("Selecciona ítems para usar durante la batalla", SwingConstants.CENTER);
        instructionLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        instructionLabel.setForeground(new Color(200, 200, 200));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Panel de información del entrenador actual
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JPanel trainerInfoRow = new JPanel(new BorderLayout(20, 0));
        trainerInfoRow.setOpaque(false);
        trainerInfoRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Información del entrenador con un estilo más distintivo
        currentTrainerLabel = new JLabel("Entrenador: Jugador 1", SwingConstants.LEFT);
        currentTrainerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        currentTrainerLabel.setForeground(PLAYER1_COLOR);

        // Panel para capacidad
        JPanel capacityPanel = new JPanel(new BorderLayout(5, 0));
        capacityPanel.setOpaque(false);

        capacityLabel = new JLabel("Espacio: 0/10", SwingConstants.RIGHT);
        capacityLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        capacityLabel.setForeground(Color.WHITE);

        // Barra de progreso para visualizar capacidad del inventario
        inventoryBar = new JProgressBar(0, MAX_ITEMS);
        inventoryBar.setValue(0);
        inventoryBar.setStringPainted(false);
        inventoryBar.setPreferredSize(new Dimension(150, 15));
        inventoryBar.setBackground(new Color(70, 70, 70));
        inventoryBar.setForeground(PLAYER1_COLOR);

        capacityPanel.add(capacityLabel, BorderLayout.NORTH);
        capacityPanel.add(inventoryBar, BorderLayout.SOUTH);

        trainerInfoRow.add(currentTrainerLabel, BorderLayout.WEST);
        trainerInfoRow.add(capacityPanel, BorderLayout.EAST);

        infoPanel.add(trainerInfoRow);

        // Agregar componentes al panel superior
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(instructionLabel);
        headerPanel.add(infoPanel);

        add(headerPanel, BorderLayout.NORTH);

        // Panel central con rejilla de ítems y seleccionados
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBackground(PANEL_BG);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Panel de la rejilla de ítems con esquinas redondeadas
        JPanel leftPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(ITEM_PANEL_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título en un panel separado con estilo
        JPanel leftTitlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(35, 40, 48));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
        };
        leftTitlePanel.setLayout(new BorderLayout());
        leftTitlePanel.setOpaque(false);
        leftTitlePanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel availableLabel = new JLabel("Ítems Disponibles", SwingConstants.CENTER);
        availableLabel.setFont(new Font("Arial", Font.BOLD, 16));
        availableLabel.setForeground(Color.WHITE);
        leftTitlePanel.add(availableLabel, BorderLayout.CENTER);

        // Grid panel con scroll
        itemsGridPanel = new JPanel(new GridLayout(GRID_ROWS, GRID_COLS, 10, 10));
        itemsGridPanel.setOpaque(false);

        JScrollPane itemsScrollPane = new JScrollPane(itemsGridPanel);
        itemsScrollPane.setOpaque(false);
        itemsScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
        itemsScrollPane.getViewport().setOpaque(false);

        // Personalizar scrollbar
        itemsScrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = ACCENT_COLOR;
                this.trackColor = new Color(60, 64, 70);
            }
        });

        leftPanel.add(leftTitlePanel, BorderLayout.NORTH);
        leftPanel.add(itemsScrollPane, BorderLayout.CENTER);

        // Panel de ítems seleccionados con esquinas redondeadas
        JPanel rightPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(ITEM_PANEL_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título para los ítems seleccionados
        JPanel rightTitlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(35, 40, 48));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
        };
        rightTitlePanel.setLayout(new BorderLayout());
        rightTitlePanel.setOpaque(false);
        rightTitlePanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel selectedLabel = new JLabel("Ítems Seleccionados", SwingConstants.CENTER);
        selectedLabel.setFont(new Font("Arial", Font.BOLD, 16));
        selectedLabel.setForeground(Color.WHITE);
        rightTitlePanel.add(selectedLabel, BorderLayout.CENTER);

        selectedItemsPanel = new JPanel();
        selectedItemsPanel.setLayout(new BoxLayout(selectedItemsPanel, BoxLayout.Y_AXIS));
        selectedItemsPanel.setOpaque(false);

        JScrollPane selectedScrollPane = new JScrollPane(selectedItemsPanel);
        selectedScrollPane.setOpaque(false);
        selectedScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
        selectedScrollPane.getViewport().setOpaque(false);

        // Personalizar scrollbar
        selectedScrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = ACCENT_COLOR;
                this.trackColor = new Color(60, 64, 70);
            }
        });

        rightPanel.add(rightTitlePanel, BorderLayout.NORTH);
        rightPanel.add(selectedScrollPane, BorderLayout.CENTER);

        centerPanel.add(leftPanel);
        centerPanel.add(rightPanel);

        add(centerPanel, BorderLayout.CENTER);

        // Panel inferior con botones
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(HEADER_BG);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(60, 60, 70)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonsPanel.setOpaque(false);

        // Botones principales con estilos mejorados
        cancelButton = createStyledButton("Cancelar", new Color(231, 76, 60));
        cancelButton.setPreferredSize(new Dimension(130, 40));

        switchTrainerButton = createStyledButton("Siguiente Entrenador ▶", ACCENT_COLOR);
        switchTrainerButton.setPreferredSize(new Dimension(200, 40));

        confirmButton = createStyledButton("Confirmar Selección", new Color(46, 204, 113));
        confirmButton.setPreferredSize(new Dimension(180, 40));
        confirmButton.setEnabled(false);

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(switchTrainerButton);
        buttonsPanel.add(confirmButton);

        footerPanel.add(buttonsPanel, BorderLayout.CENTER);

        add(footerPanel, BorderLayout.SOUTH);
    }

    /**
     * Crea un botón con estilo personalizado
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo con gradiente
                if (isEnabled()) {
                    GradientPaint gradient = new GradientPaint(
                            0, 0, color,
                            0, getHeight(), color.darker()
                    );
                    g2d.setPaint(gradient);
                } else {
                    GradientPaint gradient = new GradientPaint(
                            0, 0, new Color(100, 100, 100),
                            0, getHeight(), new Color(80, 80, 80)
                    );
                    g2d.setPaint(gradient);
                }

                // Relleno redondeado
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Borde
                g2d.setColor(isEnabled() ? color.darker() : new Color(70, 70, 70));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);

                // Texto con sombra suave
                FontMetrics fm = g2d.getFontMetrics();
                Rectangle textRect = fm.getStringBounds(getText(), g2d).getBounds();

                int textX = (getWidth() - textRect.width) / 2;
                int textY = (getHeight() - textRect.height) / 2 + fm.getAscent();

                // Sombra
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawString(getText(), textX+1, textY+1);

                // Texto principal
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                g2d.drawString(getText(), textX, textY);
            }
        };

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover con animación suave
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setFont(new Font("Arial", Font.BOLD, 15)); // Ligeramente más grande
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setFont(new Font("Arial", Font.BOLD, 14)); // Tamaño normal
            }
        });

        return button;
    }

    //==========================================================================
    // 5. GESTIÓN DE ÍTEMS
    //==========================================================================

    /**
     * Actualiza la rejilla de ítems disponibles
     */
    private void updateItemsGrid() {
        itemsGridPanel.removeAll();

        if (availableItems == null || availableItems.isEmpty()) {
            JLabel noItemsLabel = new JLabel("No hay ítems disponibles", SwingConstants.CENTER);
            noItemsLabel.setForeground(Color.WHITE);
            noItemsLabel.setFont(new Font("Arial", Font.ITALIC, 16));
            itemsGridPanel.add(noItemsLabel);
        } else {
            // Obtener los ítems seleccionados para el entrenador actual
            String currentTrainer = isPlayer1Turn ? player1Name : player2Name;
            List<ItemInfo> trainerItems = selectedItems.get(currentTrainer);

            // Mostrar cada ítem disponible
            for (Map.Entry<String, ItemInfo> entry : availableItems.entrySet()) {
                ItemInfo item = entry.getValue();
                boolean isSelected = isItemSelected(item);
                JPanel itemPanel = createItemPanel(item, isSelected);
                itemsGridPanel.add(itemPanel);
            }
        }

        itemsGridPanel.revalidate();
        itemsGridPanel.repaint();
    }

    /**
     * Crea un panel para representar un ítem
     */
    private JPanel createItemPanel(ItemInfo item, boolean isSelected) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Determinar color de fondo basado en selección y hover
                if (isSelected) {
                    // Efecto de brillo para ítems seleccionados
                    GradientPaint gradient = new GradientPaint(
                            0, 0, SELECTED_COLOR,
                            getWidth(), getHeight(), SELECTED_COLOR.darker()
                    );
                    g2d.setPaint(gradient);
                } else {
                    g2d.setColor(ITEM_PANEL_BG);
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Borde
                if (isSelected) {
                    g2d.setColor(SELECTED_COLOR.brighter());
                } else {
                    g2d.setColor(new Color(70, 70, 80));
                }
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 12, 12);
            }
        };

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Imagen del ítem con borde y efecto
        JPanel imageContainer = new JPanel(new BorderLayout());
        imageContainer.setOpaque(false);
        imageContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        imageContainer.setPreferredSize(new Dimension(70, 70));
        imageContainer.setMaximumSize(new Dimension(70, 70));

        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        loadItemImage(imageLabel, item.getName());
        imageContainer.add(imageLabel, BorderLayout.CENTER);

        // Nombre del ítem con estilo
        JPanel nameContainer = new JPanel();
        nameContainer.setOpaque(false);
        nameContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameContainer.setLayout(new BoxLayout(nameContainer, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(item.getName(), SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tipo del ítem (opcional)
        JLabel typeLabel = new JLabel(item.getType(), SwingConstants.CENTER);
        typeLabel.setForeground(new Color(180, 180, 200));
        typeLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        typeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameContainer.add(nameLabel);
        nameContainer.add(Box.createVerticalStrut(3));
        nameContainer.add(typeLabel);

        panel.add(imageContainer);
        panel.add(Box.createVerticalStrut(8));
        panel.add(nameContainer);

        // Tooltip mejorado con descripción y tipo
        panel.setToolTipText("<html><b>" + item.getName() + "</b><br>" +
                "<i>Tipo: " + item.getType() + "</i><br><br>" +
                item.getDescription() + "</html>");

        // Evento de clic para seleccionar/deseleccionar
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleItemSelection(item);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelected) {
                    panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 12));  // Efecto 3D
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));  // Normal
            }
        });

        return panel;
    }

    /**
     * Actualiza la lista de ítems seleccionados
     */
    private void updateSelectedItems() {
        selectedItemsPanel.removeAll();

        String currentTrainer = isPlayer1Turn ? player1Name : player2Name;
        List<ItemInfo> trainerItems = selectedItems.get(currentTrainer);

        if (trainerItems.isEmpty()) {
            JLabel emptyLabel = new JLabel("No hay ítems seleccionados", SwingConstants.CENTER);
            emptyLabel.setForeground(Color.WHITE);
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel hintLabel = new JLabel("Haz clic en los ítems para añadirlos", SwingConstants.CENTER);
            hintLabel.setForeground(new Color(150, 150, 170));
            hintLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            selectedItemsPanel.add(Box.createVerticalGlue());
            selectedItemsPanel.add(emptyLabel);
            selectedItemsPanel.add(Box.createVerticalStrut(5));
            selectedItemsPanel.add(hintLabel);
            selectedItemsPanel.add(Box.createVerticalGlue());
        } else {
            // Añadir separador superior
            selectedItemsPanel.add(Box.createVerticalStrut(5));

            for (ItemInfo item : trainerItems) {
                JPanel itemRow = createSelectedItemPanel(item);
                selectedItemsPanel.add(itemRow);
                selectedItemsPanel.add(Box.createVerticalStrut(8));
            }

            // Añadir información del total
            JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            totalPanel.setOpaque(false);

            JLabel totalLabel = new JLabel("Total: " + trainerItems.size() + " ítem" +
                    (trainerItems.size() != 1 ? "s" : ""));
            totalLabel.setForeground(Color.WHITE);
            totalLabel.setFont(new Font("Arial", Font.BOLD, 12));

            totalPanel.add(totalLabel);
            selectedItemsPanel.add(totalPanel);
            selectedItemsPanel.add(Box.createVerticalStrut(5));
        }

        selectedItemsPanel.revalidate();
        selectedItemsPanel.repaint();
    }

    /**
     * Crea un panel para un ítem seleccionado
     */
    private JPanel createSelectedItemPanel(ItemInfo item) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo con gradiente suave
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(55, 60, 70),
                        0, getHeight(), new Color(50, 55, 65)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Borde suave
                g2d.setColor(new Color(80, 85, 95));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            }
        };
        panel.setLayout(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Imagen pequeña con contorno
        JPanel imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Círculo de fondo para la imagen
                g2d.setColor(new Color(70, 75, 85));
                g2d.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        imagePanel.setOpaque(false);
        imagePanel.setPreferredSize(new Dimension(36, 36));

        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.setLayout(new BorderLayout());
        loadItemImage(imageLabel, item.getName(), 28, 28); // Versión más pequeña
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        // Información del ítem con mejor formato
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JLabel descLabel = new JLabel(limitString(item.getDescription(), 40));
        descLabel.setForeground(new Color(180, 180, 200));
        descLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(descLabel);

        // Botón para eliminar con efecto hover (más pequeño)
        JButton removeButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Color de fondo basado en hover
                if (getModel().isRollover()) {
                    g2d.setColor(new Color(231, 76, 60));
                } else {
                    g2d.setColor(new Color(180, 70, 60));
                }

                g2d.fillOval(0, 0, getWidth(), getHeight());

                // Símbolo X más delgado
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(1.5f));  // Línea más delgada
                int pad = 5;  // Padding más pequeño para una X más pequeña
                g2d.drawLine(pad, pad, getWidth()-pad, getHeight()-pad);
                g2d.drawLine(pad, getHeight()-pad, getWidth()-pad, pad);
            }
        };

        removeButton.setText("");
        removeButton.setPreferredSize(new Dimension(16, 16));  // Botón más pequeño
        removeButton.setBorderPainted(false);
        removeButton.setContentAreaFilled(false);
        removeButton.setFocusPainted(false);
        removeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removeButton.setToolTipText("Eliminar ítem");
        removeButton.addActionListener(e -> toggleItemSelection(item));

        panel.add(imagePanel, BorderLayout.WEST);
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(removeButton, BorderLayout.EAST);

        return panel;
    }

    /**
     * Alterna la selección de un ítem
     */
    private void toggleItemSelection(ItemInfo item) {
        String currentTrainerName = isPlayer1Turn ? player1Name : player2Name;
        List<ItemInfo> trainerItems = selectedItems.get(currentTrainerName);

        // Obtener el conteo de Pokémon a través de GUI para evitar dependencia directa
        int pokemonCount = parentGUI.getTrainerPokemonCount(isPlayer1Turn ? 1 : 2);
        int currentItemCount = trainerItems.size();

        // Si ya está seleccionado, quitarlo de la selección
        if (trainerItems.contains(item)) {
            trainerItems.remove(item);
            playSound("remove");
        }
        // Si no está seleccionado y hay espacio, añadirlo
        else if (pokemonCount + currentItemCount < MAX_ITEMS) {
            trainerItems.add(item);
            playSound("select");
        }
        // Si no hay espacio, mostrar error
        else {
            JOptionPane.showMessageDialog(this,
                    "<html><b>Inventario lleno</b><br><br>" +
                            "No puedes añadir más ítems. Capacidad máxima: " +
                            MAX_ITEMS + " (Pokémon + ítems).</html>",
                    "Inventario lleno",
                    JOptionPane.WARNING_MESSAGE);
            playSound("error");
            return;
        }

        // Actualizar UI
        updateItemsGrid();
        updateSelectedItems();
        updateTrainerInfo();
        updateButtonStates();
    }

    /**
     * Reproduce un sonido según la acción (placeholder)
     */
    private void playSound(String soundType) {
        // Esta función podría implementarse con sonidos reales en una versión futura
    }

    /**
     * Verifica si un ítem está seleccionado
     */
    private boolean isItemSelected(ItemInfo item) {
        String currentTrainer = isPlayer1Turn ? player1Name : player2Name;
        return selectedItems.get(currentTrainer).contains(item);
    }

    //==========================================================================
    // 6. GESTIÓN DE TURNOS Y ENTRENADORES
    //==========================================================================

    /**
     * Actualiza la información del entrenador actual
     */
    private void updateTrainerInfo() {
        String currentTrainer = isPlayer1Turn ? player1Name : player2Name;
        Color trainerColor = isPlayer1Turn ? PLAYER1_COLOR : PLAYER2_COLOR;

        currentTrainerLabel.setText("Entrenador: " + currentTrainer);
        currentTrainerLabel.setForeground(trainerColor);

        // Actualizar el texto e icono del botón
        if (isPlayer1Turn) {
            switchTrainerButton.setText("Siguiente Entrenador ▶");
            instructionLabel.setText("Selecciona ítems que " + player1Name + " podrá usar en batalla");
        } else {
            switchTrainerButton.setText("◀ Entrenador Anterior");
            instructionLabel.setText("Selecciona ítems que " + player2Name + " podrá usar en batalla");
        }

        // Actualizar información de capacidad
        String currentTrainerName = isPlayer1Turn ? player1Name : player2Name;
        List<ItemInfo> selectedTrainerItems = selectedItems.get(currentTrainerName);

        // Obtener el conteo de Pokémon a través de GUI para evitar dependencia directa
        int pokemonCount = parentGUI.getTrainerPokemonCount(isPlayer1Turn ? 1 : 2);
        int itemCount = selectedTrainerItems.size();
        int totalCapacity = MAX_ITEMS;
        int usedSpace = pokemonCount + itemCount;

        // Actualizar etiqueta y barra de progreso
        capacityLabel.setText("Capacidad: " + usedSpace + "/" + totalCapacity);
        inventoryBar.setValue(usedSpace);
        inventoryBar.setForeground(isPlayer1Turn ? PLAYER1_COLOR : PLAYER2_COLOR);

        // Cambiar color de barra según la ocupación
        if (usedSpace > totalCapacity * 0.8) { // Más del 80%
            inventoryBar.setForeground(new Color(231, 76, 60)); // Rojo
        } else if (usedSpace > totalCapacity * 0.6) { // Entre 60-80%
            inventoryBar.setForeground(new Color(241, 196, 15)); // Amarillo
        } else {
            inventoryBar.setForeground(isPlayer1Turn ? PLAYER1_COLOR : PLAYER2_COLOR); // Color normal
        }

        // Actualizar barra con texto
        inventoryBar.setStringPainted(true);
        inventoryBar.setString(pokemonCount + " Pokémon + " + itemCount + " ítems");
    }

    /**
     * Cambia al otro entrenador, guardando las selecciones del entrenador actual
     */
    public void switchTrainer() {
        if (!isPlayer1Turn) {
            // Volviendo del jugador 2 al jugador 1
            isPlayer1Turn = true;
            JOptionPane.showMessageDialog(this,
                    "<html><b>Volviendo a " + player1Name + "</b><br><br>" +
                            "Las selecciones de " + player2Name + " se han guardado por separado.<br>" +
                            "Ahora verás los ítems que " + player1Name + " seleccionó anteriormente.</html>",
                    "Cambio de Entrenador",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            // Pasando del jugador 1 al jugador 2
            isPlayer1Turn = false;
            player2Ready = true;
            JOptionPane.showMessageDialog(this,
                    "<html><b>Pasando a " + player2Name + "</b><br><br>" +
                            "Las selecciones de " + player1Name + " se han guardado por separado.<br>" +
                            "Cada entrenador tiene su propia selección de ítems.</html>",
                    "Cambio de Entrenador",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        // Después de cambiar isPlayer1Turn, actualizamos la interfaz
        updateTrainerInfo();
        updateItemsGrid();
        updateSelectedItems();
        updateButtonStates();
    }

    /**
     * Actualiza el estado de los botones según el contexto actual
     */
    private void updateButtonStates() {
        if (isPlayer1Turn) {
            // En turno del jugador 1, solo habilitamos "siguiente" si hay al menos un ítem seleccionado
            switchTrainerButton.setEnabled(true);
            confirmButton.setEnabled(false);
        } else {
            // En turno del jugador 2, habilitamos "confirmar"
            // y "anterior" siempre está disponible para volver al jugador 1
            switchTrainerButton.setEnabled(true);
            confirmButton.setEnabled(true);
        }
    }

    //==========================================================================
    // 7. FINALIZACIÓN Y APLICACIÓN DE SELECCIONES
    //==========================================================================

    /**
     * Maneja el evento de cancelar la selección
     */
    public void handleCancel() {
        int option = JOptionPane.showConfirmDialog(this,
                "<html><b>¿Cancelar selección de ítems?</b><br><br>" +
                        "Esta acción descartará todos los ítems seleccionados hasta ahora.</html>",
                "Confirmar Cancelación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.YES_OPTION && parentGUI != null) {
            // Limpiar selecciones
            selectedItems.clear();

            // Volver al panel anterior
            parentGUI.cardLayout.show(parentGUI.contentPanel, "MOVIMIENTOS");
        }
    }

    /**
     * Confirma la selección de ítems
     */
    public void confirmSelection() {
        if (isPlayer1Turn) {
            switchTrainer(); // Cambia al jugador 2
            return;
        }


        // Aplicar ítems a los entrenadores
        applyItemsToTrainers();

        // Mostrar resumen de selección
        showSelectionSummary();

        // Continuar al siguiente panel
        if (parentGUI != null) {
            List<String> playerPokemonList = parentGUI.pokemonSelectionPanel.getPlayerPokemons();
            List<String> opponentPokemonList = parentGUI.pokemonSelectionPanel.getOpponentPokemons();
            parentGUI.movementsPanel.initialize(parentGUI, playerPokemonList, opponentPokemonList);

            // Preparar para la batalla
            parentGUI.prepareForBattle();
            parentGUI.cardLayout.show(parentGUI.contentPanel, "BATALLA");
        }
    }

    /**
     * Muestra un resumen de la selección de ítems
     */
    private void showSelectionSummary() {
        StringBuilder summary = new StringBuilder("<html><h2>Resumen de Selección</h2>");

        // Información del primer jugador
        summary.append("<h3 style='color:#3498db'>" + player1Name + "</h3>");
        List<ItemInfo> player1Items = selectedItems.get(player1Name);

        if (player1Items.isEmpty()) {
            summary.append("<p>No ha seleccionado ningún ítem</p>");
        } else {
            summary.append("<ul>");
            for (ItemInfo item : player1Items) {
                summary.append("<li><b>" + item.getName() + "</b> - " +
                        limitString(item.getDescription(), 50) + "</li>");
            }
            summary.append("</ul>");
        }

        // Información del segundo jugador
        summary.append("<h3 style='color:#e74c3c'>" + player2Name + "</h3>");
        List<ItemInfo> player2Items = selectedItems.get(player2Name);

        if (player2Items.isEmpty()) {
            summary.append("<p>No ha seleccionado ningún ítem</p>");
        } else {
            summary.append("<ul>");
            for (ItemInfo item : player2Items) {
                summary.append("<li><b>" + item.getName() + "</b> - " +
                        limitString(item.getDescription(), 50) + "</li>");
            }
            summary.append("</ul>");
        }

        summary.append("<p>Los ítems han sido añadidos a los inventarios de los entrenadores.</p></html>");

        JOptionPane.showMessageDialog(this,
                summary.toString(),
                "Selección Completada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Aplica los ítems seleccionados a los inventarios de los entrenadores
     */
    private void applyItemsToTrainers() {
        if (parentGUI == null) return;

        // Limpiar ítems existentes
        parentGUI.clearTrainerItems(1);
        parentGUI.clearTrainerItems(2);

        // Añadir ítems al jugador 1
        for (ItemInfo item : selectedItems.get(player1Name)) {
            parentGUI.addItemToTrainer(1, item.getName());
        }

        // Añadir ítems al jugador 2
        for (ItemInfo item : selectedItems.get(player2Name)) {
            parentGUI.addItemToTrainer(2, item.getName());
        }
    }

    //==========================================================================
    // 8. UTILIDADES Y MÉTODOS AUXILIARES
    //==========================================================================

    /**
     * Carga la imagen del ítem (versión estándar con tamaño por defecto)
     */
    private void loadItemImage(JLabel label, String itemName) {
        loadItemImage(label, itemName, 60, 60);
    }

    /**
     * Carga la imagen del ítem desde la ruta resources/pociones
     */
    private void loadItemImage(JLabel label, String itemName, int width, int height) {
        // Si las imágenes ya están precargadas, usarlas directamente
        if (potionImages != null) {
            // Intentar buscar en el mapa de imágenes precargadas
            ImageIcon icon = null;

            // 1. Buscar coincidencia exacta
            if (potionImages.containsKey(itemName)) {
                icon = potionImages.get(itemName);
            }
            // 2. Buscar por nombres alternativos (minúscula, CamelCase, etc.)
            else if (potionImages.containsKey(itemName.toLowerCase())) {
                icon = potionImages.get(itemName.toLowerCase());
            }
            else if (potionImages.containsKey(itemName.toUpperCase())) {
                icon = potionImages.get(itemName.toUpperCase());
            }
            // 3. Buscar por palabras clave en el nombre
            else {
                String lowerName = itemName.toLowerCase();

                if (lowerName.contains("hyper") || lowerName.contains("hiper")) {
                    icon = potionImages.get("HyperPotion");
                }
                else if (lowerName.contains("super")) {
                    icon = potionImages.get("SuperPotion");
                }
                else if (lowerName.contains("pocion") || lowerName.contains("potion") ||
                        lowerName.contains("normal")) {
                    icon = potionImages.get("NormalPotion");
                }
                else if (lowerName.contains("revive") || lowerName.contains("revivir")) {
                    icon = potionImages.get("Revive");
                }
            }

            // Si encontramos un ícono, escalarlo y asignarlo
            if (icon != null) {
                Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(image));
                return;
            }
        }

        // Intentar cargar desde el archivo directamente si no está en el mapa
        try {
            // Intentar con los nombres exactos de las imágenes que vimos en la captura
            String[] exactNames = {"HyperPotion.png", "NormalPotion.png", "SuperPotion.png", "Revive.png"};
            String itemLower = itemName.toLowerCase();
            String fileToLoad = null;

            // Determinar qué archivo cargar basado en el nombre del ítem
            if (itemLower.contains("hyper") || itemLower.contains("hiper")) {
                fileToLoad = exactNames[0];
            } else if (itemLower.contains("normal") ||
                    (itemLower.contains("potion") && !itemLower.contains("super") && !itemLower.contains("hyper"))) {
                fileToLoad = exactNames[1];
            } else if (itemLower.contains("super")) {
                fileToLoad = exactNames[2];
            } else if (itemLower.contains("revive") || itemLower.contains("revivir")) {
                fileToLoad = exactNames[3];
            }

            if (fileToLoad != null) {
                File imageFile = new File("resources/pociones/" + fileToLoad);
                if (imageFile.exists()) {
                    ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                    Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(image));
                    return;
                }
            }

            // Si no se pudo determinar qué archivo cargar, dejar el label sin icono
            label.setIcon(null);

        } catch (Exception e) {
            System.out.println("Error al cargar imagen para " + itemName + ": " + e.getMessage());
            label.setIcon(null);
        }
    }

    /**
     * Limita un texto a un número máximo de caracteres
     */
    private String limitString(String input, int maxLength) {
        if (input == null) return "";
        if (input.length() <= maxLength) return input;
        return input.substring(0, maxLength - 3) + "...";
    }

    //==========================================================================
    // 9. GETTERS Y SETTERS
    //==========================================================================

    public JButton getConfirmButton() {
        return confirmButton;
    }

    public JButton getCancelButton() {
        return cancelButton;
    }

    public JButton getSwitchTrainerButton() {
        return switchTrainerButton;
    }
}