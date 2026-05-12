package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.util.Database;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NotifikasiController {
	private static final Logger LOGGER = Logger.getLogger(NotifikasiController.class.getName());

	public boolean jadwalkanNotifikasi(String idReservasi, LocalDateTime waktuMulai, LocalDateTime waktuSelesai, String namaLapangan) {
		try {
			DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime waktuKirimMulai = waktuMulai.minusMinutes(30);
			LocalDateTime waktuKirimSelesai = waktuSelesai.minusMinutes(15);
			String pesanMulai = "Pengingat: sewa lapangan " + namaLapangan + " dimulai pada " + waktuMulai.format(fmt);
			String pesanSelesai = "Pengingat: sewa lapangan " + namaLapangan + " berakhir pada " + waktuSelesai.format(fmt);

			if (waktuKirimMulai.isAfter(LocalDateTime.now())) {
				Database.getInstance().scheduleNotifikasi(idReservasi, "mulai_sewa", pesanMulai, waktuKirimMulai.format(fmt));
			}
			if (waktuKirimSelesai.isAfter(LocalDateTime.now())) {
				Database.getInstance().scheduleNotifikasi(idReservasi, "akhir_sewa", pesanSelesai, waktuKirimSelesai.format(fmt));
			}
			return true;
		} catch (Exception e) {
			LOGGER.log(Level.SEVERE, "Gagal jadwalkan notifikasi", e);
			return false;
		}
	}

	public boolean batalkanNotifikasi(String idReservasi) {
		try {
			return Database.getInstance().cancelNotifikasi(idReservasi);
		} catch (Exception e) {
			LOGGER.log(Level.SEVERE, "Gagal batalkan notifikasi", e);
			return false;
		}
	}
}
