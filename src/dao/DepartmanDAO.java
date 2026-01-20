package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DepartmanDAO {
    private List<String> departmanListesi;
    private final String dosyaYolu;

    public DepartmanDAO() {
        // Kullanıcı klasöründe aynı PersonelTakipData klasörünü kullan
        String kullaniciKlasoru = System.getProperty("user.home");
        this.dosyaYolu = kullaniciKlasoru + File.separator + "PersonelTakipData" +
                File.separator + "departmanlar.dat";

        // Klasörü oluştur
        File klasor = new File(kullaniciKlasoru + File.separator + "PersonelTakipData");
        if (!klasor.exists()) {
            klasor.mkdirs();
        }

        this.departmanListesi = new ArrayList<>();
        dosyadanYukle();
    }

    @SuppressWarnings("unchecked")
    private void dosyadanYukle() {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            // Dosya yoksa varsayılan departmanları ekle
            departmanListesi.addAll(Arrays.asList(
                    "IT", "İnsan Kaynakları", "Muhasebe", "Satış", "Pazarlama", "Üretim"
            ));
            dosyayaKaydet();
            System.out.println("ℹ️  Departman dosyası bulunamadı, varsayılan departmanlar oluşturuldu");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dosyaYolu))) {
            departmanListesi = (List<String>) ois.readObject();
            System.out.println("📂 Departman dosyasından " + departmanListesi.size() + " departman yüklendi");
        } catch (Exception e) {
            System.err.println("❌ Departman dosyası okuma hatası: " + e.getMessage());
            // Hata durumunda varsayılan departmanları yükle
            departmanListesi = new ArrayList<>(Arrays.asList(
                    "IT", "İnsan Kaynakları", "Muhasebe", "Satış", "Pazarlama", "Üretim"
            ));
        }
    }

    private void dosyayaKaydet() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(dosyaYolu))) {
            oos.writeObject(departmanListesi);
            System.out.println("💾 " + departmanListesi.size() + " departman kaydedildi");
        } catch (IOException e) {
            System.err.println("❌ Departman dosyası yazma hatası: " + e.getMessage());
        }
    }

    // Tüm departmanları getir
    public List<String> tumDepartmanlariGetir() {
        return new ArrayList<>(departmanListesi);
    }

    // Departman ekle
    public void departmanEkle(String departman) {
        if (departman == null || departman.trim().isEmpty()) {
            return;
        }

        String yeniDepartman = departman.trim();

        // Aynı departmanı eklemeyi önle
        if (!departmanListesi.contains(yeniDepartman)) {
            departmanListesi.add(yeniDepartman);
            dosyayaKaydet();
            System.out.println("✅ Yeni departman eklendi: " + yeniDepartman);
        }
    }

    // Departman sil
    public boolean departmanSil(String departman) {
        if (departman == null) {
            return false;
        }

        // Silinecek departmanı bul
        String silinecekDepartman = null;
        for (String d : departmanListesi) {
            if (d.equalsIgnoreCase(departman.trim())) {
                silinecekDepartman = d;
                break;
            }
        }

        if (silinecekDepartman != null) {
            departmanListesi.remove(silinecekDepartman);
            dosyayaKaydet();
            System.out.println("✅ Departman silindi: " + silinecekDepartman);
            return true;
        }

        return false;
    }

    // Tüm departmanları sıfırla (varsayılanlara dön)
    public boolean tumDepartmanlariSifirla() {
        if (!departmanListesi.isEmpty()) {
            departmanListesi.clear();
            departmanListesi.addAll(Arrays.asList(
                    "IT", "İnsan Kaynakları", "Muhasebe", "Satış", "Pazarlama", "Üretim"
            ));
            dosyayaKaydet();
            System.out.println("✅ Tüm departmanlar sıfırlandı, varsayılan departmanlar yüklendi");
            return true;
        }
        return false;
    }

    // Departman var mı kontrol et
    public boolean departmanVarMi(String departman) {
        return departmanListesi.contains(departman);
    }

    // Departman sayısı
    public int getDepartmanSayisi() {
        return departmanListesi.size();
    }

    // Varsayılan departman mı kontrol et (silinemez olarak işaretlemek için)
    public boolean varsayilanDepartmanMi(String departman) {
        List<String> varsayilanDepartmanlar = Arrays.asList(
                "IT", "İnsan Kaynakları", "Muhasebe", "Satış", "Pazarlama", "Üretim"
        );
        return varsayilanDepartmanlar.contains(departman);
    }
}