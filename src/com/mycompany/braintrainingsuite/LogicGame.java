/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.ArrayList;
import java.util.Scanner;

public class LogicGame extends Game {
    private ArrayList<String[]> questions;
    private int correctAnswers;
    private int currentQuestionIndex;

    public LogicGame() {
        super("Number Sequence Game");
        this.questions = new ArrayList<>();
        this.correctAnswers = 0;
        this.currentQuestionIndex = 0;
        loadQuestions();
    }

    private void loadQuestions() {
        questions.add(new String[]{"2, 4, 6, 8, 10", "12"});
        questions.add(new String[]{"3, 6, 9, 12, 15", "18"});
        questions.add(new String[]{"1, 1, 2, 3, 5", "8"});
        questions.add(new String[]{"20, 18, 16, 14, 12", "10"});
        questions.add(new String[]{"1, 4, 9, 16, 25", "36"});
        questions.add(new String[]{"5, 10, 20, 40, 80", "160"});
        questions.add(new String[]{"100, 90, 81, 73, 66", "60"});
        questions.add(new String[]{"2, 6, 12, 20, 30", "42"});
    }

    @Override
    public void playGame() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== " + gameName + " ===");
        System.out.println("Identify the pattern and predict the next number!\n");

        correctAnswers = 0;
        currentQuestionIndex = 0;

        for (int i = 0; i < questions.size(); i++) {
            String[] q = questions.get(i);
            System.out.print("Q" + (i + 1) + ": " + q[0] + ", ?\nYour answer: ");
            String userAnswer = scanner.nextLine().trim();

            if (userAnswer.equals(q[1])) {
                correctAnswers++;
                System.out.println("Correct!\n");
            } else {
                System.out.println("Wrong! Answer was: " + q[1] + "\n");
            }
        }

        score = calculateScore();
        isCompleted = true;
        System.out.println("You got " + correctAnswers + "/" + questions.size() + " correct.");
        System.out.println("Your score: " + score);
    }

    public ArrayList<String[]> getQuestions() { return questions; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    @Override
    public int calculateScore() {
        return (correctAnswers * 100) / questions.size();
    }
}
