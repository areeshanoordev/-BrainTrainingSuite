/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.Date;
import java.text.SimpleDateFormat;

public class GameSession {
    private Player player;
    private Game game;
    private String sessionDate;
    private int sessionScore;

    public GameSession(Player player, Game game) {
        this.player = player;
        this.game = game;
        this.sessionDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        this.sessionScore = 0;
    }

    public void startSession() {
        System.out.println("\n========================================");
        System.out.println("Starting new game session for: " + player.getName());
        System.out.println("Game: " + game.getGameName());
        System.out.println("Date: " + sessionDate);
        System.out.println("========================================");

        game.playGame();
        sessionScore = game.getScore();

        // Update player's total score
        player.addScore(sessionScore);

        System.out.println("\nSession completed!");
        System.out.println("Score earned: " + sessionScore);
        System.out.println("Total player score: " + player.getTotalScore());
    }

    public void displaySessionInfo() {
        System.out.println("Session Date: " + sessionDate);
        System.out.println("Game Played: " + game.getGameName());
        System.out.println("Score: " + sessionScore);
    }

    // Getters
    public Player getPlayer() {
        return player;
    }

    public Game getGame() {
        return game;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public int getSessionScore() {
        return sessionScore;
    }
}
