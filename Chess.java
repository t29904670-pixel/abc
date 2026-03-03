import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Chess extends JFrame {
    private final int TILE_SIZE = 70;
    private int[][] board = new int[8][8]; // Positive = White, Negative = Black
    private int selectedRow = -1, selectedCol = -1;
    private boolean whiteTurn = true;

    public Chess() {
        initBoard();
        setupUI();
    }

    private void initBoard() {
        // 1:P, 2:N, 3:B, 4:R, 5:Q, 6:K
        int[] side = {4, 2, 3, 5, 6, 3, 2, 4};
        for (int i = 0; i < 8; i++) {
            board[0][i] = -side[i];
            board[1][i] = -1;
            board[6][i] = 1;
            board[7][i] = side[i];
        }
    }

    private void setupUI() {
        BoardPanel panel = new BoardPanel();
        add(panel);
        setTitle("Java Chess: You vs AI");
        setSize(8 * TILE_SIZE, 8 * TILE_SIZE + 40);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setVisible(true);
    }

    // --- GAME LOGIC ---

    private boolean isLegal(int fr, int fc, int tr, int tc, int[][] b) {
        int piece = Math.abs(b[fr][fc]);
        int target = b[tr][tc];
        boolean isWhite = b[fr][fc] > 0;

        // Cannot take own piece
        if (isWhite && target > 0) return false;
        if (!isWhite && target < 0) return false;

        int dr = Math.abs(tr - fr);
        int dc = Math.abs(tc - fc);

        switch (piece) {
            case 1: // Pawn
                int dir = isWhite ? -1 : 1;
                if (fc == tc && b[tr][tc] == 0) {
                    if (tr - fr == dir) return true;
                    if (tr - fr == 2 * dir && (fr == 1 || fr == 6) && b[fr + dir][fc] == 0) return true;
                }
                return Math.abs(fc - tc) == 1 && tr - fr == dir && b[tr][tc] != 0;
            case 2: // Knight
                return (dr == 2 && dc == 1) || (dr == 1 && dc == 2);
            case 3: // Bishop
                return dr == dc && isPathClear(fr, fc, tr, tc, b);
            case 4: // Rook
                return (fr == tr || fc == tc) && isPathClear(fr, fc, tr, tc, b);
            case 5: // Queen
                return (dr == dc || fr == tr || fc == tc) && isPathClear(fr, fc, tr, tc, b);
            case 6: // King
                return dr <= 1 && dc <= 1;
            default: return false;
        }
    }

    private boolean isPathClear(int fr, int fc, int tr, int tc, int[][] b) {
        int rStep = Integer.compare(tr, fr);
        int cStep = Integer.compare(tc, fc);
        int r = fr + rStep, c = fc + cStep;
        while (r != tr || c != tc) {
            if (b[r][c] != 0) return false;
            r += rStep; c += cStep;
        }
        return true;
    }

    // --- AI ENGINE (MINIMAX) ---

    private void aiMove() {
        Move bestMove = getBestMove(3); // Depth 3
        if (bestMove != null) {
            board[bestMove.tr][bestMove.tc] = board[bestMove.fr][bestMove.fc];
            board[bestMove.fr][bestMove.fc] = 0;
            whiteTurn = true;
            repaint();
        }
    }

    private Move getBestMove(int depth) {
        double bestVal = 10000;
        Move bestMove = null;
        for (Move m : getAllMoves(false)) {
            int temp = board[m.tr][m.tc];
            board[m.tr][m.tc] = board[m.fr][m.fc];
            board[m.fr][m.fc] = 0;
            double val = minimax(depth - 1, -10000, 10000, true);
            board[m.fr][m.fc] = board[m.tr][m.tc];
            board[m.tr][m.tc] = temp;
            if (val <= bestVal) { bestVal = val; bestMove = m; }
        }
        return bestMove;
    }

    private double minimax(int depth, double alpha, double beta, boolean max) {
        if (depth == 0) return evaluate();
        double res = max ? -10000 : 10000;
        for (Move m : getAllMoves(max)) {
            int temp = board[m.tr][m.tc];
            board[m.tr][m.tc] = board[m.fr][m.fc];
            board[m.fr][m.fc] = 0;
            double val = minimax(depth - 1, alpha, beta, !max);
            board[m.fr][m.fc] = board[m.tr][m.tc];
            board[m.tr][m.tc] = temp;
            if (max) { res = Math.max(res, val); alpha = Math.max(alpha, res); }
            else { res = Math.min(res, val); beta = Math.min(beta, res); }
            if (beta <= alpha) break;
        }
        return res;
    }

    private double evaluate() {
        double score = 0;
        int[] vals = {0, 10, 30, 30, 50, 90, 900};
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int p = board[r][c];
                if (p > 0) score += vals[p];
                else if (p < 0) score -= vals[-p];
            }
        }
        return score;
    }

    private List<Move> getAllMoves(boolean white) {
        List<Move> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if ((white && board[r][c] > 0) || (!white && board[r][c] < 0)) {
                    for (int tr = 0; tr < 8; tr++) {
                        for (int tc = 0; tc < 8; tc++) {
                            if (isLegal(r, c, tr, tc, board)) moves.add(new Move(r, c, tr, tc));
                        }
                    }
                }
            }
        }
        return moves;
    }

    // --- GUI INNER CLASS ---

    class BoardPanel extends JPanel {
        public BoardPanel() {
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    if (!whiteTurn) return;
                    int r = e.getY() / TILE_SIZE, c = e.getX() / TILE_SIZE;
                    if (selectedRow == -1) {
                        if (board[r][c] > 0) { selectedRow = r; selectedCol = c; }
                    } else {
                        if (isLegal(selectedRow, selectedCol, r, c, board)) {
                            board[r][c] = board[selectedRow][selectedCol];
                            board[selectedRow][selectedCol] = 0;
                            whiteTurn = false;
                            new Thread(() -> aiMove()).start();
                        }
                        selectedRow = -1;
                    }
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            String[] icons = {"", "♙", "♘", "♗", "♖", "♕", "♔"};
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    g.setColor((r + c) % 2 == 0 ? new Color(240, 217, 181) : new Color(181, 136, 99));
                    g.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    if (r == selectedRow && c == selectedCol) {
                        g.setColor(new Color(255, 255, 0, 100));
                        g.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    }
                    if (board[r][c] != 0) {
                        g.setColor(board[r][c] > 0 ? Color.WHITE : Color.BLACK);
                        g.setFont(new Font("Serif", Font.PLAIN, 50));
                        g.drawString(icons[Math.abs(board[r][c])], c * TILE_SIZE + 10, r * TILE_SIZE + 55);
                    }
                }
            }
        }
    }

    static class Move {
        int fr, fc, tr, tc;
        Move(int fr, int fc, int tr, int tc) { this.fr = fr; this.fc = fc; this.tr = tr; this.tc = tc; }
    }

    public static void main(String[] args) {
        new Chess();
    }
}	
