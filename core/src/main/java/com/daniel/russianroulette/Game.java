package com.daniel.russianroulette;

import java.io.IOException;
import java.util.Scanner;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Game.java
 * Description: Runs the game, controls player turns, tracks players stats, and saves game results.
 * Name: Daniel Ajayi and Chris Rajesh
 * Date: Nov 30, 2026
 */
public class Game {

    // Store the players and game information.
    private Player[] player;
    private Revolver revolver;
    private int[][] stats;
    private Scanner s;
    private int turn;
    private int lastCompChoice;

    /**
     * Description: Creates two players and loads the revolver.
     * Precondition: Player names are given.
     * Postcondition: Players start at full health;
     * the revolver has 6 live and 4 blank shells.
     *
     * @param p1Name first player name
     * @param p2Name second player name
     */
    public Game(String p1Name, String p2Name) {
        this.player = new Player[2];
        player[0] = new Player(p1Name);
        player[1] = new Player(p2Name);
        this.revolver = new Revolver(6, 4);
        this.stats = new int[2][3];
        s = new Scanner(System.in);
    }

    /**
     * Description: Runs turns until someone loses.
     * Precondition: The game is ready.
     * Postcondition: Shows the winner and saves game results.
     */
    public void runRounds() {
        int option = 0;

        // Show results from earlier games.
        System.out.println(loadHistory());

        while (!isGameOver()) {
            System.out.println("\n" + getCurrentPlayerName() + "'s turn");
            option = getMenuChoice();
            System.out.println(playTurn(option));
        }

        System.out.println(getWinnerName() + " is the winner!!");
        endGame();
    }

    /**
     * Description: Plays one turn.
     * Precondition: Choice is 1 for opponent or 2 for self.
     * Postcondition: Updates health and stats; a blank self-shot keeps the turn.
     *
     * @param choice target choice
     * @return a message about the shot
     */
    public String playTurn(int choice) {
        String shell = "";
        Player shooter;
        Player opponent;
        Player target;
        int shooterIndex = 0;
        int damage = 0;

        // Switch between the two players.
        shooterIndex = turn % 2;

        // Reload when the revolver is empty.
        if (revolver.shellsLeft() == 0) {
            revolver.reload(6, 4);
        }

        shell = revolver.fire();

        if (shooterIndex == 0) {
            shooter = player[0];
            opponent = player[1];
        } else {
            shooter = player[1];
            opponent = player[0];
        }

        if (choice == 1) {
            target = opponent;
        } else {
            target = shooter;
        }

        damage = getDamage(shell);

        // Track shots and hits.
        stats[shooterIndex][0]++;

        if (damage > 0 && choice == 1) {
            stats[shooterIndex][1]++;
        } else if (damage > 0 && choice == 2) {
            stats[shooterIndex][2]++;
        }

        target.takeDamage(damage);

        // A blank self-shot keeps the same turn.
        if (!(choice == 2 && damage == 0)) {
            turn++;
        }

        if (damage > 0) {
            return "BANG! " + target.getName()
                + " takes " + damage + " DMG!";
        } else {
            if (choice == 2) {
                return "*CLICK* Empty chamber! "
                    + target.getName() + " keeps the gun.";
            } else {
                return "*CLICK* Blank round. "
                    + target.getName() + " escapes unharmed.";
            }
        }
    }

    /**
     * Description: Makes a random computer choice.
     * Precondition: The game is active.
     * Postcondition: Saves the choice and plays a turn.
     *
     * @return a message about the shot
     */
    public String playComputerTurn() {

        if (Math.random() < 0.5) {
            lastCompChoice = 1;
        } else {
            lastCompChoice = 2;
        }

        return playTurn(lastCompChoice);
    }

    /**
     * Description: Checks if either player is out of health.
     * Precondition: None.
     * Postcondition: Does not change the game.
     *
     * @return true if a player is no longer alive
     */
    public boolean isGameOver() {
        return (!player[0].isAlive() || !player[1].isAlive());
    }

    /**
     * Description: Gets the winner name.
     * Precondition: One player is alive and the other is not.
     * Postcondition: Does not change the game.
     *
     * @return the winning player name
     */
    public String getWinnerName() {

        if (player[0].isAlive() && !player[1].isAlive()) {
            return player[0].getName();
        } else {
            return player[1].getName();
        }
    }

    /**
     * Description: Gets the last computer choice.
     * Precondition: None.
     * Postcondition: Does not change the game.
     *
     * @return the last choice, or 0 before a computer turn
     */
    public int getLastCompChoice() {
        return lastCompChoice;
    }

    /**
     * Description: Gets the current player name.
     * Precondition: None.
     * Postcondition: Does not change the game.
     *
     * @return the current player name
     */
    public String getCurrentPlayerName() {
        return player[turn % 2].getName();
    }

    /**
     * Description: Gets a player name.
     * Precondition: Index is 0 or 1.
     * Postcondition: Does not change the game.
     *
     * @param index player position
     * @return the player name
     */
    public String getPlayerName(int index) {
        return player[index].getName();
    }

    /**
     * Description: Gets a player health.
     * Precondition: Index is 0 or 1.
     * Postcondition: Does not change the game.
     *
     * @param index player position
     * @return the player health
     */
    public int getPlayerHealth(int index) {
        return player[index].getHealth();
    }

    /**
     * Description: Prints and saves the game stats.
     * Precondition: The game has ended.
     * Postcondition: Prints stats and tries to save them.
     */
    public void endGame() {
        printStats();
        saveStats(getWinnerName());
    }

    /**
     * Description: Asks for a menu choice.
     * Precondition: The user can type input.
     * Postcondition: Returns a valid choice.
     *
     * @return 1 or 2
     */
    private int getMenuChoice() {
        int choice = 0;
        boolean valid = false;
        String input = "";

        // Ask again until the input is 1 or 2.
        while (!valid) {
            System.out.println("Menu Option");
            System.out.println("1. Shoot opponent");
            System.out.println("2. Shoot yourself");

            input = s.nextLine().trim();

            try {
                choice = Integer.parseInt(input);

                if (choice == 1 || choice == 2) {
                    valid = true;
                } else {
                    System.out.println("Enter 1 or 2");
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a number, 1 or 2");
            }
        }

        return choice;
    }

    public int getCurrentTurn() {
        return turn % 2;
    }


    /**
     * Description: Finds damage from a shell.
     * Precondition: A shell type is given.
     * Postcondition: Does not change the game.
     *
     * @param shell shell type
     * @return 3 for s, 2 for p, 1 for r, or 0 otherwise
     */
    private int getDamage(String shell) {

        // Set damage based on the shell.
        switch (shell) {
            case "s":
                return 3;
            case "p":
                return 2;
            case "r":
                return 1;
            default:
                return 0;
        }
    }

    /**
     * Description: Prints each player stats.
     * Precondition: None.
     * Postcondition: Shows shots fired, opponent hits, and self hits.
     */
    private void printStats() {
        String[] labels = {"Shots fired:", "Hits on opponent:", "Self hits:"};

        for (int i = 0; i < stats.length; i++) {
            System.out.println(player[i].getName());

            for (int column = 0; column < labels.length; column++) {
                System.out.println(labels[column] + stats[i][column]);
            }
        }
    }

    /**
     * Description: Adds results to stats.txt.
     * Precondition: A winner name is given.
     * Postcondition: Saves results or prints an error.
     *
     * @param winner winner name
     */
    private void saveStats(String winner) {
        String[] labels = {"Shots fired:", "Hits on opponent:", "Self hits:"};

        try {
            // Add new results to the history file.
            FileWriter fw = new FileWriter("stats.txt", true);
            PrintWriter pw = new PrintWriter(fw);

            pw.println(winner + " is the winner.");

            for (int i = 0; i < stats.length; i++) {
                pw.println(player[i].getName());

                for (int column = 0; column < labels.length; column++) {
                    pw.println(labels[column] + stats[i][column]);
                }
            }

            pw.close();

        } catch (IOException e) {
            System.out.println("Could not save stats.");
        }
    }

    /**
     * Description: Reads past results from stats.txt.
     * Precondition: None.
     * Postcondition:  Returns up to the last 9 lines of game history. If the file cannot be read, an error message is printed.
     *
     * @return a String containing the recent game history, or an empty string if no history is found
     */
    public String loadHistory() {
        String result = "";
        int start = 0;
        ArrayList<String> lines = new ArrayList<>();

        try {
            FileReader fr = new FileReader("stats.txt");
            Scanner fileScanner = new Scanner(fr);

            while (fileScanner.hasNextLine()) {
                lines.add(fileScanner.nextLine());
            }

            fileScanner.close();
            start = lines.size() - 9;

            if (start < 0) {
                start = 0;
            }

            for (int i = start; i < lines.size(); i++) {
                result += lines.get(i) + "\n";
            }


        } catch (IOException e) {
            System.out.println("No past games yet.");
        }
        return result;
    }

}
