package com.example.antrianbank.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LayananConstants {
    public static final List<String> KEPERLUAN_TELLER = Arrays.asList(
        "Setor Tunai",
        "Tarik Tunai",
        "Transfer",
        "Pembayaran"
    );

    public static final List<String> KEPERLUAN_CS = Arrays.asList(
        "Buka Rekening",
        "Pengajuan Kartu ATM",
        "Info Produk Bank",
        "Konsultasi Keuangan"
    );

    public static List<String> getKeperluanOptions(String layanan) {
        if (layanan == null) return Collections.emptyList();
        
        if (layanan.equalsIgnoreCase("teller")) {
            return KEPERLUAN_TELLER;
        } else if (layanan.equalsIgnoreCase("cs")) {
            return KEPERLUAN_CS;
        } else {
            return Collections.emptyList();
        }
    }
}
