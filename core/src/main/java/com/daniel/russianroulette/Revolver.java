package com.daniel.russianroulette;
import java.util.ArrayList;
import java.util.Random;
/**
 * Revolver.java
 * Description: The gun that holds the shells.
 * Name: Daniel Ajayi and Chris Rajesh
 * Date: Nov 25, 2026
 */
public class Revolver {
    // field
    private ArrayList<String> chamber;

    /**
     * Description: Creates a revolver and loads it.
     * Precondition: live and blanks are 0 or more.
     * Postcondition: the chamber holds the given number of shells in a random order.
     *
     * @param live the number of live shells
     * @param blanks the number of blank shells
     */
    public Revolver(int live, int blanks) {
        this.chamber = new ArrayList<>();
        reload(live, blanks);
    }
    /**
     * Description: Removes old shells, adds new ones, and mixes them.
     * Precondition: live and blanks are 0 or more.
     * Postcondition: the chamber holds live + blanks shells in random order.
     *
     * @param live the number of live shells
     * @param blanks the number of blank shells
     */
    public void reload(int live, int blanks) {

        int randomIndex = 0;
        String temp = "";
        int randomNum = 0;
        Random r = new Random();
        chamber = new ArrayList<>();

        // Add the live shells. Each one is randomly set to r, p or s
        for(int i = 0; i < live; i++) {

            randomNum = r.nextInt(3);

            if (randomNum == 0) {
                chamber.add("r");

            } else if (randomNum == 1) {
                chamber.add("p");
            } else {
                chamber.add("s");

            }
        }

        // Add the blank shells
        for(int i = 0; i < blanks; i++){
            chamber.add("b");
        }
        // Shuffle by swapping each shell with a random one
        for(int i = 0; i < chamber.size(); i++){
            randomIndex = r.nextInt(chamber.size());

            temp = chamber.get(i);
            chamber.set(i, chamber.get(randomIndex));
            chamber.set(randomIndex, temp);
        }
    }

    /**
     * Description: Fires the first shell.
     * Precondition: the chamber is not empty.
     * Postcondition: the first shell is removed.
     *
     * @return the shell that was fired: r(regular), p(pellet), s(slug) or b(blank)
     */
    public String fire(){
        return chamber.remove(0);
    }


    /**
     * Description: Counts the shells left.

     * Precondition: none.
     * Postcondition: the chamber is not changed.
     *
     * @return the number of shells left
     */
    public int shellsLeft(){
        return chamber.size();
    }


}
