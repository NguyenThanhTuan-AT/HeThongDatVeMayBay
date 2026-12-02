package util;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;

/** Centralized font and Swing defaults; no external font installation required. */
public final class UITheme {
    private UITheme() {}
    private static final String SAMPLE = "Tiếng Việt: Đặng Thị Hương – chuyến bay, số ghế, Ắ ằ ễ ộ ữ ỵ";
    private static final String FAMILY = chooseFamily();
    private static boolean dark;
    private static String chooseFamily() {
        var installed = java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : new String[]{"Segoe UI", "Inter", "Roboto", "Noto Sans", Font.SANS_SERIF}) {
            if ((name.equals(Font.SANS_SERIF) || installed.contains(name)) && new Font(name, Font.PLAIN, 13).canDisplayUpTo(SAMPLE) == -1) return name;
        }
        return Font.DIALOG;
    }
    public static Font title() { return new Font(FAMILY, Font.BOLD, 18); }
    public static Font section() { return new Font(FAMILY, Font.BOLD, 15); }
    public static Font body() { return new Font(FAMILY, Font.PLAIN, 13); }
    public static Font caption() { return new Font(FAMILY, Font.PLAIN, 12); }
    public static void install(boolean useDark) {
        dark = useDark;
        if (dark) FlatDarkLaf.setup(); else FlatLightLaf.setup();
        UIManager.put("defaultFont", new FontUIResource(body()));
        for (Object key : UIManager.getLookAndFeelDefaults().keySet()) {
            if (key.toString().endsWith(".font") && UIManager.get(key) instanceof Font) UIManager.put(key, new FontUIResource(body()));
        }
        UIManager.put("Component.arc", 12); UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10); UIManager.put("Table.rowHeight", 32);
        UIManager.put("ScrollBar.width", 12); UIManager.put("Table.showHorizontalLines", true);
    }
    public static boolean isDark() { return dark; }
    public static void addThemeMenu(JFrame frame) {
        JMenuBar bar = new JMenuBar(); JMenu menu = new JMenu("Giao diện");
        JCheckBoxMenuItem item = new JCheckBoxMenuItem("Chế độ tối", dark);
        item.addActionListener(e -> { install(item.isSelected()); for (Window w : Window.getWindows()) if (w.isDisplayable()) SwingUtilities.updateComponentTreeUI(w); });
        menu.add(item); bar.add(menu); frame.setJMenuBar(bar);
    }
    public static void sizeWindow(JFrame frame, int width, int height) {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(width,screen.width), Math.min(height,screen.height));
    }
}
