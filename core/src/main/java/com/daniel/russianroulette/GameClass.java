package com.daniel.russianroulette;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.audio.Music;


/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms.
 *
 * GameClass.java
 *
 * Description: This class runs the screen side of a Russian Roulette game made with libGDX.
 * It loads the pictures, sounds, music and font, draws the screens and handles the mouse and
 * keyboard. The rules of the game (health, turns, the computer's choice and the match history)
 * are kept in a separate class called Game.
 * The player starts on the start screen, where they can play, read the instructions or exit.
 * When they play, they choose to face another player or the computer (CPU), then type their
 * names and press Enter. Names are up to 6 letters, and an empty name becomes "P1" or "P2".
 * During the match, each player's name and health are shown, along with whose turn it is and
 * the latest message. On each turn the player clicks a button to shoot their opponent or
 * themselves. A picture of the result then shows for 1 second with a bang or click sound.
 * The computer takes its turn by itself after a short wait.
 * When the game is over, the winner and match history are shown, and the players can play
 * again or go back to the main menu. The menu and the match each have their own music.
 * Name: Daniel Ajayi
 * Date: December 23, 2026
 */
public class GameClass extends ApplicationAdapter {
    // drawing tools and game logic
    private SpriteBatch batch;
    private Game game;
    private String message;
    private BitmapFont font;
    private ShapeRenderer shape;
    private OrthographicCamera camera;
    private Viewport viewport;

    // position and size of the two buttons
    private int button1x = 60;
    private int button2x = 360;
    private int buttony = 40;
    private int width = 224;
    private int height = 70;

    // makes sure the game over steps only happen once
    private boolean gameEnded = false;

    // sound effects
    private Sound bangSound;
    private Sound clickSound;

    // pictures for the screens and shot results
    private Texture startScreen;
    private Texture table;
    private Texture shot;
    private Texture reverseshot;
    private Texture selfShot;
    private Texture selfClick;
    private Texture oppositionClick;
    private Texture reverseSelfShot;
    private Texture currentShotScreen = null;
    private Texture nameScreen;
    private Texture p1Click;
    private Texture oppositionSelfClick;
    private Texture modeScreen;
    private Texture instructionScreen;

    // how much longer the shot picture stays on screen
    private float shotTimer = 0f;

    // which screen is being shown
    private int nameStep = 0;

    // player names and game mode
    private String player1Name = "";
    private String player2Name = "";
    private boolean vsComp = false;

    // delay before the computer takes its turn
    private float compTimer = 0f;

    // background music and past match results
    private Music menuMusic;
    private Music gameMusic;
    private String historyText = "";


    /**
     * Description: Sets up everything the game needs. It makes the font, drawing tools and
     * camera, loads all pictures, sounds and music, and starts the menu music.
     * Precondition: all font, picture, sound and music files are in the assets folder.
     * Postcondition: everything is loaded and the start screen is ready to be drawn.
     */
    @Override
    public void create() {
        game = new Game(player1Name,player2Name);

        // build the font from the .ttf file, then free the generator
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("gamefont.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 16;
        parameter.color = Color.WHITE;
        font = generator.generateFont(parameter);
        generator.dispose();

        // drawing tools and camera
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(640,480,camera);
        message = "The cylinder is loaded. Make your move...";

        // load sounds and pictures
        bangSound = Gdx.audio.newSound(Gdx.files.internal("bang.wav"));
        clickSound = Gdx.audio.newSound(Gdx.files.internal("click.wav"));
        startScreen = new Texture(Gdx.files.internal("startscreen.png"));
        table = new Texture(Gdx.files.internal("table.png"));
        shot = new Texture(Gdx.files.internal("shot.png"));
        reverseshot = new Texture(Gdx.files.internal("reverseshot.png"));
        selfShot = new Texture(Gdx.files.internal("self shot.png"));
        reverseSelfShot = new Texture(Gdx.files.internal("reverseSelfShot.png"));
        nameScreen = new Texture(Gdx.files.internal("namescreen.png"));
        selfClick = new Texture(Gdx.files.internal("selfclick.png"));
        oppositionClick = new Texture(Gdx.files.internal("oppositionclick.png"));
        p1Click = new Texture(Gdx.files.internal("player1click.png"));
        oppositionSelfClick = new Texture(Gdx.files.internal("oppositionselfclick.png"));
        modeScreen = new Texture(Gdx.files.internal("modescreen.png"));

        // load music and start the menu song
        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("menumusic.mp3"));
        menuMusic.setLooping(true);
        menuMusic.setVolume(0.5f);
        menuMusic.play();
        gameMusic = Gdx.audio.newMusic(Gdx.files.internal("gamemusic.mp3"));
        gameMusic.setLooping(true);  // Repeats seamlessly across start screen & waiver screen
        gameMusic.setVolume(0.5f);   // 0.0f = silent, 1.0f = full volume
        instructionScreen = new Texture(Gdx.files.internal("instructions.png"));
    }

    /**
     * Description: Runs once every frame. It checks nameStep, draws that screen and handles
     * any clicks or key presses for it. During a match it also runs the computer's turn,
     * processes shots and checks if the game is over.
     * Precondition: create() has already run.
     * Postcondition: the current screen is drawn and the game is updated based on the input.
     */
    @Override
    public void render() {
        float clickX;
        float clickY;

        // clear the screen and update the camera
        viewport.apply();
        camera.update();
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        shape.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        // saved before any shot, so the right picture is picked even if the turn changes
        boolean isP1Turn = (game.getCurrentTurn() == 0);

        // start screen
        if (nameStep == 0) {
            batch.begin();
            batch.draw(startScreen, 0, 0, 640, 480);
            batch.end();

            if (Gdx.input.justTouched()) {
                // turn the mouse position into game coordinates
                Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(touch);

                if (touch.x >= 28 && touch.x <= 103 && touch.y >= 227 && touch.y <= 255) {
                    nameStep = 1; // play
                } else if (touch.x >= 24 && touch.x <= 120 && touch.y >= 186 && touch.y <= 210) {
                    Gdx.app.exit(); // exit
                } else if(touch.x >= 28 && touch.x <= 189 && touch.y >= 280 && touch.y <= 298){
                    nameStep = 5; // instructions
                }
            }

            // mode screen
        } else if (nameStep == 1) {
            batch.begin();
            batch.draw(modeScreen, 0, 0, 640, 480);
            batch.end();

            if (Gdx.input.justTouched()) {
                Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(touch);


                // Player vs Player
                if (touch.x >= 221 && touch.x <= 414 && touch.y >= 122 && touch.y <= 139 ) {
                    vsComp = false;
                    nameStep = 2;
                }
                // Player vs Computer
                else if (touch.x >= 221 && touch.x <= 440 && touch.y >= 64 && touch.y <= 78) {
                    vsComp = true;
                    player2Name = "CPU";
                    nameStep = 2;
                }
            }

            // player 1 name entry
        } else if (nameStep == 2) {

            player1Name = readTyping(player1Name);

            batch.begin();
            batch.draw(nameScreen, 0, 0, 640, 480);
            font.setColor(Color.BLACK);
            font.draw(batch, player1Name + "_", 304, 66); // "_" acts as a typing cursor
            if (vsComp) {
                font.draw(batch, "CPU", 406, 66);
            }
            font.setColor(Color.WHITE);
            font.draw(batch, "PARTICIPANT 1: TYPE NAME & PRESS ENTER", 170, 472);
            batch.end();

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                if (player1Name.isEmpty()) {
                    player1Name = "P1";
                }
                if (vsComp) {
                    // no second name needed, so start the match
                    game = new Game(player1Name, "CPU");
                    nameStep = 4;
                    menuMusic.stop();
                    gameMusic.play();
                } else {
                    nameStep = 3;
                }
            }

            // player 2 name entry
        } else if (nameStep == 3) {
            player2Name = readTyping(player2Name);

            batch.begin();
            batch.draw(nameScreen, 0, 0, 640, 480);
            font.setColor(Color.BLACK);
            font.draw(batch, player1Name, 304, 66);
            font.draw(batch, player2Name + "_", 406, 66);
            font.setColor(Color.WHITE);
            font.draw(batch, "PARTICIPANT 2: TYPE NAME & PRESS ENTER", 170, 472);
            batch.end();

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                if (player2Name.isEmpty()) player2Name = "P2";
                game = new Game(player1Name, player2Name);
                menuMusic.stop();
                gameMusic.play();
                nameStep = 4;
            }

            // instructions screen
        } else if (nameStep == 5){
            batch.begin();
            batch.draw(instructionScreen, 0, 0, 640, 480);
            batch.end();

            // Draw "Return to Home" button in the open space at the bottom
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(Color.DARK_GRAY);
            shape.rect(200, 45, 240, 50);
            shape.end();

            batch.begin();
            font.setColor(Color.WHITE);
            font.draw(batch, "RETURN TO HOME", 225, 76);
            batch.end();

            // Check if the button was clicked
            if (Gdx.input.justTouched()) {
                Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(touch);

                if (touch.x >= 200 && touch.x <= 440 && touch.y >= 45 && touch.y <= 95) {
                    nameStep = 0; // Return to Start Screen
                }
            }
        }

        // the match
        else {

            // 1. Computer's Turn (runs automatically when it's CPU's turn)
            if (shotTimer <= 0 && vsComp && game.getCurrentTurn() == 1 && !game.isGameOver()) {
                compTimer += Gdx.graphics.getDeltaTime();

                if (compTimer >= 1.2f) {
                    compTimer = 0f;
                    message = game.playComputerTurn();

                    // choice 1 means the CPU shot the opponent, otherwise it shot itself
                    if (game.getLastCompChoice() == 1) {
                        if (message.contains("BANG")) {
                            currentShotScreen = shot;
                            bangSound.play();
                        } else {
                            currentShotScreen = oppositionClick;
                            clickSound.play();
                        }
                    } else {
                        if (message.contains("BANG")) {
                            currentShotScreen = reverseSelfShot;
                            bangSound.play();
                        } else {
                            currentShotScreen = oppositionSelfClick;
                            clickSound.play();
                        }
                    }

                    shotTimer = 1f;

                    // end the game if that shot finished it
                    if (game.isGameOver() && !gameEnded) {
                        message = "GAME OVER — " + game.getWinnerName().toUpperCase() + " SURVIVES!";
                        game.endGame();
                        historyText = game.loadHistory();
                        gameMusic.stop();
                        gameEnded = true;
                    }
                }

                // 2. Human player's click
            } else if (shotTimer <= 0 && Gdx.input.justTouched()) {
                Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(touch);
                clickX = touch.x;
                clickY = touch.y;

                if (!game.isGameOver()) {
                    // left button: shoot opponent
                    if (clickX >= button1x && clickX <= button1x + width && clickY >= buttony && clickY <= buttony + height) {
                        message = game.playTurn(1);
                        if (message.contains("BANG!")) {
                            if (isP1Turn) {
                                currentShotScreen = reverseshot;
                            } else {
                                currentShotScreen = shot;
                            }
                            shotTimer = 1f;
                            bangSound.play();
                        } else if (message.contains("CLICK")) {
                            if (isP1Turn) {
                                currentShotScreen = p1Click;
                            } else {
                                currentShotScreen = oppositionClick;
                            }
                            shotTimer = 1f;
                            clickSound.play();
                        }

                        // right button: shoot yourself
                    } else if (clickX >= button2x && clickX <= button2x + width && clickY >= buttony && clickY <= buttony + height) {
                        message = game.playTurn(2);
                        if (message.contains("BANG!")) {
                            if (isP1Turn) {
                                currentShotScreen = selfShot;
                            } else {
                                currentShotScreen = reverseSelfShot;
                            }
                            shotTimer = 1f;
                            bangSound.play();
                        } else if (message.contains("CLICK")) {
                            if (isP1Turn) {
                                currentShotScreen = selfClick;
                            } else {
                                currentShotScreen = oppositionSelfClick;
                            }

                            shotTimer = 1f;
                            clickSound.play();
                        }
                    }

                    // end the game if that shot finished it
                    if (game.isGameOver() && !gameEnded) {
                        message = "GAME OVER — " + game.getWinnerName().toUpperCase() + " SURVIVES!";
                        game.endGame();
                        historyText = game.loadHistory();
                        gameMusic.stop();
                        gameEnded = true;
                    }

                } else {
                    // game is over, so the buttons are now Play Again and Main Menu
                    if (clickX >= button1x && clickX <= button1x + width && clickY >= buttony && clickY <= buttony + height) {
                        game = new Game(player1Name, player2Name);
                        gameEnded = false;
                        gameMusic.play();
                        message = "Fresh cylinder loaded. Your move...";
                    } else if (clickX >= button2x && clickX <= button2x + width && clickY >= buttony && clickY <= buttony + height){
                        nameStep = 0;
                        gameEnded = false;
                        player1Name = "";
                        player2Name = "";
                        menuMusic.play();
                    }
                }
            }


            // show the shot picture while the timer is running, otherwise show the table
            if (shotTimer > 0) {
                shotTimer -= Gdx.graphics.getDeltaTime(); // Counts down in seconds
                batch.begin();
                batch.draw(currentShotScreen, 0, 0, 640, 480);
                batch.end();
            } else {
                batch.begin();
                batch.draw(table, 0, 0, 640, 480);
                batch.end();

                // draw the two buttons
                shape.begin(ShapeRenderer.ShapeType.Filled);
                shape.setColor(Color.RED);
                shape.rect(button1x, buttony, width, height);
                shape.setColor(0.1f, 0.1f, 0.1f, 0.85f);
                shape.rect(button2x, buttony, width, height);

                // draw one green box for each health point
                shape.setColor(Color.GREEN);
                for (int i = 0; i < game.getPlayerHealth(0); i++) {
                    shape.rect(20 + (i * 14), 405, 12, 14);
                }

                for (int i = 0; i < game.getPlayerHealth(1); i++) {
                    shape.rect(400 + (i * 14), 405, 12, 14);
                }
                shape.end();

                // draw names and health
                batch.begin();
                font.setColor(Color.WHITE);
                font.draw(batch, game.getPlayerName(0) + " health: " + game.getPlayerHealth(0), 20, 440);
                font.draw(batch, game.getPlayerName(1) + " health: " + game.getPlayerHealth(1), 400, 440);

                // show whose turn it is
                if (!game.isGameOver()) {
                    font.setColor(Color.YELLOW);
                    if (game.getCurrentTurn() == 0) {
                        font.draw(batch, ">> YOUR TURN <<", 20, 385);
                    } else {
                        font.draw(batch, ">> YOUR TURN <<", 400, 385);
                    }
                    font.setColor(Color.WHITE);
                }


                // button labels, plus match history when the game is over
                if (!game.isGameOver()) {
                    font.draw(batch, "Shoot Opponent", button1x + 50, buttony + height / 2 + 7);
                    font.draw(batch, "Shoot Yourself", button2x + 50, buttony + height / 2 + 7);
                } else {
                    font.draw(batch, "Play Again", button1x + 70, buttony + 42);
                    font.draw(batch, "Main Menu", button2x + 71 , buttony + 42);
                    font.draw(batch, historyText, 150, 315);
                }
                font.draw(batch, message, 143, 370);
                batch.end();
            }
        }
    }

    /**
     * Description: Adds any letter that was just pressed to the text, and removes the last
     * letter if Backspace was pressed.
     * Precondition: currentText is not null.
     * Postcondition: returns the updated text. Letters are only added while the text is
     * shorter than 6 characters.
     *
     * @param currentText the name typed so far
     * @return the name after this frame's key presses
     */
    private String readTyping(String currentText) {
        // check every key from A to Z
        for (int key = Input.Keys.A; key <= Input.Keys.Z; key++) {
            if (Gdx.input.isKeyJustPressed(key) && currentText.length() < 6) {
                currentText += Input.Keys.toString(key);
            }
        }

        // delete the last letter
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && currentText.length() > 0) {
            currentText = currentText.substring(0, currentText.length() - 1);
        }
        return currentText;
    }


    /**
     * Description: Frees the memory used by the drawing tools, font, sounds, music and pictures.
     * Precondition: create() has already run.
     * Postcondition: all loaded resources are released.
     */
    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shape.dispose();
        bangSound.dispose();
        clickSound.dispose();
        startScreen.dispose();
        table.dispose();
        shot.dispose();
        reverseshot.dispose();
        selfShot.dispose();
        reverseSelfShot.dispose();
        nameScreen.dispose();
        modeScreen.dispose();
        menuMusic.dispose();
        gameMusic.dispose();
        instructionScreen.dispose();
        selfClick.dispose();
        oppositionClick.dispose();
        oppositionSelfClick.dispose();
        p1Click.dispose();
    }

    /**
     * Description: Adjusts the viewport when the window size changes, and keeps the camera
     * centred.
     * Precondition: create() has already run.
     * Postcondition: the game fits the new window size without stretching.
     *
     * @param width the new window width
     * @param height the new window height
     */
    @Override
    public void resize(int width, int height){
        viewport.update(width, height, true);
    }
}
