package com.koykutuphane.db;

import com.koykutuphane.model.Kitap;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Kitap tablosu CRUD işlemleri.
 */
public class KitapDAO implements GenelDAO<Kitap> {

    private final Connection conn;

    public KitapDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─── GenelDAO<Kitap> sözleşmesi ─────────────────────────────────────
    @Override
    public List<Kitap> tumunuGetir() throws SQLException {
        return tumKitaplariGetir();
    }

    // ─── Tüm kitapları getir ─────────────────────────────────────────────
    public List<Kitap> tumKitaplariGetir() throws SQLException {
        String sql = "SELECT * FROM kitaplar ORDER BY baslik";
        return executeQuery(sql);
    }

    // ─── Arama (başlık, yazar, kategori filtreli) ────────────────────────
    public List<Kitap> ara(String arama, String kategori) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT * FROM kitaplar WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (arama != null && !arama.isBlank()) {
            sb.append(" AND (LOWER(baslik) LIKE ? OR LOWER(yazar) LIKE ?)");
            String like = "%" + arama.toLowerCase() + "%";
            params.add(like); params.add(like);
        }
        if (kategori != null && !kategori.equals("Tümü")) {
            sb.append(" AND kategori = ?");
            params.add(kategori);
        }
        sb.append(" ORDER BY baslik");

        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return mapResultSet(ps.executeQuery());
        }
    }

    // ─── ID ile kitap ────────────────────────────────────────────────────
    public Kitap idIleGetir(int id) throws SQLException {
        String sql = "SELECT * FROM kitaplar WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            List<Kitap> list = mapResultSet(ps.executeQuery());
            return list.isEmpty() ? null : list.get(0);
        }
    }

    // ─── Ekle ────────────────────────────────────────────────────────────
    public int ekle(Kitap k) throws SQLException {
        String sql = """
            INSERT INTO kitaplar(isbn,baslik,yazar,kategori,yayin_yili,
                                 toplam_adet,mevcut_adet,raf_no,aciklama)
            VALUES(?,?,?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getIsbn());
            ps.setString(2, k.getBaslik());
            ps.setString(3, k.getYazar());
            ps.setString(4, k.getKategori());
            ps.setInt(5,    k.getYayinYili());
            ps.setInt(6,    k.getToplamAdet());
            ps.setInt(7,    k.getMevcutAdet());
            ps.setString(8, k.getRafNo());
            ps.setString(9, k.getAciklama());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    // ─── Güncelle ────────────────────────────────────────────────────────
    public void guncelle(Kitap k) throws SQLException {
        String sql = """
            UPDATE kitaplar SET isbn=?,baslik=?,yazar=?,kategori=?,
            yayin_yili=?,toplam_adet=?,raf_no=?,aciklama=? WHERE id=?""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getIsbn());
            ps.setString(2, k.getBaslik());
            ps.setString(3, k.getYazar());
            ps.setString(4, k.getKategori());
            ps.setInt(5,    k.getYayinYili());
            ps.setInt(6,    k.getToplamAdet());
            ps.setString(7, k.getRafNo());
            ps.setString(8, k.getAciklama());
            ps.setInt(9,    k.getId());
            ps.executeUpdate();
        }
    }

    // ─── Sil ─────────────────────────────────────────────────────────────
    public void sil(int id) throws SQLException {
        // Ödünçte kitap silinemesin
        String checkSql = "SELECT COUNT(*) FROM odunc_islemleri WHERE kitap_id=? AND durum='ODUNCTE'";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0)
                throw new SQLException("Bu kitap şu anda ödünçte olduğu için silinemez.");
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kitaplar WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ─── Mevcut adet güncelle ─────────────────────────────────────────────
    public void mevcutAdetGuncelle(int kitapId, int delta) throws SQLException {
        String sql = "UPDATE kitaplar SET mevcut_adet = mevcut_adet + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, kitapId);
            ps.executeUpdate();
        }
    }

    // ─── Kategorileri getir ───────────────────────────────────────────────
    public List<String> kategorileriGetir() throws SQLException {
        String sql = "SELECT DISTINCT kategori FROM kitaplar ORDER BY kategori";
        List<String> list = new ArrayList<>();
        list.add("Tümü");
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    // ─── İstatistik ──────────────────────────────────────────────────────
    public int[] istatistikGetir() throws SQLException {
        // [0]=toplam, [1]=oduncte, [2]=mevcut
        String sql = "SELECT SUM(toplam_adet), SUM(toplam_adet - mevcut_adet), SUM(mevcut_adet) FROM kitaplar";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return new int[]{ rs.getInt(1), rs.getInt(2), rs.getInt(3) };
        }
        return new int[]{0, 0, 0};
    }

    // ─── Yardımcılar ─────────────────────────────────────────────────────
    private List<Kitap> executeQuery(String sql) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapResultSet(rs);
        }
    }

    private List<Kitap> mapResultSet(ResultSet rs) throws SQLException {
        List<Kitap> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Kitap(
                rs.getInt("id"),
                rs.getString("isbn"),
                rs.getString("baslik"),
                rs.getString("yazar"),
                rs.getString("kategori"),
                rs.getInt("yayin_yili"),
                rs.getInt("toplam_adet"),
                rs.getInt("mevcut_adet"),
                rs.getString("raf_no"),
                rs.getString("aciklama"),
                rs.getString("eklenme_tarih")
            ));
        }
        return list;
    }
}
