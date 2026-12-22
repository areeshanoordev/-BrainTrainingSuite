/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.braintrainingsuite;

import java.util.ArrayList;
import java.util.Scanner;

public class AnalogyGame extends Game {
    private ArrayList<String[]> analogies;
    private int correctAnswers;

    public AnalogyGame() {
        super("Word Analogies Game");
        this.analogies = new ArrayList<>();
        this.correctAnswers = 0;
        loadAnalogies();
    }

    private void loadAnalogies() {
        analogies.add(new String[]{"Hot : Cold :: Day : ?", "Night"});
        analogies.add(new String[]{"Dog : Bark :: Cat : ?", "Meow"});
        analogies.add(new String[]{"Pencil : Write :: Scissors : ?", "Cut"});
        analogies.add(new String[]{"Car : Road :: Ship : ?", "Sea"});
        analogies.add(new String[]{"Happy : Sad :: Laugh : ?", "Cry"});
        analogies.add(new String[]{"Square : Four :: Triangle : ?", "Three"});
        analogies.add(new String[]{"Doctor : Hospital :: Teacher : ?", "School"});
        analogies.add(new String[]{"Bird : Fly :: Fish : ?", "Swim"});
        analogies.add(new String[]{"January : First :: December : ?", "Twelfth"});
        analogies.add(new String[]{"Apple : Fruit :: Carrot : ?", "Vegetable"});
    }

    @Override
    public void playGame() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== " + gameName + " ===");
        System.out.println("Solve analogy-based questions!\n");

        correctAnswers = 0;

        for (int i = 0; i < analogies.size(); i++) {
            String[] q = analogies.get(i);
            System.out.print("Q" + (i + 1) + ": " + q[0] + "\nYour answer: ");
            String userAnswer = scanner.nextLine().trim();

            if (userAnswer.equalsIgnoreCase(q[1])) {
                correctAnswers++;
                System.out.println("Correct!\n");
            } else {
                System.out.println("Wrong! Answer was: " + q[1] + "\n");
            }
        }

        score = calculateScore();
        isCompleted = true;
        System.out.println("You got " + correctAnswers + "/" + analogies.size() + " correct.");
        System.out.println("Your score: " + score);
    }

    public ArrayList<String[]> getAnalogies() { return analogies; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    @Override
    public int calculateScore() {
        return (correctAnswers * 100) / analogies.size();
    }
}
