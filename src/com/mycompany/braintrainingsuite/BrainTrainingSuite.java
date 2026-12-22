/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.braintrainingsuite;
import java.util.ArrayList;
import java.util.Scanner;
/**
 *
 * @author H-P
 */
public class BrainTrainingSuite {

    private ArrayList<Player> players;
    private ArrayList<GameStats> gameStatsList;
    private Scanner scanner;

    public BrainTrainingSuite() {
        players = new ArrayList<>();
        gameStatsList = new ArrayList<>();
        scanner = new Scanner(System.in);
        initializeGameStats();
    }

    private void initializeGameStats() {
        gameStatsList.add(new GameStats("Memory Matrix Game"));
        gameStatsList.add(new GameStats("Mental Math Game"));
        gameStatsList.add(new GameStats("Number Sequence Game"));
        gameStatsList.add(new GameStats("Word Analogies Game"));
    }

    public void start() {
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    registerPlayer();
                    break;
                case 2:
                    selectAndPlayGame();
                    break;
                case 3:
                    viewPlayerStats();
                    break;
                case 4:
                    viewSkillAnalysis();
                    break;
                case 5:
                    displayAllPlayers();
                    break;
                case 6:
                    System.out.println("Thank you for using Daily Brain Training Suite!");
                    System.out.println("Keep training your brain!");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("   DAILY BRAIN TRAINING SUITE");
        System.out.println("========================================");
        System.out.println("1. Register New Player");
        System.out.println("2. Play a Game");
        System.out.println("3. View My Statistics");
        System.out.println("4. Skill Analysis (Recommendations)");
        System.out.println("5. Show All Players");
        System.out.println("6. Exit");
        System.out.println("========================================");
    }

    private void registerPlayer() {
        System.out.println("\n--- Register New Player ---");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter age: ");
        int age = getIntInput("");

        Player newPlayer = new Player(name, age);
        players.add(newPlayer);
        System.out.println("Player registered successfully!");
        newPlayer.displayPlayerInfo();
    }

    private Player selectPlayer() {
        if (players.isEmpty()) {
            System.out.println("No players registered! Please register first.");
            return null;
        }

        System.out.println("\n--- Select Player ---");
        for (int i = 0; i < players.size(); i++) {
            System.out.println((i + 1) + ". " + players.get(i).getName() + " (Age: " + players.get(i).getAge() + ")");
        }

        int choice = getIntInput("Select player: ");
        if (choice >= 1 && choice <= players.size()) {
            return players.get(choice - 1);
        }
        System.out.println("Invalid selection!");
        return null;
    }

    private void selectAndPlayGame() {
        Player currentPlayer = selectPlayer();
        if (currentPlayer == null) return;

        System.out.println("\n--- Select Game ---");
        System.out.println("1. Memory Matrix Game");
        System.out.println("2. Mental Math Game");
        System.out.println("3. Number Sequence Game");
        System.out.println("4. Word Analogies Game");
        System.out.println("5. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        Game selectedGame = null;

        switch (choice) {
            case 1:
                selectedGame = new MemoryGame();
                break;
            case 2:
                selectedGame = new MathGame();
                break;
            case 3:
                selectedGame = new LogicGame();
                break;
            case 4:
                selectedGame = new AnalogyGame();
                break;
            case 5:
                return;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        GameSession session = new GameSession(currentPlayer, selectedGame);
        session.startSession();

        updateGameStats(selectedGame.getGameName(), selectedGame.getScore());
    }

    private void updateGameStats(String gameName, int score) {
        for (GameStats stats : gameStatsList) {
            if (stats.getGameName().equals(gameName)) {
                java.util.Date date = new java.util.Date();
                String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(date);
                stats.addScore(score, dateStr);
                break;
            }
        }
    }

    private void viewPlayerStats() {
        Player player = selectPlayer();
        if (player == null) return;

        System.out.println("\n=== Player Statistics ===");
        player.displayPlayerInfo();

        System.out.println("\n=== Game-wise Statistics ===");
        for (GameStats stats : gameStatsList) {
            stats.displayStats();
            System.out.println();
        }
    }

    private void viewSkillAnalysis() {
        Player player = selectPlayer();
        if (player == null) return;

        System.out.println("\n=== SKILL ANALYSIS for " + player.getName() + " ===");
        System.out.println("Based on your performance:\n");

        // Find weakest skill based on average scores
        String weakestSkill = "";
        double lowestAvg = 100;

        for (GameStats stats : gameStatsList) {
            double avg = stats.getAverageScore();
            String skill = "";

            if (stats.getGameName().equals("Memory Matrix Game")) {
                skill = "MEMORY";
            } else if (stats.getGameName().equals("Mental Math Game")) {
                skill = "MATH";
            } else if (stats.getGameName().equals("Number Sequence Game")) {
                skill = "LOGIC";
            } else if (stats.getGameName().equals("Word Analogies Game")) {
                skill = "LANGUAGE";
            }

            System.out.println(skill + ": Average Score = " + avg + "%");

            if (avg < lowestAvg) {
                lowestAvg = avg;
                weakestSkill = skill;
            }
        }

        System.out.println("\n========================================");
        System.out.println("RECOMMENDATION:");
        if (lowestAvg < 70) {
            System.out.println("Your weakest skill is " + weakestSkill + " (" + lowestAvg + "%).");
            System.out.println("We recommend practicing the " + getRecommendedGame(weakestSkill) + " more often!");
        } else {
            System.out.println("Great job! You're doing well in all skills.");
            System.out.println("Keep playing to maintain your cognitive abilities!");
        }
        System.out.println("========================================");
    }

    private String getRecommendedGame(String skill) {
        switch (skill) {
            case "MEMORY": return "Memory Matrix Game";
            case "MATH": return "Mental Math Game";
            case "LOGIC": return "Number Sequence Game";
            case "LANGUAGE": return "Word Analogies Game";
            default: return "any game";
        }
    }

    private void displayAllPlayers() {
        if (players.isEmpty()) {
            System.out.println("No players registered!");
            return;
        }

        System.out.println("\n=== All Registered Players ===");
        for (Player p : players) {
            p.displayPlayerInfo();
            System.out.println("------------------------");
        }
    }

    private int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input! Please enter a number: ");
            scanner.next();
        }
        int num = scanner.nextInt();
        scanner.nextLine(); // Clear buffer
        return num;
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            BrainTrainingSuite program = new BrainTrainingSuite();
            program.start();
        } else {
            javax.swing.SwingUtilities.invokeLater(() -> new BrainTrainingGUI().setVisible(true));
        }
    }
}