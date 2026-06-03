package com.koykutuphane.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Bir kitabın ödünç verme / iade kaydını temsil eder.
 */
public class OduncIslem {

    public enum Durum { ODUNCTE, IADE_EDILDI }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private int    id;
    private int    kitapId;
    private int    kullaniciId;
    private String kitapBaslik;
    private String kullaniciAd;
    private String kullaniciNo;
    private LocalDate oduncTarih;
    private LocalDate beklenenIade;
    private LocalDate gercekIade;    // null → hâlâ ödünçte
    private Durum  durum;

    public OduncIslem(int id, int kitapId, int kullaniciId,
                      String kitapBaslik, String kullaniciAd, String kullaniciNo,
                      String oduncTarih, String beklenenIade, String gercekIade, String durum) {
        this.id            = id;
        this.kitapId       = kitapId;
        this.kullaniciId   = kullaniciId;
        this.kitapBaslik   = kitapBaslik;
        this.kullaniciAd   = kullaniciAd;
        this.kullaniciNo   = kullaniciNo;
        this.oduncTarih    = LocalDate.parse(oduncTarih, FMT);
        this.beklenenIade  = LocalDate.parse(beklenenIade, FMT);
        this.gercekIade    = (gercekIade != null && !gercekIade.isEmpty())
                              ? LocalDate.parse(gercekIade, FMT) : null;
        this.durum         = Durum.valueOf(durum);
    }

    // ─── Getters ────────────────────────────────────────────────────────────
    public int        getId()             { return id; }
    public int        getKitapId()        { return kitapId; }
    public int        getKullaniciId()    { return kullaniciId; }
    public String     getKitapBaslik()    { return kitapBaslik; }
    public String     getKullaniciAd()    { return kullaniciAd; }
    public String     getKullaniciNo()    { return kullaniciNo; }
    public LocalDate  getOduncTarih()     { return oduncTarih; }
    public LocalDate  getBeklenenIade()   { return beklenenIade; }
    public LocalDate  getGercekIade()     { return gercekIade; }
    public Durum      getDurum()          { return durum; }

    public String getOduncTarihStr()    { return oduncTarih.format(FMT); }
    public String getBeklenenIadeStr()  { return beklenenIade.format(FMT); }
    public String getGercekIadeStr()    { return gercekIade != null ? gercekIade.format(FMT) : ""; }

    public void setDurum(Durum d)         { this.durum = d; }
    public void setGercekIade(LocalDate d){ this.gercekIade = d; }

    /** Gecikmiş mi? (iade edilmemiş VE son tarihi geçmiş) */
    public boolean isGecikti() {
        return durum == Durum.ODUNCTE && LocalDate.now().isAfter(beklenenIade);
    }

    /** Gecikme günü sayısı (negatifse erken). */
    public long gecikmeGunu() {
        if (durum == Durum.IADE_EDILDI) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), beklenenIade);
    }
}
