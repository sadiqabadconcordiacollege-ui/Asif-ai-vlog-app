package com.example.data.content

import com.example.model.QuranAyah
import com.example.model.QuranSurah

/**
 * Preloaded core daily Surahs and Ayatul Kursi available 100% offline immediately upon install.
 * Full 114-Surah Quran text (Arabic + Urdu + English) can be downloaded in the Offline tab
 * from api.alquran.cloud and persisted locally to app storage.
 */
object QuranPreloadedData {
    val surahs: List<QuranSurah> = listOf(
        QuranSurah(
            number = 1,
            nameArabic = "الفاتحة",
            nameEnglish = "Al-Fatihah",
            meaningEnglish = "The Opening",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے", "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
                QuranAyah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "سب تعریف اللہ ہی کے لیے ہے جو تمام جہانوں کا پالنے والا ہے", "[All] praise is [due] to Allah, Lord of the worlds -"),
                QuranAyah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "بڑا مہربان نہایت رحم والا ہے", "The Entirely Merciful, the Especially Merciful,"),
                QuranAyah(4, "مَالِكِ يَوْمِ الدِّينِ", "انصاف کے دن کا مالک ہے", "Sovereign of the Day of Recompense."),
                QuranAyah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں", "It is You we worship and You we ask for help."),
                QuranAyah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "ہمیں سیدھا راستہ دکھا", "Guide us to the straight path -"),
                QuranAyah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "ان لوگوں کا راستہ جن پر تو نے انعام کیا، نہ ان کا جن پر غضب کیا گیا اور نہ گمراہوں کا", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray."),
            ),
        ),
        QuranSurah(
            number = 2,
            nameArabic = "آية الكرسي (البقرة ٢٥٥)",
            nameEnglish = "Ayatul Kursi (Al-Baqarah 255)",
            meaningEnglish = "The Verse of the Throne",
            revelationType = "Medinan",
            ayahs = listOf(
                QuranAyah(
                    255,
                    "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                    "اللہ کے سوا کوئی معبود نہیں، وہ زندہ ہے، سب کو تھامنے والا ہے، اسے نہ اونگھ آتی ہے اور نہ نیند۔ جو کچھ آسمانوں میں ہے اور جو کچھ زمین میں ہے سب اسی کا ہے۔ کون ہے جو اس کے سامنے اس کی اجازت کے بغیر سفارش کر سکے؟ وہ جانتا ہے جو ان کے آگے ہے اور جو ان کے پیچھے ہے۔ اور وہ اس کے علم میں سے کسی چیز کا احاطہ نہیں کر سکتے مگر جتنا وہ چاہے۔ اس کی کرسی آسمانوں اور زمین کو گھیرے ہوئے ہے اور ان دونوں کی حفاظت اسے تھکاتی نہیں۔ اور وہ بہت بلند اور عظیم ہے۔",
                    "Allah - there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
                ),
            ),
        ),
        QuranSurah(
            number = 97,
            nameArabic = "القدر",
            nameEnglish = "Al-Qadr",
            meaningEnglish = "The Power",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "بے شک ہم نے اس (قرآن) کو شبِ قدر میں نازل فرمایا", "Indeed, We sent the Quran down during the Night of Decree."),
                QuranAyah(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "اور آپ کو کیا معلوم کہ شبِ قدر کیا ہے؟", "And what can make you know what is the Night of Decree?"),
                QuranAyah(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "شبِ قدر ہزار مہینوں سے بہتر ہے", "The Night of Decree is better than a thousand months."),
                QuranAyah(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "اس میں فرشتے اور روح (جبریل) اپنے رب کے حکم سے ہر کام لے کر اترتے ہیں", "The angels and the Spirit descend therein by permission of their Lord for every matter."),
                QuranAyah(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "وہ رات صبح طلوع ہونے تک سراسر سلامتی ہے", "Peace it is until the emergence of dawn."),
            ),
        ),
        QuranSurah(
            number = 103,
            nameArabic = "العصر",
            nameEnglish = "Al-Asr",
            meaningEnglish = "The Declining Day",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "وَالْعَصْرِ", "زمانے کی قسم", "By time,"),
                QuranAyah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "بے شک انسان گھاٹے میں ہے", "Indeed, mankind is in loss,"),
                QuranAyah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "سوائے ان لوگوں کے جو ایمان لائے اور نیک عمل کیے اور ایک دوسرے کو حق اور صبر کی وصیت کی", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience."),
            ),
        ),
        QuranSurah(
            number = 105,
            nameArabic = "الفيل",
            nameEnglish = "Al-Fil",
            meaningEnglish = "The Elephant",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "کیا آپ نے نہیں دیکھا کہ آپ کے رب نے ہاتھی والوں کے ساتھ کیا کیا؟", "Have you not considered, [O Muhammad], how your Lord dealt with the companions of the elephant?"),
                QuranAyah(2, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "کیا اس نے ان کی چال کو ناکام نہیں بنا دیا؟", "Did He not make their plan into misguidance?"),
                QuranAyah(3, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "اور ان پر جھنڈ کے جھنڈ پرندے بھیجے", "And He sent against them birds in flocks,"),
                QuranAyah(4, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "جو ان پر پکی ہوئی مٹی کی کنکریاں مارتے تھے", "Striking them with stones of hard clay,"),
                QuranAyah(5, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "پھر انہیں کھائے ہوئے بھوسے کی طرح کر دیا", "And He made them like eaten straw."),
            ),
        ),
        QuranSurah(
            number = 106,
            nameArabic = "قريش",
            nameEnglish = "Quraysh",
            meaningEnglish = "Quraysh",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "لِإِيلَافِ قُرَيْشٍ", "قریش کو مانوس کرنے کے باعث", "For the accustomed security of the Quraysh -"),
                QuranAyah(2, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "ان کو سردی اور گرمی کے سفر سے مانوس رکھنے کی وجہ سے", "Their accustomed security [in] the caravan of winter and summer -"),
                QuranAyah(3, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "تو انہیں چاہیے کہ اس گھر (کعبہ) کے رب کی عبادت کریں", "Let them worship the Lord of this House,"),
                QuranAyah(4, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "جس نے انہیں بھوک میں کھلایا اور خوف سے امن بخشا", "Who has fed them, [saving them] from hunger and made them safe, [saving them] from fear."),
            ),
        ),
        QuranSurah(
            number = 108,
            nameArabic = "الكوثر",
            nameEnglish = "Al-Kawthar",
            meaningEnglish = "The Abundance",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "بے شک ہم نے آپ کو (حوضِ) کوثر عطا فرمایا", "Indeed, We have granted you, [O Muhammad], al-Kawthar."),
                QuranAyah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "پس اپنے رب کے لیے نماز پڑھیے اور قربانی کیجیے", "So pray to your Lord and sacrifice [to Him alone]."),
                QuranAyah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "بے شک آپ کا دشمن ہی بے نام و نشان ہے", "Indeed, your enemy is the one cut off."),
            ),
        ),
        QuranSurah(
            number = 109,
            nameArabic = "الكافرون",
            nameEnglish = "Al-Kafirun",
            meaningEnglish = "The Disbelievers",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "کہہ دیجیے: اے کافرو!", "Say, \"O disbelievers,"),
                QuranAyah(2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "میں اس کی عبادت نہیں کرتا جس کی تم عبادت کرتے ہو", "I do not worship what you worship."),
                QuranAyah(3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "اور نہ تم اس کی عبادت کرنے والے ہو جس کی میں عبادت کرتا ہوں", "Nor are you worshippers of what I worship."),
                QuranAyah(4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "اور نہ میں اس کی عبادت کرنے والا ہوں جس کی تم عبادت کرتے رہے ہو", "Nor will I be a worshipper of what you worship."),
                QuranAyah(5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "اور نہ تم اس کی عبادت کرنے والے ہو جس کی میں عبادت کرتا ہوں", "Nor will you be worshippers of what I worship."),
                QuranAyah(6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "تمہارے لیے تمہارا دین اور میرے لیے میرا دین ہے", "For you is your religion, and for me is my religion.\""),
            ),
        ),
        QuranSurah(
            number = 112,
            nameArabic = "الإخلاص",
            nameEnglish = "Al-Ikhlas",
            meaningEnglish = "The Sincerity",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "کہہ دیجیے: وہ اللہ ایک ہے", "Say, \"He is Allah, [who is] One,"),
                QuranAyah(2, "اللَّهُ الصَّمَدُ", "اللہ بے نیاز ہے", "Allah, the Eternal Refuge."),
                QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "نہ اس کی کوئی اولاد ہے اور نہ وہ کسی سے پیدا ہوا", "He neither begets nor is born,"),
                QuranAyah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "اور نہ کوئی اس کا ہمسر ہے", "Nor is there to Him any equivalent.\""),
            ),
        ),
        QuranSurah(
            number = 113,
            nameArabic = "الفلق",
            nameEnglish = "Al-Falaq",
            meaningEnglish = "The Daybreak",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "کہہ دیجیے: میں صبح کے رب کی پناہ مانگتا ہوں", "Say, \"I seek refuge in the Lord of daybreak"),
                QuranAyah(2, "مِن شَرِّ مَا خَلَقَ", "ہر اس چیز کے شر سے جو اس نے پیدا کی", "From the evil of that which He created"),
                QuranAyah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "اور اندھیری رات کے شر سے جب وہ چھا جائے", "And from the evil of darkness when it settles"),
                QuranAyah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "اور گرہوں میں پھونکنے والیوں کے شر سے", "And from the evil of the blowers in knots"),
                QuranAyah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "اور حسد کرنے والے کے شر سے جب وہ حسد کرے", "And from the evil of an envier when he envies.\""),
            ),
        ),
        QuranSurah(
            number = 114,
            nameArabic = "الناس",
            nameEnglish = "An-Nas",
            meaningEnglish = "Mankind",
            revelationType = "Meccan",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "کہہ دیجیے: میں لوگوں کے رب کی پناہ مانگتا ہوں", "Say, \"I seek refuge in the Lord of mankind,"),
                QuranAyah(2, "مَلِكِ النَّاسِ", "لوگوں کے بادشاہ کی", "The Sovereign of mankind,"),
                QuranAyah(3, "إِلَٰهِ النَّاسِ", "لوگوں کے معبود کی", "The God of mankind,"),
                QuranAyah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "وسوسہ ڈالنے والے، پیچھے ہٹ جانے والے کے شر سے", "From the evil of the retreating whisperer -"),
                QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "جو لوگوں کے سینوں میں وسوسے ڈالتا ہے", "Who whispers [evil] into the breasts of mankind -"),
                QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "جنوں اور انسانوں میں سے", "From among the jinn and mankind.\""),
            ),
        ),
    )
}
