package com.daniel.russianroulette;
/**
 * Player.java
 * Description: Stores a player's name and health.
 * Name: Daniel Ajayi and Chris Rajesh
 * Date: Nov 25, 2026
 */
public class Player {


    // fields
    private final String name;
    public static final int MAX_HEALTH = 15;
    private int health;

    /**
     * Description: Creates a player with full health.
     * Precondition: name is not null.
     * Postcondition: the player has the given name and MAX_HEALTH health.
     *
     * @param name the player's name
     */
    public Player(String name){
        this.name = name;
        this.health = MAX_HEALTH;
    }
    /**
     * Description: Gets the player's name.
     * Precondition: none.
     * Postcondition: the player is not changed.
     *
     * @return the player's name
     */
    public String getName(){
        return this.name;
    }

    /**
     * Description: Gets the player's current health.
     * Precondition: none.
     * Postcondition: the player is not changed.
     *
     * @return the health
     */
    public int getHealth(){
        return health;
    }

    /**
     * Description: Keeps a number between 0 and MAX_HEALTH.
     * Precondition: none.
     * Postcondition: Returns 0 for low values and MAX_HEALTH for high values.
     *
     * @param value the number to check
     * @return the value between 0 and MAX_HEALTH
     */
    private static int clamp(int value){
        if(value < 0){
            return 0;
        }else if(value > MAX_HEALTH){
            return MAX_HEALTH;
        }else{
            return value;
        }
    }
    /**
     * Description: Takes health away from the player without going below 0.
     * Precondition: damageAmount is 0 or more.
     * Postcondition: health goes down by damageAmount, but not below 0.
     * @param damageAmount how much health to take away
     */
    public void takeDamage(int damageAmount) {
        this.health = clamp(this.health - damageAmount);
    }
    /**
     * Description: Checks if the player is alive
     * Precondition: none.
     * Postcondition: the player is not changed
     * @return true if health is above 0
     */
    public boolean isAlive() {
        return health > 0;
    }


}
