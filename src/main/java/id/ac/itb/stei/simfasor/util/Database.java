package id.ac.itb.stei.simfasor.util;

import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.model.Notifikasi;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Database {
    private static final Logger LOGGER = Logger.getLogger(Database.class.getName());
    private static final String DB_PATH = "src/main/resources/db/simfasor.db";
    private static final String INIT_SQL = "/sql/init.sql";
    private static Database instance;

    private Database() {
    }

    public static synchronized Database getInstance() {
        if (instance == null) instance = new Database();
        return instance;
    }

    public void init() {
        try {
            File dbFile = new File(DB_PATH);
            if (!dbFile.getParentFile().exists()) {
                dbFile.getParentFile().mkdirs();
            }
            if (!dbFile.exists()) {
                dbFile.createNewFile();
            }

            try (Connection c = getConnection()) {
                String sql = readResource(INIT_SQL);
                if (sql != null && !sql.trim().isEmpty()) {
                    try (Statement s = c.createStatement()) {
                        for (String statement : sql.split(";")) {
                            String trimmed = statement.trim();
                            if (!trimmed.isEmpty()) {
                                s.executeUpdate(trimmed);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal inisialisasi database", e);
        }
    }

    private String readResource(String resource) {
        try (InputStream is = getClass().getResourceAsStream(resource)) {
            if (is == null) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal membaca resource " + resource, e);
            return null;
        }
    }

    public Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + DB_PATH.replace("\\", "/");
        return DriverManager.getConnection(url);
    }

    public boolean saveLapangan(Lapangan l) {
        String sql = "INSERT OR REPLACE INTO lapangan(id_lapangan, nama_lapangan, deskripsi, tarif_per_jam, status_lapangan, created_at, updated_at) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, l.getIdLapangan());
            p.setString(2, l.getNamaLapangan());
            p.setString(3, l.getDeskripsi());
            p.setDouble(4, l.getTarifPerJam());
            p.setString(5, l.getStatus());
            p.setString(6, l.getCreatedAt() == null ? null : l.getCreatedAt().toString());
            p.setString(7, l.getUpdatedAt() == null ? null : l.getUpdatedAt().toString());
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "saveLapangan failed", e);
            return false;
        }
    }

    public boolean deleteLapangan(String id) {
        String sql = "DELETE FROM lapangan WHERE id_lapangan = ?";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, id);
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteLapangan failed", e);
            return false;
        }
    }

    public boolean savePenyewa(Penyewa p) {
        String sql = "INSERT OR REPLACE INTO penyewa(id_penyewa, nama_depan, nama_belakang, email, no_hp, alamat, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
            st.setInt(1, p.getIdPenyewa());
            st.setString(2, p.getNamaDepan());
            st.setString(3, p.getNamaBelakang());
            st.setString(4, p.getEmail());
            st.setString(5, p.getNoHp());
            st.setString(6, p.getAlamat());
            st.setString(7, p.getCreatedAt() == null ? null : p.getCreatedAt().toString());
            st.setString(8, p.getUpdatedAt() == null ? null : p.getUpdatedAt().toString());
            st.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "savePenyewa failed", e);
            return false;
        }
    }

    public boolean deletePenyewa(int id) {
        String sql = "DELETE FROM penyewa WHERE id_penyewa = ?";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deletePenyewa failed", e);
            return false;
        }
    }

    public boolean saveReservasi(Reservasi r) {
        String sql = "INSERT OR REPLACE INTO reservasi(id_reservasi, id_penyewa, id_lapangan, tanggal, jam_mulai, durasi, tarif_total, status_pembayaran, status_reservasi, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getIdReservasi());
            p.setInt(2, r.getPenyewa() == null ? 0 : r.getPenyewa().getIdPenyewa());
            p.setString(3, r.getLapangan() == null ? null : r.getLapangan().getIdLapangan());
            p.setString(4, r.getTanggal() == null ? null : r.getTanggal().toString());
            p.setString(5, r.getJamMulai() == null ? null : r.getJamMulai().toString());
            p.setInt(6, r.getDurasi());
            p.setDouble(7, r.getTotalBiaya());
            p.setString(8, r.getStatusPembayaran());
            p.setString(9, r.getStatusReservasi());
            p.setString(10, r.getCreatedAt() == null ? null : r.getCreatedAt().toString());
            p.setString(11, r.getUpdatedAt() == null ? null : r.getUpdatedAt().toString());
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "saveReservasi failed", e);
            return false;
        }
    }

    public boolean updateReservasiStatus(String idReservasi, String statusPembayaran, String statusReservasi) {
        String sql = "UPDATE reservasi SET status_pembayaran = ?, status_reservasi = ?, updated_at = ? WHERE id_reservasi = ?";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, statusPembayaran);
            p.setString(2, statusReservasi);
            p.setString(3, new Timestamp(System.currentTimeMillis()).toString());
            p.setString(4, idReservasi);
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateReservasiStatus failed", e);
            return false;
        }
    }

    public boolean scheduleNotifikasi(String idReservasi, String tipe, String isi, String waktuTerjadwal) {
        String sql = "INSERT INTO notifikasi(id_reservasi, tipe_notifikasi, isi_pesan, waktu_terjadwal, status_terkirim) VALUES (?,?,?,?,0)";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, idReservasi);
            p.setString(2, tipe);
            p.setString(3, isi);
            p.setString(4, waktuTerjadwal);
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "scheduleNotifikasi failed", e);
            return false;
        }
    }

    public boolean cancelNotifikasi(String idReservasi) {
        String sql = "DELETE FROM notifikasi WHERE id_reservasi = ? AND status_terkirim = 0";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, idReservasi);
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "cancelNotifikasi failed", e);
            return false;
        }
    }

    public java.util.List<id.ac.itb.stei.simfasor.model.Lapangan> loadLapangan() {
        java.util.List<id.ac.itb.stei.simfasor.model.Lapangan> out = new java.util.ArrayList<>();
        String sql = "SELECT id_lapangan, nama_lapangan, deskripsi, tarif_per_jam, status_lapangan, created_at, updated_at FROM lapangan";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                id.ac.itb.stei.simfasor.model.Lapangan l = new id.ac.itb.stei.simfasor.model.Lapangan();
                l.setIdLapangan(r.getString("id_lapangan"));
                l.setNamaLapangan(r.getString("nama_lapangan"));
                l.setDeskripsi(r.getString("deskripsi"));
                l.setTarifPerJam(r.getDouble("tarif_per_jam"));
                l.setStatus(r.getString("status_lapangan"));
                out.add(l);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "loadLapangan failed", e);
        }
        return out;
    }

    public java.util.List<id.ac.itb.stei.simfasor.model.Penyewa> loadPenyewa() {
        java.util.List<id.ac.itb.stei.simfasor.model.Penyewa> out = new java.util.ArrayList<>();
        String sql = "SELECT id_penyewa, nama_depan, nama_belakang, email, no_hp, alamat, created_at, updated_at FROM penyewa";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                id.ac.itb.stei.simfasor.model.Penyewa pny = new id.ac.itb.stei.simfasor.model.Penyewa();
                pny.setIdPenyewa(r.getInt("id_penyewa"));
                pny.setNamaDepan(r.getString("nama_depan"));
                pny.setNamaBelakang(r.getString("nama_belakang"));
                pny.setEmail(r.getString("email"));
                pny.setNoHp(r.getString("no_hp"));
                pny.setAlamat(r.getString("alamat"));
                out.add(pny);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "loadPenyewa failed", e);
        }
        return out;
    }

    public java.util.List<id.ac.itb.stei.simfasor.model.Reservasi> loadReservasi() {
        java.util.List<id.ac.itb.stei.simfasor.model.Reservasi> out = new java.util.ArrayList<>();
        String sql = "SELECT id_reservasi, id_penyewa, id_lapangan, tanggal, jam_mulai, durasi, tarif_total, status_pembayaran, status_reservasi, created_at, updated_at FROM reservasi";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                id.ac.itb.stei.simfasor.model.Reservasi rs = new id.ac.itb.stei.simfasor.model.Reservasi();
                rs.setIdReservasi(r.getString("id_reservasi"));
                int idP = r.getInt("id_penyewa");
                id.ac.itb.stei.simfasor.model.Penyewa py = new id.ac.itb.stei.simfasor.model.Penyewa();
                py.setIdPenyewa(idP);
                rs.setPenyewa(py);
                String idL = r.getString("id_lapangan");
                id.ac.itb.stei.simfasor.model.Lapangan lp = new id.ac.itb.stei.simfasor.model.Lapangan();
                lp.setIdLapangan(idL);
                rs.setLapangan(lp);
                String tgl = r.getString("tanggal");
                if (tgl != null) rs.setTanggal(java.time.LocalDate.parse(tgl));
                String jm = r.getString("jam_mulai");
                if (jm != null) rs.setJamMulai(java.time.LocalTime.parse(jm));
                rs.setDurasi(r.getInt("durasi"));
                rs.setTotalBiaya(r.getDouble("tarif_total"));
                rs.setStatusPembayaran(r.getString("status_pembayaran"));
                rs.setStatusReservasi(r.getString("status_reservasi"));
                out.add(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "loadReservasi failed", e);
        }
        return out;
    }

    public java.util.List<Notifikasi> loadNotifikasi() {
        java.util.List<Notifikasi> out = new java.util.ArrayList<>();
        String sql = "SELECT id_notifikasi, id_reservasi, tipe_notifikasi, isi_pesan, waktu_terjadwal, status_terkirim FROM notifikasi ORDER BY waktu_terjadwal ASC";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Notifikasi n = new Notifikasi();
                n.setIdNotifikasi(r.getInt("id_notifikasi"));
                n.setIdReservasi(r.getString("id_reservasi"));
                n.setTipeNotifikasi(r.getString("tipe_notifikasi"));
                n.setIsiPesan(r.getString("isi_pesan"));
                String waktu = r.getString("waktu_terjadwal");
                if (waktu != null) {
                    try {
                        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        n.setWaktuTerjadwal(java.time.LocalDateTime.parse(waktu, fmt));
                    } catch (Exception ex) {
                        LOGGER.log(Level.WARNING, "Failed parse waktu_terjadwal='" + waktu + "'", ex);
                    }
                }
                n.setStatusTerkirim(r.getInt("status_terkirim") == 1);
                out.add(n);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "loadNotifikasi failed", e);
        }
        return out;
    }
}
