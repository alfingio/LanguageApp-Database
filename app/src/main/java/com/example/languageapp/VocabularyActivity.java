package com.example.languageapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;

/** Halaman kosakata per‑bahasa + kategori. */
public class VocabularyActivity extends AppCompatActivity {

DatabaseHelper dbHelper;
SQLiteDatabase database;
        
    private Spinner      categorySpinner;
    private ListView     vocabList;
    private TextToSpeech tts;

    /** language → { category → words[] } */
    private final HashMap<String, LinkedHashMap<String, String[]>> vocabulariesByCategory
            = new HashMap<>();

    /* ------------------------------------------------ lifecycle */
    @Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_vocabulary);

    dbHelper = new DatabaseHelper(this);
    database = dbHelper.getWritableDatabase();

    /* --- bahasa terpilih dari intent --- */
    String lang = getIntent().getStringExtra("language");
    if (lang == null) lang = "Inggris";

    /* --- view binding --- */
    View root = findViewById(R.id.root_layout);
    TextView title = findViewById(R.id.language_header);
    categorySpinner = findViewById(R.id.category_spinner);
    vocabList = findViewById(R.id.vocab_list);

    /* --- warna header sesuai bahasa --- */
    switch (lang) {
        case "Inggris":
            root.setBackgroundColor(Color.parseColor("#2196F3"));
            title.setText("🇬🇧  Vocabulary: English");
            break;
        case "Korea":
            root.setBackgroundColor(Color.parseColor("#E91E63"));
            title.setText("🇰🇷  Vocabulary: 한국어");
            break;
        case "Arab":
            root.setBackgroundColor(Color.parseColor("#2E7D32"));
            title.setText("🇸🇦  مفردات: العربية");
            break;
        case "Prancis":
            root.setBackgroundColor(Color.parseColor("#3F51B5"));
            title.setText("🇫🇷  Vocabulaire: Français");
            break;
        case "Spanyol":
            root.setBackgroundColor(Color.parseColor("#FF9800"));
            title.setText("🇪🇸  Vocabulario: Español");
            break;
        default:
            title.setText("Kosakata");
    }

    /* --- DATA KOSAKATA LENGKAP --- */
    initVocabulary();   // ⬅️ jangan hapus!

    LinkedHashMap<String, String[]> categoryMap =
            vocabulariesByCategory.getOrDefault(lang, new LinkedHashMap<>());

    /* --- isi spinner kategori --- */
    ArrayList<String> categories = new ArrayList<>(categoryMap.keySet());
    ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
            this, R.layout.spinner_selected, categories);
    catAdapter.setDropDownViewResource(R.layout.spinner_dropdown);
    categorySpinner.setAdapter(catAdapter);

    /* --- listener spinner → ListView --- */
    categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view,
                                   int position, long id) {
            String cat = categories.get(position);
            String[] ws = categoryMap.getOrDefault(cat,
                    new String[]{"(Belum ada kosakata)"});
            vocabList.setAdapter(
                    new VocabularyAdapter(VocabularyActivity.this, ws, tts));
            vocabList.scheduleLayoutAnimation();
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) { /* no-op */ }
    });

    /* — pilih indeks 0 secara otomatis */
    if (!categories.isEmpty()) categorySpinner.setSelection(0);

    /* --- animasi ListView --- */
    vocabList.setLayoutAnimation(AnimationUtils.loadLayoutAnimation(
            this, R.anim.item_animation_fade_slide));

    /* --- Text-to-Speech dengan pengecekan voice-pack --- */
    final String finalLang = lang;
    tts = new TextToSpeech(this, status -> {
        if (status != TextToSpeech.SUCCESS) {
            Toast.makeText(this, "Gagal memulai Text-to-Speech", Toast.LENGTH_SHORT).show();
            return;
        }

        /* tentukan Locale target */
        Locale targetLocale;
        switch (finalLang) {
            case "Inggris": targetLocale = Locale.ENGLISH; break;
            case "Korea":   targetLocale = Locale.KOREAN; break;
            case "Arab":    targetLocale = new Locale("ar"); break;
            case "Prancis": targetLocale = Locale.FRENCH; break;
            case "Spanyol": targetLocale = new Locale("es", "ES"); break;
            default:        targetLocale = Locale.ENGLISH;
        }

        int result = tts.setLanguage(targetLocale);

        if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {

            /* voice-pack belum ada → tawarkan instalasi */
            new AlertDialog.Builder(this)
                    .setTitle("Data suara belum tersedia")
                    .setMessage("Untuk mendengar suara dalam bahasa " + finalLang +
                            ", Anda perlu menginstal data suara terlebih dahulu. " +
                            "Buka pengaturan sekarang?")
                    .setPositiveButton("Ya", (d, w) -> {
                        Intent install = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                        startActivity(install);
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        }
    });

    /* --- 🌟 Tambahan: animasi transisi antar activity --- */
    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
}


    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    /* ------------------------------------------------ kosakata lengkap */
    private void initVocabulary() {

        vocabulariesByCategory.clear();            // pastikan bersih sebelum isi ulang

        /* ========== BAHASA INGGRIS ========== */
        LinkedHashMap<String,String[]> en = new LinkedHashMap<>();
        en.put("Salam", new String[]{
                "Hello - Halo", "Hi - Hai", "Good morning - Selamat pagi",
                "Good afternoon - Selamat siang", "Good evening - Selamat malam",
                "Good night - Selamat tidur", "Welcome - Selamat datang",
                "Nice to meet you - Senang bertemu", "How are you? - Apa kabar?",
                "What's up? - Ada apa?", "Long time no see - Lama tak jumpa",
                "Goodbye - Selamat tinggal", "See you later - Sampai jumpa",
                "See you tomorrow - Sampai besok", "Take care - Hati‑hati",
                "Have a nice day - Semoga harimu menyenangkan",
                "Good luck - Semoga berhasil", "Congratulations - Selamat!",
                "Happy birthday - Selamat ulang tahun", "Merry Christmas - Selamat Natal"
        });
        en.put("Kata Kerja", new String[]{
                "Eat - Makan", "Drink - Minum", "Go - Pergi", "Come - Datang", "Run - Lari",
                "Walk - Jalan", "Sleep - Tidur", "Wake up - Bangun", "Write - Menulis",
                "Read - Membaca", "Speak - Berbicara", "Listen - Mendengarkan",
                "See - Melihat", "Think - Berpikir", "Know - Tahu", "Learn - Belajar",
                "Teach - Mengajar", "Work - Bekerja", "Play - Bermain", "Buy - Membeli"
        });
        en.put("Makanan", new String[]{
                "Rice - Nasi", "Bread - Roti", "Chicken - Ayam", "Fish - Ikan", "Meat - Daging",
                "Beef - Daging sapi", "Pork - Daging babi", "Vegetable - Sayur",
                "Fruit - Buah", "Egg - Telur", "Milk - Susu", "Coffee - Kopi", "Tea - Teh",
                "Water - Air", "Juice - Jus", "Soup - Sup", "Noodle - Mie",
                "Cake - Kue", "Ice cream - Es krim", "Salad - Salad"
        });
        en.put("Ekspresi Umum", new String[]{
                "Thank you - Terima kasih", "You're welcome - Sama‑sama",
                "I love you - Aku cinta kamu", "I'm sorry - Maaf", "Excuse me - Permisi",
                "Help! - Tolong!", "Yes - Ya", "No - Tidak",
                "I don't understand - Saya tidak mengerti",
                "Where is the toilet? - Di mana kamar mandi?",
                "How much is this? - Berapa harganya?", "I'm hungry - Saya lapar",
                "I'm thirsty - Saya haus", "I'm tired - Saya lelah", "I'm lost - Saya tersesat",
                "Call the police - Panggil polisi", "Good job! - Kerja bagus!",
                "No problem - Tidak masalah", "Bless you - Semoga sehat", "See you soon - Sampai jumpa lagi"
        });
        en.put("Percakapan", new String[]{
                "How are you? – Apa kabar?",
                "I'm fine, thanks – Saya baik, terima kasih",
                "What's your name? – Siapa nama kamu?",
                "My name is… – Nama saya…",
                "Where are you from? – Dari mana asalmu?",
                "What do you do? – Apa pekerjaanmu?",
                "Can you help me? – Bisakah kamu membantu saya?",
                "I don't understand – Saya tidak mengerti",
                "How old are you? – Berapa umurmu?",
                "How much is this? – Berapa harganya?",
                "Where do you live? – Di mana kamu tinggal?",
                "I live in… – Saya tinggal di…",
                "Do you speak English? – Apakah kamu bisa berbahasa Inggris?",
                "A little – Sedikit",
                "What time is it? – Jam berapa sekarang?",
                "I'm looking for… – Saya sedang mencari…",
                "How far is it? – Seberapa jauh?",
                "Could you repeat that? – Bisakah kamu ulangi?",
                "Nice to meet you too – Senang bertemu juga",
                "What is this? – Apa ini?",
                "It's delicious – Enak sekali",
                "I'm sorry, I'm late – Maaf saya terlambat",
                "See you next time – Sampai jumpa lain waktu",
                "Have you eaten? – Apakah kamu sudah makan?",
                "I don't know – Saya tidak tahu",
                "Never mind – Tidak apa‑apa",
                "What happened? – Ada apa?",
                "That's great – Bagus sekali",
                "That's okay – Tidak masalah",
                "Let's go – Ayo pergi"
        });
        vocabulariesByCategory.put("Inggris", en);

        /* ========== BAHASA KOREA ========== */
        LinkedHashMap<String,String[]> kr = new LinkedHashMap<>();
        kr.put("Salam", new String[]{
                "안녕하세요 (Annyeonghaseyo) - Halo",
                "안녕 (Annyeong) - Hai / Selamat tinggal",
                "좋은 아침 (Joeun achim) - Selamat pagi",
                "안녕히 주무세요 (Annyeonghi jumuseyo) - Selamat malam (formal)",
                "잘 자요 (Jal jayo) - Selamat tidur",
                "반갑습니다 (Bangapseumnida) - Senang bertemu",
                "어떻게 지내세요? (Eotteoke jinaeseyo?) - Apa kabar?",
                "또 봬요 (Tto bwaeyo) - Sampai ketemu lagi",
                "어서 오세요 (Eoseo oseyo) - Selamat datang",
                "행운을 빌어요 (Haenguneul bireoyo) - Semoga beruntung",
                "축하합니다 (Chukahamnida) - Selamat!",
                "생일 축하해요 (Saengil chukahaeyo) - Selamat ulang tahun",
                "메리 크리스마스 (Meri keuriseumaseu) - Selamat Natal",
                "새해 복 많이 받으세요 (Saehae bok mani badeuseyo) - Selamat tahun baru",
                "좋은 하루 되세요 (Joeun haru doeseyo) - Semoga harimu menyenangkan",
                "조심하세요 (Josimhaseyo) - Hati‑hati",
                "감사합니다 (Gamsahamnida) - Terima kasih",
                "천만에요 (Cheonmaneyo) - Sama‑sama",
                "미안해요 (Mianhaeyo) - Maaf",
                "실례합니다 (Sillyehamnida) - Permisi"
        });
        kr.put("Kata Kerja", new String[]{
                "먹다 (Meokda) - Makan", "마시다 (Masida) - Minum", "가다 (Gada) - Pergi",
                "오다 (Oda) - Datang", "달리다 (Dallida) - Lari", "걷다 (Geotda) - Jalan",
                "자다 (Jada) - Tidur", "일어나다 (Ireonada) - Bangun",
                "쓰다 (Sseuda) - Menulis", "읽다 (Ikda) - Membaca", "말하다 (Malhada) - Berbicara",
                "듣다 (Deutda) - Mendengar", "보다 (Boda) - Melihat",
                "생각하다 (Saenggakada) - Berpikir", "알다 (Alda) - Tahu",
                "배우다 (Baeuda) - Belajar", "가르치다 (Gareuchida) - Mengajar",
                "일하다 (Ilhada) - Bekerja", "놀다 (Nolda) - Bermain",
                "사다 (Sada) - Membeli"
        });
        kr.put("Makanan", new String[]{
                "밥 (Bap) - Nasi", "빵 (Ppang) - Roti", "치킨 (Chikin) - Ayam",
                "생선 (Saengseon) - Ikan", "고기 (Gogi) - Daging", "소고기 (Sogogi) - Daging sapi",
                "돼지고기 (Dwaejigogi) - Daging babi", "야채 (Yachae) - Sayur",
                "과일 (Gwa-il) - Buah", "계란 (Gyeran) - Telur", "우유 (Uyu) - Susu",
                "커피 (Keopi) - Kopi", "차 (Cha) - Teh", "물 (Mul) - Air",
                "주스 (Juseu) - Jus", "국 (Guk) - Sup", "면 (Myeon) - Mie",
                "케이크 (Keikeu) - Kue", "아이스크림 (Aiseukeurim) - Es krim",
                "샐러드 (Saelleodeu) - Salad"
        });
        kr.put("Ekspresi Umum", new String[]{
                "감사합니다 (Gamsahamnida) - Terima kasih", "천만에요 (Cheonmaneyo) - Sama‑sama",
                "사랑해요 (Saranghaeyo) - Aku cinta kamu", "미안합니다 (Mianhamnida) - Maaf",
                "실례합니다 (Sillyehamnida) - Permisi", "네 (Ne) - Ya", "아니요 (Aniyo) - Tidak",
                "도와주세요! (Dowajuseyo!) - Tolong!", "화장실 어디예요? (Hwajangsil eodiyeyo?) - Di mana kamar mandi?",
                "이해하지 못합니다 (Ihaehaji mothamnida) - Saya tidak mengerti",
                "얼마예요? (Eolmayeyo?) - Berapa harganya?", "배고파요 (Baegopayo) - Saya lapar",
                "목말라요 (Mokmallayo) - Saya haus", "피곤해요 (Pigonhaeyo) - Saya lelah",
                "길을 잃었어요 (Gireul ileosseoyo) - Saya tersesat", "경찰을 부르세요 (Gyeongchareul bureuseyo) - Panggil polisi",
                "잘했어요! (Jalhaesseoyo) - Bagus!", "문제 없어요 (Munje eopseoyo) - Tidak masalah",
                "축하해요! (Chukahaeyo) - Selamat!", "생일 축하해요! (Saengil chukahaeyo) - Selamat ulang tahun!"
        });
        kr.put("Percakapan", new String[]{
                "잘 지냈어요? (Jal jinaesseoyo?) – Apa kabar?",
                "잘 지냈어요, 감사합니다 (Jal jinaesseoyo, gamsahamnida) – Saya baik, terima kasih",
                "이름이 뭐예요? (Ireumi mwoyeyo?) – Siapa nama kamu?",
                "제 이름은 …입니다 (Je ireumeun …imnida) – Nama saya …",
                "어디에서 왔어요? (Eodieseo wasseoyo?) – Dari mana asalmu?",
                "무슨 일 하세요? (Museun il haseyo?) – Apa pekerjaanmu?",
                "도와줄 수 있어요? (Dowajul su isseoyo?) – Bisa bantu saya?",
                "잘 모르겠어요 (Jal moreugesseoyo) – Saya tidak mengerti",
                "나이가 어떻게 되세요? (Naiga eotteoke doeseyo?) – Berapa umurmu?",
                "이거 얼마예요? (Igeo eolmayeyo?) – Berapa ini?",
                "어디 살아요? (Eodi sarayo?) – Di mana kamu tinggal?",
                "저는 …에 살아요 (Jeoneun …e sarayo) – Saya tinggal di …",
                "영어 할 수 있어요? (Yeongeo hal su isseoyo?) – Bisa bahasa Inggris?",
                "조금요 (Jogeumyo) – Sedikit",
                "지금 몇 시예요? (Jigeum myeot siyeyo?) – Jam berapa sekarang?",
                "…을 찾고 있어요 (…eul chatgo isseoyo) – Saya sedang mencari …",
                "얼마나 멀어요? (Eolmana meoreoyo?) – Seberapa jauh?",
                "다시 말해 주세요 (Dasi malhae juseyo) – Tolong ulangi",
                "저도 반가워요 (Jeodo bangawoyo) – Senang bertemu juga",
                "이게 뭐예요? (Ige mwoyeyo?) – Apa ini?",
                "맛있어요 (Masisseoyo) – Enak sekali",
                "늦어서 미안해요 (Neujeoseo mianhaeyo) – Maaf saya terlambat",
                "다음에 봐요 (Daeume bwayo) – Sampai jumpa lain waktu",
                "밥 먹었어요? (Bap meogeosseoyo?) – Sudah makan?",
                "모르겠어요 (Moreugesseoyo) – Saya tidak tahu",
                "괜찮아요 (Gwaenchana yo) – Tidak apa‑apa",
                "무슨 일이에요? (Museun irieyo?) – Ada apa?",
                "좋네요 (Johneyo) – Bagus sekali",
                "괜찮습니다 (Gwaenchanseumnida) – Tidak masalah",
                "가요! (Gayo!) – Ayo pergi"
        });
        vocabulariesByCategory.put("Korea", kr);

        /* ========= BAHASA ARAB ========= */
        LinkedHashMap<String,String[]> ar = new LinkedHashMap<>();
        ar.put("Salam", new String[]{
                "مرحبا (Marhaban) - Halo", "أهلاً (Ahlan) - Hai",
                "صباح الخير (Sabah alkhayr) - Selamat pagi", "مساء الخير (Masa' alkhayr) - Selamat malam",
                "مع السلامة (Ma’a salama) - Selamat tinggal",
                "تشرفت بلقائك (Tasharraftu biliqa'ik) - Senang bertemu",
                "كيف حالك؟ (Kayfa haluk?) - Apa kabar?", "أراك لاحقاً (Araka lahikan) - Sampai jumpa lagi",
                "أتمنى لك يوماً سعيداً (Atamanna laka yawman sa'eedan) - Semoga harimu menyenangkan",
                "انتبه لنفسك (Intabih linafsik) - Hati‑hati", "تصبح على خير (Tusbah 'ala khayr) - Selamat tidur",
                "حظاً سعيداً (Hadzan sa'idan) - Semoga berhasil", "مبروك (Mabrouk) - Selamat!",
                "عيد ميلاد سعيد (Eid milad sa'id) - Selamat ulang tahun", "عام سعيد (Aam sa'id) - Selamat tahun baru",
                "مرحبا بك (Marhaban bik) - Selamat datang", "يسعد صباحك (Yesaed sabahak) - Selamat pagi (dialek)",
                "ليلة سعيدة (Layla sa'eeda) - Selamat malam", "وداعاً (Wada'an) - Selamat tinggal (formal)",
                "تهانينا (Tahaniina) - Selamat!"
        });
        ar.put("Kata Kerja", new String[]{
                "أكل (Akala) - Makan", "شرب (Shariba) - Minum", "ذهب (Dhahaba) - Pergi",
                "جاء (Jaa'a) - Datang", "ركض (Rakada) - Lari", "مشى (Mashaa) - Jalan",
                "نام (Naama) - Tidur", "استيقظ (Istayqaza) - Bangun",
                "كتب (Kataba) - Menulis", "قرأ (Qara'a) - Membaca", "تحدث (Tahaddatha) - Berbicara",
                "سمع (Sami'a) - Mendengar", "شاهد (Shahada) - Melihat",
                "فكر (Fakkara) - Berpikir", "عرف (Arafa) - Tahu",
                "تعلم (Ta'allama) - Belajar", "علّم (Allama) - Mengajar",
                "عمل (Amila) - Bekerja", "لعب (La'iba) - Bermain",
                "اشترى (Ishtara) - Membeli"
        });
        ar.put("Makanan", new String[]{
                "أرز (Aruz) - Nasi", "خبز (Khobz) - Roti", "دجاج (Dajaj) - Ayam",
                "سمك (Samak) - Ikan", "لحم (Lahm) - Daging", "لحم بقر (Lahm baqar) - Daging sapi",
                "لحم خنزير (Lahm khinzir) - Daging babi", "خضار (Khodar) - Sayur",
                "فاكهة (Fakihah) - Buah", "بيض (Baidh) - Telur", "حليب (Halib) - Susu",
                "قهوة (Qahwah) - Kopi", "شاي (Shay) - Teh", "ماء (Ma') - Air",
                "عصير (Asir) - Jus", "شوربة (Shurba) - Sup", "نودلز (Nudhulz) - Mie",
                "كعك (Ka'ak) - Kue", "آيس كريم (Ice cream) - Es krim", "سلطة (Salatah) - Salad"
        });
        ar.put("Ekspresi Umum", new String[]{
                "شكرا (Shukran) - Terima kasih", "على الرحب والسعة (Ala ar-raghbi wass'ah) - Sama‑sama",
                "أحبك (Uhibbuka) - Aku cinta kamu", "أنا آسف (Ana asif) - Maaf",
                "عفواً (Afwan) - Permisi", "نعم (Na'am) - Ya", "لا (La) - Tidak",
                "النجدة! (Al-najda!) - Tolong!", "أين الحمام؟ (Ayna alhamam?) - Di mana kamar mandi?",
                "لا أفهم (La afham) - Saya tidak mengerti", "كم الثمن؟ (Kam ath-thaman?) - Berapa harganya?",
                "أنا جائع (Ana jaa'i) - Saya lapar", "أنا عطشان (Ana atshaan) - Saya haus",
                "أنا متعب (Ana muta'ab) - Saya lelah", "أنا ضائع (Ana daai') - Saya tersesat",
                "اتصل بالشرطة (Ittasil bilshurta) - Panggil polisi", "أحسنت (Ahsant) - Bagus!",
                "لا مشكلة (La mushkila) - Tidak masalah", "تهانينا (Tahaniina) - Selamat!",
                "عيد ميلاد سعيد! (Eid milad sa'id) - Selamat ulang tahun!"
        });
        ar.put("Percakapan", new String[]{
                "كيف حالك؟ (Kayfa ḥāluka?) – Apa kabar?",
                "أنا بخير، شكراً (Ana bikhayr, shukran) – Saya baik, terima kasih",
                "ما اسمك؟ (Ma ismuka?) – Siapa nama kamu?",
                "اسمي … (Ismi …) – Nama saya …",
                "من أين أنت؟ (Min ayna anta?) – Dari mana asalmu?",
                "ماذا تعمل؟ (Māda ta‘mal?) – Apa pekerjaanmu?",
                "هل يمكنك مساعدتي؟ (Hal yumkinuka musā‘adati?) – Bisakah membantu saya?",
                "لا أفهم (Lā afham) – Saya tidak mengerti",
                "كم عمرك؟ (Kam ‘umruka?) – Berapa umurmu?",
                "بكم هذا؟ (Bikam hādhā?) – Berapa harganya?",
                "أين تعيش؟ (Ayna ta‘īsh?) – Di mana kamu tinggal?",
                "أعيش في … (A‘īshu fī …) – Saya tinggal di …",
                "هل تتكلم الإنجليزية؟ (Hal tatakallamu al‑inglīziyyah?) – Bisa bahasa Inggris?",
                "قليلاً (Qalīlan) – Sedikit",
                "كم الساعة؟ (Kam as‑sā‘ah?) – Jam berapa sekarang?",
                "أبحث عن … (Abḥathu ‘an …) – Saya mencari …",
                "كم يبعد؟ (Kam yab‘ud?) – Seberapa jauh?",
                "هل يمكنك الإعادة؟ (Hal yumkinuka al‑i‘ādah?) – Bisakah ulangi?",
                "تشرفت بلقائك أيضاً (Tasharraftu biliqā’ika ayḍan) – Senang bertemu juga",
                "ما هذا؟ (Mā hādhā?) – Apa ini?",
                "إنه لذيذ (Innahu ladhīdh) – Enak sekali",
                "آسف على التأخير (Āsif ‘ala at‑ta’khīr) – Maaf terlambat",
                "أراك المرة القادمة (Arāka al‑marrah al‑qādimah) – Sampai jumpa lain waktu",
                "هل أكلت؟ (Hal akalta?) – Sudah makan?",
                "لا أعرف (Lā a‘rif) – Saya tidak tahu",
                "لا بأس (Lā ba’s) – Tidak apa‑apa",
                "ماذا حدث؟ (Mādhā ḥadatha?) – Ada apa?",
                "هذا رائع (Hādhā rā’i‘) – Bagus sekali",
                "لا مشكلة (Lā mushkilah) – Tidak masalah",
                "هيا بنا (Hayyā binā) – Ayo pergi"
        });
        vocabulariesByCategory.put("Arab", ar);

        /* ========== BAHASA PRANCIS ========== */
        LinkedHashMap<String,String[]> fr = new LinkedHashMap<>();
        fr.put("Salam", new String[]{
                "Bonjour - Halo", "Salut - Hai", "Bonsoir - Selamat malam",
                "Bonne nuit - Selamat tidur", "Au revoir - Selamat tinggal",
                "Enchanté - Senang bertemu", "Comment ça va? - Apa kabar?",
                "À bientôt - Sampai jumpa", "Bonne journée - Semoga harimu menyenangkan",
                "Prends soin de toi - Hati‑hati", "Bienvenue - Selamat datang",
                "Bonne chance - Semoga berhasil", "Félicitations - Selamat!",
                "Joyeux anniversaire - Selamat ulang tahun", "Joyeux Noël - Selamat Natal",
                "Bonne année - Selamat tahun baru", "À demain - Sampai besok",
                "À tout à l'heure - Sampai nanti", "Repose‑toi bien - Istirahat yang baik",
                "Passe une bonne soirée - Selamat malam (ucapan)"
        });
        fr.put("Kata Kerja", new String[]{
                "Manger - Makan", "Boire - Minum", "Aller - Pergi", "Venir - Datang",
                "Courir - Lari", "Marcher - Jalan", "Dormir - Tidur", "Se réveiller - Bangun",
                "Écrire - Menulis", "Lire - Membaca", "Parler - Berbicara", "Écouter - Mendengar",
                "Voir - Melihat", "Penser - Berpikir", "Savoir - Tahu", "Apprendre - Belajar",
                "Enseigner - Mengajar", "Travailler - Bekerja", "Jouer - Bermain", "Acheter - Membeli"
        });
        fr.put("Makanan", new String[]{
                "Riz - Nasi", "Pain - Roti", "Poulet - Ayam", "Poisson - Ikan",
                "Viande - Daging", "Boeuf - Daging sapi", "Porc - Daging babi",
                "Légumes - Sayur", "Fruits - Buah", "Œuf - Telur", "Lait - Susu",
                "Café - Kopi", "Thé - Teh", "Eau - Air", "Jus - Jus", "Soupe - Sup",
                "Nouilles - Mie", "Gâteau - Kue", "Glace - Es krim", "Salade - Salad"
        });
        fr.put("Ekspresi Umum", new String[]{
                "Merci - Terima kasih", "De rien - Sama‑sama", "Je t’aime - Aku cinta kamu",
                "Je suis désolé - Maaf", "Excusez‑moi - Permisi", "Oui - Ya", "Non - Tidak",
                "À l’aide ! - Tolong!", "Où sont les toilettes ? - Di mana kamar mandi?",
                "Je ne comprends pas - Saya tidak mengerti", "Combien ça coûte ? - Berapa harganya?",
                "J’ai faim - Saya lapar", "J’ai soif - Saya haus", "Je suis fatigué - Saya lelah",
                "Je suis perdu - Saya tersesat", "Appelez la police - Panggil polisi",
                "Bon travail ! - Kerja bagus!", "Pas de problème - Tidak masalah",
                "Félicitations ! - Selamat!", "Joyeux anniversaire ! - Selamat ulang tahun!"
        });
        fr.put("Percakapan", new String[]{
                "Comment ça va ? – Apa kabar?",
                "Ça va bien, merci – Saya baik, terima kasih",
                "Comment tu t’appelles ? – Siapa namamu?",
                "Je m’appelle … – Nama saya …",
                "Tu viens d’où ? – Dari mana asalmu?",
                "Que fais‑tu dans la vie ? – Apa pekerjaanmu?",
                "Peux‑tu m’aider ? – Bisakah kamu membantu saya?",
                "Je ne comprends pas – Saya tidak mengerti",
                "Quel âge as‑tu ? – Berapa umurmu?",
                "C’est combien ? – Berapa harganya?",
                "Où habites‑tu ? – Di mana kamu tinggal?",
                "J’habite à … – Saya tinggal di …",
                "Parles‑tu anglais ? – Bisa bahasa Inggris?",
                "Un peu – Sedikit",
                "Quelle heure est‑il ? – Jam berapa sekarang?",
                "Je cherche … – Saya mencari …",
                "C’est loin ? – Apakah jauh?",
                "Peux‑tu répéter ? – Bisakah kamu ulangi?",
                "Ravi de te revoir – Senang bertemu juga",
                "Qu’est‑ce que c’est ? – Apa ini?",
                "C’est délicieux – Enak sekali",
                "Désolé pour le retard – Maaf saya terlambat",
                "À la prochaine – Sampai jumpa lain waktu",
                "Tu as mangé ? – Sudah makan?",
                "Je ne sais pas – Saya tidak tahu",
                "Ce n’est pas grave – Tidak apa‑apa",
                "Que s’est‑il passé ? – Ada apa?",
                "C’est génial – Bagus sekali",
                "Pas de problème – Tidak masalah",
                "Allons‑y – Ayo pergi"
        });
        vocabulariesByCategory.put("Prancis", fr);

        /* ========== BAHASA SPANYOL ========== */
        LinkedHashMap<String,String[]> es = new LinkedHashMap<>();
        es.put("Salam", new String[]{
                "Hola - Halo", "Buenos días - Selamat pagi", "Buenas tardes - Selamat sore",
                "Buenas noches - Selamat malam", "Adiós - Selamat tinggal",
                "Encantado - Senang bertemu", "¿Cómo estás? - Apa kabar?",
                "Hasta luego - Sampai jumpa", "Que tengas un buen día - Semoga harimu menyenangkan",
                "Cuídate - Hati‑hati", "Bienvenido - Selamat datang",
                "Buena suerte - Semoga berhasil", "Felicidades - Selamat!",
                "Feliz cumpleaños - Selamat ulang tahun", "Feliz Navidad - Selamat Natal",
                "Feliz año nuevo - Selamat tahun baru", "Hasta mañana - Sampai besok",
                "Nos vemos pronto - Sampai jumpa lagi", "Que descanses - Selamat istirahat",
                "Que tengas buena noche - Selamat malam (ucapan)"
        });
        es.put("Kata Kerja", new String[]{
                "Comer - Makan", "Beber - Minum", "Ir - Pergi", "Venir - Datang",
                "Correr - Lari", "Caminar - Jalan", "Dormir - Tidur", "Despertar - Bangun",
                "Escribir - Menulis", "Leer - Membaca", "Hablar - Berbicara", "Escuchar - Mendengar",
                "Ver - Melihat", "Pensar - Berpikir", "Saber - Tahu", "Aprender - Belajar",
                "Enseñar - Mengajar", "Trabajar - Bekerja", "Jugar - Bermain", "Comprar - Membeli"
        });
        es.put("Makanan", new String[]{
                "Arroz - Nasi", "Pan - Roti", "Pollo - Ayam", "Pescado - Ikan",
                "Carne - Daging", "Carne de res - Daging sapi", "Carne de cerdo - Daging babi",
                "Verdura - Sayur", "Fruta - Buah", "Huevo - Telur", "Leche - Susu",
                "Café - Kopi", "Té - Teh", "Agua - Air", "Jugo - Jus", "Sopa - Sup",
                "Fideos - Mie", "Pastel - Kue", "Helado - Es krim", "Ensalada - Salad"
        });
        es.put("Ekspresi Umum", new String[]{
                "Gracias - Terima kasih", "De nada - Sama‑sama", "Te quiero - Aku cinta kamu",
                "Lo siento - Maaf", "Disculpe - Permisi", "Sí - Ya", "No - Tidak",
                "¡Ayuda! - Tolong!", "¿Dónde está el baño? - Di mana kamar mandi?",
                "No entiendo - Saya tidak mengerti", "¿Cuánto cuesta? - Berapa harganya?",
                "Tengo hambre - Saya lapar", "Tengo sed - Saya haus", "Estoy cansado - Saya lelah",
                "Estoy perdido - Saya tersesat", "Llame a la policía - Panggil polisi",
                "¡Buen trabajo! - Kerja bagus!", "No hay problema - Tidak masalah",
                "¡Felicidades! - Selamat!", "¡Feliz cumpleaños! - Selamat ulang tahun!"
        });
        es.put("Percakapan", new String[]{
                "¿Cómo estás? – Apa kabar?",
                "Estoy bien, gracias – Saya baik, terima kasih",
                "¿Cómo te llamas? – Siapa namamu?",
                "Me llamo … – Nama saya …",
                "¿De dónde eres? – Dari mana asalmu?",
                "¿A qué te dedicas? – Apa pekerjaanmu?",
                "¿Puedes ayudarme? – Bisakah kamu membantu saya?",
                "No entiendo – Saya tidak mengerti",
                "¿Cuántos años tienes? – Berapa umurmu?",
                "¿Cuánto cuesta esto? – Berapa ini?",
                "¿Dónde vives? – Di mana kamu tinggal?",
                "Vivo en … – Saya tinggal di …",
                "¿Hablas inglés? – Bisa bahasa Inggris?",
                "Un poco – Sedikit",
                "¿Qué hora es? – Jam berapa sekarang?",
                "Busco … – Saya sedang mencari …",
                "¿Está lejos? – Apakah jauh?",
                "¿Puedes repetir? – Bisa ulangi?",
                "Encantado de verte – Senang bertemu juga",
                "¿Qué es esto? – Apa ini?",
                "Está delicioso – Enak sekali",
                "Perdón por llegar tarde – Maaf saya terlambat",
                "Hasta la próxima – Sampai jumpa lain waktu",
                "¿Has comido? – Apakah kamu sudah makan?",
                "No lo sé – Saya tidak tahu",
                "No importa – Tidak apa‑apa",
                "¿Qué pasó? – Ada apa?",
                "Es genial – Bagus sekali",
                "No hay problema – Tidak masalah",
                "¡Vamos! – Ayo pergi"
        });
        vocabulariesByCategory.put("Spanyol", es);
    }

}
