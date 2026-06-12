package Model;

import java.io.Serializable;

/**
 * Represents the geographic coordinates of a Movie.
 */
public class Coordinates implements Serializable {

    private Integer x; //Field can't be null
    private float y;

    /**
     * Constructs a new Coordinates object.
     *
     * @param x The X coordinate. Cannot be null.
     * @param y The Y coordinate.
     */
    public Coordinates(Integer x, float y){
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the X coordinate.
     *
     * @return The X coordinate.
     */
    public Integer getX() {
        return x;
    }

    /**
     * Gets the Y coordinate.
     *
     * @return The Y coordinate.
     */
    public float getY(){
        return y;
    }

    @Override
    public String toString(){
        return x + "; " + y;
    }
}
