# 📚 Köy Okulu Kütüphane Otomasyonu

> **Görsel Programlama Final Projesi** — İstanbul Arel Üniversitesi  
> Bilgisayar Mühendisliği | 2025-2026 Bahar | Dr. Öğr. Üyesi Sibel Birtane Akar

---

## 🎯 Proje Hakkında

İnternet erişimi olmayan bir köy okulunda kütüphane süreçlerini dijitalleştiren masaüstü uygulaması. Sistem tek bir terminal üzerinden iki farklı rol tarafından kullanılır:

- **Öğretmen** → Tam yetki: kitap yönetimi, üye kaydı, ödünç/iade, raporlama
- **Öğrenci** → Kısıtlı yetki: kişisel profil, katalog arama, mevcudiyet kontrolü

Uygulama tamamen **çevrimdışı** çalışır — internet bağlantısı gerektirmez.

---

## 🖥️ Ekran Görüntüleri

| Giriş Ekranı | Öğretmen Paneli |
|---|---|
| Animasyonlu kütüphane rafı (Java 2D) | CardLayout navigasyon |

| Kitap Yönetimi | Raporlama |
|---|---|
| Dinamik arama, kategori filtresi | Ayın Kitap Kurdu, Öğrenci Karnesi |

---

## ⚙️ Teknik Detaylar

| Bileşen | Teknoloji |
|---|---|
| Dil | Java 21 |
| Arayüz | Java Swing (JFrame, JPanel, JDialog, JTable) |
| Veritabanı | SQLite 3 (yerel dosya) |
| JDBC | sqlite-jdbc-3.36.0.3.jar |
| Şifreleme | SHA-256 (java.security) |
| Mimari | 4 Katmanlı (UI / DAO / Model / Util) |

---

## 📁 Proje Yapısı

```
KoyKutuphane/
├── lib/
│   └── sqlite-jdbc.jar          ← Buraya koy (aşağıdaki linkten indir)
├── docs/
│   └── Dokumantasyon.pdf        ← Teknik dokümantasyon
├── koykutuphane.db              ← Otomatik oluşur (ilk çalıştırmada)
├── .project / .classpath        ← Eclipse proje dosyaları
├── calistir.bat                 ← Windows çalıştırma scripti
├── calistir.sh                  ← Linux/Mac çalıştırma scripti
└── src/main/java/com/koykutuphane/
    ├── Main.java
    ├── db/
    │   ├── GenelDAO.java        ← interface
    │   ├── DatabaseManager.java ← Singleton
    │   ├── KitapDAO.java
    │   ├── KullaniciDAO.java
    │   └── OduncDAO.java
    ├── model/
    │   ├── Kitap.java
    │   ├── Kullanici.java       ← enum Rol
    │   └── OduncIslem.java      ← enum Durum
    ├── ui/
    │   ├── common/
    │   │   ├── Refreshable.java ← interface
    │   │   └── LoginFrame.java  ← BookshelfPanel (inner class)
    │   ├── teacher/
    │   │   ├── OgretmenFrame.java
    │   │   ├── KitapYonetimiPanel.java
    │   │   ├── OduncTakipPanel.java
    │   │   ├── UyeKayitPanel.java
    │   │   └── RaporlamaPanel.java
    │   └── student/
    │       ├── OgrenciFrame.java
    │       ├── OgrenciProfilPanel.java
    │       └── OgrenciKatalogPanel.java
    ├── report/
    │   └── ReportExporter.java
    └── util/
        └── UITheme.java
```

---

## 🚀 Kurulum

### 1. SQLite JAR İndir

Aşağıdaki linkten direkt indir:

```
https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
```

İndirilen dosyayı `lib/` klasörüne koy ve adını `sqlite-jdbc.jar` yap.

> ⚠️ Daha yeni sürümleri (3.40+) **slf4j** bağımlılığı gerektirdiği için çalışmaz.  
> Mutlaka **3.36.0.3** sürümünü kullan.

---

### 2. Eclipse ile Aç

1. ZIP'i çıkart → `KoyKutuphane/` klasörü oluşur
2. Eclipse: `File → Import → General → Existing Projects into Workspace`
3. `Browse` ile `KoyKutuphane/` klasörünü seç → `Finish`
4. Proje üstüne sağ tık → `Build Path → Configure Build Path`
5. `Libraries → Add JARs → lib/sqlite-jdbc.jar → OK → Apply`
6. `Main.java` üstüne sağ tık → `Run As → Java Application`

---

### 3. Komut Satırı ile Çalıştır

**Windows:**
```bat
calistir.bat
```

**Linux / Mac:**
```bash
chmod +x calistir.sh
./calistir.sh
```

---

## 🔑 Giriş Bilgileri

| Rol | Kullanıcı No | Şifre |
|---|---|---|
| Öğretmen | `ogretmen` | `1234` |
| Öğrenci | `101` | `ali101` |
| Öğrenci | `102` | `ayse102` |
| Öğrenci | `103` | `mehmet103` |
| Öğrenci | `104` | `fatma104` |
| Öğrenci | `105` | `emre105` |

> İlk çalıştırmada `koykutuphane.db` otomatik oluşturulur ve örnek verilerle doldurulur.  
> Sıfırlamak için `koykutuphane.db` dosyasını sil ve tekrar çalıştır.

---

## ✨ Özellikler

### Öğretmen Modülü
- 🔐 SHA-256 şifreli güvenli giriş
- 📖 Kitap ekleme / düzenleme / silme (ödünçte kitap silinemez)
- 👥 Üye kaydı — öğrenci ve öğretmen ekleme, aktif/pasif toggle
- 🔄 Ödünç ver ve iade al — transaction güvenceli
- 🔴 Gecikmiş iadeler otomatik kırmızı vurgulanır
- 🏆 Ayın Kitap Kurdu — SQL GROUP BY sorgusu ile otomatik
- 📋 Öğrenci karnesi — TXT ve CSV dışa aktarma
- 📊 Alt çubukta anlık kitap / ödünç sayacı

### Öğrenci Modülü
- 👤 Kişisel profil — toplam ve aktif ödünç sayısı
- 🔍 Anlık arama — her harf girişinde JTable süzülür
- 🗂️ Kategori filtresi ve "Sadece Mevcut" filtresi
- 📍 Kitap detayı — raf no, mevcudiyet, açıklama

---

## 🏗️ Mimari Kararlar

### Interface Kullanımı
```java
// GenelDAO<T> — tüm DAO'ların CRUD sözleşmesi
public interface GenelDAO<T> {
    int     ekle(T entity)     throws SQLException;
    void    guncelle(T entity) throws SQLException;
    void    sil(int id)        throws SQLException;
    T       idIleGetir(int id) throws SQLException;
    List<T> tumunuGetir()      throws SQLException;
}

// Refreshable — tüm panellerin ortak sözleşmesi
public interface Refreshable {
    void refresh();
}
```

### Singleton — DatabaseManager
```java
public static synchronized DatabaseManager getInstance() {
    if (instance == null) instance = new DatabaseManager();
    return instance;
}
```

### Transaction — Ödünç/İade
```java
conn.setAutoCommit(false);
try {
    // 1. odunc_islemleri kaydı ekle
    // 2. kitaplar.mevcut_adet güncelle
    conn.commit();
} catch (SQLException e) {
    conn.rollback(); // ikisi birlikte ya olur ya olmaz
}
```

---

## 🗄️ Veritabanı Şeması

```sql
kullanicilar  (id, kullanici_no, ad, soyad, sifre_hash, rol, sinif, aktif)
kitaplar      (id, isbn, baslik, yazar, kategori, yayin_yili, toplam_adet, mevcut_adet, raf_no)
odunc_islemleri (id, kitap_id FK, kullanici_id FK, odunc_tarih, beklenen_iade, gercek_iade, durum)
```

---

## 📄 Dokümantasyon

Teknik dokümantasyon `docs/Dokumantasyon.pdf` dosyasında bulunmaktadır. İçerik:

- Proje amacı ve senaryo
- Mimari tasarım ve katman yapısı
- Veritabanı şeması (ER diyagramı dahil)
- Sınıf ve interface diyagramı (21 dosya)
- Algoritma açıklamaları (SHA-256, Singleton, Transaction, SQL sorguları)
- Kurulum ve kullanım kılavuzu
- Hata yönetimi
- Değerlendirme kriterleri karşılaştırması

---

## 📦 Teslim Yapısı

```
KoyKutuphane_FINAL.zip
├── src/          ← Kaynak kodlar (21 .java dosyası)
├── lib/          ← sqlite-jdbc.jar
├── docs/         ← Dokumantasyon.pdf
├── koykutuphane.db
├── .project
├── .classpath
├── calistir.bat
└── calistir.sh
```
