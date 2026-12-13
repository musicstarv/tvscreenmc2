package me.tvscreen.mod;

import com.sun.jna.Pointer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Окно выбора игры для трансляции. */
final class Picker {
    private static final Preferences PREFS = Preferences.userRoot().node("tvstream");
    private static final String[] QUALITY = {
        "512x384, 10 к/с (слабый ПК)", "640x480, 15 к/с", "854x480, 20 к/с", "1280x720, 30 к/с"
    };
    private static final int[][] Q = {{512, 384, 10}, {640, 480, 15}, {854, 480, 20}, {1280, 720, 30}};

    private static JFrame frame;
    private static DefaultListModel<Win.WindowInfo> model;
    private static JList<Win.WindowInfo> list;
    private static JComboBox<String> quality;
    private static JButton startBtn;
    private static JLabel status;

    private Picker() {}

    static void open() {
        SwingUtilities.invokeLater(Picker::show);
    }

    static void closeWindow() {
        SwingUtilities.invokeLater(() -> {
            if (frame != null) {
                frame.setVisible(false);
            }
        });
    }

    private static void show() {
        if (!Win.supported()) {
            JOptionPane.showMessageDialog(null, "TvStream работает только в Windows.");
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        if (frame == null) {
            build();
        }
        refresh();
        frame.setVisible(true);
        frame.setState(JFrame.NORMAL);
        frame.toFront();
    }

    private static void build() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        frame = new JFrame("TvStream - трансляция в Minecraft");
        frame.setAlwaysOnTop(true);
        frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

        model = new DefaultListModel<>();
        list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createTitledBorder("Выбери окно с игрой"));

        JButton refreshBtn = new JButton("Обновить список");
        refreshBtn.addActionListener(e -> refresh());

        quality = new JComboBox<>(QUALITY);
        quality.setSelectedIndex(Math.min(PREFS.getInt("quality", 1), Q.length - 1));

        startBtn = new JButton("Транслировать");
        startBtn.addActionListener(e -> toggle());
        status = new JLabel("Выбери окно и нажми «Транслировать»");

        JPanel bottom = new JPanel(new GridLayout(0, 1, 4, 4));
        bottom.add(refreshBtn);
        bottom.add(quality);
        bottom.add(startBtn);
        bottom.add(status);

        frame.setLayout(new BorderLayout(8, 8));
        frame.add((Component) scroll, BorderLayout.CENTER);
        frame.add((Component) bottom, BorderLayout.SOUTH);
        ((JPanel) frame.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.setSize(520, 460);
        frame.setLocationRelativeTo(null);
    }

    private static void refresh() {
        model.clear();
        for (Win.WindowInfo w : Win.windows()) {
            if (!w.title().startsWith("TvStream")) {
                model.addElement(w);
            }
        }
    }

    private static void setStatus(String s) {
        SwingUtilities.invokeLater(() -> status.setText(s));
    }

    private static void toggle() {
        Streamer st = TvStreamMod.STREAMER;
        if (st.isRunning()) {
            st.stop();
            return;
        }
        Win.WindowInfo sel = list.getSelectedValue();
        if (sel == null) {
            setStatus("Сначала выбери окно в списке");
            return;
        }
        int qi = quality.getSelectedIndex();
        PREFS.putInt("quality", qi);
        Pointer hwnd = sel.hwnd();
        startBtn.setText("Остановить");
        st.start(hwnd, Q[qi][0], Q[qi][1], Q[qi][2], Display::submit, Picker::setStatus, () -> {
            Display.clear();
            SwingUtilities.invokeLater(() -> startBtn.setText("Транслировать"));
        });
        frame.setState(JFrame.ICONIFIED); // свернуть, чтобы вернуться в Minecraft
    }
}
