package com.example.languageapp;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class VocabularyAdapter extends BaseAdapter {

    private final Context ctx;
    private final String[] words;
    private final TextToSpeech tts;

    public VocabularyAdapter(Context ctx, String[] words, TextToSpeech tts) {
        this.ctx   = ctx;
        this.words = words;
        this.tts   = tts;
    }

    @Override public int getCount()        { return words.length; }
    @Override public Object getItem(int i) { return words[i]; }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int pos, View convertView, ViewGroup parent) {
        ViewHolder h;

        if (convertView == null) {
            convertView = LayoutInflater.from(ctx)
                    .inflate(R.layout.list_item_vocabulary, parent, false);

            h = new ViewHolder();
            h.text = convertView.findViewById(R.id.text_word);
            h.icon = convertView.findViewById(R.id.icon_audio);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        // ── tampilkan teks kosakata ───────────────
        String row = words[pos];
        h.text.setText(row);

        // ── ambil frasa asing (tanpa arti & transliterasi) untuk TTS ──
        String rawSpeak;
        if (row.contains(" – ")) {
            rawSpeak = row.substring(0, row.indexOf(" – "));
        } else if (row.contains(" - ")) {
            rawSpeak = row.substring(0, row.indexOf(" - "));
        } else {
            rawSpeak = row;
        }
        final String speak = rawSpeak.replaceAll("\\s*\\(.*?\\)", "").trim();

        // ── putar suara saat ikon diklik ──────────
        h.icon.setOnClickListener(v ->
                tts.speak(speak, TextToSpeech.QUEUE_FLUSH, null, null));

        return convertView;
    }


    /* pola ViewHolder standar */
    private static class ViewHolder {
        TextView  text;
        ImageView icon;
    }
}
