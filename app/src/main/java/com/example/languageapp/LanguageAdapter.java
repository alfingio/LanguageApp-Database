package com.example.languageapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

public class LanguageAdapter
        extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> {

    private final Context ctx;
    private final String[] languages;
    private final int[] flags;

    public LanguageAdapter(Context ctx, String[] languages, int[] flags) {
        this.ctx       = ctx;
        this.languages = languages;
        this.flags     = flags;
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(ctx)
                .inflate(R.layout.item_language_card, parent, false);
        return new LanguageViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull LanguageViewHolder h, int pos) {

        String lang = languages[pos];

        /* ── isi konten dasar ───────────────────────────── */
        h.txtLang.setText(lang);
        h.imgFlag.setImageResource(flags[pos]);

        /* ── atur warna banner + tint ikon sesuai bahasa ─ */
        int color;
        switch (lang) {
            case "Inggris":
                color = ContextCompat.getColor(ctx, R.color.blue_eng);
                break;
            case "Korea":
                color = ContextCompat.getColor(ctx, R.color.pink_kor);
                break;
            case "Arab":
                color = ContextCompat.getColor(ctx, R.color.green_ar);
                break;
            case "Prancis":
                color = ContextCompat.getColor(ctx, R.color.blue_fr);
                break;
            case "Spanyol":
                color = ContextCompat.getColor(ctx, R.color.orange_es);
                break;
            default:
                color = ContextCompat.getColor(ctx, R.color.teal_700);
        }

        h.banner.setBackgroundColor(color);
        /* tint segitiga play agar kontras dengan banner */
        h.iconPlay.setColorFilter(color, PorterDuff.Mode.SRC_IN);

        /* ── buka VocabularyActivity saat kartu diklik ── */
        h.card.setOnClickListener(v -> {
            Intent i = new Intent(ctx, VocabularyActivity.class);
            i.putExtra("language", lang);
            ctx.startActivity(i);
        });
    }

    @Override
    public int getItemCount() { return languages.length; }

    /* ViewHolder */
    static class LanguageViewHolder extends RecyclerView.ViewHolder {
        CardView  card;
        View      banner;
        TextView  txtLang, txtMore;
        ImageView imgFlag, iconPlay;
        LanguageViewHolder(@NonNull View v) {
            super(v);
            card      = (CardView)  v;
            banner    = v.findViewById(R.id.banner_header);
            txtLang   = v.findViewById(R.id.text_language);
            txtMore   = v.findViewById(R.id.text_more);
            imgFlag   = v.findViewById(R.id.image_flag);
            iconPlay  = v.findViewById(R.id.icon_play);
        }
    }
}
