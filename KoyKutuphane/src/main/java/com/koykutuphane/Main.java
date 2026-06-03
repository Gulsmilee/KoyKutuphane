package com.koykutuphane;

import com.koykutuphane.db.DatabaseManager;
import com.koykutuphane.ui.common.LoginFrame;
import com.koykutuphane.util.UITheme;

import javax.swing.*;

/**
 * Uygulamanın giriş noktası.
 * 1. Global tema uygulanır.
 * 2. Veritabanı başlatılır (koykutuphane.db dosyası yoksa oluşturulur).
 * 3. Giriş ekranı açılır.
 */
public class Main {

    public static void main(String[] args) {

        // Tüm Swing işlemleri EDT üzerinde başlatılmalı
        SwingUtilities.invokeLater(() -> {
            try {
                // 1. Tema
                UITheme.apply();

                // 2. Veritabanı — singleton ilk çağrıda şemayı ve seed veriyi oluşturur
                DatabaseManager.getInstance();

                // 3. Giriş ekranı
                new LoginFrame();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Uygulama başlatılamadı:\n" + e.getMessage(),
                    "Kritik Hata", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });

        // Uygulama kapanınca veritabanı bağlantısını kapat
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
            DatabaseManager.getInstance().close()
        ));
    }
}
