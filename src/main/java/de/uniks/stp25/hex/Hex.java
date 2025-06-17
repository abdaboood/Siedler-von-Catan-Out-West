package de.uniks.stp25.hex;

import java.util.ArrayList;
import java.util.Objects;

public class Hex {

    static public ArrayList<Hex> directions = new ArrayList<Hex>() {{
        // Index 0 -> Osten
        add(new Hex(1, 0, -1));
        // Index 1 -> Südosten
        add(new Hex(0, 1, -1));
        // Index 2 -> Südwesten
        add(new Hex(-1, 1, 0));
        // Index 3 -> Westen
        add(new Hex(-1, 0, 1));
        // Index 4 -> Nordwesten
        add(new Hex(0, -1, 1));
        // Index 5 -> Nordosten
        add(new Hex(1, -1, 0));
    }};
    static public ArrayList<Hex> diagonals = new ArrayList<Hex>() {{
        add(new Hex(2, -1, -1));
        add(new Hex(1, -2, 1));
        add(new Hex(-1, -1, 2));
        add(new Hex(-2, 1, 1));
        add(new Hex(-1, 2, -1));
        add(new Hex(1, 1, -2));
    }};
    public final int q;
    public final int r;
    public final int s;



    public Hex(int q, int r, int s) {
        this.q = q;
        this.r = r;
        this.s = s;
        if (q + r + s != 0) throw new IllegalArgumentException("q + r + s must be 0");
    }

    static public Hex direction(int direction) {
        return Hex.directions.get(direction);
    }

    public Hex add(Hex b) {
        return new Hex(q + b.q, r + b.r, s + b.s);
    }

    public Hex subtract(Hex b) {
        return new Hex(q - b.q, r - b.r, s - b.s);
    }

    public Hex scale(int k) {
        return new Hex(q * k, r * k, s * k);
    }

    public Hex rotateLeft() {
        return new Hex(-s, -q, -r);
    }

    public Hex rotateRight() {
        return new Hex(-r, -s, -q);
    }

    public Hex neighbor(int direction) {
        return add(Hex.direction(direction));
    }

    public Hex diagonalNeighbor(int direction) {
        return add(Hex.diagonals.get(direction));
    }


    public int length() {
        return (Math.abs(q) + Math.abs(r) + Math.abs(s)) / 2;
    }


    public int distance(Hex b) {
        return subtract(b).length();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Hex hex = (Hex) o;
        return q == hex.q &&
                r == hex.r &&
                s == hex.s;
    }

    @Override
    public int hashCode() {
        return Objects.hash(q, r, s); // Verwendet java.util.Objects.hash für einfache Implementierung
    }

    @Override
    public String toString() {
        return "Hex(" + q + ", " + r + ", " + s + ')';
    }
}