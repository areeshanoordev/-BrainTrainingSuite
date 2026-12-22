/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.Random;
import java.util.Scanner;

public class MemoryGame extends Game {
    private int gridSize;
    private boolean[][] pattern;
    private boolean[][] userPattern;

    public MemoryGame() {
        super("Memory Matrix Game");
        this.gridSize = 3;
        this.pattern = new boolean[gridSize][gridSize];
        this.userPattern = new boolean[gridSize][gridSize];
    }

    public MemoryGame(int gridSize) {
        super("Memory Matrix Game");
        this.gridSize = gridSize;
        this.pattern = new boolean[gridSize][gridSize];
        this.userPattern = new boolean[gridSize][gridSize];
    }

    @Override
    public void playGame() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== " + gameName + " ===");
        System.out.println("Remember the flashing pattern and reproduce it!");

        generatePattern();
        displayPattern();

        System.out.println("\nPattern shown! Now reproduce it:");
        getUserInput();

        score = calculateScore();
        isCompleted = true;

        System.out.println("Your score: " + score);
    }

    private void generatePattern() {
        Random rand = new Random();
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                pattern[i][j] = rand.nextBoolean();
            }
        }
    }

    private void displayPattern() {
        System.out.println("\nPattern:");
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                System.out.print(pattern[i][j] ? "[X] " : "[ ] ");
            }
            System.out.println();
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for (int k = 0; k < 10; k++) System.out.println();
    }

    private void getUserInput() {
        Scanner scanner = new Scanner(System.in);
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                System.out.print("Position [" + i + "][" + j + "] was lit? (true/false): ");
                userPattern[i][j] = scanner.nextBoolean();
            }
        }
    }

    public void generateNewPattern() { generatePattern(); }
    public boolean[][] getPattern() { return pattern; }
    public void setUserPattern(boolean[][] userPattern) { this.userPattern = userPattern; }
    public int getGridSize() { return gridSize; }

    @Override
    public int calculateScore() {
        int correct = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (pattern[i][j] == userPattern[i][j]) {
                    correct++;
                }
            }
        }
        return (correct * 100) / (gridSize * gridSize);
    }
}
