package model;

import java.io.Serializable;
import java.time.LocalDate;

public class Personel implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String ad;
    private String soyad;
    private String departman;
    private String pozisyon;
    private double maas;
    private LocalDate iseBaslamaTarihi;
    private String telefon;
    private String email;

    // Constructor'lar
    public Personel() {}

    public Personel(String ad, String soyad, String departman, String pozisyon,
                    double maas, LocalDate iseBaslamaTarihi, String telefon, String email) {
        this.ad = ad;
        this.soyad = soyad;
        this.departman = departman;
        this.pozisyon = pozisyon;
        this.maas = maas;
        this.iseBaslamaTarihi = iseBaslamaTarihi;
        this.telefon = telefon;
        this.email = email;
    }

    // Getter ve Setter metodları
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getDepartman() { return departman; }
    public void setDepartman(String departman) { this.departman = departman; }

    public String getPozisyon() { return pozisyon; }
    public void setPozisyon(String pozisyon) { this.pozisyon = pozisyon; }

    public double getMaas() { return maas; }
    public void setMaas(double maas) { this.maas = maas; }

    public LocalDate getIseBaslamaTarihi() { return iseBaslamaTarihi; }
    public void setIseBaslamaTarihi(LocalDate iseBaslamaTarihi) {
        this.iseBaslamaTarihi = iseBaslamaTarihi;
    }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return ad + " " + soyad + " - " + departman;
    }
}