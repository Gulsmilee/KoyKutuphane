package com.koykutuphane.report;

import com.koykutuphane.model.OduncIslem;
import com.koykutuphane.model.Kullanici;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportExporter {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** TXT olarak yaz — RaporlamaPanel direkt çağırır */
    public static void txtYaz(File hedef, Kullanici ogrenci,
                               int yil, List<OduncIslem> liste)
            throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(
                    new FileOutputStream(hedef), StandardCharsets.UTF_8))) {

            pw.println("╔══════════════════════════════════════════════════════╗");
            pw.println("║     KÖY OKULU KÜTÜPHANESİ — ÖĞRENCİ KARNESİ        ║");
            pw.println("╚══════════════════════════════════════════════════════╝");
            pw.println();
            pw.printf("  Öğrenci   : %s%n", ogrenci.getTamAd());
            pw.printf("  Numara    : %s%n", ogrenci.getKullaniciNo());
            pw.printf("  Sınıf     : %s%n",
                ogrenci.getSinif() != null ? ogrenci.getSinif() : "-");
            pw.printf("  Yıl       : %d%n", yil);
            pw.printf("  Tarih     : %s%n", LocalDate.now().format(FMT));
            pw.println();
            pw.println("──────────────────────────────────────────────────────");
            pw.printf("  %-4s  %-35s  %-12s  %-12s  %-12s%n",
                "No", "Kitap Adı", "Ödünç", "Son İade", "Durum");
            pw.println("──────────────────────────────────────────────────────");

            int sira = 1;
            for (OduncIslem o : liste) {
                String durum = o.getDurum() == OduncIslem.Durum.IADE_EDILDI
                    ? "İade Edildi" : "Ödünçte";
                pw.printf("  %-4d  %-35s  %-12s  %-12s  %-12s%n",
                    sira++,
                    trunc(o.getKitapBaslik(), 35),
                    o.getOduncTarih().format(FMT),
                    o.getBeklenenIade().format(FMT),
                    durum);
            }

            pw.println("──────────────────────────────────────────────────────");
            pw.printf("  Toplam   : %d kitap%n", liste.size());
            long okunan = liste.stream()
                .filter(o -> o.getDurum() == OduncIslem.Durum.IADE_EDILDI)
                .count();
            pw.printf("  Tamamlanan: %d%n", okunan);
            pw.printf("  Devam eden: %d%n", liste.size() - okunan);
        }
    }

    /** CSV olarak yaz — RaporlamaPanel direkt çağırır */
    public static void csvYaz(File hedef, Kullanici ogrenci,
                               int yil, List<OduncIslem> liste)
            throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(
                    new FileOutputStream(hedef), StandardCharsets.UTF_8))) {
            // BOM — Excel Türkçe karakterleri doğru okusun
            pw.print('\uFEFF');
            pw.println("Öğrenci Karnesi");
            pw.printf("Ad Soyad;%s%n",  ogrenci.getTamAd());
            pw.printf("Numara;%s%n",    ogrenci.getKullaniciNo());
            pw.printf("Sınıf;%s%n",     ogrenci.getSinif());
            pw.printf("Yıl;%d%n",       yil);
            pw.println();
            pw.println("Sıra;Kitap Adı;Ödünç Tarihi;Beklenen İade;Gerçek İade;Durum");

            int sira = 1;
            for (OduncIslem o : liste) {
                String durum = o.getDurum() == OduncIslem.Durum.IADE_EDILDI
                    ? "İade Edildi" : "Ödünçte";
                pw.printf("%d;\"%s\";%s;%s;%s;%s%n",
                    sira++,
                    o.getKitapBaslik().replace("\"", "\"\""),
                    o.getOduncTarih().format(FMT),
                    o.getBeklenenIade().format(FMT),
                    o.getGercekIade() != null
                        ? o.getGercekIade().format(FMT) : "",
                    durum);
            }
            pw.printf("%nToplam;%d%n", liste.size());
        }
    }

    private static String trunc(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}