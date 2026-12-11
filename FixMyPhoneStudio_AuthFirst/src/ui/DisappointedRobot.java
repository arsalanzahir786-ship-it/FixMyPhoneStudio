package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class DisappointedRobot extends JPanel {
    private int tick;
    private final Timer timer = new Timer(40, e -> {
        tick++;
        repaint();
        if (tick >= 110) ((Timer)e.getSource()).stop();
    });

    public DisappointedRobot() {
        setPreferredSize(new Dimension(360, 245));
        setBackground(new Color(245, 248, 252));
    }

    public static void showError(JFrame owner) {
        JDialog dialog = new JDialog(owner, "Robot is disappointed", true);
        DisappointedRobot robot = new DisappointedRobot();
        JButton retry = Theme.button("Okay, I'll try again");
        retry.addActionListener(e -> dialog.dispose());
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(robot, BorderLayout.CENTER);
        content.add(retry, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.getRootPane().setDefaultButton(retry);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        robot.timer.start();
        try { dialog.setVisible(true); }
        finally { robot.timer.stop(); }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(getWidth() / 2 - 180, 0);
        int slump = Math.min(12, tick / 3);
        int shake = tick < 45 ? (int)(Math.sin(tick * 0.65) * 9) : 0;
        g.setColor(new Color(218, 225, 235));
        g.fillOval(116, 174, 128, 12);
        g.setColor(new Color(75, 95, 120));
        g.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(145, 127, 124, 155 + slump);
        g.drawLine(215, 127, 236, 155 + slump);
        g.drawLine(160, 155, 153, 174);
        g.drawLine(200, 155, 207, 174);
        g.setColor(new Color(110, 150, 185));
        g.fillRoundRect(140, 112 + slump / 2, 80, 51, 20, 20);
        g.setColor(new Color(235, 242, 250));
        g.fillRoundRect(160, 133 + slump / 2, 40, 12, 8, 8);
        g.translate(shake, slump);
        g.setColor(new Color(75, 95, 120));
        g.setStroke(new BasicStroke(4));
        g.drawLine(180, 35, 180, 20);
        g.setColor(new Color(235, 100, 100));
        g.fillOval(173, 10, 14, 14);
        g.setColor(new Color(110, 150, 185));
        g.fillRoundRect(112, 34, 136, 83, 26, 26);
        g.setColor(new Color(32, 46, 65));
        g.fillRoundRect(122, 45, 116, 61, 18, 18);
        g.setColor(new Color(133, 222, 245));
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(140, 64, 158, 72);
        g.drawLine(202, 72, 220, 64);
        g.fillOval(146, 76, 10, tick % 30 > 26 ? 2 : 9);
        g.fillOval(204, 76, 10, tick % 30 > 26 ? 2 : 9);
        g.drawArc(169, 88, 22, 13, 0, 180);
        g.translate(-shake, -slump);
        g.setColor(new Color(32, 46, 65));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        String message = tick < 45 ? "Seriously? Wrong login?" : "My circuits are disappointed.";
        g.drawString(message, (360 - g.getFontMetrics().stringWidth(message)) / 2, 210);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        String hint = "Incorrect username or password. Try again!";
        g.drawString(hint, (360 - g.getFontMetrics().stringWidth(hint)) / 2, 232);
        g.dispose();
    }
}
