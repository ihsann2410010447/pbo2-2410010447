/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.siperpus;

import id.ac.uniska.pbo2.siperpus.config.Database;
import java.sql.Connection;

public class UjiKoneksi {
    public static void main(String[] args) throws Exception {
        try (Connection conn = Database.buka()) {
            System.out.println("Koneksi berhasil: " + conn.getCatalog());
        }
    }
}
