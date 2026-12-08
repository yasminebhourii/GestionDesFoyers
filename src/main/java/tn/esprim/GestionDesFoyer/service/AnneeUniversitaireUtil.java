package tn.esprim.GestionDesFoyer.service;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
public class AnneeUniversitaireUtil {
    private AnneeUniversitaireUtil() {}

    public static int anneeDebut(Date d) {
        LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ld.getMonthValue() >= 9 ? ld.getYear() : ld.getYear() - 1;
    }
    public static Date debut(Date d) { return toDate(LocalDate.of(anneeDebut(d), 9, 1)); }
    public static Date fin(Date d)   { return toDate(LocalDate.of(anneeDebut(d) + 1, 8, 31)); }
    public static String libelle(Date d) {
        int a = anneeDebut(d);
        return a + "-" + (a + 1);
    }
    private static Date toDate(LocalDate ld) {
        return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
