package com.koykutuphane.db;

import java.sql.*;
import java.io.File;

/**
 * Veritabanı bağlantısını ve şema oluşturmayı yöneten singleton sınıf.
 * SQLite kullanır - internet gerektirmez, proje klasöründe yerel .db dosyası oluşturur.
 */
public class DatabaseManager {

    private static final String DB_FILE = "koykutuphane.db";
    private static final String DB_URL  = "jdbc:sqlite:" + DB_FILE;
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            // SQLite JDBC sürücüsünü yükle
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initializeSchema();
            seedDefaultData();
        } catch (Exception e) {
            throw new RuntimeException("Veritabanı başlatılamadı: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Bağlantı yenilenemedi", e);
        }
        return connection;
    }

    /** Tüm tabloları oluşturur (yoksa). */
    private void initializeSchema() throws SQLException {
        String[] ddl = {
            // ─── KULLANICILAR ───────────────────────────────────────────────
            """
            CREATE TABLE IF NOT EXISTS kullanicilar (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                kullanici_no TEXT NOT NULL UNIQUE,   -- öğrenci numarası veya öğretmen kodu
                ad          TEXT NOT NULL,
                soyad       TEXT NOT NULL,
                sifre_hash  TEXT NOT NULL,
                rol         TEXT NOT NULL CHECK(rol IN ('OGRETMEN','OGRENCI')),
                sinif       TEXT,                    -- yalnızca öğrenciler için
                aktif       INTEGER NOT NULL DEFAULT 1,
                kayit_tarih TEXT NOT NULL DEFAULT (date('now'))
            )""",

            // ─── KİTAPLAR ───────────────────────────────────────────────────
            """
            CREATE TABLE IF NOT EXISTS kitaplar (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                isbn        TEXT UNIQUE,
                baslik      TEXT NOT NULL,
                yazar       TEXT NOT NULL,
                kategori    TEXT NOT NULL,
                yayin_yili  INTEGER,
                toplam_adet INTEGER NOT NULL DEFAULT 1,
                mevcut_adet INTEGER NOT NULL DEFAULT 1,
                raf_no      TEXT,
                aciklama    TEXT,
                eklenme_tarih TEXT NOT NULL DEFAULT (date('now'))
            )""",

            // ─── ÖDÜNÇ İŞLEMLERİ ────────────────────────────────────────────
            """
            CREATE TABLE IF NOT EXISTS odunc_islemleri (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                kitap_id        INTEGER NOT NULL REFERENCES kitaplar(id) ON DELETE RESTRICT,
                kullanici_id    INTEGER NOT NULL REFERENCES kullanicilar(id) ON DELETE RESTRICT,
                odunc_tarih     TEXT NOT NULL DEFAULT (date('now')),
                beklenen_iade   TEXT NOT NULL,
                gercek_iade     TEXT,               -- NULL => hâlâ ödünçte
                durum           TEXT NOT NULL DEFAULT 'ODUNCTE' CHECK(durum IN ('ODUNCTE','IADE_EDILDI'))
            )""",

            // ─── İNDEKSLER ──────────────────────────────────────────────────
            "CREATE INDEX IF NOT EXISTS idx_kitap_baslik   ON kitaplar(baslik)",
            "CREATE INDEX IF NOT EXISTS idx_kitap_yazar    ON kitaplar(yazar)",
            "CREATE INDEX IF NOT EXISTS idx_kitap_kategori ON kitaplar(kategori)",
            "CREATE INDEX IF NOT EXISTS idx_odunc_durum    ON odunc_islemleri(durum)",
            "CREATE INDEX IF NOT EXISTS idx_odunc_kullanici ON odunc_islemleri(kullanici_id)"
        };

        try (Statement st = connection.createStatement()) {
            for (String sql : ddl) st.execute(sql);
        }
    }

    /** Varsayılan öğretmen hesabı ve örnek veriler ekler (sadece ilk çalıştırmada). */
    private void seedDefaultData() throws SQLException {
        // Öğretmen hesabı yoksa ekle
        String checkSql = "SELECT COUNT(*) FROM kullanicilar WHERE rol='OGRETMEN'";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(checkSql)) {
            if (rs.getInt(1) > 0) return; // zaten var
        }

        // Varsayılan öğretmen: kullanıcı=ogretmen, şifre=1234
        String insertOgr = """
            INSERT INTO kullanicilar(kullanici_no,ad,soyad,sifre_hash,rol)
            VALUES('ogretmen','Sibel','Akar',?,  'OGRETMEN')""";
        try (PreparedStatement ps = connection.prepareStatement(insertOgr)) {
            ps.setString(1, hashPassword("1234"));
            ps.executeUpdate();
        }

        // Örnek öğrenciler
        String[][] ogrenciler = {
            {"101","Ali","Yılmaz","ali101","5-A"},
            {"102","Ayşe","Kaya","ayse102","5-A"},
            {"103","Mehmet","Demir","mehmet103","6-B"},
            {"104","Fatma","Çelik","fatma104","6-B"},
            {"105","Emre","Şahin","emre105","7-C"}
        };
        String insertOg = """
            INSERT INTO kullanicilar(kullanici_no,ad,soyad,sifre_hash,rol,sinif)
            VALUES(?,?,?,?,'OGRENCI',?)""";
        try (PreparedStatement ps = connection.prepareStatement(insertOg)) {
            for (String[] o : ogrenciler) {
                ps.setString(1, o[0]);
                ps.setString(2, o[1]);
                ps.setString(3, o[2]);
                ps.setString(4, hashPassword(o[3]));
                ps.setString(5, o[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // Örnek kitaplar
        String[][] kitaplar = {
            {"978-975-01","Küçük Prens","Antoine de Saint-Exupéry","Roman","1943","3","A-01"},
            {"978-975-02","Şeker Portakalı","José Mauro de Vasconcelos","Roman","1968","2","A-02"},
            {"978-975-03","Dünyanın Merkezine Yolculuk","Jules Verne","Bilim Kurgu","1864","2","B-01"},
            {"978-975-04","Siyah Güzelim","Anna Sewell","Çocuk","1877","1","C-01"},
            {"978-975-05","Robinson Crusoe","Daniel Defoe","Macera","1719","2","A-03"},
            {"978-975-06","Sherlock Holmes","Arthur Conan Doyle","Polisiye","1887","3","D-01"},
            {"978-975-07","Hayvanlar Çiftliği","George Orwell","Roman","1945","2","A-04"},
            {"978-975-08","Evrenin Kısa Tarihi","Stephen Hawking","Bilim","1988","1","E-01"},
            {"978-975-09","Gulliver'in Gezileri","Jonathan Swift","Macera","1726","2","A-05"},
            {"978-975-10","Tom Sawyer","Mark Twain","Çocuk","1876","2","C-02"},
            {"978-975-11","Aritmetik","Ahmet Karaçam","Matematik","2020","1","F-01"},
            {"978-975-12","Türkiye Tarihi","Mehmet Erdoğan","Tarih","2019","1","G-01"}
        };
        String insertK = """
            INSERT INTO kitaplar(isbn,baslik,yazar,kategori,yayin_yili,toplam_adet,mevcut_adet,raf_no)
            VALUES(?,?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = connection.prepareStatement(insertK)) {
            for (String[] k : kitaplar) {
                ps.setString(1, k[0]);
                ps.setString(2, k[1]);
                ps.setString(3, k[2]);
                ps.setString(4, k[3]);
                ps.setInt(5,    Integer.parseInt(k[4]));
                ps.setInt(6,    Integer.parseInt(k[5]));
                ps.setInt(7,    Integer.parseInt(k[5])); // mevcut = toplam başlangıçta
                ps.setString(8, k[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Basit SHA-256 tabanlı şifre hash'i. */
    public static String hashPassword(String plain) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException ignored) {}
    }
}
