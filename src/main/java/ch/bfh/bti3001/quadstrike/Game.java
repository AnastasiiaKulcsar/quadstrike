/*
 * Copyright (c) 2024 by Bern University of Applied Sciences
 * All rights reserved. Unauthorized reproduction and distribution of this file
 * for purposes other than personal educational use is strictly prohibited. This
 * prohibition includes uploading this file, in whole or in part, to any AI services,
 * including but not limited to ChatGPT.
 */
package ch.bfh.bti3001.quadstrike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a QuadStrike game session between two players.
 */
public class Game {

    private final String player1;
    private final String player2;
    private final Board board;
    private String currentPlayer;
    private final List<Move> moves;

    /**
     * Initializes a new game with two players and an empty board.
     *
     * @param playerName1 The name of Player 1.
     * @param playerName2 The name of Player 2.
     */
    public Game(String playerName1, String playerName2) {
        this.player1 = playerName1;
        this.player2 = playerName2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.moves = new ArrayList<>();
    }

    /**
     * Restarts the game by clearing all moves, resetting the board, and setting Player 1 as the current player.
     */
    public void restart() {
        board.clear();
        moves.clear();
        currentPlayer = player1;
    }

    /**
     * Returns the current game board.
     *
     * @return The game board.
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the name of Player 1.
     *
     * @return Player 1's name.
     */
    public String getPlayerName1() {
        return player1;
    }

    /**
     * Returns the name of Player 2.
     *
     * @return Player 2's name.
     */
    public String getPlayerName2() {
        return player2;
    }

    /**
     * Returns the name of the current player or the winner if the game is over.
     *
     * @return The current player or the winner.
     */
    public String getCurrentPlayer() {
        return board.gameOver() ? currentPlayer : currentPlayer;
    }

    /**
     * Returns the number of moves played so far.
     *
     * @return The number of moves.
     */
    public int getNumberOfMoves() {
        return moves.size();
    }

    /**
     * Plays a single move for the current player and updates the game state.
     *
     * @param move The move to play.
     */
    public void play(Move move) {
        if (!checkMove(move)) {
            throw new RuntimeException("The move " + move + " is not playable.");
        }
        if (currentPlayer.equals(player1)) {
            board.playCross(move.getX(), move.getY());
        } else {
            board.playCircle(move.getX(), move.getY());
        }
        moves.add(move);
        if (!board.gameOver()) {
            currentPlayer = currentPlayer.equals(player1) ? player2 : player1;
        }
    }

    /**
     * Plays a list of moves sequentially.
     *
     * @param moves The list of moves to play.
     */
    public void play(List<Move> moves) {
        for (Move move : moves) {
            play(move);
        }
    }

    /**
     * Checks if a given move is playable.
     *
     * @param move The move to check.
     * @return True if the move is playable, false otherwise.
     */
    public boolean checkMove(Move move) {
        return board.isPlayable(move.getX(), move.getY());
    }

    /**
     * Returns an unmodifiable list of moves played so far.
     *
     * @return The list of moves.
     */
    public List<Move> getMoves() {
        return Collections.unmodifiableList(moves);
    }

    /**
     * Checks if the game is over.
     *
     * @return True if the game is over, false otherwise.
     */
    public boolean gameOver() {
        return board.gameOver();
    }
}