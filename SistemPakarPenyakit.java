import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * SISTEM PAKAR DIAGNOSA PENYAKIT
 * Pendekatan 1 : Berbasis Aturan (Rule-Based)
 * Pendekatan 2 : Sistem Bobot (Weighted System)
 */
public class SistemPakarPenyakit extends JFrame {

    // --- 1. KONSTANTA WARNA ---
    static final Color WARNA_UTAMA       = new Color(0, 110, 215);   // Biru utama
    static final Color WARNA_AKSEN       = new Color(255, 205, 20);  // Kuning aksen
    static final Color WARNA_INFEKSI     = new Color(220, 20, 60);   // Merah untuk infeksi
    static final Color WARNA_NON_INFEKSI = WARNA_AKSEN;              // Kuning untuk non-infeksi
    static final Color WARNA_BACKGROUND  = new Color(235, 244, 255); // Biru muda untuk latar belakang
    static final Color WARNA_KARTU       = Color.WHITE;              // Putih untuk panel kartu

    // Warna spesifik per penyakit
    static final Color WARNA_FLU         = WARNA_UTAMA;
    static final Color WARNA_DBD         = WARNA_INFEKSI;
    static final Color WARNA_DIABETES    = new Color(0, 120, 215);
    static final Color WARNA_HIPERTENSI  = WARNA_INFEKSI;

    // --- 2. KONSTANTA FONT ---
    static final Font FONT_JUDUL  = new Font("Segoe UI", Font.BOLD, 16);
    static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 12);
    static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font FONT_KECIL  = new Font("Segoe UI", Font.PLAIN, 11);
    static final Font FONT_MONO   = new Font("Monospaced", Font.PLAIN, 12);

    // --- 3. BASIS PENGETAHUAN (GEJALA & BOBOT) ---
    static final String[] DAFTAR_GEJALA = {
        // Influenza (0-3)
        "Demam 37.5–39°C (menggigil ringan, suhu naik bertahap)",
        "Batuk kering & berdahak ringan (frekuensi >3x/jam)",
        "Pilek (hidung tersumbat, berair, cairan bening, bersin berulang)",
        "Sakit tenggorokan (nyeri menelan, faring kemerahan)",
        
        // Demam Berdarah (4-7)
        "Demam tinggi >39°C mendadak (pola naik-turun 2–7 hari)",
        "Nyeri sendi/otot (nyeri otot & tulang)",
        "Ruam kulit (bintik merah, tidak hilang ditekan, uji torniket +)",
        "Mual/muntah (>2x/hari, nafsu makan turun)",
        
        // Diabetes (8-11)
        "Sering haus (minum >3 liter/hari)",
        "Sering buang air kecil (>8x/hari, terutama malam)",
        "Mudah lelah & energi cepat habis (gula darah >200 mg/dL)",
        "Luka sulit sembuh (infeksi berulang, penyembuhan >2 minggu)",
        
        // Hipertensi (12-16)
        "Sakit kepala berdenyut (pagi hari, terutama bagian belakang)",
        "Pusing (berputar & terasa ringan saat ganti posisi)",
        "Penglihatan kabur (gangguan visual, penyempitan pembuluh retina)",
        "Tekanan darah ≥140/90 mmHg, detak jantung meningkat",
        "Mimisan (perdarahan dari hidung)"
    };

    // Pengelompokan index gejala berdasarkan penyakit
    static final int[] INDEX_FLU      = {0, 1, 2, 3};
    static final int[] INDEX_DBD      = {4, 5, 6, 7};
    static final int[] INDEX_DIABETES = {8, 9, 10, 11};
    static final int[] INDEX_HIPERTENSI = {12, 13, 14, 15, 16};

    // Bobot masing-masing gejala (Total per penyakit = 1.0)
    static final double[] BOBOT_GEJALA = {
        0.30, 0.25, 0.25, 0.20,       // Influenza
        0.30, 0.25, 0.25, 0.20,       // Demam Berdarah
        0.25, 0.25, 0.25, 0.25,       // Diabetes
        0.20, 0.20, 0.20, 0.25, 0.15  // Hipertensi
    };

    // Parameter Sistem Pakar
    static final int MINIMAL_GEJALA_RULE_BASED = 2;   // Syarat minimal rule-based
    static final double BATAS_THRESHOLD_WEIGHTED = 0.40; // Syarat minimal skor weighted

    // Data Penyakit
    static final String[] NAMA_PENYAKIT = {"Influenza", "Demam Berdarah", "Diabetes", "Hipertensi"};
    static final String[] KATEGORI_PENYAKIT = {"Infeksi", "Infeksi", "Non-Infeksi", "Non-Infeksi"};
    static final Color[] WARNA_PENYAKIT = {WARNA_FLU, WARNA_DBD, WARNA_DIABETES, WARNA_HIPERTENSI};
    static final int[][] GRUP_INDEX_GEJALA = {INDEX_FLU, INDEX_DBD, INDEX_DIABETES, INDEX_HIPERTENSI};

    // --- 4. KOMPONEN GUI GLOBAL ---
    JCheckBox[] checkboxGejala = new JCheckBox[DAFTAR_GEJALA.length];
    JLabel labelHasilRuleBased, labelHasilWeighted;
    JTextArea textAreaHasilRule, textAreaHasilWeighted;
    DefaultTableModel modelTabelRiwayat;
    int jumlahPercobaan = 0;

    // --- 5. KONSTRUKTOR UTAMA ---
    public SistemPakarPenyakit() {
        inisialisasiFrameUtama();
        
        // Membangun tampilan utama (Header dan Tab)
        add(buatPanelHeader(), BorderLayout.NORTH);

        JTabbedPane panelTab = new JTabbedPane();
        panelTab.setFont(FONT_HEADER);
        panelTab.addTab("  Diagnosa  ", buatTabDiagnosa());
        panelTab.addTab("  Riwayat Uji  ", buatTabRiwayat());
        panelTab.addTab("  Basis Pengetahuan  ", buatTabPengetahuan());
        
        add(panelTab, BorderLayout.CENTER);
        setVisible(true);
    }

    private void inisialisasiFrameUtama() {
        setTitle("Sistem Pakar Diagnosa Penyakit - iKnow PENS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 760);
        setMinimumSize(new Dimension(960, 660));
        setLocationRelativeTo(null); // Membuka aplikasi di tengah layar
        getContentPane().setBackground(WARNA_BACKGROUND);
        setLayout(new BorderLayout());
    }

    // --- 6. PEMBUATAN UI: HEADER ---
    private JPanel buatPanelHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(WARNA_UTAMA);
        panel.setBorder(new EmptyBorder(12, 18, 12, 18));

        // Judul di sebelah kiri
        JPanel panelKiri = new JPanel(new GridLayout(3, 1, 0, 1));
        panelKiri.setOpaque(false);
        buatLabel(panelKiri, "SISTEM PAKAR DIAGNOSA PENYAKIT", FONT_JUDUL, Color.WHITE);
        buatLabel(panelKiri, "Berbasis Aturan (Rule-Based)  &  Sistem Bobot (Weighted System)", FONT_KECIL, new Color(195, 215, 255));

        // Label infeksi/non-infeksi di sebelah kanan
        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelKanan.setOpaque(false);
        panelKanan.add(buatLabelPill("INFEKSI", WARNA_INFEKSI));
        panelKanan.add(buatLabelPill("NON-INFEKSI", WARNA_NON_INFEKSI));

        panel.add(panelKiri, BorderLayout.WEST);
        panel.add(panelKanan, BorderLayout.EAST);
        return panel;
    }

    // --- 7. PEMBUATAN UI: TAB DIAGNOSA ---
    private JPanel buatTabDiagnosa() {
        JPanel panelUtama = new JPanel(new BorderLayout(15, 15));
        panelUtama.setBackground(WARNA_BACKGROUND);
        panelUtama.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 7A. PANEL KIRI: Formulir Pilihan Gejala
        JPanel panelKiri = new JPanel(new BorderLayout(0, 10));
        panelKiri.setBackground(WARNA_BACKGROUND);

        JLabel judulGejala = new JLabel("  Pilih Gejala yang Dialami Pasien:");
        judulGejala.setFont(FONT_HEADER); 
        judulGejala.setForeground(WARNA_UTAMA);
        panelKiri.add(judulGejala, BorderLayout.NORTH);

        // Kontainer untuk menampung semua grup checkbox
        JPanel kontainerCheckbox = new JPanel();
        kontainerCheckbox.setLayout(new BoxLayout(kontainerCheckbox, BoxLayout.Y_AXIS));
        kontainerCheckbox.setBackground(WARNA_KARTU);

        String[] namaGrup = {"INFLUENZA", "DEMAM BERDARAH", "DIABETES", "HIPERTENSI"};
        String[] kategoriGrup = {"Penyakit Infeksi", "Penyakit Infeksi", "Penyakit Non-Infeksi", "Penyakit Non-Infeksi"};

        // Looping untuk membuat UI berdasarkan kategori penyakit
        for (int i = 0; i < 4; i++) {
            // Header kategori penyakit
            JPanel headerGrup = new JPanel(new BorderLayout());
            headerGrup.setBackground(WARNA_PENYAKIT[i]);
            headerGrup.setBorder(new CompoundBorder(
                new LineBorder(WARNA_PENYAKIT[i].darker(), 2, true),
                new EmptyBorder(8, 15, 8, 15)
            ));
            
            JLabel labelGrup = new JLabel(namaGrup[i] + "   ·   " + kategoriGrup[i]);
            labelGrup.setFont(FONT_HEADER);
            labelGrup.setForeground(Color.WHITE);
            headerGrup.add(labelGrup, BorderLayout.WEST);
            kontainerCheckbox.add(headerGrup);

            // Panel daftar pertanyaan (gejala)
            JPanel panelListGejala = new JPanel();
            panelListGejala.setLayout(new BoxLayout(panelListGejala, BoxLayout.Y_AXIS));
            panelListGejala.setBackground(WARNA_KARTU);
            
            // PENGATURAN PADDING AGAR LEBIH RAPI (Atas, Kiri, Bawah, Kanan)
            panelListGejala.setBorder(new EmptyBorder(10, 30, 15, 15));

            for (int indexGejala : GRUP_INDEX_GEJALA[i]) {
                checkboxGejala[indexGejala] = new JCheckBox(DAFTAR_GEJALA[indexGejala]);
                checkboxGejala[indexGejala].setFont(FONT_BODY);
                checkboxGejala[indexGejala].setBackground(WARNA_KARTU);
                // Jarak antar checkbox
                checkboxGejala[indexGejala].setBorder(new EmptyBorder(6, 0, 6, 0));
                
                panelListGejala.add(checkboxGejala[indexGejala]);
            }
            kontainerCheckbox.add(panelListGejala);
        }

        JScrollPane scrollGejala = new JScrollPane(kontainerCheckbox);
        scrollGejala.setBorder(new LineBorder(new Color(200, 212, 230), 1));
        scrollGejala.getVerticalScrollBar().setUnitIncrement(16); // Agar scroll lebih mulus
        panelKiri.add(scrollGejala, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelTombol.setBackground(WARNA_BACKGROUND);
        
        JButton tombolDiagnosa = buatTombol("  Diagnosa  ", WARNA_UTAMA);
        JButton tombolReset = buatTombol("  Reset  ", WARNA_INFEKSI);
        
        tombolDiagnosa.addActionListener(e -> jalankanDiagnosa());
        tombolReset.addActionListener(e -> resetFormulir());
        
        panelTombol.add(tombolDiagnosa); 
        panelTombol.add(tombolReset);
        panelKiri.add(panelTombol, BorderLayout.SOUTH);

        // 7B. PANEL KANAN: Hasil Diagnosa
        JPanel panelKanan = new JPanel(new GridLayout(2, 1, 0, 10));
        panelKanan.setBackground(WARNA_BACKGROUND);
        panelKanan.add(buatKartuHasil(true));  // Kartu untuk Rule-Based
        panelKanan.add(buatKartuHasil(false)); // Kartu untuk Weighted System

        // Pemisah antara Kiri dan Kanan
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelKiri, panelKanan);
        splitPane.setDividerLocation(580);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);

        panelUtama.add(splitPane, BorderLayout.CENTER);
        return panelUtama;
    }

    // --- 8. PEMBUATAN UI: KARTU HASIL ---
    private JPanel buatKartuHasil(boolean isRuleBased) {
        JPanel kartu = new JPanel(new BorderLayout(0, 10));
        kartu.setBackground(WARNA_KARTU);
        kartu.setBorder(new CompoundBorder(
            new LineBorder(new Color(180, 180, 180), 2, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Header Kartu
        JPanel panelAtas = new JPanel(new GridLayout(2, 1, 0, 5));
        panelAtas.setBackground(WARNA_KARTU);
        
        String judulKartu = isRuleBased 
            ? "Pendekatan 1: Rule-Based  (min. " + MINIMAL_GEJALA_RULE_BASED + " gejala cocok)"
            : "Pendekatan 2: Weighted System  (threshold " + (int)(BATAS_THRESHOLD_WEIGHTED*100) + "%)";
            
        String subJudulKartu = isRuleBased
            ? "IF gejala_cocok >= " + MINIMAL_GEJALA_RULE_BASED + "  THEN diagnosa penyakit"
            : "Skor = Σ bobot_gejala_aktif  ;  diagnosa = skor tertinggi";

        JLabel labelJudul = new JLabel(judulKartu); 
        labelJudul.setFont(FONT_HEADER); 
        labelJudul.setForeground(WARNA_UTAMA);
        
        JLabel labelSubJudul = new JLabel(subJudulKartu);
        labelSubJudul.setFont(FONT_KECIL); 
        labelSubJudul.setForeground(Color.GRAY);
        
        panelAtas.add(labelJudul); 
        panelAtas.add(labelSubJudul);
        kartu.add(panelAtas, BorderLayout.NORTH);

        // Label Kesimpulan Hasil
        JLabel labelHasil = new JLabel("— Belum Didiagnosa —", SwingConstants.CENTER);
        labelHasil.setFont(new Font("Segoe UI", Font.BOLD, 16));
        labelHasil.setForeground(Color.GRAY);
        labelHasil.setOpaque(true);
        labelHasil.setBackground(new Color(240, 240, 240));
        labelHasil.setBorder(new EmptyBorder(10, 10, 10, 10));
        kartu.add(labelHasil, BorderLayout.SOUTH);

        // Area Detail Perhitungan
        JTextArea areaTeksDetail = new JTextArea("Pilih gejala lalu klik Diagnosa ...");
        areaTeksDetail.setFont(FONT_MONO); 
        areaTeksDetail.setEditable(false);
        areaTeksDetail.setLineWrap(true); 
        areaTeksDetail.setWrapStyleWord(true);
        areaTeksDetail.setBackground(new Color(250, 250, 250));
        areaTeksDetail.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollArea = new JScrollPane(areaTeksDetail);
        scrollArea.setBorder(new LineBorder(new Color(200, 200, 200), 1));
        kartu.add(scrollArea, BorderLayout.CENTER);

        // Assign komponen ke variabel global untuk diupdate nanti
        if (isRuleBased) { 
            labelHasilRuleBased = labelHasil; 
            textAreaHasilRule = areaTeksDetail; 
        } else { 
            labelHasilWeighted = labelHasil; 
            textAreaHasilWeighted = areaTeksDetail; 
        }

        return kartu;
    }

    // --- 9. PEMBUATAN UI: TAB RIWAYAT ---
    private JPanel buatTabRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(WARNA_BACKGROUND);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel judulTab = new JLabel("  Riwayat Percobaan Diagnosa");
        judulTab.setFont(FONT_HEADER); 
        judulTab.setForeground(WARNA_UTAMA);
        panel.add(judulTab, BorderLayout.NORTH);

        String[] kolomTabel = {"No.", "Gejala yang Dipilih", "Hasil Rule-Based", "Hasil Weighted", "Kategori"};
        modelTabelRiwayat = new DefaultTableModel(kolomTabel, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // Cegah edit sel tabel
        };
        
        JTable tabelRiwayat = new JTable(modelTabelRiwayat);
        tabelRiwayat.setFont(FONT_KECIL); 
        tabelRiwayat.setRowHeight(25);
        tabelRiwayat.getTableHeader().setFont(FONT_HEADER);
        tabelRiwayat.getTableHeader().setBackground(WARNA_UTAMA);
        tabelRiwayat.getTableHeader().setForeground(Color.WHITE);
        tabelRiwayat.setGridColor(new Color(220, 226, 238));

        // Pengaturan lebar kolom
        int[] lebarKolom = {40, 360, 160, 160, 120};
        for (int i = 0; i < lebarKolom.length; i++) {
            tabelRiwayat.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }

        JScrollPane scrollTabel = new JScrollPane(tabelRiwayat);
        scrollTabel.setBorder(new LineBorder(new Color(200, 210, 228), 1));
        panel.add(scrollTabel, BorderLayout.CENTER);

        // Tombol hapus riwayat
        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBawah.setBackground(WARNA_BACKGROUND);
        JButton tombolHapus = buatTombol("  Hapus Riwayat  ", WARNA_INFEKSI);
        tombolHapus.addActionListener(e -> { 
            modelTabelRiwayat.setRowCount(0); 
            jumlahPercobaan = 0; 
        });
        panelBawah.add(tombolHapus);
        
        panel.add(panelBawah, BorderLayout.SOUTH);
        return panel;
    }

    // --- 10. PEMBUATAN UI: TAB BASIS PENGETAHUAN ---
    private JPanel buatTabPengetahuan() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(WARNA_BACKGROUND);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel judulTab = new JLabel("  Dokumentasi Basis Pengetahuan Sistem Pakar");
        judulTab.setFont(FONT_HEADER); 
        judulTab.setForeground(WARNA_UTAMA);
        panel.add(judulTab, BorderLayout.NORTH);

        JTextArea areaDokumentasi = new JTextArea(teksBasisPengetahuan());
        areaDokumentasi.setFont(FONT_MONO); 
        areaDokumentasi.setEditable(false);
        areaDokumentasi.setBackground(new Color(248, 250, 255));

        JScrollPane scrollArea = new JScrollPane(areaDokumentasi);
        scrollArea.setBorder(new LineBorder(new Color(200, 210, 228), 1));
        panel.add(scrollArea, BorderLayout.CENTER);
        
        return panel;
    }

    // --- 11. LOGIKA UTAMA: PROSES DIAGNOSA ---
    private void jalankanDiagnosa() {
        boolean[] statusGejalaAktif = new boolean[DAFTAR_GEJALA.length];
        List<String> labelGejalaAktif = new ArrayList<>();

        // 1. Identifikasi gejala mana saja yang dicentang user
        for (int i = 0; i < DAFTAR_GEJALA.length; i++) {
            statusGejalaAktif[i] = checkboxGejala[i].isSelected();
            if (statusGejalaAktif[i]) {
                // Ambil teks sebelum tanda kurung agar lebih singkat
                String namaSingkat = DAFTAR_GEJALA[i].split("\\(")[0].trim();
                labelGejalaAktif.add(namaSingkat);
            }
        }

        // Validasi: Pastikan ada minimal 1 gejala dipilih
        if (labelGejalaAktif.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Silakan centang minimal satu gejala terlebih dahulu.",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Jalankan perhitungan berdasarkan kedua metode
        int indexHasilRule = hitungRuleBased(statusGejalaAktif, labelGejalaAktif);
        int indexHasilWeighted = hitungWeightedSystem(statusGejalaAktif, labelGejalaAktif);

        // 3. Simpan riwayat pengujian ke tabel
        simpanKeRiwayat(labelGejalaAktif, indexHasilRule, indexHasilWeighted);
    }

    /**
     * Algoritma 1: Berbasis Aturan (Rule-Based)
     */
    private int hitungRuleBased(boolean[] statusGejalaAktif, List<String> labelGejalaAktif) {
        int[] jumlahKecocokan = new int[4];
        
        // Hitung berapa banyak gejala yang cocok per penyakit
        for (int p = 0; p < 4; p++) {
            for (int index : GRUP_INDEX_GEJALA[p]) {
                if (statusGejalaAktif[index]) {
                    jumlahKecocokan[p]++;
                }
            }
        }

        // Cari penyakit dengan kecocokan terbanyak (dan harus memenuhi nilai minimum rule)
        int nilaiMaksimal = -1;
        int indexPenyakitTerpilih = -1;
        
        for (int i = 0; i < 4; i++) {
            if (jumlahKecocokan[i] >= MINIMAL_GEJALA_RULE_BASED && jumlahKecocokan[i] > nilaiMaksimal) { 
                nilaiMaksimal = jumlahKecocokan[i]; 
                indexPenyakitTerpilih = i; 
            }
        }

        // Format output teks
        StringBuilder output = new StringBuilder();
        output.append("=== DIAGNOSA – RULE-BASED ===\n\n");
        output.append("Gejala yang dialami (").append(labelGejalaAktif.size()).append("):\n");
        for (String gejala : labelGejalaAktif) {
            output.append("  • ").append(gejala).append("\n");
        }
        
        output.append("\nPencocokan Aturan (Syarat Minimal: ").append(MINIMAL_GEJALA_RULE_BASED).append(" gejala):\n");
        for (int i = 0; i < 4; i++) {
            int totalGejalaPenyakit = GRUP_INDEX_GEJALA[i].length;
            boolean memenuhiSyarat = jumlahKecocokan[i] >= MINIMAL_GEJALA_RULE_BASED;
            
            output.append(String.format("  %-16s : %d/%d gejala   %s\n",
                NAMA_PENYAKIT[i], 
                jumlahKecocokan[i], 
                totalGejalaPenyakit,
                memenuhiSyarat ? "[MEMENUHI]" : ""));
        }

        output.append("\nKesimpulan:\n");
        if (indexPenyakitTerpilih >= 0) {
            output.append("  DIAGNOSA : ").append(NAMA_PENYAKIT[indexPenyakitTerpilih]).append("\n");
            output.append("  KATEGORI : ").append(KATEGORI_PENYAKIT[indexPenyakitTerpilih]).append("\n");
            updateLabelKesimpulan(labelHasilRuleBased, NAMA_PENYAKIT[indexPenyakitTerpilih], KATEGORI_PENYAKIT[indexPenyakitTerpilih], WARNA_PENYAKIT[indexPenyakitTerpilih]);
        } else {
            output.append("  Tidak Teridentifikasi (Gejala tidak memenuhi syarat minimal).");
            updateLabelKesimpulanAbu(labelHasilRuleBased);
        }
        
        textAreaHasilRule.setText(output.toString());
        textAreaHasilRule.setCaretPosition(0);
        
        return indexPenyakitTerpilih;
    }

    /**
     * Algoritma 2: Sistem Pembobotan (Weighted System)
     */
    private int hitungWeightedSystem(boolean[] statusGejalaAktif, List<String> labelGejalaAktif) {
        double[] totalSkor = new double[4];
        
        // Jumlahkan bobot gejala yang aktif per penyakit
        for (int p = 0; p < 4; p++) {
            for (int index : GRUP_INDEX_GEJALA[p]) {
                if (statusGejalaAktif[index]) {
                    totalSkor[p] += BOBOT_GEJALA[index];
                }
            }
        }

        // Cari skor tertinggi
        double skorMaksimal = -1; 
        int indexPenyakitTerpilih = -1;
        
        for (int i = 0; i < 4; i++) {
            if (totalSkor[i] > skorMaksimal) { 
                skorMaksimal = totalSkor[i]; 
                indexPenyakitTerpilih = i; 
            }
        }

        // Format output teks
        StringBuilder output = new StringBuilder();
        output.append("=== DIAGNOSA – WEIGHTED SYSTEM ===\n\n");
        output.append("Perhitungan Skor Bobot:\n");
        
        for (int i = 0; i < 4; i++) {
            boolean lolosThreshold = totalSkor[i] >= BATAS_THRESHOLD_WEIGHTED;
            output.append(String.format("  %-16s : Skor %.2f (%d%%)  %s\n",
                NAMA_PENYAKIT[i], 
                totalSkor[i], 
                (int)(totalSkor[i] * 100),
                lolosThreshold ? "[LOLOS]" : ""));
        }
        
        output.append(String.format("\nBatas Threshold Minimum : %.0f%%\n", BATAS_THRESHOLD_WEIGHTED * 100));
        output.append("\nKesimpulan:\n");
        
        if (skorMaksimal >= BATAS_THRESHOLD_WEIGHTED) {
            output.append("  DIAGNOSA : ").append(NAMA_PENYAKIT[indexPenyakitTerpilih]).append("\n");
            output.append("  KATEGORI : ").append(KATEGORI_PENYAKIT[indexPenyakitTerpilih]).append("\n");
            updateLabelKesimpulan(labelHasilWeighted, NAMA_PENYAKIT[indexPenyakitTerpilih], KATEGORI_PENYAKIT[indexPenyakitTerpilih], WARNA_PENYAKIT[indexPenyakitTerpilih]);
        } else {
            output.append("  Tidak Teridentifikasi (Skor di bawah threshold).");
            updateLabelKesimpulanAbu(labelHasilWeighted);
            indexPenyakitTerpilih = -1; // Batalkan pilihan jika di bawah threshold
        }
        
        textAreaHasilWeighted.setText(output.toString());
        textAreaHasilWeighted.setCaretPosition(0);
        
        return indexPenyakitTerpilih;
    }

    private void simpanKeRiwayat(List<String> labelGejalaAktif, int indexRule, int indexWeighted) {
        jumlahPercobaan++;
        
        // Gabungkan list gejala menjadi satu string, potong jika terlalu panjang
        String ringkasanGejala = String.join(", ", labelGejalaAktif);
        if (ringkasanGejala.length() > 65) {
            ringkasanGejala = ringkasanGejala.substring(0, 62) + "...";
        }
        
        String hasilRule = (indexRule >= 0) ? NAMA_PENYAKIT[indexRule] : "Tidak Teridentifikasi";
        String hasilWeighted = (indexWeighted >= 0) ? NAMA_PENYAKIT[indexWeighted] : "Tidak Teridentifikasi";
        
        // Tentukan kategori dari salah satu hasil yang sukses
        String kategori = "-";
        if (indexRule >= 0) kategori = KATEGORI_PENYAKIT[indexRule];
        else if (indexWeighted >= 0) kategori = KATEGORI_PENYAKIT[indexWeighted];

        modelTabelRiwayat.addRow(new Object[]{jumlahPercobaan, ringkasanGejala, hasilRule, hasilWeighted, kategori});
    }

    // --- 12. METHOD UTILITAS / BANTUAN ---
    private void resetFormulir() {
        for (JCheckBox cb : checkboxGejala) cb.setSelected(false);
        updateLabelKesimpulanAbu(labelHasilRuleBased);
        updateLabelKesimpulanAbu(labelHasilWeighted);
        labelHasilRuleBased.setText("— Belum Didiagnosa —");
        labelHasilWeighted.setText("— Belum Didiagnosa —");
        textAreaHasilRule.setText("Pilih gejala lalu klik Diagnosa ...");
        textAreaHasilWeighted.setText("Pilih gejala lalu klik Diagnosa ...");
    }

    private void buatLabel(JPanel panel, String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks); 
        label.setFont(font); 
        label.setForeground(warna); 
        panel.add(label);
    }

    private JLabel buatLabelPill(String teks, Color warnaLatar) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        boolean terang = warnaLatar.equals(WARNA_AKSEN);
        label.setForeground(terang ? Color.BLACK : Color.WHITE);
        label.setOpaque(true); 
        label.setBackground(warnaLatar);
        label.setBorder(new CompoundBorder(
            new LineBorder(warnaLatar, 1, true), 
            new EmptyBorder(3, 9, 3, 9)
        ));
        return label;
    }

    private JButton buatTombol(String teks, Color warnaLatar) {
        JButton tombol = new JButton(teks);
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tombol.setBackground(warnaLatar);
        boolean terang = warnaLatar.equals(WARNA_AKSEN);
        tombol.setForeground(terang ? Color.BLACK : Color.WHITE);
        tombol.setOpaque(true);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setBorder(new EmptyBorder(10, 20, 10, 20));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    private void updateLabelKesimpulan(JLabel label, String penyakit, String kategori, Color warnaDasar) {
        label.setText(penyakit + "  [" + kategori + "]");
        label.setForeground(warnaDasar.darker());
        // Buat warna latar menjadi versi pastel yang sangat transparan dari warna utama
        label.setBackground(new Color(
            Math.min(warnaDasar.getRed()   + 200, 255),
            Math.min(warnaDasar.getGreen() + 200, 255),
            Math.min(warnaDasar.getBlue()  + 200, 255)
        ));
    }

    private void updateLabelKesimpulanAbu(JLabel label) {
        label.setText("Tidak Teridentifikasi");
        label.setForeground(new Color(130, 130, 130));
        label.setBackground(new Color(240, 240, 245));
    }

    private String teksBasisPengetahuan() {
        return "PENDEKATAN 1: RULE-BASED\n" +
               "----------------------------------------------------\n" +
               "Aturan umum: Jika gejala cocok >= " + MINIMAL_GEJALA_RULE_BASED + " maka diagnosa ditetapkan.\n\n" +
               "R1 [INFLUENZA]\n" +
               "IF Demam OR Batuk OR Pilek OR Sakit Tenggorokan\n" +
               "AND hitungan >= " + MINIMAL_GEJALA_RULE_BASED + " -> Influenza\n\n" +
               "R2 [DEMAM BERDARAH]\n" +
               "IF Demam Tinggi OR Nyeri Sendi OR Ruam Kulit OR Mual\n" +
               "AND hitungan >= " + MINIMAL_GEJALA_RULE_BASED + " -> Demam Berdarah\n\n" +
               "...\n\n" +
               "PENDEKATAN 2: WEIGHTED SYSTEM\n" +
               "----------------------------------------------------\n" +
               "Diagnosa berdasarkan total akumulasi bobot.\n" +
               "Syarat minimal (Threshold) = " + (int)(BATAS_THRESHOLD_WEIGHTED * 100) + "%.\n";
               // Teks ini disingkat agar bersih, dapat Anda kembalikan ke format panjang jika diperlukan.
    }

    // --- 13. METODE MAIN ---
    public static void main(String[] args) {
        try { 
            // Menggunakan tampilan native sistem operasi (Windows/Mac)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(() -> new SistemPakarPenyakit());
    }
}