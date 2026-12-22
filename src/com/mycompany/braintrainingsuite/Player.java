/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

public class Player {
    private int id;
    private String name;
    private int age;
    private int totalScore;
    private int gamesPlayed;

  
    public Player(String name, int age) {
        this(0, name, age, 0, 0);
    }

    public Player(int id, String name, int age, int totalScore, int gamesPlayed) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.totalScore = totalScore;
        this.gamesPlayed = gamesPlayed;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }

    @Override
    public String toString() {
        return name + " (Age: " + age + ", ID: " + id + ")";
    }

   
    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }


    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void addScore(int score) {
        this.totalScore += score;
        this.gamesPlayed++;
    }

    public double getAverageScore() {
        if (gamesPlayed == 0) {
            return 0;
        }
        return (double) totalScore / gamesPlayed;
    }

    public void displayPlayerInfo() {
        System.out.println("Player Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Total Score: " + totalScore);
        System.out.println("Games Played: " + gamesPlayed);
        System.out.println("Average Score: " + getAverageScore());
    }
}
