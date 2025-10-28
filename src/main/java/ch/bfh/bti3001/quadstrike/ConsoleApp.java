/*
 * Copyright (c) 2024 by Bern University of Applied Sciences
 * All rights reserved. Unauthorized reproduction and distribution of this file
 * for purposes other than personal educational use is strictly prohibited.
 */
package ch.bfh.bti3001.quadstrike;

import java.util.Scanner;

/**
 * Provides a command-line interface for the QuadStrike game.
 */
public class ConsoleApp {

    /**
     * Launches the QuadStrike game in the console.
     *
     * @param args The list of (ignored) application arguments
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean playAgain = true;

        System.out.println("Welcome to QuadStrike!");

        while (playAgain) {
            // Prompt players to enter their names
            System.out.print("Enter name of Player 1: ");
            String player1Name = scanner.nextLine();

            System.out.print("Enter name of Player 2: ");
            String player2Name = scanner.nextLine();

            Game game = new Game(player1Name, player2Name);
            boolean isGameOver = false;

            System.out.println("Player 1: Cross (X), Player 2: Circle (O)");

            while (!isGameOver) {
                System.out.println("\nCurrent board:");
                System.out.println(game.getBoard());
                System.out.println(game.getCurrentPlayer() + ", it's your turn.");

                System.out.print("Enter your move (x y): ");
                int x, y;
                try {
                    x = scanner.nextInt();
                    y = scanner.nextInt();
                } catch (Exception e) {
                    System.out.println("Invalid input. Please enter two integers separated by a space.");
                    scanner.nextLine(); // Clear invalid input
                    continue;
                }

                try {
                    game.play(new Move(x, y));
                } catch (RuntimeException e) {
                    System.out.println(e.getMessage());
                    continue;
                }

                if (game.gameOver()) {
                    isGameOver = true;
                    System.out.println(game.getBoard());
                    System.out.println("\nGAME OVER: " + game.getCurrentPlayer() + " wins after " + game.getNumberOfMoves() + " moves: " + game.getMoves());
                }
            }

            // Ask if the user wants to play again
            System.out.print("\nStart new game [y/n]? ");
            String response = scanner.next();
            scanner.nextLine(); // Consume newline
            playAgain = response.equalsIgnoreCase("y");
        }

        System.out.println("Bye!");
        scanner.close();
    }
}