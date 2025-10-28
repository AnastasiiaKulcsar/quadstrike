/*
 * Copyright (c) 2024 by Bern University of Applied Sciences
 * All rights reserved. Unauthorized reproduction and distribution of this file
 * for purposes other than personal educational use is strictly prohibited. This
 * prohibition includes uploading this file, in whole or in part, to any AI services,
 * including but not limited to ChatGPT.
 */


/**
 * Represents a move in the QuadStrike game. A move is defined by its position on the game board, using an x-coordinate
 * (column index) and a y-coordinate (row index).
 */
package ch.bfh.bti3001.quadstrike;

/**
 * Represents a move in the QuadStrike game.
 */
public class Move {

    private final int x;
    private final int y;

    /**
     * Creates a new move with the specified coordinates.
     *
     * @param x The x-coordinate of the move.
     * @param y The y-coordinate of the move.
     */
    public Move(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the x-coordinate of the move.
     *
     * @return The x-coordinate.
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the y-coordinate of the move.
     *
     * @return The y-coordinate.
     */
    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Move move = (Move) obj;
        return x == move.x && y == move.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }
}


