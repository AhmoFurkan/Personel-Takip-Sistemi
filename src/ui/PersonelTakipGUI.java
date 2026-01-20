package ui;

import dao.PersonelDAO;
import dao.DepartmanDAO;
import model.Personel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class PersonelTakipGUI extends JFrame {
    private PersonelDAO personelDAO;
    private DepartmanDAO departmanDAO;
    private JTable personelTablosu;
    private DefaultTableModel tableModel;
    private JTextField adField, soyadField, pozisyonField, maasField, telefonField, emailField, tarihField;
    private JComboBox<String> departmanComboBox;
    private JTextField aramaField;
    private JComboBox<String> departmanFilterCombo;

    // Tarih formatları
    private DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Departman listesi
    private List<String> departmanListesi;

    public PersonelTakipGUI() {
        personelDAO = new PersonelDAO();
        departmanDAO = new DepartmanDAO();

        // Departman listesini DAO'dan al
        departmanListesi = departmanDAO.tumDepartmanlariGetir();

        initializeUI();

        System.out.println("\n========================================");
        System.out.println("   PERSONEL TAKİP SİSTEMİ - DOSYA MODU   ");
        System.out.println("   Veriler: " + personelDAO.getDosyaYolu());
        System.out.println("   Departmanlar: " + departmanListesi.size() + " kayıtlı departman");
        System.out.println("========================================\n");

        personelListesiniYukle();
    }

    private void initializeUI() {
        setTitle("Personel Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Ana panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Üst panel - Arama ve Filtreleme
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        // Arama paneli
        JPanel aramaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaPanel.add(new JLabel("Ara:"));
        aramaField = new JTextField(20);
        aramaPanel.add(aramaField);

        JButton araButton = new JButton("Ara");
        araButton.addActionListener(e -> aramaYap());
        aramaPanel.add(araButton);

        JButton tumunuGosterButton = new JButton("Tümünü Göster");
        tumunuGosterButton.addActionListener(e -> personelListesiniYukle());
        aramaPanel.add(tumunuGosterButton);

        // Filtre paneli
        JPanel filtrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtrePanel.add(new JLabel("Departmana Göre Filtrele:"));

        // Filtre ComboBox'ını oluştur (Tümü + departmanlar)
        List<String> filtreDepartmanlar = new ArrayList<>();
        filtreDepartmanlar.add("Tümü");
        filtreDepartmanlar.addAll(departmanListesi);
        departmanFilterCombo = new JComboBox<>(filtreDepartmanlar.toArray(new String[0]));
        filtrePanel.add(departmanFilterCombo);

        JButton filtreleButton = new JButton("Filtrele");
        filtreleButton.addActionListener(e -> departmanaGoreFiltrele());
        filtrePanel.add(filtreleButton);

        // Yeni Departman Ekle butonu
        JButton departmanEkleButton = new JButton("Yeni Departman Ekle");
        departmanEkleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                yeniDepartmanEkle();
            }
        });
        filtrePanel.add(departmanEkleButton);

        // Departman Sil butonu (YENİ EKLENDİ)
        JButton departmanSilButton = new JButton("Departman Sil");
        departmanSilButton.setBackground(new Color(220, 80, 80));
        departmanSilButton.setForeground(Color.WHITE);
        departmanSilButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                departmanSil();
            }
        });
        filtrePanel.add(departmanSilButton);
        // Tüm Departmanları Sıfırla butonu (isteğe bağlı)
        JButton tumunuSifirlaButton = new JButton("Tümünü Sıfırla");
        tumunuSifirlaButton.setBackground(new Color(255, 165, 0)); // Turuncu renk
        tumunuSifirlaButton.setForeground(Color.BLACK);
        tumunuSifirlaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tumDepartmanlariSifirla();
            }
        });
        filtrePanel.add(tumunuSifirlaButton);

        topPanel.add(aramaPanel);
        topPanel.add(filtrePanel);

        // Orta panel - Personel tablosu
        String[] columns = {"ID", "Ad", "Soyad", "Departman", "Pozisyon", "Maaş", "İşe Başlama", "Telefon", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        personelTablosu = new JTable(tableModel);
        personelTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        personelTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliPersoneliFormaYukle();
            }
        });

        JScrollPane scrollPane = new JScrollPane(personelTablosu);

        // Alt panel - Form ve Butonlar
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Form paneli
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Personel Bilgileri"));

        formPanel.add(new JLabel("Ad:"));
        adField = new JTextField();
        formPanel.add(adField);

        formPanel.add(new JLabel("Soyad:"));
        soyadField = new JTextField();
        formPanel.add(soyadField);

        formPanel.add(new JLabel("Departman:"));
        departmanComboBox = new JComboBox<>(departmanListesi.toArray(new String[0]));
        departmanComboBox.setEditable(true);
        formPanel.add(departmanComboBox);

        formPanel.add(new JLabel("Pozisyon:"));
        pozisyonField = new JTextField();
        formPanel.add(pozisyonField);

        formPanel.add(new JLabel("Maaş:"));
        maasField = new JTextField();
        formPanel.add(maasField);

        formPanel.add(new JLabel("Telefon:"));
        telefonField = new JTextField();
        formPanel.add(telefonField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("İşe Başlama (YYYY-MM-DD):"));
        tarihField = new JTextField();
        formPanel.add(tarihField);

        // Buton paneli
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // YENİ EKLE butonu
        JButton yeniEkleButton = new JButton("Yeni Ekle");
        yeniEkleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                formuTemizle();
                tarihField.setText(LocalDate.now().format(inputFormatter));
                adField.requestFocus();
            }
        });

        // KAYDET butonu
        JButton kaydetButton = new JButton("Kaydet");
        kaydetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (!formValidMi()) {
                        return;
                    }

                    // ComboBox'tan departmanı al
                    String departman = departmanComboBox.getSelectedItem().toString().trim();

                    Personel yeniPersonel = new Personel(
                            adField.getText().trim(),
                            soyadField.getText().trim(),
                            departman,
                            pozisyonField.getText().trim(),
                            Double.parseDouble(maasField.getText().trim()),
                            LocalDate.parse(tarihField.getText().trim(), inputFormatter),
                            telefonField.getText().trim(),
                            emailField.getText().trim()
                    );

                    personelDAO.personelEkle(yeniPersonel);

                    // Yeni departmanı listeye ekle
                    departmanListeyeEkle(departman);

                    personelListesiniYukle();
                    formuTemizle();
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Personel başarıyla eklendi!");
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hatalı tarih formatı! Lütfen YYYY-MM-DD formatında girin.\nÖrnek: 2020-05-10",
                            "Hata", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hatalı maaş formatı! Lütfen sayısal değer girin.",
                            "Hata", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hata: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // GÜNCELLE butonu
        JButton guncelleButton = new JButton("Güncelle");
        guncelleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = personelTablosu.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Lütfen güncellenecek bir personel seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    if (!formValidMi()) {
                        return;
                    }

                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    Personel guncelPersonel = personelDAO.idyeGoreGetir(id);

                    if (guncelPersonel != null) {
                        // ComboBox'tan departmanı al
                        String yeniDepartman = departmanComboBox.getSelectedItem().toString().trim();

                        guncelPersonel.setAd(adField.getText().trim());
                        guncelPersonel.setSoyad(soyadField.getText().trim());
                        guncelPersonel.setDepartman(yeniDepartman);
                        guncelPersonel.setPozisyon(pozisyonField.getText().trim());
                        guncelPersonel.setMaas(Double.parseDouble(maasField.getText().trim()));
                        guncelPersonel.setIseBaslamaTarihi(LocalDate.parse(tarihField.getText().trim(), inputFormatter));
                        guncelPersonel.setTelefon(telefonField.getText().trim());
                        guncelPersonel.setEmail(emailField.getText().trim());

                        boolean success = personelDAO.personelGuncelle(guncelPersonel);
                        if (success) {
                            // Yeni departmanı listeye ekle
                            departmanListeyeEkle(yeniDepartman);

                            personelListesiniYukle();
                            JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                                    "Personel başarıyla güncellendi!");
                        } else {
                            JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                                    "Personel güncellenirken hata oluştu!", "Hata", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hatalı tarih formatı! Lütfen YYYY-MM-DD formatında girin.\nÖrnek: 2020-05-10",
                            "Hata", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hatalı maaş formatı! Lütfen sayısal değer girin.",
                            "Hata", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Hata: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // SİL butonu
        JButton silButton = new JButton("Sil");
        silButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = personelTablosu.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Lütfen silinecek bir personel seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(PersonelTakipGUI.this,
                        "Bu personeli silmek istediğinizden emin misiniz?",
                        "Silme Onayı", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    int id = (int) tableModel.getValueAt(selectedRow, 0);
                    boolean success = personelDAO.personelSil(id);
                    if (success) {
                        personelListesiniYukle();
                        formuTemizle();
                        JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                                "Personel başarıyla silindi!");
                    } else {
                        JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                                "Personel silinirken hata oluştu!", "Hata", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        // TÜMÜNÜ SİL butonu
        JButton tumunuSilButton = new JButton("Tümünü Sil");
        tumunuSilButton.setBackground(new Color(220, 80, 80));
        tumunuSilButton.setForeground(Color.WHITE);
        tumunuSilButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int personelSayisi = personelDAO.getPersonelSayisi();
                if (personelSayisi == 0) {
                    JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                            "Silinecek personel yok!",
                            "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(PersonelTakipGUI.this,
                        "TÜM PERSONEL KAYITLARINI SİLMEK İSTEDİĞİNİZE EMİN MİSİNİZ?\n\n" +
                                "Bu işlem geri alınamaz! " + personelSayisi + " personel silinecek.",
                        "TÜMÜNÜ SİLME ONAYI",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = personelDAO.tumPersonelleriSil();
                    if (success) {
                        personelListesiniYukle();
                        formuTemizle();
                        JOptionPane.showMessageDialog(PersonelTakipGUI.this,
                                "Tüm personel kayıtları başarıyla silindi!",
                                "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        // FORMU TEMİZLE butonu
        JButton temizleButton = new JButton("Formu Temizle");
        temizleButton.addActionListener(e -> formuTemizle());

        buttonPanel.add(yeniEkleButton);
        buttonPanel.add(kaydetButton);
        buttonPanel.add(guncelleButton);
        buttonPanel.add(silButton);
        buttonPanel.add(temizleButton);
        buttonPanel.add(tumunuSilButton);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Yeni departman ekleme metodu
    private void yeniDepartmanEkle() {
        String yeniDepartman = JOptionPane.showInputDialog(
                this,
                "Yeni departman adını girin:",
                "Yeni Departman Ekle",
                JOptionPane.PLAIN_MESSAGE
        );

        if (yeniDepartman != null && !yeniDepartman.trim().isEmpty()) {
            // DepartmanDAO'ya kaydet
            departmanDAO.departmanEkle(yeniDepartman.trim());

            // Listeyi yenile
            departmanListesi = departmanDAO.tumDepartmanlariGetir();

            // Combobox'ları güncelle
            comboboxlariGuncelle();

            JOptionPane.showMessageDialog(this,
                    "Departman başarıyla eklendi: " + yeniDepartman,
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Departman silme metodu (YENİ EKLENDİ)
    private void departmanSil() {
        // Mevcut departmanları liste olarak göster
        String[] departmanlar = departmanListesi.toArray(new String[0]);

        if (departmanlar.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Silinecek departman yok!",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Kullanıcıdan silinecek departmanı seçmesini iste
        String secilenDepartman = (String) JOptionPane.showInputDialog(
                this,
                "Silinecek departmanı seçin:",
                "Departman Sil",
                JOptionPane.QUESTION_MESSAGE,
                null,
                departmanlar,
                departmanlar[0]
        );

        if (secilenDepartman == null) {
            return; // Kullanıcı iptal etti
        }

        // Varsayılan departman mı kontrol et
        if (departmanDAO.varsayilanDepartmanMi(secilenDepartman)) {
            int onay = JOptionPane.showConfirmDialog(this,
                    secilenDepartman + " varsayılan bir departmandır.\n" +
                            "Yine de silmek istiyor musunuz?\n\n" +
                            "Uyarı: Varsayılan departmanları sildiğinizde, programı yeniden başlattığınızda\n" +
                            "tekrar görünebilirler.",
                    "Varsayılan Departman Silme",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (onay != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Bu departmanda çalışan personeller var mı kontrol et
        List<Personel> departmanPersonelleri = personelDAO.departmanaGoreGetir(secilenDepartman);
        if (!departmanPersonelleri.isEmpty()) {
            int onay = JOptionPane.showConfirmDialog(this,
                    secilenDepartman + " departmanında " + departmanPersonelleri.size() + " personel bulunuyor.\n" +
                            "Departmanı silerseniz, bu personellerin departman bilgileri de silinecek.\n\n" +
                            "Yine de silmek istiyor musunuz?",
                    "Departman Silme Onayı",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (onay != JOptionPane.YES_OPTION) {
                return;
            }

            // Personellerin departman bilgisini temizle
            for (Personel p : departmanPersonelleri) {
                p.setDepartman("Belirtilmemiş");
                personelDAO.personelGuncelle(p);
            }
        }

        // Departmanı sil
        boolean silindi = departmanDAO.departmanSil(secilenDepartman);

        if (silindi) {
            // Listeyi yenile
            departmanListesi = departmanDAO.tumDepartmanlariGetir();

            // Combobox'ları güncelle
            comboboxlariGuncelle();

            JOptionPane.showMessageDialog(this,
                    "Departman başarıyla silindi: " + secilenDepartman,
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);

            // Personel listesini yenile (departmanı değişen personelleri görmek için)
            personelListesiniYukle();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Departman silinemedi: " + secilenDepartman,
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Tüm departmanları sıfırla metodu (YENİ EKLENDİ)
    private void tumDepartmanlariSifirla() {
        int onay = JOptionPane.showConfirmDialog(this,
                "TÜM DEPARTMANLARI SIFIRLAMAK İSTEDİĞİNİZE EMİN MİSİNİZ?\n\n" +
                        "Bu işlem tüm özel departmanları silecek ve\n" +
                        "varsayılan departmanlara (IT, İnsan Kaynakları, Muhasebe, Satış, Pazarlama, Üretim) dönecektir.\n\n" +
                        "Personellerin departman bilgileri 'Belirtilmemiş' olarak değiştirilecek.",
                "Tüm Departmanları Sıfırla",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (onay == JOptionPane.YES_OPTION) {
            // Tüm departmanları sıfırla
            departmanDAO.tumDepartmanlariSifirla();

            // Listeyi yenile
            departmanListesi = departmanDAO.tumDepartmanlariGetir();

            // Combobox'ları güncelle
            comboboxlariGuncelle();

            // Tüm personellerin departmanını "Belirtilmemiş" yap
            List<Personel> tumPersoneller = personelDAO.tumPersonelleriGetir();
            for (Personel p : tumPersoneller) {
                p.setDepartman("Belirtilmemiş");
                personelDAO.personelGuncelle(p);
            }

            // Personel listesini yenile
            personelListesiniYukle();

            JOptionPane.showMessageDialog(this,
                    "Tüm departmanlar sıfırlandı ve varsayılan departmanlar yüklendi.\n" +
                            "Personellerin departman bilgileri 'Belirtilmemiş' olarak güncellendi.",
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Combobox'ları güncelleme metodu
    private void comboboxlariGuncelle() {
        // Form ComboBox'ını güncelle
        departmanComboBox.removeAllItems();
        for (String d : departmanListesi) {
            departmanComboBox.addItem(d);
        }

        // Filtre ComboBox'ını güncelle
        List<String> filtreDepartmanlar = new ArrayList<>();
        filtreDepartmanlar.add("Tümü");
        filtreDepartmanlar.addAll(departmanListesi);

        departmanFilterCombo.removeAllItems();
        for (String d : filtreDepartmanlar) {
            departmanFilterCombo.addItem(d);
        }
        departmanFilterCombo.setSelectedItem("Tümü");
    }

    // Departmanı listeye ekleme metodu
    private void departmanListeyeEkle(String departman) {
        if (departman == null || departman.trim().isEmpty()) {
            return;
        }

        String dep = departman.trim();

        // DepartmanDAO'ya ekle (tekrarları önler ve dosyaya kaydeder)
        departmanDAO.departmanEkle(dep);

        // Listeyi yenile
        departmanListesi = departmanDAO.tumDepartmanlariGetir();

        // Combobox'ları güncelle
        comboboxlariGuncelle();
        departmanComboBox.setSelectedItem(dep);
    }

    private void personelListesiniYukle() {
        List<Personel> personeller = personelDAO.tumPersonelleriGetir();
        tabloyuGuncelle(personeller);
    }

    private void tabloyuGuncelle(List<Personel> personeller) {
        tableModel.setRowCount(0);

        for (Personel personel : personeller) {
            Object[] row = {
                    personel.getId(),
                    personel.getAd(),
                    personel.getSoyad(),
                    personel.getDepartman(),
                    personel.getPozisyon(),
                    String.format("%,.2f", personel.getMaas()) + " TL",
                    personel.getIseBaslamaTarihi().format(displayFormatter),
                    personel.getTelefon(),
                    personel.getEmail()
            };
            tableModel.addRow(row);
        }
    }

    private void seciliPersoneliFormaYukle() {
        int selectedRow = personelTablosu.getSelectedRow();
        if (selectedRow != -1) {
            try {
                adField.setText((String) tableModel.getValueAt(selectedRow, 1));
                soyadField.setText((String) tableModel.getValueAt(selectedRow, 2));

                // Departman ComboBox'ını ayarla
                String departman = (String) tableModel.getValueAt(selectedRow, 3);
                departmanComboBox.setSelectedItem(departman);

                pozisyonField.setText((String) tableModel.getValueAt(selectedRow, 4));

                // Maaşı formatlı şekilden al
                String maasStr = (String) tableModel.getValueAt(selectedRow, 5);
                maasStr = maasStr.replace(" TL", "").replace(",", "").trim();
                maasField.setText(maasStr);

                telefonField.setText((String) tableModel.getValueAt(selectedRow, 7));
                emailField.setText((String) tableModel.getValueAt(selectedRow, 8));

                // Tarihi al ve formatını dönüştür
                String displayTarih = (String) tableModel.getValueAt(selectedRow, 6);
                LocalDate tarih = LocalDate.parse(displayTarih, displayFormatter);
                tarihField.setText(tarih.format(inputFormatter));

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Veri yüklenirken hata oluştu: " + e.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aramaYap() {
        String aramaKelimesi = aramaField.getText().trim();
        if (!aramaKelimesi.isEmpty()) {
            List<Personel> sonuc = personelDAO.ismeGoreAra(aramaKelimesi);
            tabloyuGuncelle(sonuc);
        } else {
            personelListesiniYukle();
        }
    }

    private void departmanaGoreFiltrele() {
        String seciliDepartman = (String) departmanFilterCombo.getSelectedItem();
        if (seciliDepartman.equals("Tümü")) {
            personelListesiniYukle();
        } else {
            List<Personel> sonuc = personelDAO.departmanaGoreGetir(seciliDepartman);
            tabloyuGuncelle(sonuc);
        }
    }

    private void formuTemizle() {
        adField.setText("");
        soyadField.setText("");
        departmanComboBox.setSelectedIndex(0);
        pozisyonField.setText("");
        maasField.setText("");
        telefonField.setText("");
        emailField.setText("");
        tarihField.setText("");
        personelTablosu.clearSelection();
    }

    private boolean formValidMi() {
        // Boş alan kontrolü
        if (adField.getText().trim().isEmpty() ||
                soyadField.getText().trim().isEmpty() ||
                departmanComboBox.getSelectedItem() == null ||
                departmanComboBox.getSelectedItem().toString().trim().isEmpty() ||
                pozisyonField.getText().trim().isEmpty() ||
                maasField.getText().trim().isEmpty() ||
                telefonField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                tarihField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Tüm alanları doldurunuz!",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Maaş kontrolü
        try {
            double maas = Double.parseDouble(maasField.getText().trim());
            if (maas <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Maaş 0'dan büyük olmalıdır!",
                        "Hata", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Geçerli bir maaş giriniz!",
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Tarih kontrolü
        try {
            LocalDate.parse(tarihField.getText().trim(), inputFormatter);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Tarih formatı YYYY-MM-DD şeklinde olmalıdır!\nÖrnek: 2020-05-10",
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Email basit kontrolü
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Geçerli bir email adresi giriniz!",
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

}