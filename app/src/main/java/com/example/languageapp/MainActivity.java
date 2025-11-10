package com.example.languageapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    // data
    private final String[] languages = {"Inggris", "Korea", "Arab", "Prancis", "Spanyol"};
    private final int[] flags = {
            R.drawable.flag_inggris,
            R.drawable.flag_korea,
            R.drawable.flag_arab,
            R.drawable.flag_prancis,
            R.drawable.flag_spanyol
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);          // ⬅️ layout dg RecyclerView id language_recycler

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (db != null) {
        Toast.makeText(this, "Database berhasil dibuat/terhubung!", Toast.LENGTH_SHORT).show();
        } else {
        Toast.makeText(this, "Gagal membuat database!", Toast.LENGTH_SHORT).show();
        }


        /* --- siapkan RecyclerView --- */
        RecyclerView recycler = findViewById(R.id.language_recycler);

        // grid 2 kolom (bisa ubah 1 atau 3 sesuai kebutuhan)
        recycler.setLayoutManager(new GridLayoutManager(this, 2));

        // adapter
        LanguageAdapter adapter = new LanguageAdapter(this, languages, flags);
        recycler.setAdapter(adapter);

        // animasi masuk (opsional)
        recycler.scheduleLayoutAnimation();
    }

    /* dipanggil oleh adapter (callback lambda) */
    public void openVocabulary(String language) {
        Intent intent = new Intent(this, VocabularyActivity.class);
        intent.putExtra("language", language);
        startActivity(intent);
        overridePendingTransition(android.R.anim.slide_in_left,
                android.R.anim.slide_out_right);
    }
}
