package main;

import java.awt.EventQueue;
import javax.swing.JOptionPane;
import view.DangNhapFrame;

public class Main {
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            util.UITheme.install(false);
            try { new DangNhapFrame().setVisible(true); }
            catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null, "Không thể mở dữ liệu: " + e.getMessage(), "FlightDesk • Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
