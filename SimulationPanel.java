import javax.swing.JPanel;
import java.awt.*;
import java.util.List;

class SimulationPanel extends JPanel {

    private final List<House> houses;

    SimulationPanel(List<House> houses) {
        this.houses = houses;
        setPreferredSize(new Dimension(Config.W, Config.H));
        setBackground(Color.WHITE);
    }

    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(220, 235, 255));
        g.fillRect(0, 0, Config.W / 2, Config.H / 2);
        g.setColor(new Color(255, 236, 210));
        g.fillRect(Config.W / 2, Config.H / 2, Config.W / 2, Config.H / 2);
        g.setColor(Color.GRAY);
        g.drawRect(0, 0, Config.W / 2, Config.H / 2);
        g.drawRect(Config.W / 2, Config.H / 2, Config.W / 2, Config.H / 2);
        g.drawString("Зона капітальних будинків", 8, 16);
        g.drawString("Зона деревяних будинків", Config.W / 2 + 8, Config.H / 2 + 16);

        int s = Config.HOUSE_SIZE;
        synchronized (houses) {
            for (House h : houses) {
                int x = (int) Math.round(h.x - s / 2.0);
                int y = (int) Math.round(h.y - s / 2.0);
                if (h.kind == House.Kind.CAPITAL) {
                    g.setColor(new Color(70, 90, 120));
                    g.fillRect(x, y, s, s);
                    g.setColor(Color.WHITE);
                    g.fillRect(x + 4, y + 4, 5, 5);
                    g.fillRect(x + s - 9, y + 4, 5, 5);
                    g.fillRect(x + 4, y + s - 9, 5, 5);
                    g.fillRect(x + s - 9, y + s - 9, 5, 5);
                } else {
                    g.setColor(new Color(150, 100, 50));
                    g.fillRect(x, y + s / 3, s, s - s / 3);
                    g.setColor(new Color(110, 60, 30));
                    g.fillPolygon(new int[]{x - 2, x + s / 2, x + s + 2},
                            new int[]{y + s / 3, y - 2, y + s / 3}, 3);
                }
                g.setColor(h.stop ? Color.RED : Color.DARK_GRAY);
                g.drawRect(x, y, s, s);
            }
        }
    }
}