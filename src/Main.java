/*
 * Saya Bentar Bintang Umeir sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

import view.MainFrame;

import javax.swing.*;

/**
 * Titik awal untuk menjalankan aplikasi desktop Beach Eco Warrior pada Swing EDT.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
