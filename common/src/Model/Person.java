package Model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a Person, acting as the operator for a Movie.
 */
public class Person implements Serializable {

    private String name; //Cannot be null, cannot be empty
    private String passportID; //Value of this field has to be unique, length <= 39, can be null
    private EyeColor eyeColor; //Can be null
    private HairColor hairColor; //Can be null

    public Person(String name, String passportID, EyeColor eyeColor, HairColor hairColor) {
        this.name = name;
        this.passportID = passportID;
        this.eyeColor = eyeColor;
        this.hairColor = hairColor;
        // Убрали добавление в usedPassports
    }

    public String getPassportId() {
        return passportID;
    }

    public EyeColor getEyeColor() {
        return eyeColor;
    }

    public HairColor getHairColor() {
        return hairColor;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        StringBuilder data = new StringBuilder("Name: " + name);
        if (passportID != null) data.append(", ID: ").append(passportID);
        if (eyeColor != null) data.append(", Eye Color: ").append(eyeColor);
        if (hairColor != null) data.append(", Hair Color: ").append(hairColor);
        return data.toString();
    }
}