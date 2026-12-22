/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.Random;
import java.util.Scanner;

public class MathGame extends Game {
    private int numQuestions;
    private int correctAnswers;
    private int timeLimit; 

    public MathGame() {
        super("Mental Math Game");
        this.numQuestions = 5;
        this.correctAnswers = 0;
        this.timeLimit = 30;
    }

    public MathGame(int numQuestions, int timeLimit) {
        super("Mental Math Game");
        this.numQuestions = numQuestions;
        this.correctAnswers = 0;
        this.timeLimit = timeLimit;
    }

    @Override
    public void playGame() {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        System.out.println("\n=== " + gameName + " ===");
        System.out.println("Solve arithmetic problems under " + timeLimit + " seconds!");
        System.out.println("You have " + numQuestions + " questions.\n");

        long startTime = System.currentTimeMillis();
        correctAnswers = 0;

        for (int i = 1; i <= numQuestions; i++) {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            if (elapsed >= timeLimit) {
                System.out.println("\nTime's up!");
                break;
            }

            int a = rand.nextInt(20) + 1;
            int b = rand.nextInt(20) + 1;
            int operation = rand.nextInt(4); 

            int answer = 0;
            String opSymbol = "";

            switch (operation) {
                case 0:
                    answer = a + b;
                    opSymbol = "+";
                    break;
                case 1:
                    answer = a - b;
                    opSymbol = "-";
                    break;
                case 2:
                    answer = a * b;
                    opSymbol = "*";
                    break;
                case 3:
                    b = Math.max(b, 1);
                    a = a * b; 
                    answer = a / b;
                    opSymbol = "/";
                    break;
            }

            System.out.print("Q" + i + ": " + a + " " + opSymbol + " " + b + " = ");
            int userAnswer = scanner.nextInt();

            if (userAnswer == answer) {
                correctAnswers++;
                System.out.println("Correct!");
            } else {
                System.out.println("Wrong! Answer was: " + answer);
            }
        }

        score = calculateScore();
        isCompleted = true;
        System.out.println("\nGame Over! You got " + correctAnswers + "/" + numQuestions + " correct.");
        System.out.println("Your score: " + score);
    }

    @Override
    public int calculateScore() {
        return (correctAnswers * 100) / numQuestions;
    }

    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }
    public int getNumQuestions() { return numQuestions; }
    public int getTimeLimit() { return timeLimit; }

    public int getCorrectAnswers() {
        return correctAnswers;
    }
}
