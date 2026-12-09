package view;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

public final class PemilihTanggal {
    private PemilihTanggal() { }

    public static JSpinner buat(LocalDate awal) {
        Date tanggalAwal = Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(tanggalAwal, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd MMM yyyy"));
        return spinner;
    }

    public static LocalDate baca(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
    }
}