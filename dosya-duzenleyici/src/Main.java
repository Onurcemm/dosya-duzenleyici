import java.util.ArrayList;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import java.nio.file.Files;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        String secim;
        do {
            System.out.println("1) Duzenle");
            System.out.println("2) Geri al");
            System.out.println("3) Cikis");
            System.out.print("Seciminiz: ");
            secim = input.nextLine().trim();

            switch (secim) {
                case "1":
                    duzenle(input);
                    break;
                case "2":
                    geriAl();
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
        if (nokta == -1) {
            uzanti = "Uzantısız";
        } else {
            uzanti = ad.substring(nokta + 1).toLowerCase(Locale.ROOT);
        }
        return uzanti;
    }

    // Uzantiya gore dosyanin gidecegi klasorun adini verir
    public static String klasorBul(String uzanti) {
        switch (uzanti) {
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
                return "Resimler";
            case "pdf":
            case "docx":
            case "txt":
                return "Belgeler";
            case "zip":
            case "rar":
                return "Arsivler";
            default:
                return uzanti;
        }
    }

    public static void kayitYaz(String satir) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter("tasima-kaydi.txt", true))) {
            yazici.write(satir);
            yazici.newLine();
        } catch (IOException e) {
            System.out.println("Kayit yazilamadi: " + e.getMessage());
        }
    }

    public static void geriAl() {
        ArrayList<String> kalanlar = new ArrayList<>(); // geri alinamayan kayitlar
        try (BufferedReader okuyucu = new BufferedReader(new FileReader("tasima-kaydi.txt"))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                String[] parcalar = satir.split(" -> ");
                if (parcalar.length != 2) {
                    System.out.println("Kayit anlasilamadi: " + satir);
                    kalanlar.add(satir);
                    continue;
                }
                System.out.println("Eski: " + parcalar[0] + " | Yeni: " + parcalar[1]);
                File eskiDosya = new File(parcalar[0]);
                File yeniDosya = new File(parcalar[1]);
                try {
                    Files.move(yeniDosya.toPath(), eskiDosya.toPath());
                    System.out.println("Dosya geri alindi: " + eskiDosya.getName());
                } catch (IOException e) {
                    // Bir dosya tasinamazsa digerlerine devam et, kaydini sakla
                    System.out.println("Geri alinamadi: " + eskiDosya.getName() + " (" + e.getMessage() + ")");
                    kalanlar.add(satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Geri alma başarısız: " + e.getMessage());
            return;
        }

        try {
            Files.delete(new File("tasima-kaydi.txt").toPath());
        } catch (IOException e) {
            System.out.println("Kayit silinemedi: " + e.getMessage());
            return;
        }
        for (String kalan : kalanlar) {
            kayitYaz(kalan);
        }

        if (kalanlar.isEmpty()) {
            System.out.println("Geri alma tamamlandi.");
        } else {
            System.out.println(kalanlar.size() + " dosya geri alinamadi, kayitlari saklandi.");
        }
    }

    public static void duzenle(Scanner input) {
        System.out.print("Klasor yolu: ");
        String yol = input.nextLine();
        if (yol.isBlank()) {
            System.out.println("Gecersiz giris!");
            return;
        }
        File klasor = new File(yol);
        File[] dosyalar = klasor.listFiles();
        if (dosyalar == null) {
            System.out.println("Bu klasor bulunmamakta.");
            return;
        }
        int adet = 0;
        for (File dosya : dosyalar) {
            if (dosya.isFile()) {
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
            if (!dosya.isFile()) {
                continue;
            }
            String ad = dosya.getName();
            String uzanti = uzantiBul(ad);
            String klasorAdi = klasorBul(uzanti);
            System.out.println(ad + " -> " + klasorAdi);

            File hedefKlasor = new File(klasor, klasorAdi);
            hedefKlasor.mkdirs();
            File hedefDosya = new File(hedefKlasor, ad);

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