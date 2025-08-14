package main;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.UIManager;

import view.BacklogView;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        javax.swing.SwingUtilities.invokeLater(() -> new BacklogView().setVisible(true));
    }
}
