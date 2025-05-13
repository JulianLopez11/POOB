package src.domain;


import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;



/**
 * Clase que representa a un entrenador Pokémon
 */
public class Trainer {
    protected String nombre;
    protected Color color;
    protected List<Pokemon> team;
    protected Inventory inventory;
    protected Pokemon activePokemon;
    private static final int MAX_TEAM_SIZE = 6;


    /**
     * Constructor para crear un entrenador
     *
     * @param name Nombre del entrenador
     */
    public Trainer(String name, Color color) {
        nombre = name;
        this.color = color;
        inventory = new Inventory();
        team = new ArrayList<>();
    }

    /**
     * Añade un Pokémon al equipo del entrenador
     *
     * @param pokemon Pokémon a añadir
     * @return true si se añadió correctamente, false si el equipo está lleno
     */
    public boolean addPokemon(Pokemon pokemon) {
        if (team == null) {
            team = new ArrayList<>(); // Ensure team is initialized
        }

        if (team.size() < MAX_TEAM_SIZE) {
            team.add(pokemon);
            if (team.size() == 1) {
                activePokemon = pokemon; // Automatically set the first Pokémon as active
            }
            return true;
        }
        return false;
    }

    /**
     * Cambia el Pokémon activo
     *
     * @param pokemon Pokémon a cambiar
     * @return true si se cambió correctamente, false en caso contrario
     */
    public boolean switchPokemon(Pokemon pokemon) {
        if (pokemon == null || team == null || !team.contains(pokemon) || pokemon.isFainted()) {
            return false;
        }
        activePokemon = pokemon;
        return true;
    }

    /**
     * Añade un ítem al inventario
     *
     * @param item Ítem a añadir
     */
    public void addItem(Item item) {
        inventory.addItem(item);
    }

    /**
     * Usa un ítem del inventario
     *
     * @param item   Ítem a usar
     * @param pokemon   Objetivo del ítem (normalmente un Pokémon)
     * @return true si se usó correctamente, false en caso contrario
     */
    public boolean useItem(Pokemon pokemon , Item item) {
        inventory.useItem(pokemon,item);
        return true;
    }
    /**
     * Obtains all items present in the trainer's inventory.
     *
     * @return A list containing all the items in the inventory.
     */
    public HashMap<String,Item> getAllItems() {
        if (inventory == null) {
            return new HashMap<>(); // Return an empty list if the inventory is null
        }
        return inventory.getItems(); // Assuming inventory has a method for retrieving all items
    }

    /**
     * Obtiene el nombre del entrenador
     *
     * @return Nombre del entrenador
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del entrenador
     *
     * @param nombre Nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el equipo de Pokémon
     *
     * @return Lista con los Pokémon del equipo
     */
    public List<Pokemon> getTeam() {
        return new ArrayList<>(team);
    }

    /**
     * Obtiene el Pokémon activo
     *
     * @return Pokémon activo actual
     */
    public Pokemon getActivePokemon() {
        return activePokemon;
    }

    /**
     * Obtiene el inventario del entrenador
     *
     * @return Inventario del entrenador
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Verifica si todos los Pokémon del equipo están debilitados
     *
     * @return true si todos están debilitados, false si al menos uno sigue en pie
     */
    public boolean isDefeated() {
        for (Pokemon pokemon : team) {
            if (!pokemon.isFainted()) {
                return false;
            }
        }
        return true;
    }

    public ArrayList<Pokemon> getAlivePokemons() {
        ArrayList<Pokemon> alivePokemons = new ArrayList<>();
        for (Pokemon pokemon : team) {
            if (!pokemon.isFainted()) {
                alivePokemons.add(pokemon);
            }
        }
        return alivePokemons;
    }

    /**
     * Establece el inventario del entrenador
     *
     * @param inventory Nuevo inventario
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Movement decide(Pokemon pokemon){
        return null;
    }

    @Override
    public String toString() {
        return "Pokémon: " + team.size();
    }
}