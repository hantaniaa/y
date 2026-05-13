package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Notifikasi;
import id.ac.itb.stei.simfasor.model.Reservasi;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.HashSet;
import java.util.Set;

/** Controller untuk CRUD, penjadwalan, pengiriman, dan pembatalan notifikasi. */
public class NotifikasiController {
    private static final Logger LOGGER = Logger.getLogger(NotifikasiController.class.getName());

    private final List<Notifikasi> listNotifikasi;
    private final Set<String> deletedNotificationKeys;
    private final ReservasiController reservasiController;
    private int idCounter;

    public NotifikasiController() {
        this(null);
    }

    public NotifikasiController(ReservasiController reservasiController) {
        this.reservasiController = reservasiController;
        this.listNotifikasi = new ArrayList<>();
        this.deletedNotificationKeys = new HashSet<>();
        this.idCounter = 0;
        sinkronisasiDariReservasi();
    }

    public boolean tambahNotifikasi(Notifikasi n) {
        if (!validasiNotifikasi(n)) {
            LOGGER.log(Level.WARNING, "Gagal tambah notifikasi: data tidak valid.");
            return false;
        }

        if (n.getIdNotifikasi() == null || n.getIdNotifikasi().isBlank()) {
            n.setIdNotifikasi(generateIdBaru());
        }

        if (n.getStatusNotifikasi() == null || n.getStatusNotifikasi().isBlank()) {
            n.setStatusNotifikasi(Notifikasi.STATUS_TERJADWAL);
        }

        listNotifikasi.add(n);
        return true;
    }

    public List<Notifikasi> getDaftarNotifikasi() {
        sinkronisasiDariReservasi();

        List<Notifikasi> hasil = new ArrayList<>(listNotifikasi);
        hasil.sort(Comparator.comparing(
                Notifikasi::getWaktuKirim,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        return hasil;
    }

    public List<Notifikasi> getDaftarNotifikasi(String statusFilter) {
        List<Notifikasi> hasil = new ArrayList<>();

        for (Notifikasi n : getDaftarNotifikasi()) {
            boolean cocok = statusFilter == null || statusFilter.isBlank()
                    || "Semua Status".equalsIgnoreCase(statusFilter)
                    || statusFilter.equalsIgnoreCase(n.getStatusNotifikasi());

            if (cocok) {
                hasil.add(n);
            }
        }

        return hasil;
    }

    public Notifikasi getNotifikasiById(String idNotifikasi) {
        if (idNotifikasi == null || idNotifikasi.isBlank()) {
            return null;
        }

        for (Notifikasi n : listNotifikasi) {
            if (idNotifikasi.equals(n.getIdNotifikasi())) {
                return n;
            }
        }

        return null;
    }

    public boolean ubahNotifikasi(String idNotifikasi, Notifikasi dataBaru) {
        Notifikasi target = getNotifikasiById(idNotifikasi);

        if (target == null || !validasiNotifikasi(dataBaru)) {
            return false;
        }

        target.setReservasi(dataBaru.getReservasi());
        target.setWaktuKirim(dataBaru.getWaktuKirim());
        target.setIsiPesan(dataBaru.getIsiPesan());
        target.setTipeNotifikasi(dataBaru.getTipeNotifikasi());
        target.setStatusNotifikasi(dataBaru.getStatusNotifikasi());

        return true;
    }

    public boolean hapusNotifikasi(String idNotifikasi) {
        Notifikasi target = getNotifikasiById(idNotifikasi);

        if (target == null) {
            return false;
        }

        String key = buatKey(target.getReservasi(), target.getTipeNotifikasi());

        if (key != null) {
            deletedNotificationKeys.add(key);
        }

        listNotifikasi.remove(target);
        return true;
    }

    public void jadwalkanNotifikasi(Reservasi r) {
        if (!validasiReservasiUntukNotifikasi(r)) {
            return;
        }

        if (Reservasi.STATUS_BATAL.equalsIgnoreCase(r.getStatusPembayaran())) {
            batalkanNotifikasi(r.getIdReservasi());
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime mulai = LocalDateTime.of(r.getTanggal(), r.getJamMulai());

        LocalTime jamSelesai = r.getJamSelesai();
        LocalDateTime selesai = LocalDateTime.of(r.getTanggal(), jamSelesai);

        if (selesai.isBefore(now)) {
            return;
        }

        if (!mulai.isBefore(now)) {
            tambahJikaBelumAda(r, Notifikasi.TIPE_MULAI_H_1, mulai.minusHours(1));
            tambahJikaBelumAda(r, Notifikasi.TIPE_MULAI_NOW, mulai);
        }

        if (!selesai.isBefore(now)) {
            tambahJikaBelumAda(r, Notifikasi.TIPE_SELESAI_H_1, selesai.minusHours(1));
            tambahJikaBelumAda(r, Notifikasi.TIPE_SELESAI_NOW, selesai);
        }
    }

    public List<Notifikasi> kirimNotifikasiPengingat() {
        sinkronisasiDariReservasi();

        List<Notifikasi> terkirim = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Notifikasi n : listNotifikasi) {
            if (n.isSiapDikirim(now)) {
                n.ubahStatusTerkirim(true);
                terkirim.add(n);
            }
        }

        return terkirim;
    }

    public void batalkanNotifikasi(String idReservasi) {
        if (idReservasi == null || idReservasi.isBlank()) {
            return;
        }

        for (Notifikasi n : listNotifikasi) {
            Reservasi r = n.getReservasi();

            if (r != null && idReservasi.equals(r.getIdReservasi()) && !n.isDibaca()) {
                n.setStatusNotifikasi(Notifikasi.STATUS_DIBATALKAN);
            }
        }
    }

    public boolean tandaiDibaca(String idNotifikasi) {
        Notifikasi n = getNotifikasiById(idNotifikasi);

        if (n == null) {
            return false;
        }

        n.setDibaca(true);
        return true;
    }

    public void tandaiSemuaDibaca() {
        for (Notifikasi n : listNotifikasi) {
            if (n.isStatusTerkirim() && !Notifikasi.STATUS_DIBATALKAN.equals(n.getStatusNotifikasi())) {
                n.setDibaca(true);
            }
        }
    }

    public int getJumlahBelumDibaca() {
        int count = 0;

        for (Notifikasi n : listNotifikasi) {
            if (n.isStatusTerkirim()
                    && !n.isDibaca()
                    && !Notifikasi.STATUS_DIBATALKAN.equals(n.getStatusNotifikasi())) {
                count++;
            }
        }

        return count;
    }

    public int getJumlahTerjadwal() {
        return hitungStatus(Notifikasi.STATUS_TERJADWAL);
    }

    public int getJumlahTerkirim() {
        int count = 0;

        for (Notifikasi n : getDaftarNotifikasi()) {
            if (n.isStatusTerkirim()) {
                count++;
            }
        }

        return count;
    }

    public void sinkronisasiDariReservasi() {
        if (reservasiController == null) {
            return;
        }

        for (Reservasi r : reservasiController.getDaftarReservasi()) {
            if (Reservasi.STATUS_BATAL.equalsIgnoreCase(r.getStatusPembayaran())) {
                batalkanNotifikasi(r.getIdReservasi());
            } else {
                jadwalkanNotifikasi(r);
            }
        }
    }

    private void tambahJikaBelumAda(Reservasi r, String tipe, LocalDateTime waktuKirim) {
        String key = buatKey(r, tipe);

        if (key == null) {
            return;
        }

        if (deletedNotificationKeys.contains(key)) {
            return;
        }

        if (sudahAda(r.getIdReservasi(), tipe)) {
            return;
        }

        tambahNotifikasi(new Notifikasi(
                generateIdBaru(),
                r,
                waktuKirim,
                buatIsiPesan(r, tipe),
                tipe
        ));
    }

    private boolean sudahAda(String idReservasi, String tipe) {
        for (Notifikasi n : listNotifikasi) {
            Reservasi r = n.getReservasi();

            if (r != null && idReservasi.equals(r.getIdReservasi()) && tipe.equals(n.getTipeNotifikasi())) {
                return true;
            }
        }

        return false;
    }

    private String buatKey(Reservasi reservasi, String tipe) {
        if (reservasi == null || reservasi.getIdReservasi() == null || tipe == null) {
            return null;
        }

        return reservasi.getIdReservasi() + "::" + tipe;
    }

    private String buatIsiPesan(Reservasi r, String tipe) {
        String penyewa = r.getPenyewa() == null ? "Penyewa" : r.getPenyewa().getNamaLengkap();
        String lapangan = r.getLapangan() == null ? "Lapangan" : r.getLapangan().getNamaLapangan();
        String tanggal = String.valueOf(r.getTanggal());
        String mulai = String.valueOf(r.getJamMulai());
        String selesai = String.valueOf(r.getJamSelesai());

        if (Notifikasi.TIPE_MULAI_H_1.equals(tipe)) {
            return "Reservasi " + r.getIdReservasi() + " atas nama " + penyewa + " di " + lapangan
                    + " akan mulai dalam 1 jam (" + tanggal + " " + mulai + ") dan selesai pukul " + selesai + ".";
        }

        if (Notifikasi.TIPE_MULAI_NOW.equals(tipe)) {
            return "Reservasi " + r.getIdReservasi() + " atas nama " + penyewa + " di " + lapangan
                    + " sudah mulai sekarang dan akan selesai pukul " + selesai + ".";
        }

        if (Notifikasi.TIPE_SELESAI_H_1.equals(tipe)) {
            return "Reservasi " + r.getIdReservasi() + " atas nama " + penyewa + " di " + lapangan
                    + " akan selesai dalam 1 jam pada pukul " + selesai + ".";
        }

        return "Reservasi " + r.getIdReservasi() + " atas nama " + penyewa + " di " + lapangan
                + " telah selesai pada pukul " + selesai + ".";
    }

    private boolean validasiNotifikasi(Notifikasi n) {
        return n != null
                && n.getReservasi() != null
                && n.getWaktuKirim() != null
                && n.getIsiPesan() != null
                && !n.getIsiPesan().isBlank();
    }

    private boolean validasiReservasiUntukNotifikasi(Reservasi r) {
        return r != null
                && r.getIdReservasi() != null
                && !r.getIdReservasi().isBlank()
                && r.getTanggal() != null
                && r.getJamMulai() != null
                && r.getJamSelesai() != null
                && r.getDurasi() > 0;
    }

    private int hitungStatus(String status) {
        int count = 0;

        for (Notifikasi n : getDaftarNotifikasi()) {
            if (status.equals(n.getStatusNotifikasi())) {
                count++;
            }
        }

        return count;
    }

    private String generateIdBaru() {
        idCounter++;
        return String.format("N%03d", idCounter);
    }
}
