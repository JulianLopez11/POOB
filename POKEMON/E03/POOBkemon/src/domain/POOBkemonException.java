package src.domain;
public class POOBkemonException extends Exception {
   public static final String INVALID_MOVEMENT = "Invalid Movement" ;
    public static final String INVALID_POKEMON = "Invalid Pokemon" ;
   public static final String INVALID_VALUES = "Invalid Values" ;
   public static final String DURATION_OVER = "Duration Over" ;
   public static final String INVALID_ITEM = "Invalid Item" ;
   public static final String FROZEN = "Frozzed" ;
   public static final String PARALYZED = "Paralyzed" ;
   public static final String CONFUSED = "Confused" ;


    public POOBkemonException(String message) {
        super(message);
    }
}