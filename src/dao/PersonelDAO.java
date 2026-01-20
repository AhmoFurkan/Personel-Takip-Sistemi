package dao;

import model.Personel;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PersonelDAO {
    private List<Personel> personelListesi;
    private final String dosyaYolu;

    // SABİT DOSYA YOLU - Bilgisayarınızdaki her yerde çalışır
    private String getSabitDosyaYolu() {
        // Kullanıcı klasöründe (C:\Users\KullanıcıAdı\PersonelData)
        String kullaniciKlasoru = System.getProperty("user.home");
        String sabitYol = kullaniciKlasoru + File.separator + "PersonelTakipData";

        // Klasörü oluştur
        File klasor = new File(sabitYol);
        if (!klasor.exists()) {
            klasor.mkdirs();
            System.out.println("✅ Sabit veri klasörü oluşturuldu: " + sabitYol);
        }

        return sabitYol + File.separator + "personeller.dat";
    }

    public PersonelDAO() {
        // SABİT dosya yolunu kullan
        this.dosyaYolu = getSabitDosyaYolu();
        this.personelListesi = new ArrayList<>();

        System.out.println("💾 SABİT VERİ DOSYASI: " + dosyaYolu);

        // Dosyadan verileri yükle
        dosyadanYukle();

        System.out.println("✅ " + personelListesi.size() + " personel yüklendi");
    }

    @SuppressWarnings("unchecked")
    private void dosyadanYukle() {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            System.out.println("ℹ️  Veri dosyası bulunamadı, yeni oluşturulacak");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dosyaYolu))) {
            personelListesi = (List<Personel>) ois.readObject();
            System.out.println("📂 Veri dosyasından " + personelListesi.size() + " personel yüklendi");

        } catch (Exception e) {
            System.err.println("❌ Dosya okuma hatası: " + e.getMessage());
            personelListesi = new ArrayList<>();
        }
    }

    private void dosyayaKaydet() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(dosyaYolu))) {
            oos.writeObject(personelListesi);
            System.out.println("💾 " + personelListesi.size() + " personel SABİT dosyaya kaydedildi");
        } catch (IOException e) {
            System.err.println("❌ Dosya yazma hatası: " + e.getMessage());
        }
    }

    // 1. TÜM PERSONEL GETİR
    public List<Personel> tumPersonelleriGetir() {
        return new ArrayList<>(personelListesi);
    }

    // 2. ID'YE GÖRE PERSONEL GETİR (EKSİK OLAN METOD)
    public Personel idyeGoreGetir(int id) {
        for (Personel p : personelListesi) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // 3. PERSONEL EKLE
    public void personelEkle(Personel personel) {
        int yeniId = personelListesi.isEmpty() ? 1 :
                personelListesi.get(personelListesi.size() - 1).getId() + 1;
        personel.setId(yeniId);

        personelListesi.add(personel);
        dosyayaKaydet();
        System.out.println("✅ Personel eklendi: ID " + yeniId);
    }

    // 4. PERSONEL GÜNCELLE
    public boolean personelGuncelle(Personel guncelPersonel) {
        for (int i = 0; i < personelListesi.size(); i++) {
            if (personelListesi.get(i).getId() == guncelPersonel.getId()) {
                personelListesi.set(i, guncelPersonel);
                dosyayaKaydet();
                return true;
            }
        }
        return false;
    }

    // 5. PERSONEL SİL
    public boolean personelSil(int id) {
        for (int i = 0; i < personelListesi.size(); i++) {
            if (personelListesi.get(i).getId() == id) {
                personelListesi.remove(i);
                dosyayaKaydet();
                return true;
            }
        }
        return false;
    }

    // 6. TÜM PERSONELLERİ SİL
    public boolean tumPersonelleriSil() {
        if (personelListesi.isEmpty()) {
            System.out.println("ℹ️  Silinecek personel yok");
            return false;
        }

        personelListesi.clear();
        dosyayaKaydet();
        System.out.println("✅ Tüm personeller silindi");
        return true;
    }

    // 7. DEPARTMANA GÖRE PERSONEL GETİR
    public List<Personel> departmanaGoreGetir(String departman) {
        List<Personel> sonuc = new ArrayList<>();
        for (Personel p : personelListesi) {
            if (p.getDepartman().equalsIgnoreCase(departman)) {
                sonuc.add(p);
            }
        }
        return sonuc;
    }

    // 8. İSME GÖRE ARA
    public List<Personel> ismeGoreAra(String aramaKelimesi) {
        List<Personel> sonuc = new ArrayList<>();
        String aramaKucuk = aramaKelimesi.toLowerCase();

        for (Personel p : personelListesi) {
            if (p.getAd().toLowerCase().contains(aramaKucuk) ||
                    p.getSoyad().toLowerCase().contains(aramaKucuk)) {
                sonuc.add(p);
            }
        }
        return sonuc;
    }

    // 9. PERSONEL SAYISI
    public int getPersonelSayisi() {
        return personelListesi.size();
    }

    // 10. DOSYA YOLU
    public String getDosyaYolu() {
        return dosyaYolu;
    }

    // 11. YEDEKLEME
    public boolean verileriYedekle(String hedefDosyaYolu) {
        try {
            File kaynak = new File(dosyaYolu);
            File hedef = new File(hedefDosyaYolu);

            // Hedef klasörü oluştur
            hedef.getParentFile().mkdirs();

            // Dosyayı kopyala
            try (InputStream in = new FileInputStream(kaynak);
                 OutputStream out = new FileOutputStream(hedef)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

            System.out.println("✅ Veriler yedeklendi: " + hedefDosyaYolu);
            return true;

        } catch (IOException e) {
            System.err.println("❌ Yedekleme hatası: " + e.getMessage());
            return false;
        }
    }

    // 12. GERİ YÜKLEME
    public boolean verileriGeriYukle(String kaynakDosyaYolu) {
        try {
            File kaynak = new File(kaynakDosyaYolu);
            if (!kaynak.exists()) {
                System.err.println("❌ Kaynak dosya bulunamadı: " + kaynakDosyaYolu);
                return false;
            }

            // Yeni verileri yükle
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(kaynak))) {
                List<Personel> yuklenenListe = (List<Personel>) ois.readObject();

                // Eski listeyi temizle ve yenisini ata
                personelListesi.clear();
                personelListesi.addAll(yuklenenListe);
            }

            // Ana dosyaya kaydet
            dosyayaKaydet();

            System.out.println("✅ Veriler geri yüklendi: " + personelListesi.size() + " personel");
            return true;

        } catch (Exception e) {
            System.err.println("❌ Geri yükleme hatası: " + e.getMessage());
            return false;
        }
    }

    // 13. DEBUG: TÜM PERSONEL LİSTESİNİ GÖSTER
    public void debugPersonelListesi() {
        System.out.println("\n=== DEBUG: Personel Listesi (" + personelListesi.size() + " kayıt) ===");
        for (Personel p : personelListesi) {
            System.out.println("ID: " + p.getId() +
                    ", Ad: " + p.getAd() +
                    ", Soyad: " + p.getSoyad() +
                    ", Departman: " + p.getDepartman());
        }
        System.out.println("========================================\n");
    }
}