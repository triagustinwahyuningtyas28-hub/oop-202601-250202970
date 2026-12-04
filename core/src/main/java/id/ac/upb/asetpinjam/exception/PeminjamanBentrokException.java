package id.ac.upb.asetpinjam.exception;

/** Minggu 9: jadwal peminjaman bentrok. Pesan menyebut aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    public PeminjamanBentrokException() {
        super("Peminjaman bentrok: aset sudah dipinjam pada rentang waktu yang sama");
    }

    public PeminjamanBentrokException(String kodeAset) {
        super("Peminjaman bentrok: aset " + kodeAset
                + " sudah dipinjam pada rentang waktu yang sama");
    }
}
