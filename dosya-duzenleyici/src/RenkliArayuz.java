import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.ToolTipManager;
import javax.swing.TransferHandler;
import javax.swing.UIManager;

public class RenkliArayuz {
    static final Color ZEMIN = new Color(0xE8E4FF);
    static final Color MASA = new Color(0xF6F4FF);
    static final Color MUREKKEP = new Color(0x1E1842);
    static final Color SOLUK = new Color(0x5D5784);
    static final Color[] RENKLER = {
            new Color(0xFF6F86), new Color(0x4F9DFF), new Color(0xFFC02E),
            new Color(0x3FD39A), new Color(0xC58BFF), new Color(0xFF9A4D), new Color(0x35C9D9), new Color( 0xA9A6C4)};

    static final boolean MAC = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac");

    static final int KART_EN = 92;
    static final int KART_BOY = 108;
    static final int UCUS_SURESI = 750; // milisaniye


    static class Kart {
        final String ad;
        final String hedef;
        final double egim;

        Kart(String ad, String hedef) {
            this.ad = ad;
            this.hedef = hedef;
            this.egim = (Math.abs(ad.hashCode() % 9) - 4) * 0.012;
        }
    }


    static class Cekmece {
        final String ad;
        final Color renk;
        int sayi;
        long ziplama;

        Cekmece(String ad, Color renk) {
            this.ad = ad;
            this.renk = renk;
        }
    }


    static class Ucus {
        final Kart kart;
        final int yer;
        final boolean iceri;
        final long baslangic;
        boolean sayildi;

        Ucus(Kart kart, int yer, boolean iceri, long baslangic) {
            this.kart = kart;
            this.yer = yer;
            this.iceri = iceri;
            this.baslangic = baslangic;
        }
    }

    static class Konfeti {
        double x, y, hizX, hizY, donus;
        Color renk;
    }

    File klasor;
    String sonCikti = "";
    boolean okunabilir;
    final ArrayList<Kart> kartlar = new ArrayList<>();
    final ArrayList<Cekmece> cekmeceler = new ArrayList<>();
    final ArrayList<Ucus> ucuslar = new ArrayList<>();
    final ArrayList<Konfeti> konfetiler = new ArrayList<>();
    long konfetiBasi;
    String bitisMesaji = "";
    boolean kutla;

    final JFrame pencere = new JFrame("Dosya Düzenleyici");
    final JLabel klasorYazisi = new JLabel();
    final JLabel durumYazisi = new JLabel();
    final Dugme secDugmesi = new Dugme("Klasör seç", Color.WHITE, MUREKKEP);
    final Dugme ayrintiDugmesi = new Dugme("Ayrıntılar", ZEMIN, MUREKKEP);
    final Dugme geriAlDugmesi = new Dugme("Geri al", Color.WHITE, MUREKKEP);
    final Dugme duzenleDugmesi = new Dugme("Düzenle", MUREKKEP, Color.WHITE);
    final Dugme vazgecDugmesi = new Dugme("Vazgeç", Color.WHITE, MUREKKEP);
    final Dugme onayDugmesi = new Dugme("Evet, taşı", RENKLER[3], MUREKKEP);
    final Masa masa = new Masa();
    final Timer saat = new Timer(16, olay -> kare());

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (!MAC) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    System.out.println("Sistem gorunumu yuklenemedi: " + e.getMessage());
                }
            }
            new RenkliArayuz().pencere.setVisible(true);
        });
    }

    RenkliArayuz() {
        cekmeceBul("Resimler");
        cekmeceBul("Belgeler");
        cekmeceBul("Arsivler");

        JLabel baslik = new JLabel("Dosya Düzenleyici");
        baslik.setFont(yaziTipi(30, true));
        baslik.setForeground(MUREKKEP);
        klasorYazisi.setFont(yaziTipi(14, false));
        klasorYazisi.setForeground(SOLUK);
        durumYazisi.setFont(yaziTipi(16, false));
        durumYazisi.setForeground(MUREKKEP);

        JPanel yazilar = new JPanel(new BorderLayout(0, 2));
        yazilar.setOpaque(false);
        yazilar.add(baslik, BorderLayout.NORTH);
        yazilar.add(klasorYazisi, BorderLayout.SOUTH);
        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        sag.setOpaque(false);
        sag.add(secDugmesi);
        JPanel ust = new JPanel(new BorderLayout(16, 0));
        ust.setOpaque(false);
        ust.add(yazilar, BorderLayout.CENTER);
        ust.add(sag, BorderLayout.EAST);

        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        dugmeler.setOpaque(false);
        for (Dugme dugme : new Dugme[]{ayrintiDugmesi, geriAlDugmesi, duzenleDugmesi, vazgecDugmesi, onayDugmesi}) {
            dugmeler.add(dugme);
        }
        JPanel alt = new JPanel(new BorderLayout(16, 0));
        alt.setOpaque(false);
        alt.add(durumYazisi, BorderLayout.CENTER);
        alt.add(dugmeler, BorderLayout.EAST);

        JPanel icerik = new JPanel(new BorderLayout(0, 18));
        icerik.setBackground(ZEMIN);
        icerik.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        icerik.add(ust, BorderLayout.NORTH);
        icerik.add(masa, BorderLayout.CENTER);
        icerik.add(alt, BorderLayout.SOUTH);

        secDugmesi.addActionListener(olay -> klasorSec());
        duzenleDugmesi.addActionListener(olay -> onayIste());
        vazgecDugmesi.addActionListener(olay -> yenile());
        onayDugmesi.addActionListener(olay -> duzenle());
        geriAlDugmesi.addActionListener(olay -> geriAl());
        ayrintiDugmesi.addActionListener(olay -> ayrintiGoster());

        pencere.setContentPane(icerik);
        pencere.getRootPane().setTransferHandler(new KlasorBirakma());
        pencere.setIconImages(Arrays.asList(simge(16), simge(32), simge(64), simge(256)));
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setMinimumSize(new Dimension(960, 580));
        pencere.setSize(980, 720);
        pencere.setLocationRelativeTo(null);
        yenile();
    }

    // ---------- KLASOR ----------

    void klasorSec() {
        if (MAC) {
            System.setProperty("apple.awt.fileDialogForDirectories", "true");
            FileDialog secici = new FileDialog(pencere, "Klasör seç", FileDialog.LOAD);
            secici.setVisible(true);
            if (secici.getFile() != null) {
                klasorAc(new File(secici.getDirectory(), secici.getFile()));
            }
            return;
        }
        JFileChooser secici = new JFileChooser(klasor);
        secici.setDialogTitle("Klasör seç");
        secici.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (secici.showDialog(pencere, "Bu klasörü seç") == JFileChooser.APPROVE_OPTION) {
            klasorAc(secici.getSelectedFile());
        }
    }

    void klasorAc(File yeniKlasor) {
        klasor = yeniKlasor.getAbsoluteFile();
        sonCikti = "";
        yenile();
    }

    void yenile() {
        ucuslar.clear();
        kartlar.clear();
        File[] dosyalar = klasor == null ? null : klasor.listFiles();
        okunabilir = dosyalar != null;
        int kalan = 0;
        if (dosyalar != null) {
            Arrays.sort(dosyalar);
            for (File dosya : dosyalar) {
                if (Main.tasinabilir(dosya)) {
                    String hedef = Main.klasorBul(Main.uzantiBul(dosya.getName()));
                    cekmeceBul(hedef);
                    kartlar.add(new Kart(dosya.getName(), hedef));
                } else if (dosya.isFile() && !dosya.isHidden()) {
                    kalan++;
                }
            }
        }
        for (Cekmece cekmece : cekmeceler) {
            cekmece.sayi = klasor == null ? 0 : dosyaSay(new File(klasor, cekmece.ad));
        }

        klasorYazisi.setText(klasor == null ? "Dağınık klasörünü seç, gerisini bana bırak." : klasor.getPath());
        if (klasor == null) {
            durumYazisi.setText("Başlamak için bir klasör seç.");
        } else if (!okunabilir) {
            durumYazisi.setText("Bu klasör okunamadı.");
        } else if (kartlar.isEmpty()) {
            durumYazisi.setText("Taşınacak dosya yok.");
        } else {
            durumYazisi.setText(kartlar.size() + " dosya taşınmaya hazır"
                    + (kalan > 0 ? ", " + kalan + " dosya yerinde kalacak." : "."));
        }
        dugmeleriAyarla(false);
        masa.repaint();
    }

    Cekmece cekmeceBul(String ad) {
        for (Cekmece cekmece : cekmeceler) {
            if (cekmece.ad.equals(ad)) {
                return cekmece;
            }
        }
        // klasorBul'a yeni bir grup eklenirse burada kendiliginden rengini alir
        Cekmece yeni = new Cekmece(ad, RENKLER[cekmeceler.size() % RENKLER.length]);
        cekmeceler.add(yeni);
        return yeni;
    }

    static int dosyaSay(File dizin) {
        File[] icindekiler = dizin.listFiles();
        int adet = 0;
        if (icindekiler != null) {
            for (File dosya : icindekiler) {
                if (!dosya.isHidden() && (dosya.isFile() || Main.uzantiBul(dosya.getName()).equals("app"))){
                    adet++;
                }
            }
        }
        return adet;
    }

    void dugmeleriAyarla(boolean onayBekliyor) {
        boolean ucuyor = !ucuslar.isEmpty();
        ayrintiDugmesi.setVisible(!onayBekliyor && !sonCikti.isEmpty());
        geriAlDugmesi.setVisible(!onayBekliyor);
        duzenleDugmesi.setVisible(!onayBekliyor);
        vazgecDugmesi.setVisible(onayBekliyor);
        onayDugmesi.setVisible(onayBekliyor);
        secDugmesi.setEnabled(!ucuyor && !onayBekliyor);
        ayrintiDugmesi.setEnabled(!ucuyor);
        geriAlDugmesi.setEnabled(!ucuyor && okunabilir);
        duzenleDugmesi.setEnabled(!ucuyor && !kartlar.isEmpty());
    }

    // ---------- ISLEMLER ----------

    void onayIste() {
        yenile(); // pencere acikken klasor degismis olabilir
        if (kartlar.isEmpty()) {
            return;
        }
        durumYazisi.setText(kartlar.size() + " dosya taşınacak, emin misin?");
        dugmeleriAyarla(true);
        vazgecDugmesi.requestFocusInWindow();
    }

    void duzenle() {
        // Onay pencerede alindi, Main'in (e/h) sorusuna "e" cevabini biz veriyoruz
        String cikti = Arayuz.ciktiyiYakala(() -> Main.duzenle(new Scanner("e\n"), klasor));
        String soru = "(e/h): ";
        int soruYeri = cikti.indexOf(soru);
        sonCikti = soruYeri == -1 ? cikti : cikti.substring(soruYeri + soru.length());

        long simdi = System.currentTimeMillis();
        long ara = Math.min(80, 1000 / Math.max(1, kartlar.size()));
        int tasinan = 0;
        for (int i = 0; i < kartlar.size(); i++) {
            Kart kart = kartlar.get(i);
            boolean gitti = !new File(klasor, kart.ad).exists()
                    && new File(new File(klasor, kart.hedef), kart.ad).exists();
            if (gitti) {
                ucuslar.add(new Ucus(kart, i, true, simdi + tasinan * ara));
                tasinan++;
            }
        }
        int tasinamayan = kartlar.size() - tasinan;
        bitisMesaji = tasinan + " dosya yerini buldu."
                + (tasinamayan > 0 ? " " + tasinamayan + " dosya taşınamadı, Ayrıntılar'a bak." : "");
        kutla = tasinan > 0 && tasinamayan == 0;
        ucusuBaslat("Dosyalar yerlerine gidiyor…");
    }

    void geriAl() {
        yenile();
        HashSet<String> oncekiler = new HashSet<>();
        for (Kart kart : kartlar) {
            oncekiler.add(kart.ad);
        }
        int[] oncekiSayilar = new int[cekmeceler.size()];
        for (int i = 0; i < oncekiSayilar.length; i++) {
            oncekiSayilar[i] = cekmeceler.get(i).sayi;
        }

        sonCikti = Arayuz.ciktiyiYakala(() -> Main.geriAl(klasor));
        yenile();
        // Sayilar eski halinden baslasin, dosyalar ciktikca azalsin
        for (int i = 0; i < oncekiSayilar.length; i++) {
            cekmeceler.get(i).sayi = oncekiSayilar[i];
        }

        ArrayList<Integer> donenler = new ArrayList<>();
        for (int i = 0; i < kartlar.size(); i++) {
            if (!oncekiler.contains(kartlar.get(i).ad)) {
                donenler.add(i);
            }
        }
        long simdi = System.currentTimeMillis();
        long ara = Math.min(80, 1000 / Math.max(1, donenler.size()));
        for (int i = 0; i < donenler.size(); i++) {
            int yer = donenler.get(i);
            ucuslar.add(new Ucus(kartlar.get(yer), yer, false, simdi + i * ara));
        }
        kutla = false;
        if (sonCikti.contains("Geri alinamadi") || sonCikti.contains("başarısız") || sonCikti.contains("silinemedi")) {
            bitisMesaji = donenler.size() + " dosya geri döndü, bazıları dönemedi. Ayrıntılar'a bak.";
        } else if (donenler.isEmpty()) {
            bitisMesaji = "Bu klasörde geri alınacak bir şey yok.";
        } else {
            bitisMesaji = donenler.size() + " dosya eski yerine döndü.";
        }
        ucusuBaslat("Dosyalar geri dönüyor…");
    }

    void ucusuBaslat(String mesaj) {
        durumYazisi.setText(mesaj);
        dugmeleriAyarla(false);
        saat.start();
    }

    void ayrintiGoster() {
        JTextArea alan = new JTextArea(sonCikti, 14, 52);
        alan.setEditable(false);
        alan.setCaretPosition(0);
        JOptionPane.showMessageDialog(pencere, new JScrollPane(alan), "Ayrıntılar", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- ANIMASYON ----------

    // Saniyede yaklasik 60 kez calisir, is bitince kendini durdurur
    void kare() {
        long simdi = System.currentTimeMillis();
        boolean havadaVar = false;
        for (Ucus ucus : ucuslar) {
            long gecen = simdi - ucus.baslangic;
            // Iceri girerken varinca, disari cikarken kalkinca say
            if (!ucus.sayildi && gecen >= (ucus.iceri ? UCUS_SURESI : 0)) {
                ucus.sayildi = true;
                Cekmece cekmece = cekmeceBul(ucus.kart.hedef);
                cekmece.sayi = Math.max(0, cekmece.sayi + (ucus.iceri ? 1 : -1));
                cekmece.ziplama = simdi;
            }
            havadaVar |= gecen < UCUS_SURESI;
        }

        if (!havadaVar && !bitisMesaji.isEmpty()) {
            yenile(); // ekrandaki son durum her zaman diskten gelir
            durumYazisi.setText(bitisMesaji);
            bitisMesaji = "";
            if (kutla) {
                konfetiAt(simdi);
            }
        }
        for (Konfeti parca : konfetiler) {
            parca.x += parca.hizX;
            parca.y += parca.hizY;
            parca.hizY += 0.35; // yer cekimi
            parca.donus += 0.15;
        }
        if (simdi - konfetiBasi > 1800) {
            konfetiler.clear();
        }

        boolean ziplayanVar = false;
        for (Cekmece cekmece : cekmeceler) {
            ziplayanVar |= simdi - cekmece.ziplama < 300;
        }
        masa.repaint();
        if (!havadaVar && konfetiler.isEmpty() && !ziplayanVar) {
            saat.stop();
        }
    }

    void konfetiAt(long simdi) {
        konfetiBasi = simdi;
        Random rastgele = new Random();
        for (int i = 0; i < 90; i++) {
            Konfeti parca = new Konfeti();
            Point2D cikis = masa.cekmeceMerkezi(cekmeceler.get(i % cekmeceler.size()).ad);
            parca.x = cikis.getX();
            parca.y = cikis.getY() - 60;
            parca.hizX = (rastgele.nextDouble() - 0.5) * 9;
            parca.hizY = -6 - rastgele.nextDouble() * 8;
            parca.donus = rastgele.nextDouble() * 6;
            parca.renk = RENKLER[rastgele.nextInt(RENKLER.length)];
            konfetiler.add(parca);
        }
    }

    // ---------- CIZIM ----------

    static Font yaziTipi(int boyut, boolean kalin) {
        String aday = MAC ? "Avenir Next" : kalin ? "Segoe UI Black" : "Segoe UI Semibold";
        Font font = new Font(aday, MAC && kalin ? Font.BOLD : Font.PLAIN, boyut);
        if (!font.getFamily().equals(Font.DIALOG)) { // Dialog donerse o yazi tipi kurulu degil
            return font;
        }
        return new Font(Font.SANS_SERIF, kalin ? Font.BOLD : Font.PLAIN, boyut);
    }

    static Graphics2D hazirla(Graphics g) {
        Graphics2D c = (Graphics2D) g.create();
        c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        c.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return c;
    }

    static Color koyu(Color renk) {
        return new Color(renk.getRed() * 4 / 5, renk.getGreen() * 4 / 5, renk.getBlue() * 4 / 5);
    }

    static String kisalt(String metin, FontMetrics olcu, int en) {
        if (olcu.stringWidth(metin) <= en) {
            return metin;
        }
        int son = metin.length();
        while (son > 1 && olcu.stringWidth(metin.substring(0, son) + "…") > en) {
            son--;
        }
        return metin.substring(0, son) + "…";
    }

    static Image simge(int boyut) {
        BufferedImage resim = new BufferedImage(boyut, boyut, BufferedImage.TYPE_INT_ARGB);
        Graphics2D c = hazirla(resim.getGraphics());
        c.scale(boyut / 64.0, boyut / 64.0);
        c.setColor(MUREKKEP);
        c.fill(new RoundRectangle2D.Double(0, 0, 64, 64, 18, 18));
        for (int i = 0; i < 3; i++) {
            c.setColor(RENKLER[i]);
            c.fill(new RoundRectangle2D.Double(12 + i * 3, 12 + i * 11, 40 - i * 6, 18, 8, 8));
        }
        c.dispose();
        return resim;
    }

    // Ortadaki cizim alani: ustte dosyalar, altta renkli klasorler
    class Masa extends JComponent {
        static final int CEKMECE_BOY = 136;

        Masa() {
            ToolTipManager.sharedInstance().registerComponent(this);
        }

        int dosyaAlani() {
            return getHeight() - CEKMECE_BOY - 26;
        }

        int sutun() {
            return Math.max(1, (getWidth() - 24) / (KART_EN + 18));
        }

        int kapasite() {
            return sutun() * Math.max(1, (dosyaAlani() - 16) / (KART_BOY + 14));
        }

        // Sigmayan kartlar son yerdeki "+N" kartinda toplanir
        int gorunenKart() {
            return kartlar.size() <= kapasite() ? kartlar.size() : kapasite() - 1;
        }

        Point2D kartMerkezi(int yer) {
            int gorunenYer = Math.min(yer, kapasite() - 1);
            int adim = KART_EN + 18;
            double bosluk = (getWidth() - sutun() * adim) / 2.0;
            return new Point2D.Double(
                    bosluk + (gorunenYer % sutun()) * adim + adim / 2.0,
                    18 + (gorunenYer / sutun()) * (KART_BOY + 14) + KART_BOY / 2.0);
        }

        double cekmeceEn() {
            return (getWidth() - 16.0 * (cekmeceler.size() - 1)) / cekmeceler.size();
        }

        Point2D cekmeceMerkezi(String ad) {
            int sira = cekmeceler.indexOf(cekmeceBul(ad));
            return new Point2D.Double(sira * (cekmeceEn() + 16) + cekmeceEn() / 2, getHeight() - 50);
        }

        @Override
        public String getToolTipText(MouseEvent olay) {
            for (int i = 0; i < gorunenKart(); i++) {
                Point2D m = kartMerkezi(i);
                if (Math.abs(m.getX() - olay.getX()) < KART_EN / 2.0
                        && Math.abs(m.getY() - olay.getY()) < KART_BOY / 2.0) {
                    return kartlar.get(i).ad + " → " + kartlar.get(i).hedef;
                }
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D c = hazirla(g);
            long simdi = System.currentTimeMillis();
            c.setColor(MASA);
            c.fill(new RoundRectangle2D.Double(0, 0, getWidth(), dosyaAlani(), 28, 28));

            if (kartlar.isEmpty()) {
                bosMasaCiz(c);
            }
            HashSet<Kart> ucanlar = new HashSet<>();
            for (Ucus ucus : ucuslar) {
                ucanlar.add(ucus.kart);
            }
            for (int i = 0; i < gorunenKart(); i++) {
                Kart kart = kartlar.get(i);
                if (!ucanlar.contains(kart)) {
                    kartCiz(c, kart, kartMerkezi(i), 1, kart.egim);
                }
            }
            if (kartlar.size() > gorunenKart() && ucuslar.isEmpty()) {
                fazlaCiz(c, kartlar.size() - gorunenKart());
            }

            // Ucan kart arka kapak ile on kapak arasinda cizilir, boylece klasorun icine girer
            for (int i = 0; i < cekmeceler.size(); i++) {
                arkaKapakCiz(c, i);
            }
            for (Ucus ucus : ucuslar) {
                ucusCiz(c, ucus, simdi);
            }
            for (int i = 0; i < cekmeceler.size(); i++) {
                onKapakCiz(c, i, simdi);
            }
            for (Konfeti parca : konfetiler) {
                AffineTransform eski = c.getTransform();
                c.translate(parca.x, parca.y);
                c.rotate(parca.donus);
                c.setColor(parca.renk);
                c.fillRect(-5, -3, 10, 6);
                c.setTransform(eski);
            }
            c.dispose();
        }

        void bosMasaCiz(Graphics2D c) {
            boolean secili = klasor != null;
            String buyuk = !secili ? "Klasörünü buraya bırak" : okunabilir ? "Masa tertemiz" : "Bu klasör açılamadı";
            String kucuk = !secili ? "ya da sağ üstten seç"
                    : okunabilir ? "Burada taşınacak dosya yok" : "Başka bir klasör dene";
            if (!secili) {
                c.setColor(new Color(0xB9B0EE));
                c.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1,
                        new float[]{9, 9}, 0));
                c.draw(new RoundRectangle2D.Double(14, 14, getWidth() - 28, dosyaAlani() - 28, 20, 20));
            }
            int orta = dosyaAlani() / 2;
            c.setColor(MUREKKEP);
            c.setFont(yaziTipi(26, true));
            ortala(c, buyuk, getWidth() / 2.0, orta);
            c.setColor(SOLUK);
            c.setFont(yaziTipi(15, false));
            ortala(c, kucuk, getWidth() / 2.0, orta + 28);
        }

        void ortala(Graphics2D c, String metin, double x, double y) {
            c.drawString(metin, (float) (x - c.getFontMetrics().stringWidth(metin) / 2.0), (float) y);
        }

        void kartCiz(Graphics2D c, Kart kart, Point2D merkez, double olcek, double aci) {
            AffineTransform eski = c.getTransform();
            c.translate(merkez.getX(), merkez.getY());
            c.rotate(aci);
            c.scale(olcek, olcek);
            c.translate(-KART_EN / 2.0, -KART_BOY / 2.0);
            Color renk = cekmeceBul(kart.hedef).renk;

            int kivrim = 20;
            Path2D kagit = new Path2D.Double(); // sag ust kosesi kivrik kagit
            kagit.moveTo(8, 0);
            kagit.lineTo(KART_EN - kivrim, 0);
            kagit.lineTo(KART_EN, kivrim);
            kagit.lineTo(KART_EN, KART_BOY - 8);
            kagit.quadTo(KART_EN, KART_BOY, KART_EN - 8, KART_BOY);
            kagit.lineTo(8, KART_BOY);
            kagit.quadTo(0, KART_BOY, 0, KART_BOY - 8);
            kagit.lineTo(0, 8);
            kagit.quadTo(0, 0, 8, 0);
            c.translate(0, 3);
            c.setColor(new Color(30, 24, 66, 28));
            c.fill(kagit);
            c.translate(0, -3);
            c.setColor(Color.WHITE);
            c.fill(kagit);
            Path2D kose = new Path2D.Double();
            kose.moveTo(KART_EN - kivrim, 0);
            kose.lineTo(KART_EN, kivrim);
            kose.lineTo(KART_EN - kivrim, kivrim);
            kose.closePath();
            c.setColor(renk);
            c.fill(kose);

            c.fill(new RoundRectangle2D.Double(10, 34, KART_EN - 20, 32, 10, 10));
            c.setColor(MUREKKEP);
            c.setFont(yaziTipi(15, true));
            ortala(c, Main.uzantiBul(kart.ad).toUpperCase(Locale.ROOT), KART_EN / 2.0, 55);
            c.setFont(yaziTipi(12, false));
            ortala(c, kisalt(kart.ad, c.getFontMetrics(), KART_EN - 14), KART_EN / 2.0, 89);
            c.setTransform(eski);
        }

        void fazlaCiz(Graphics2D c, int fazla) {
            Point2D m = kartMerkezi(kapasite() - 1);
            c.setColor(ZEMIN);
            c.fill(new RoundRectangle2D.Double(m.getX() - KART_EN / 2.0, m.getY() - KART_BOY / 2.0,
                    KART_EN, KART_BOY, 16, 16));
            c.setColor(MUREKKEP);
            c.setFont(yaziTipi(22, true));
            ortala(c, "+" + fazla, m.getX(), m.getY() + 2);
            c.setFont(yaziTipi(12, false));
            ortala(c, "dosya daha", m.getX(), m.getY() + 22);
        }

        void ucusCiz(Graphics2D c, Ucus ucus, long simdi) {
            double t = (simdi - ucus.baslangic) / (double) UCUS_SURESI;
            if (t >= 1 && ucus.iceri || t < 0 && !ucus.iceri) {
                return; // klasorun icinde, gorunmez
            }
            t = Math.max(0, Math.min(1, t));
            t = t * t * (3 - 2 * t); // yavas basla, yavas bitir
            double yol = ucus.iceri ? t : 1 - t; // 0: masada, 1: klasorde
            Point2D a = kartMerkezi(ucus.yer);
            Point2D b = cekmeceMerkezi(ucus.kart.hedef);
            double tepeX = (a.getX() + b.getX()) / 2;
            double tepeY = Math.min(a.getY(), b.getY()) - 70;
            double k = 1 - yol;
            Point2D yer = new Point2D.Double( // iki nokta arasinda yay cizen egri
                    k * k * a.getX() + 2 * k * yol * tepeX + yol * yol * b.getX(),
                    k * k * a.getY() + 2 * k * yol * tepeY + yol * yol * b.getY());
            double yon = b.getX() >= a.getX() ? 1 : -1;
            kartCiz(c, ucus.kart, yer, 1 - 0.4 * yol, ucus.kart.egim + yon * 0.5 * Math.sin(Math.PI * yol));
        }

        void arkaKapakCiz(Graphics2D c, int sira) {
            double en = cekmeceEn();
            double x = sira * (en + 16);
            double y = getHeight() - CEKMECE_BOY;
            c.setColor(koyu(cekmeceler.get(sira).renk));
            c.fill(new RoundRectangle2D.Double(x, y, en * 0.42, 50, 20, 20)); // klasorun kulagi
            c.fill(new RoundRectangle2D.Double(x, y + 16, en, CEKMECE_BOY - 16, 24, 24));
        }

        void onKapakCiz(Graphics2D c, int sira, long simdi) {
            Cekmece cekmece = cekmeceler.get(sira);
            double en = cekmeceEn();
            double x = sira * (en + 16);
            // Dosya girince kapak kisa bir an asagi esner
            double gecen = Math.min(1, (simdi - cekmece.ziplama) / 300.0);
            double esneme = 9 * Math.sin(Math.PI * gecen);
            double y = getHeight() - CEKMECE_BOY + 34 + esneme;
            c.setColor(cekmece.renk);
            c.fill(new RoundRectangle2D.Double(x, y, en, getHeight() - y, 24, 24));
            c.setColor(MUREKKEP);
            c.setFont(yaziTipi(14, true));
            c.drawString(cekmece.ad, (float) x + 12, (float) y + 32);
            c.setFont(yaziTipi(32, true));
            String sayi = String.valueOf(cekmece.sayi);
            c.drawString(sayi, (float) (x + en - 12 - c.getFontMetrics().stringWidth(sayi)), (float) y + 82);
        }
    }

    // Yuvarlak kenarli renkli dugme
    static class Dugme extends JButton {
        final Color zemin;

        Dugme(String metin, Color zemin, Color yazi) {
            super(metin);
            this.zemin = zemin;
            setForeground(yazi);
            setFont(yaziTipi(15, false));
            setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 22));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics olcu = getFontMetrics(getFont());
            return new Dimension(olcu.stringWidth(getText()) + 44, olcu.getHeight() + 22);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D c = hazirla(g);
            Color renk = zemin;
            if (!isEnabled()) {
                renk = new Color(0xD5CFF3);
            } else if (getModel().isPressed() || getModel().isRollover()) {
                renk = zemin.equals(MUREKKEP) ? new Color(0x3A3170) : new Color(
                        zemin.getRed() * 19 / 20, zemin.getGreen() * 19 / 20, zemin.getBlue() * 19 / 20);
            }
            c.setColor(renk);
            c.fill(new RoundRectangle2D.Double(3, 3, getWidth() - 6, getHeight() - 6, 22, 22));
            if (isFocusOwner()) { // klavyeyle gezen nerede oldugunu gorsun
                c.setColor(RENKLER[1]);
                c.setStroke(new BasicStroke(2.5f));
                c.draw(new RoundRectangle2D.Double(1.5, 1.5, getWidth() - 3, getHeight() - 3, 25, 25));
            }
            c.setColor(isEnabled() ? getForeground() : SOLUK);
            c.setFont(getFont());
            FontMetrics olcu = c.getFontMetrics();
            c.drawString(getText(), (getWidth() - olcu.stringWidth(getText())) / 2f,
                    (getHeight() - olcu.getHeight()) / 2f + olcu.getAscent());
            c.dispose();
        }
    }

    // Pencereye surukleyip birakilan klasoru acar
    class KlasorBirakma extends TransferHandler {
        @Override
        public boolean canImport(TransferSupport destek) {
            return secDugmesi.isEnabled() && destek.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
        }

        @Override
        public boolean importData(TransferSupport destek) {
            if (!canImport(destek)) {
                return false;
            }
            try {
                List<?> birakilanlar = (List<?>) destek.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                File ilk = (File) birakilanlar.get(0);
                if (!ilk.isDirectory()) {
                    durumYazisi.setText("Dosya değil, klasör bırakmalısın.");
                    return false;
                }
                klasorAc(ilk);
                return true;
            } catch (Exception e) {
                durumYazisi.setText("Bırakılan klasör okunamadı.");
                return false;
            }
        }
    }
}
