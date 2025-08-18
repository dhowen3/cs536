/*
 * cs532 project file header
 * project : p1 , part 2
 *
 * name : david owen
 * csl username : dowen
 * email : dhowen@wisc.edu
 */


/**
 * a class to represent a Symbol object
 */
public class Sym {
    // string representation of string's type
    private String type;

    /**
     * the constructor; initializes the Sym to have the given type.
     * @param type string representation of sym's type
     */
    public Sym(String type) {
        this.type = type;
    }

    /**
     * returns this Sym's type.
     * @return string representation of sym's type
     */
    public String getType() {
        return this.type;
    }

    /**
     * returns this Sym's type
     * @return string representation of sym's type
     */
    public String toString() {
        return this.type;
    }
}
