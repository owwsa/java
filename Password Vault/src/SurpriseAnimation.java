import java.awt.*;
import javax.swing.*;

public class SurpriseAnimation {
    public static void show(String message) {
        JWindow window = new JWindow();
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createLineBorder(Color.RED, 8));
        panel.add(label, BorderLayout.CENTER);
        window.add(panel);
        window.setSize(520, 300);
        window.setLocationRelativeTo(null);
        window.setVisible(true);

        Color[] colors = { Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.MAGENTA, Color.ORANGE };
        final int[] tick = { 0 };
        Timer timer = new Timer(120, null);
        timer.addActionListener(e -> {
            label.setForeground(colors[tick[0] % colors.length]);
            label.setFont(new Font("SansSerif", Font.BOLD, 38 + (tick[0] % 2) * 12));
            tick[0]++;
            if (tick[0] > 40) { timer.stop(); window.dispose(); }
        });
        timer.start();
    }
}
