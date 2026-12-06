package com.rhea.inattool;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class Kelimeler {
    private static final String[] VARSAYILAN = {
        "NABER", "NASILSIN", "SA", "AS", "İYİYİM", "SEN NASILSIN"
    };

    private Kelimeler() { }

    static List<String> yukle(Context c) {
        SharedPreferences sp = c.getSharedPreferences("rit", Context.MODE_PRIVATE);
        String kayit = sp.getString("kelimeler", null);
        List<String> liste = new ArrayList<>();
        if (kayit == null) {
            liste.addAll(Arrays.asList(VARSAYILAN));
        } else {
            for (String k : kayit.split("\n")) {
                if (!k.trim().isEmpty()) liste.add(k);
            }
        }
        return liste;
    }

    static void kaydet(Context c, List<String> liste) {
        c.getSharedPreferences("rit", Context.MODE_PRIVATE)
                .edit().putString("kelimeler", String.join("\n", liste)).apply();
    }
}
