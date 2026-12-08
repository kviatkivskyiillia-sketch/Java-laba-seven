import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public final class Simulator implements Runnable {

    private static final String[] PRIORITY_NAMES = {
            "MIN_PRIORITY (1)", "NORM_PRIORITY (5)", "MAX_PRIORITY (10)"
    };
    private static final int[] PRIORITY_VALUES = {
            Thread.MIN_PRIORITY, Thread.NORM_PRIORITY, Thread.MAX_PRIORITY
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Simulator());
    }

    public void run() {
        JFrame frame = new JFrame("Лаб. №7 - Багатопотокова симуляція (варіант 7)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        List<House> houses = new ArrayList<>();         // спільна колекція
        SimulationPanel panel = new SimulationPanel(houses);

        BaseAI capital = new CapitalHouse(houses, panel);
        BaseAI wooden = new WoodenHouseAI(houses, panel);

        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.add(buildRow("Капітальні будинки:", capital));
        controls.add(buildRow("Деревяні будинки:", wooden));

        frame.add(panel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                capital.stopAI();
                wooden.stopAI();
            }
        });

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        capital.start();
        wooden.start();
    }

    private JPanel buildRow(String title, BaseAI ai) {
        JButton pause = new JButton("Пауза");
        JButton resume = new JButton("Продовжити");
        resume.setEnabled(false);

        JComboBox<String> priority = new JComboBox<>(PRIORITY_NAMES);
        priority.setSelectedIndex(1);

        pause.addActionListener(e -> {
            ai.pauseAI();
            pause.setEnabled(false);
            resume.setEnabled(true);
        });
        resume.addActionListener(e -> {
            ai.resumeAI();
            pause.setEnabled(true);
            resume.setEnabled(false);
        });
        priority.addActionListener(e ->
                ai.setPriority(PRIORITY_VALUES[priority.getSelectedIndex()]));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        row.add(new JLabel(title));
        row.add(pause);
        row.add(resume);
        row.add(new JLabel("Пріоритет:"));
        row.add(priority);
        return row;
    }
}