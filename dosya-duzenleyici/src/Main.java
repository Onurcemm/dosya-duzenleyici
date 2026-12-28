import java.util.ArrayList;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Main {
    // Kayit her zaman ayni yerde dursun: program nereden acilirsa acilsin geri alma calisir
    static final File KAYIT = new File(System.getProperty("user.home"), ".dosya-duzenleyici/tasima-kaydi.txt");

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        // Sag tik menusunden acilinca program secilen klasorun icinde baslar
        File seciliKlasor = null;
        if (args.length > 0 && args[0].equals("--bu-klasor")) {
            seciliKlasor = new File("").getAbsoluteFile();
            System.out.println("Klasor: " + seciliKlasor.getPath());
        }
        String secim;
        do {
            System.out.println("1) Duzenle");
            System.out.println("2) Geri al");
            System.out.println("3) Cikis");
            System.out.print("Seciminiz: ");
            secim = input.nextLine().trim();

            switch (secim) {
                case "1":
                    duzenle(input, seciliKlasor);
                    break;
                case "2":
                    geriAl(seciliKlasor);
                    break;
                case "3":
                    System.out.println("Başarıyla cikis yapıldı.");
                    break;
                default:
                    System.out.println("Hatali giris.");
            }
        } while (!secim.equals("3"));
    }

    public static String uzantiBul(String ad) {
        int nokta = ad.lastIndexOf(".");
        String uzanti;
        if (nokta == -1 || nokta == ad.length() - 1) {
            uzanti = "Uzantısız";
        } else {
            uzanti = ad.substring(nokta + 1).toLowerCase(Locale.ROOT);
        }
        return uzanti;
    }

    // Uzantiya gore dosyanin gidecegi klasorun adini verir, tanimadigi uzantida Diger, dokunulmayacaklarda null dondurur
    public static String klasorBul(String uzanti) {
        switch (uzanti) {
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "heic":
            case "webp":
            case "svg":
            case "bmp":
            case "tiff":
                return "Resimler";
            case "pdf":
            case "docx":
            case "txt":
            case "doc":
            case "xls":
            case "xlsx":
            case "ppt":
            case "pptx":
            case "csv":
            case "rtf":
            case "md":
                return "Belgeler";
            case "zip":
            case "rar":
            case "7z":
            case "tar":
            case "gz":
                return "Arsivler";
            case "mp3":
            case "wav":
            case "m4a":
            case "flac":
                return "Muzikler";
            case "mp4":
            case "mov":
            case "mkv":
            case "avi":
                return "Videolar";
            case "dmg":
            case "pkg":
            case "exe":
            case "msi":
            case "app":
                return "Kurulumlar";
            case "java":
            case "py":
            case "js":
            case "html":
            case "css":
            case "json":
            case "xml":
                return "Kodlar";
            case "crdownload":
            case "part":
            case "tmp":
            case "lnk":
            case "url":
                return null;
            default:
                return "Diger";
        }
    }

    // Gizli dosyalar ve klasorBul'un null dondurdugu turler (yarim inenler gibi) yerinde kalir
    // Klasorlerden sadece .app tasinir; programin kendisi ve Applications icindeki uygulamalar yerinde kalir
    public static boolean tasinabilir(File dosya) {
        if(dosya.isHidden()){
            return false;
        }
        String uzanti = uzantiBul(dosya.getName());
        if(dosya.isDirectory() && !uzanti.equals("app")){
            return false;
        }
        if(dosya.getName().equals("Dosya Duzenleyicisi.app")){
            return false;
        }
        if (uzanti.equals("app") && dosya.getParentFile().getName().equals("Applications")) {
            return false;
        }
        return klasorBul(uzanti) != null;
    }

    public static void kayitYaz(String satir) {
        KAYIT.getParentFile().mkdirs();
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(KAYIT, StandardCharsets.UTF_8, true))) {
            yazici.write(satir);
            yazici.newLine();
        } catch (IOException e) {
            System.out.println("Kayit yazilamadi: " + e.getMessage());
        }
    }

    // seciliKlasor null degilse sadece o klasorun tasimalari geri alinir
    public static void geriAl(File seciliKlasor) {
        if (!KAYIT.exists()) {
            System.out.println("Geri alinacak kayit yok.");
            return;
        }
        int geriAlinan = 0;
        int alinamayan = 0;
        ArrayList<String> kalanlar = new ArrayList<>(); // geri alinamayan kayitlar
        ArrayList<File> acilanKlasorler = new ArrayList<>(); // bosalirsa silinecek klasorler
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(KAYIT, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                String[] parcalar = satir.split(" -> ");
                if (parcalar.length != 2) {
                    System.out.println("Kayit anlasilamadi: " + satir);
                    kalanlar.add(satir);
                    continue;
                }
                File eskiDosya = new File(parcalar[0]);
                File yeniDosya = new File(parcalar[1]);
                if (seciliKlasor != null && !seciliKlasor.equals(eskiDosya.getParentFile())) {
                    kalanlar.add(satir); // baska klasorun kaydi, dokunma
                    continue;
                }
                // Sadece programin kendi klasorleri (Resimler gibi) silinmeye aday olur
                File hedefKlasor = yeniDosya.getParentFile();
                String klasorAdi = klasorBul(uzantiBul(yeniDosya.getName()));
                if (hedefKlasor != null && hedefKlasor.getName().equals(klasorAdi)
                        && !acilanKlasorler.contains(hedefKlasor)) {
                    acilanKlasorler.add(hedefKlasor);
                }
                try {
                    Files.move(yeniDosya.toPath(), eskiDosya.toPath());
                    System.out.println("Dosya geri alindi: " + eskiDosya.getName());
                    geriAlinan++;
                } catch (IOException e) {
                    // Bir dosya tasinamazsa digerlerine devam et, kaydini sakla
                    System.out.println("Geri alinamadi: " + eskiDosya.getName() + " (" + e.getMessage() + ")");
                    kalanlar.add(satir);
                    alinamayan++;
                }
            }
        } catch (IOException e) {
            System.out.println("Geri alma başarısız: " + e.getMessage());
            return;
        }

        try {
            Files.delete(KAYIT.toPath());
        } catch (IOException e) {
            System.out.println("Kayit silinemedi: " + e.getMessage());
            return;
        }
        for (String kalan : kalanlar) {
            kayitYaz(kalan);
        }
        bosKlasorleriSil(acilanKlasorler);

        System.out.println(geriAlinan + " dosya geri alindi.");
        if (alinamayan > 0) {
            System.out.println(alinamayan + " dosya geri alinamadi, kayitlari saklandi.");
        }
    }

    // Icinde herhangi bir sey (gizli dosya bile) olan klasore dokunmaz
    public static void bosKlasorleriSil(ArrayList<File> klasorler) {
        for (File klasor : klasorler) {
            String[] icindekiler = klasor.list();
            if (icindekiler != null && icindekiler.length == 0 && klasor.delete()) {
                System.out.println("Bos klasor silindi: " + klasor.getName());
            }
        }
    }

    // Hedefte ayni isimli dosya varsa foto (1).jpg, foto (2).jpg diye bos bir ad bulur
    public static File bosDosyaBul(File hedefKlasor, String ad){
        File aday = new File(hedefKlasor, ad);
        int nokta = ad.lastIndexOf(".");
        String govde = ad;
        String son = "";
        if(nokta != -1){
            govde = ad.substring(0,nokta);
            son = ad.substring(nokta);
        }
        int sayi = 1;
        while(aday.exists()){
            aday = new File(hedefKlasor,govde + " (" + sayi + ")" + son);
            sayi++;
        }
        return aday;

    }

    public static void duzenle(Scanner input, File seciliKlasor) {
        File klasor = seciliKlasor;
        if (klasor == null) {
            System.out.print("Klasor yolu: ");
            String yol = input.nextLine();
            if (yol.isBlank()) {
                System.out.println("Gecersiz giris!");
                return;
            }
            klasor = new File(yol).getAbsoluteFile();
        }
        File[] dosyalar = klasor.listFiles();
        if (dosyalar == null) {
            System.out.println("Bu klasor bulunmamakta.");
            return;
        }
        int adet = 0;
        for (File dosya : dosyalar) {
            if (tasinabilir(dosya)) {
                adet++;
            }
        }
        if (adet == 0) {
            System.out.println("Tasinacak dosya bulunmamakta.");
            return;
        }

        System.out.print(adet + " dosya taşınacak,emin misin?(e/h): ");
        String cevap = input.nextLine();
        if (!cevap.equalsIgnoreCase("e")) {
            System.out.println("Iptal edildi.");
            return;
        }
        for (File dosya : dosyalar) {
            if (!tasinabilir(dosya)) {
                continue;
            }
            String ad = dosya.getName();
            String uzanti = uzantiBul(ad);
            String klasorAdi = klasorBul(uzanti);
            System.out.println(ad + " -> " + klasorAdi);

            File hedefKlasor = new File(klasor, klasorAdi);
            hedefKlasor.mkdirs();
            File hedefDosya = bosDosyaBul(hedefKlasor, ad);

            try {
                Files.move(dosya.toPath(), hedefDosya.toPath());
                System.out.println("Dosya basariyla tasindi.");
                kayitYaz(dosya.getPath() + " -> " + hedefDosya.getPath());
            } catch (IOException e) {
                System.out.println("Tasinamadi: " + ad + " (" + e.getMessage() + ")");
            }
        }
    }
}