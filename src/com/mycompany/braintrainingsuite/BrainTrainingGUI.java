package com.mycompany.braintrainingsuite;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 * Swing GUI for the Daily Brain Training Suite.
 * All players, scores and game history are stored in the SQLite database
 * through {@link DatabaseManager}.
 */
public class BrainTrainingGUI extends JFrame {

    private static final Color NAVY = new Color(20, 51, 94);
    private static final Color ORANGE = new Color(230, 126, 34);
    private static final Color LIGHT = new Color(238, 244, 252);
    private static final Color GREEN = new Color(22, 128, 57);

    private final DatabaseManager database = new DatabaseManager();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // Home screen controls
    private final JTextField nameField = new JTextField(18);
    private final JTextField ageField = new JTextField(6);
    private final JComboBox<Player> playerCombo = new JComboBox<>();
    private final JLabel statusLabel = new JLabel("Database connected: brain_training.db");

    // Generic quiz screen (Math / Logic / Analogy)
    private final JLabel quizTitle = new JLabel("", SwingConstants.CENTER);
    private final JLabel quizQuestion = new JLabel("", SwingConstants.CENTER);
    private final JLabel quizProgress = new JLabel("", SwingConstants.CENTER);
    private final JTextField quizAnswer = new JTextField(20);
    private List<String[]> quizQuestions = new ArrayList<>();
    private int quizIndex;
    private int quizCorrect;
    private String quizGameName = "";

    // Memory game screen
    private final JButton[][] memoryButtons = new JButton[3][3];
    private final JLabel memoryStatus = new JLabel("", SwingConstants.CENTER);
    private final JButton memorySubmit = new JButton("Submit Pattern");
    private MemoryGame memoryGame;
    private boolean memoryInputEnabled;

    // Statistics screen
    private final DefaultTableModel statsModel = new DefaultTableModel(
            new String[]{"Game", "Times Played", "Highest Score", "Average Score"}, 0);
    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[]{"Game", "Score", "Date & Time"}, 0);
    private final JLabel recommendationLabel = new JLabel("", SwingConstants.CENTER);

    public BrainTrainingGUI() {
        super("Daily Brain Training Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 640);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);

        cards.add(buildHomePanel(), "HOME");
        cards.add(buildQuizPanel(), "QUIZ");
        cards.add(buildMemoryPanel(), "MEMORY");
        cards.add(buildStatsPanel(), "STATS");
        add(cards, BorderLayout.CENTER);

        refreshPlayers();
    }

    // ------------------------------------------------------------------ HOME
    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("DAILY BRAIN TRAINING SUITE", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(NAVY);
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 1, 10, 10));
        center.setBackground(Color.WHITE);

        JPanel register = new JPanel();
        register.setBackground(LIGHT);
        register.setBorder(BorderFactory.createTitledBorder("1. Register New Player (saved in database)"));
        register.add(new JLabel("Name:"));
        register.add(nameField);
        register.add(new JLabel("Age:"));
        register.add(ageField);
        JButton registerButton = styledButton("Register Player", GREEN);
        registerButton.addActionListener(e -> registerPlayer());
        register.add(registerButton);
        center.add(register);

        JPanel select = new JPanel();
        select.setBackground(LIGHT);
        select.setBorder(BorderFactory.createTitledBorder("2. Select Player"));
        playerCombo.setPreferredSize(new Dimension(360, 32));
        select.add(playerCombo);
        JButton refreshButton = styledButton("Refresh", NAVY);
        refreshButton.addActionListener(e -> refreshPlayers());
        select.add(refreshButton);
        center.add(select);

        JPanel games = new JPanel(new GridLayout(2, 2, 12, 12));
        games.setBackground(Color.WHITE);
        games.setBorder(BorderFactory.createTitledBorder("3. Play a Game"));
        JButton memoryBtn = styledButton("Memory Matrix Game", NAVY);
        memoryBtn.addActionListener(e -> startMemoryGame());
        JButton mathBtn = styledButton("Mental Math Game", NAVY);
        mathBtn.addActionListener(e -> startMathGame());
        JButton logicBtn = styledButton("Number Sequence Game", NAVY);
        logicBtn.addActionListener(e -> startLogicGame());
        JButton analogyBtn = styledButton("Word Analogies Game", NAVY);
        analogyBtn.addActionListener(e -> startAnalogyGame());
        games.add(memoryBtn);
        games.add(mathBtn);
        games.add(logicBtn);
        games.add(analogyBtn);
        center.add(games);

        JPanel reports = new JPanel();
        reports.setBackground(LIGHT);
        reports.setBorder(BorderFactory.createTitledBorder("4. Reports (loaded from database)"));
        JButton statsBtn = styledButton("My Statistics & Skill Analysis", ORANGE);
        statsBtn.addActionListener(e -> showStats());
        JButton allBtn = styledButton("Show All Players", ORANGE);
        allBtn.addActionListener(e -> showAllPlayers());
        reports.add(statsBtn);
        reports.add(allBtn);
        center.add(reports);

        panel.add(center, BorderLayout.CENTER);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setForeground(GREEN);
        panel.add(statusLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JButton styledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(230, 42));
        return button;
    }

    private void refreshPlayers() {
        Player selected = (Player) playerCombo.getSelectedItem();
        playerCombo.removeAllItems();
        for (Player player : database.getAllPlayers()) {
            playerCombo.addItem(player);
        }
        if (selected != null) {
            for (int i = 0; i < playerCombo.getItemCount(); i++) {
                if (playerCombo.getItemAt(i).getId() == selected.getId()) {
                    playerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        statusLabel.setText("Database connected: brain_training.db  |  Registered players: " + playerCombo.getItemCount());
    }

    private Player selectedPlayer() {
        Player player = (Player) playerCombo.getSelectedItem();
        if (player == null) {
            JOptionPane.showMessageDialog(this, "Pehle ek player register/select karein.", "No Player", JOptionPane.WARNING_MESSAGE);
        }
        return player;
    }

    private void registerPlayer() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Player ka name likhein.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            if (age <= 0 || age > 120) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age sahi number mein likhein (1-120).", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Player player = database.addPlayer(name, age);
        nameField.setText("");
        ageField.setText("");
        refreshPlayers();
        for (int i = 0; i < playerCombo.getItemCount(); i++) {
            if (playerCombo.getItemAt(i).getId() == player.getId()) playerCombo.setSelectedIndex(i);
        }
        JOptionPane.showMessageDialog(this, "Player database mein save ho gaya!\n" + player, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------ QUIZ
    private JPanel buildQuizPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        panel.setBackground(Color.WHITE);
        quizTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        quizTitle.setForeground(NAVY);
        panel.add(quizTitle, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 1, 14, 14));
        center.setBackground(Color.WHITE);
        quizProgress.setFont(new Font("SansSerif", Font.BOLD, 15));
        quizProgress.setForeground(ORANGE);
        quizQuestion.setFont(new Font("SansSerif", Font.BOLD, 24));
        quizAnswer.setFont(new Font("SansSerif", Font.PLAIN, 20));
        quizAnswer.setHorizontalAlignment(JTextField.CENTER);
        center.add(quizProgress);
        center.add(quizQuestion);
        center.add(quizAnswer);
        JButton submit = styledButton("Submit Answer", GREEN);
        submit.addActionListener(e -> submitQuizAnswer());
        quizAnswer.addActionListener(e -> submitQuizAnswer());
        JPanel submitPanel = new JPanel();
        submitPanel.setBackground(Color.WHITE);
        submitPanel.add(submit);
        center.add(submitPanel);
        panel.add(center, BorderLayout.CENTER);

        JButton back = styledButton("Back to Home", NAVY);
        back.addActionListener(e -> cardLayout.show(cards, "HOME"));
        panel.add(back, BorderLayout.SOUTH);
        return panel;
    }

    private void startQuiz(String gameName, List<String[]> questions, String instruction) {
        if (selectedPlayer() == null) return;
        quizGameName = gameName;
        quizQuestions = questions;
        quizIndex = 0;
        quizCorrect = 0;
        quizTitle.setText(gameName);
        JOptionPane.showMessageDialog(this, instruction, gameName, JOptionPane.INFORMATION_MESSAGE);
        showQuizQuestion();
        cardLayout.show(cards, "QUIZ");
        quizAnswer.requestFocusInWindow();
    }

    private void showQuizQuestion() {
        quizProgress.setText("Question " + (quizIndex + 1) + " of " + quizQuestions.size()
                + "   |   Correct: " + quizCorrect);
        quizQuestion.setText(quizQuestions.get(quizIndex)[0]);
        quizAnswer.setText("");
    }

    private void submitQuizAnswer() {
        if (quizIndex >= quizQuestions.size()) return;
        String userAnswer = quizAnswer.getText().trim();
        String correctAnswer = quizQuestions.get(quizIndex)[1];
        if (userAnswer.equalsIgnoreCase(correctAnswer)) {
            quizCorrect++;
            JOptionPane.showMessageDialog(this, "Correct!", "Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Wrong! Correct answer: " + correctAnswer, "Result", JOptionPane.WARNING_MESSAGE);
        }
        quizIndex++;
        if (quizIndex < quizQuestions.size()) {
            showQuizQuestion();
        } else {
            int score = (quizCorrect * 100) / quizQuestions.size();
            finishGame(quizGameName, score, "You got " + quizCorrect + "/" + quizQuestions.size() + " correct.");
        }
    }

    private void startMathGame() {
        MathGame game = new MathGame();
        Random rand = new Random();
        List<String[]> questions = new ArrayList<>();
        for (int i = 0; i < game.getNumQuestions(); i++) {
            int a = rand.nextInt(20) + 1;
            int b = rand.nextInt(20) + 1;
            int operation = rand.nextInt(4);
            int answer;
            String symbol;
            switch (operation) {
                case 0: answer = a + b; symbol = "+"; break;
                case 1: answer = a - b; symbol = "-"; break;
                case 2: answer = a * b; symbol = "*"; break;
                default: a = a * b; answer = a / b; symbol = "/"; break;
            }
            questions.add(new String[]{a + " " + symbol + " " + b + " = ?", String.valueOf(answer)});
        }
        startQuiz(game.getGameName(), questions, "Solve " + game.getNumQuestions() + " arithmetic problems.");
    }

    private void startLogicGame() {
        LogicGame game = new LogicGame();
        List<String[]> questions = new ArrayList<>();
        for (String[] q : game.getQuestions()) {
            questions.add(new String[]{q[0] + ", ?", q[1]});
        }
        startQuiz(game.getGameName(), questions, "Pattern pehchano aur next number likho.");
    }

    private void startAnalogyGame() {
        AnalogyGame game = new AnalogyGame();
        startQuiz(game.getGameName(), new ArrayList<>(game.getAnalogies()), "Analogy complete karo. Ek word mein jawab do.");
    }

    // ---------------------------------------------------------------- MEMORY
    private JPanel buildMemoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);
        JLabel title = new JLabel("Memory Matrix Game", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(NAVY);
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 10, 10));
        grid.setBackground(Color.WHITE);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(120, 95));
                button.setBackground(Color.WHITE);
                button.setFocusPainted(false);
                final int row = i, col = j;
                button.addActionListener(e -> {
                    if (!memoryInputEnabled) return;
                    boolean selected = button.getBackground().equals(ORANGE);
                    button.setBackground(selected ? Color.WHITE : ORANGE);
                    button.setText(selected ? "" : "X");
                });
                memoryButtons[i][j] = button;
                grid.add(button);
            }
        }
        panel.add(grid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(0, 1, 8, 8));
        bottom.setBackground(Color.WHITE);
        memoryStatus.setFont(new Font("SansSerif", Font.BOLD, 15));
        memoryStatus.setForeground(ORANGE);
        bottom.add(memoryStatus);
        JPanel buttons = new JPanel();
        buttons.setBackground(Color.WHITE);
        memorySubmit.setFont(new Font("SansSerif", Font.BOLD, 14));
        memorySubmit.setBackground(GREEN);
        memorySubmit.setForeground(Color.WHITE);
        memorySubmit.addActionListener(e -> submitMemoryPattern());
        JButton back = styledButton("Back to Home", NAVY);
        back.addActionListener(e -> cardLayout.show(cards, "HOME"));
        buttons.add(memorySubmit);
        buttons.add(back);
        bottom.add(buttons);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void startMemoryGame() {
        if (selectedPlayer() == null) return;
        memoryGame = new MemoryGame();
        memoryGame.generateNewPattern();
        memoryInputEnabled = false;
        memorySubmit.setEnabled(false);
        boolean[][] pattern = memoryGame.getPattern();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                memoryButtons[i][j].setBackground(pattern[i][j] ? NAVY : Color.WHITE);
                memoryButtons[i][j].setText(pattern[i][j] ? "X" : "");
                memoryButtons[i][j].setForeground(Color.WHITE);
            }
        }
        memoryStatus.setText("Pattern yaad karo... 3 seconds mein chhup jayega!");
        cardLayout.show(cards, "MEMORY");
        Timer timer = new Timer(3000, e -> {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    memoryButtons[i][j].setBackground(Color.WHITE);
                    memoryButtons[i][j].setText("");
                }
            }
            memoryInputEnabled = true;
            memorySubmit.setEnabled(true);
            memoryStatus.setText("Ab wahi pattern click karke banao, phir Submit karo.");
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void submitMemoryPattern() {
        boolean[][] userPattern = new boolean[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                userPattern[i][j] = memoryButtons[i][j].getBackground().equals(ORANGE);
            }
        }
        memoryGame.setUserPattern(userPattern);
        int score = memoryGame.calculateScore();
        memoryGame.setScore(score);
        memoryGame.setCompleted(true);
        finishGame(memoryGame.getGameName(), score, "Pattern match score calculate ho gaya.");
    }

    // ----------------------------------------------------------------- STATS
    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setBackground(Color.WHITE);
        JLabel title = new JLabel("Player Statistics & Skill Analysis", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(NAVY);
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 12, 12));
        center.setBackground(Color.WHITE);
        JTable statsTable = new JTable(statsModel);
        statsTable.setRowHeight(26);
        JScrollPane statsScroll = new JScrollPane(statsTable);
        statsScroll.setBorder(BorderFactory.createTitledBorder("Game-wise Statistics (from database)"));
        center.add(statsScroll);
        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(24);
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Game History (from database)"));
        center.add(historyScroll);
        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(0, 1, 8, 8));
        bottom.setBackground(Color.WHITE);
        recommendationLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        recommendationLabel.setForeground(GREEN);
        bottom.add(recommendationLabel);
        JButton back = styledButton("Back to Home", NAVY);
        back.addActionListener(e -> cardLayout.show(cards, "HOME"));
        JPanel backPanel = new JPanel();
        backPanel.setBackground(Color.WHITE);
        backPanel.add(back);
        bottom.add(backPanel);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void showStats() {
        Player player = selectedPlayer();
        if (player == null) return;
        statsModel.setRowCount(0);
        String weakestGame = "";
        double lowestAverage = Double.MAX_VALUE;
        boolean playedAny = false;
        for (GameStats stats : database.getPlayerGameStats(player.getId())) {
            statsModel.addRow(new Object[]{
                    stats.getGameName(),
                    stats.getScores().size(),
                    stats.getHighestScore(),
                    String.format("%.1f%%", stats.getAverageScore())});
            if (!stats.getScores().isEmpty()) {
                playedAny = true;
                if (stats.getAverageScore() < lowestAverage) {
                    lowestAverage = stats.getAverageScore();
                    weakestGame = stats.getGameName();
                }
            }
        }
        historyModel.setRowCount(0);
        for (DatabaseManager.SessionRecord record : database.getPlayerHistory(player.getId())) {
            historyModel.addRow(new Object[]{record.gameName(), record.score(), record.playedAt()});
        }
        if (!playedAny) {
            recommendationLabel.setText(player.getName() + " ne abhi koi game nahi khela. Pehle ek game khelein!");
        } else if (lowestAverage < 70) {
            recommendationLabel.setText("Recommendation: " + weakestGame + " zyada practice karein (average "
                    + String.format("%.1f", lowestAverage) + "%).");
        } else {
            recommendationLabel.setText("Great job " + player.getName() + "! Saari skills achhi hain. Practice jaari rakhein!");
        }
        cardLayout.show(cards, "STATS");
    }

    private void showAllPlayers() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Age", "Total Score", "Games Played", "Average"}, 0);
        for (Player player : database.getAllPlayers()) {
            model.addRow(new Object[]{player.getId(), player.getName(), player.getAge(),
                    player.getTotalScore(), player.getGamesPlayed(),
                    String.format("%.1f", player.getAverageScore())});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(680, 320));
        JOptionPane.showMessageDialog(this, scroll, "All Registered Players (Database)", JOptionPane.INFORMATION_MESSAGE);
    }

    // -------------------------------------------------------------- FINISH
    private void finishGame(String gameName, int score, String detail) {
        Player player = selectedPlayer();
        if (player == null) return;
        database.saveGameSession(player, gameName, score);
        refreshPlayers();
        JOptionPane.showMessageDialog(this,
                detail + "\nGame: " + gameName + "\nScore: " + score
                        + "\nScore database mein save ho gaya hai.",
                "Game Completed", JOptionPane.INFORMATION_MESSAGE);
        cardLayout.show(cards, "HOME");
    }
}
