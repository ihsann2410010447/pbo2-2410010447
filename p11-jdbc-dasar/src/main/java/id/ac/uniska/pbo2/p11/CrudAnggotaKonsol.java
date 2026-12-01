/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.p11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Operasi CRUD tabel anggota dengan PreparedStatement dan try-with-resources.
 */
public class CrudAnggotaKonsol {

    public static void main(String[] args) throws SQLException {
        String npmUji = "2410099999";

        int id = tambah(npmUji, "Anggota Uji", "Teknik Informatika", "uji@contoh.com");
        System.out.println("Anggota baru disimpan dengan id " + id);

        cariNama("uji");
        ubahEmail(npmUji, "uji.baru@contoh.com");
        hapusNpm(npmUji);

        tampilkanSemua();
    }

    /**
     * CREATE: menyimpan anggota baru dan mengembalikan id yang dibuat MySQL.
     */
    static int tambah(String npm, String nama, String prodi, String email)
            throws SQLException {
        String sql = "INSERT INTO anggota (npm, nama, prodi, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.buka(); PreparedStatement ps = conn.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, npm);
            ps.setString(2, nama);
            ps.setString(3, prodi);
            ps.setString(4, email);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    /**
     * READ: menampilkan NPM, nama, prodi, diurutkan berdasarkan NPM.
     */
    static void tampilkanSemua() throws SQLException {
        String sql = "SELECT npm, nama, prodi FROM anggota ORDER BY npm";
        try (Connection conn = KoneksiDatabase.buka(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            System.out.println("\nDaftar anggota:");
            while (rs.next()) {
                System.out.printf("%-12s %-20s %s%n",
                        rs.getString("npm"), rs.getString("nama"), rs.getString("prodi"));
            }
        }
    }

    /**
     * READ dengan parameter: mencari nama yang mengandung kata tertentu.
     */
    static void cariNama(String kata) throws SQLException {
        String sql = "SELECT npm, nama, prodi FROM anggota WHERE nama LIKE ? ORDER BY nama";
        try (Connection conn = KoneksiDatabase.buka(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nHasil pencarian \"" + kata + "\":");
                while (rs.next()) {
                    System.out.println("  " + rs.getString("npm") + "  "
                            + rs.getString("nama") + "  " + rs.getString("prodi"));
                }
            }
        }
    }

    /**
     * UPDATE: mengubah email berdasarkan NPM dan mencetak jumlah baris
     * terpengaruh.
     */
    static void ubahEmail(String npm, String emailBaru) throws SQLException {
        String sql = "UPDATE anggota SET email = ? WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailBaru);
            ps.setString(2, npm);
            int baris = ps.executeUpdate();
            System.out.println("\nEmail diubah, baris terpengaruh: " + baris);
        }
    }

    /**
     * DELETE: menghapus anggota berdasarkan NPM.
     */
    static void hapusNpm(String npm) throws SQLException {
        String sql = "DELETE FROM anggota WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, npm);
            int baris = ps.executeUpdate();
            System.out.println("\nAnggota dihapus, baris terpengaruh: " + baris);
        }
    }
}
