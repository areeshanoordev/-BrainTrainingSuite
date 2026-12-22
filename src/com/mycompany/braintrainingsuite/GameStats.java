/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.ArrayList;

public class GameStats {
    private String gameName;
    private ArrayList<Integer> scores;
    private ArrayList<String> gameDates;

    public GameStats(String gameName) {
        this.gameName = gameName;
        this.scores = new ArrayList<>();
        this.gameDates = new ArrayList<>();
    }

    public String getGameName() {
        return gameName;
    }

    public ArrayList<Integer> getScores() {
        return scores;
    }

    public ArrayList<String> getGameDates() {
        return gameDates;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public void addScore(int score, String date) {
        scores.add(score);
        gameDates.add(date);
    }

    public int getHighestScore() {
        int max = 0;
        for (int s : scores) {
            if (s > max) {
                max = s;
            }
        }
        return max;
    }

    public double getAverageScore() {
        if (scores.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (int s : scores) {
            sum += s;
        }
        return (double) sum / scores.size();
    }

    public void displayStats() {
        System.out.println("Game: " + gameName);
        System.out.println("Scores: " + scores);
        System.out.println("Highest Score: " + getHighestScore());
        System.out.println("Average Score: " + getAverageScore());
    }
}
