package tikethub.model;

/**
 * ABSTRACTION lewat interface: setiap objek yang bisa dicetak sebagai e-tiket
 * wajib menyediakan method cetakETiket(), tanpa peduli bagaimana isinya disusun.
 */
public interface Dicetak {
    String cetakETiket();
}
