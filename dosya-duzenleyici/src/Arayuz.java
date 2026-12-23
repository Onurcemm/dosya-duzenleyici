import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// Dosya duzenleyicinin penceresi. Asil isi Main'deki metotlar yapar, burasi sadece gosterir.
public class Arayuz {
    File klasor; // secilen klasor, henuz secilmediyse null
    int adet;    // tasinacak dosya sayisi

    final JFrame pencere = new JFrame("Dosya Düzenleyici");
    final JLabel klasorYazisi = new JLabel("Henüz klasör seçilmedi.");
    final JLabel durumYazisi = new JLabel(" ");
    final JButton secDugmesi = new JButton("Klasör seç…");
    final JButton duzenleDugmesi = new JButton("Düzenle");
    final JButton geriAlDugmesi = new JButton("Geri al");
    final JTextArea sonucAlani = new JTextArea();
    final DefaultTableModel liste = new DefaultTableModel(new String[]{"Dosya", "Gideceği klasör"}, 0) {
        @Override
        public boolean isCellEditable(int satir, int sutun) {
            return false;
        }
    };

    public static void main(String[] args) {
        // Swing pencereleri kendi is parcaciginda acilmali
        SwingUtilities.invokeLater(() -> new Arayuz().pencere.setVisible(true));
    }

    Arayuz() {
        JPanel ust = new JPanel(new BorderLayout(12, 0));
        ust.add(klasorYazisi, BorderLayout.CENTER);
        ust.add(secDugmesi, BorderLayout.EAST);

        JTable tablo = new JTable(liste);
        tablo.setRowHeight(24);
        tablo.setFillsViewportHeight(true);

        sonucAlani.setEditable(false);
        sonucAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane sonucKutusu = new JScrollPane(sonucAlani);
        sonucKutusu.setBorder(BorderFactory.createTitledBorder("Sonuç"));

        JSplitPane orta = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablo), sonucKutusu);
        orta.setBorder(null);
        orta.setDividerLocation(230);
        orta.setResizeWeight(0.6);

        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dugmeler.add(geriAlDugmesi);
        dugmeler.add(duzenleDugmesi);
        JPanel alt = new JPanel(new BorderLayout());
        alt.add(durumYazisi, BorderLayout.CENTER);
        alt.add(dugmeler, BorderLayout.EAST);

        JPanel icerik = new JPanel(new BorderLayout(0, 12));
        icerik.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        icerik.add(ust, BorderLayout.NORTH);
        icerik.add(orta, BorderLayout.CENTER);
        icerik.add(alt, BorderLayout.SOUTH);

        secDugmesi.addActionListener(olay -> klasorSec());
        duzenleDugmesi.addActionListener(olay -> onaylaVeDuzenle());
        geriAlDugmesi.addActionListener(olay -> geriAl());

        pencere.setContentPane(icerik);
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setMinimumSize(new Dimension(520, 400));
        pencere.setSize(680, 540);
        pencere.setLocationRelativeTo(null); // ekranin ortasinda ac
        yenile();
    }

    void klasorSec() {
        // Bu ayar Mac'in kendi secim penceresinde dosya yerine klasor sectirir
        System.setProperty("apple.awt.fileDialogForDirectories", "true");
        FileDialog secici = new FileDialog(pencere, "Klasör seç", FileDialog.LOAD);
        secici.setVisible(true);
        if (secici.getFile() != null) { // null: kullanici vazgecti
            klasorAc(new File(secici.getDirectory(), secici.getFile()));
        }
    }

    void klasorAc(File yeniKlasor) {
        klasor = yeniKlasor.getAbsoluteFile();
        sonucAlani.setText("");
        yenile();
    }

    // Listeyi, sayiyi ve dugmeleri klasorun su anki haline gore gunceller
    void yenile() {
        liste.setRowCount(0);
        adet = 0;
        File[] dosyalar = klasor == null ? null : klasor.listFiles();
        if (dosyalar != null) {
            Arrays.sort(dosyalar);
            for (File dosya : dosyalar) {
                if (Main.tasinabilir(dosya)) {
                    String hedef = Main.klasorBul(Main.uzantiBul(dosya.getName()));
                    liste.addRow(new Object[]{dosya.getName(), hedef});
                    adet++;
                }
            }
        }

        if (klasor == null) {
            durumYazisi.setText("Başlamak için bir klasör seç.");
        } else {
            klasorYazisi.setText(klasor.getPath());
            klasorYazisi.setToolTipText(klasor.getPath());
            if (dosyalar == null) {
                durumYazisi.setText("Bu klasör okunamadı.");
            } else if (adet == 0) {
                durumYazisi.setText("Taşınacak dosya yok.");
            } else {
                durumYazisi.setText(adet + " dosya taşınacak.");
            }
        }
        duzenleDugmesi.setEnabled(adet > 0);
        geriAlDugmesi.setEnabled(dosyalar != null);
    }

    void onaylaVeDuzenle() {
        yenile(); // liste acikken klasor degismis olabilir
        if (adet == 0) {
            return;
        }
        int cevap = JOptionPane.showConfirmDialog(pencere,
                adet + " dosya taşınacak, emin misin?\n" + klasor.getPath(),
                "Düzenle", JOptionPane.YES_NO_OPTION);
        if (cevap == JOptionPane.YES_OPTION) {
            duzenle();
        }
    }

    void duzenle() {
        // Onay pencerede alindi, Main'in (e/h) sorusuna "e" cevabini biz veriyoruz
        String cikti = ciktiyiYakala(() -> Main.duzenle(new Scanner("e\n"), klasor));
        String soru = "(e/h): ";
        int soruYeri = cikti.indexOf(soru);
        if (soruYeri != -1) {
            cikti = cikti.substring(soruYeri + soru.length());
        }
        sonucGoster(cikti);
    }

    void geriAl() {
        sonucGoster(ciktiyiYakala(() -> Main.geriAl(klasor)));
    }

    void sonucGoster(String metin) {
        sonucAlani.setText(metin);
        yenile();
    }

    // Main sonuclari ekrana yazdiriyor; is bitene kadar o yazilari terminal yerine metne toplar
    static String ciktiyiYakala(Runnable is) {
        PrintStream eskiCikis = System.out;
        ByteArrayOutputStream toplanan = new ByteArrayOutputStream();
        System.setOut(new PrintStream(toplanan, true, StandardCharsets.UTF_8));
        try {
            is.run();
        } finally {
            System.setOut(eskiCikis); // hata olsa bile eski haline getir
        }
        return toplanan.toString(StandardCharsets.UTF_8);
    }
}
