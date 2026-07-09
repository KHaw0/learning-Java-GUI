import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Minesweeper extends JFrame {

    int rows = 16;
    int cols = 16;
    int mines = 40;

    JButton[][] buttons = new JButton[rows][cols];
    int[][] board = new int[rows][cols];
    boolean[][] revealed = new boolean[rows][cols];
    boolean[][] flagged = new boolean[rows][cols];

    JPanel boardPanel;
    JLabel timerLabel;
    JLabel mineLabel;
    JButton restartButton;

    Timer timer;
    int seconds = 0;
    int flagCount = 0;
    boolean gameOver = false;

    static final Font NUMBER_FONT = new Font("Arial", Font.BOLD, 12);
    static final Font EMOJI_FONT  = new Font("Segoe UI Emoji", Font.PLAIN, 12);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Minesweeper::new);
    }

    public Minesweeper() {
        setTitle("Minesweeper");
        setSize(700, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        timerLabel    = new JLabel("Time: 0");
        mineLabel     = new JLabel("Mines: " + mines);
        restartButton = new JButton("Restart");

        topPanel.add(mineLabel);
        topPanel.add(restartButton);
        topPanel.add(timerLabel);
        add(topPanel, BorderLayout.NORTH);

        boardPanel = new JPanel(new GridLayout(rows, cols));
        add(boardPanel, BorderLayout.CENTER);

        restartButton.addActionListener(e -> restartGame());

        timer = new Timer(1000, e -> {
            seconds++;
            timerLabel.setText("Time: " + seconds);
        });

        initGame();
        setVisible(true);
    }

    void initGame() {
        Random rand = new Random();
        int count = 0;
        while (count < mines) {
            int r = rand.nextInt(rows), c = rand.nextInt(cols);
            if (board[r][c] != -1) { board[r][c] = -1; count++; }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (board[r][c] == -1) continue;
                int mc = 0;
                for (int i = -1; i <= 1; i++)
                    for (int j = -1; j <= 1; j++) {
                        int nr = r+i, nc = c+j;
                        if (nr>=0 && nr<rows && nc>=0 && nc<cols && board[nr][nc]==-1) mc++;
                    }
                board[r][c] = mc;
            }
        }
        createButtons();
        timer.start();
    }

    void createButtons() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton btn = new JButton();
                btn.setFont(NUMBER_FONT);
                btn.setOpaque(true);
                btn.setFocusPainted(false);
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setBackground(UIManager.getColor("Button.background"));

                buttons[r][c] = btn;
                int row = r, col = c;

                MouseAdapter listener = new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        if (gameOver) return;
                        if (SwingUtilities.isRightMouseButton(e)) {
                            if (!revealed[row][col]) {
                                flagged[row][col] = !flagged[row][col];
                                flagCount += flagged[row][col] ? 1 : -1;
                                if (flagged[row][col]) {
                                    btn.setFont(EMOJI_FONT);
                                    btn.setText("\uD83D\uDEA9"); // 🚩 unicode escape
                                } else {
                                    btn.setFont(NUMBER_FONT);
                                    btn.setText("");
                                }
                                mineLabel.setText("Mines: " + (mines - flagCount));
                            }
                        } else {
                            if (!flagged[row][col]) revealTile(row, col);
                        }
                    }
                };

                btn.putClientProperty("listener", listener);
                btn.addMouseListener(listener);
                boardPanel.add(btn);
            }
        }
    }

    void revealTile(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return;
        if (revealed[r][c] || flagged[r][c]) return;

        revealed[r][c] = true;
        JButton btn = buttons[r][c];

        MouseListener ml = (MouseListener) btn.getClientProperty("listener");
        if (ml != null) btn.removeMouseListener(ml);

        if (board[r][c] == -1) {
            btn.setBackground(Color.RED);
            btn.setFont(EMOJI_FONT);
            btn.setText("\uD83D\uDCA3"); // 💣 unicode escape
            gameOver();
            return;
        }

        btn.setBackground(new Color(200, 200, 200));
        if (board[r][c] > 0) {
            btn.setFont(NUMBER_FONT);
            btn.setForeground(getNumberColor(board[r][c]));
            btn.setText(String.valueOf(board[r][c]));
        } else {
            btn.setText("");
        }

        if (board[r][c] == 0)
            for (int i = -1; i <= 1; i++)
                for (int j = -1; j <= 1; j++)
                    revealTile(r+i, c+j);

        checkWin();
    }

    Color getNumberColor(int n) {
        switch (n) {
            case 1: return Color.BLUE;
            case 2: return new Color(0, 128, 0);
            case 3: return Color.RED;
            case 4: return new Color(0, 0, 128);
            case 5: return new Color(128, 0, 0);
            case 6: return new Color(0, 139, 139);
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
        }
        return Color.BLACK;
    }

    void gameOver() {
        gameOver = true;
        timer.stop();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                MouseListener ml = (MouseListener) buttons[r][c].getClientProperty("listener");
                if (ml != null) buttons[r][c].removeMouseListener(ml);

                if (board[r][c] == -1) {
                    if (flagged[r][c]) {
                        buttons[r][c].setBackground(new Color(180, 255, 180));
                        buttons[r][c].setFont(EMOJI_FONT);
                        buttons[r][c].setText("\u2705"); // ✅
                    } else {
                        buttons[r][c].setBackground(new Color(255, 180, 180));
                        buttons[r][c].setFont(EMOJI_FONT);
                        buttons[r][c].setText("\uD83D\uDCA3"); // 💣
                    }
                } else if (flagged[r][c]) {
                    buttons[r][c].setBackground(new Color(255, 200, 200));
                    buttons[r][c].setFont(EMOJI_FONT);
                    buttons[r][c].setText("\u274C"); // ❌
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Game Over!");
    }

    void checkWin() {
        int safe = rows * cols - mines, count = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (revealed[r][c]) count++;
        if (count == safe) {
            gameOver = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, "You Win!  Time: " + seconds + "s");
        }
    }

    void restartGame() {
        timer.stop();
        boardPanel.removeAll();
        board    = new int[rows][cols];
        revealed = new boolean[rows][cols];
        flagged  = new boolean[rows][cols];
        buttons  = new JButton[rows][cols];
        seconds  = 0;
        flagCount = 0;
        gameOver = false;
        timerLabel.setText("Time: 0");
        mineLabel.setText("Mines: " + mines);
        initGame();
        boardPanel.revalidate();
        boardPanel.repaint();
    }
}