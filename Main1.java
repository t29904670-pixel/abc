import javax.swing.*;
import java.awt.*;

public class Main1 extends JPanel implements Runnable {

    int x = 50, y = 50, dx = 3, dy = 3;

    public Main1() {
        new Thread(this).start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.RED);
        g.fillOval(x, y, 40, 40);
    }

    public void run() {
        while (true) {
            x += dx;
            y += dy;

            if (x < 0 || x > getWidth() - 40) dx *= -1;
            if (y < 0 || y > getHeight() - 40) dy *= -1;

            repaint();
            try { Thread.sleep(10); } catch (Exception e) {}
        }
    }

    public static void main1(String[] args) {
        JFrame f = new JFrame("Bouncing Ball");
        f.add(new Main());
        f.setSize(500, 400);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
