package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk memastikan perilaku Factory dan Strategy.
 * Fokus: validasi masukan factory dan pembuktian bahwa LayananDenda benar-benar
 * mendelegasikan ke strategi yang disuntikkan.
 */
@Tag("week10")
class FactoryDanStrategiTest {

    @Test
    void factoryRuangMenolakKapasitasNol() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryRuangMenolakKapasitasNegatif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryLaptopMempertahankanSpesifikasi() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-9", "Laptop Lab", "i5/16GB", "INV-9");
        assertThat(a).isInstanceOf(Laptop.class);
        Laptop laptop = (Laptop) a;
        assertThat(laptop.getKode()).isEqualTo("L-9");
        assertThat(laptop.getNama()).isEqualTo("Laptop Lab");
        assertThat(laptop.getSpesifikasi()).isEqualTo("i5/16GB");
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-9");
    }

    @Test
    void factoryAlatLabMenolakJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Kimia"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Kimia", "TINGGI", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryAlatLabMempertahankanAtribut() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-2", "Mikroskop", "Lab Bio", "RENDAH");
        assertThat(a).isInstanceOf(AlatLab.class);
        AlatLab alat = (AlatLab) a;
        assertThat(alat.getLaboratorium()).isEqualTo("Lab Bio");
        assertThat(alat.getTingkatRisiko()).isEqualTo(TingkatRisiko.RENDAH);
    }

    @Test
    void layananDendaStrategiBerbedaMemberiHasilBerbeda() {
        Aset ruang = new Ruang("R-1", "Aula", 10);
        long flat = new LayananDenda(new DendaFlat()).hitung(ruang, 10);
        long progresif = new LayananDenda(new DendaProgresif()).hitung(ruang, 10);
        assertThat(progresif).isGreaterThan(flat);
        assertThat(flat).isEqualTo(ruang.hitungDenda(10));
    }

    @Test
    void layananDendaStrategiKustomDipakaiApaAdanya() {
        Aset laptop = new Laptop("L-1", "Laptop", "i7", "INV-1");
        LayananDenda layanan = new LayananDenda((aset, hari) -> hari * 1000L);
        assertThat(layanan.hitung(laptop, 3)).isEqualTo(3000L);
        assertThat(layanan.hitung(laptop, 0)).isEqualTo(0L);
    }

    @Test
    void factoryMenolakAtributNullUntukKapasitas() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", (String) null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
