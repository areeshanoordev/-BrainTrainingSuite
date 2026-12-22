/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

public abstract class Game {
    protected String gameName;
    protected int score;
    protected boolean isCompleted;

    public Game(String gameName) {
        this.gameName = gameName;
        this.score = 0;
        this.isCompleted = false;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public abstract void playGame();

    public abstract int calculateScore();

    public void displayGameInfo() {
        System.out.println("Game: " + gameName);
        System.out.println("Score: " + score);
        System.out.println("Completed: " + isCompleted);
    }
}
