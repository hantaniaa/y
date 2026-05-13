package id.ac.itb.stei.simfasor.model;

import java.util.Date;
import java.util.List;

public class Laporan {
    private String idLaporan;
    private Date periodeAwal;
    private Date periodeAkhir;
    private Double totalPendapatan;
    private List<Reservasi> rincianReservasi;

    public Laporan(String idLaporan, Date periodeAwal, Date periodeAkhir, List<Reservasi> rincianReservasi) {
        this.idLaporan = idLaporan;
        this.periodeAwal = periodeAwal;
        this.periodeAkhir = periodeAkhir;
        this.rincianReservasi = rincianReservasi;
        this.totalPendapatan = hitungPendapatan(this.rincianReservasi);
    }

    public List<Reservasi> getRincianReservasi() { return rincianReservasi; }
    public Double getTotalPendapatan() { return totalPendapatan; }
    public String getIdLaporan() { return idLaporan; }

    public Double hitungPendapatan(List<Reservasi> reservasiList) {
        List<Reservasi> targetList = (reservasiList != null) ? reservasiList : this.rincianReservasi;
        Double total = 0.0;
        
        if (targetList != null) {
            for (Reservasi r : targetList) {
                if ("Lunas".equalsIgnoreCase(r.getStatusPembayaran())) {
                    total += r.getTotalBiaya();
                }
            }
        }
        
        this.totalPendapatan = total;
        return total;
    }

    public String getLaporanDetail() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Laporan Detail ===\n");
        sb.append("ID Laporan      : ").append(idLaporan != null ? idLaporan : "-").append("\n");
        sb.append("Periode Awal    : ").append(periodeAwal != null ? periodeAwal.toString() : "-").append("\n");
        sb.append("Periode Akhir   : ").append(periodeAkhir != null ? periodeAkhir.toString() : "-").append("\n");
        sb.append("Total Pendapatan: Rp ").append(totalPendapatan != null ? totalPendapatan : 0.0).append("\n");
        sb.append("Jumlah Reservasi: ").append(rincianReservasi != null ? rincianReservasi.size() : 0).append("\n");
        return sb.toString();
    }
}
