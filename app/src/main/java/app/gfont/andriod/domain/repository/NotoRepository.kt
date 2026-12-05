package app.gfont.andriod.domain.repository

import app.gfont.andriod.domain.model.NotoEmojiItem
import app.gfont.andriod.domain.model.NotoItem
import app.gfont.andriod.domain.model.ScriptCategory

class NotoRepository {

    fun getLivingScripts(): List<NotoItem> = listOf(
        NotoItem("noto_devanagari", "Noto Sans Devanagari", "नमस्ते", "South Asia", "सभी मनुष्यों को गौरव और अधिकारों के विषय में जन्मजात स्वतंत्रता और समानता प्राप्त हैं।", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_japanese", "Noto Sans JP", "こんにちは", "East Asia", "すべての人間は、生まれながらにして自由であり、かつ、尊厳と権利とについて平等である。", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_korean", "Noto Sans KR", "안녕하세요", "East Asia", "모든 인간은 태어날 때부터 자유로우며 그 존엄과 권리에 있어 동등하다.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_arabic", "Noto Sans Arabic", "مرحبا", "Middle East", "يولد جميع الناس أحراراً متساوين في الكرامة والحقوق.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_cyrillic", "Noto Sans Cyrillic", "Здравствуйте", "Eastern Europe", "Все люди рождаются свободными и равными в своем достоинстве и правах.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_thai", "Noto Sans Thai", "สวัสดี", "Southeast Asia", "มนุษย์ทั้งปวงเกิดมามีอิสระและเสมอภาคกันในศักดิ์ศรีและสิทธิ", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_hebrew", "Noto Sans Hebrew", "שלום", "Middle East", "כל בני אדם נולדו בני חורין ושווים בערכם ובזכויותיהם.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_greek", "Noto Sans Greek", "Γειά σας", "Southern Europe", "Όλοι οι άνθρωποι γεννιούνται ελεύθεροι και ίσοι στην αξιοπρέπεια και τα δικαιώματα.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_tamil", "Noto Sans Tamil", "வணக்கம்", "South Asia", "மனிதப் பிறவியினர் அனைவரும் சுதந்திரமாகவே பிறக்கின்றனர்.", scriptType = ScriptCategory.LIVING),
        NotoItem("noto_bengali", "Noto Sans Bengali", "নমস্কার", "South Asia", "সমস্ত মানুষ স্বাধীনভাবে সমান মর্যাদা এবং অধিকার নিয়ে জন্মগ্রহণ করে।", scriptType = ScriptCategory.LIVING)
    )

    fun getHistoricalScripts(): List<NotoItem> = listOf(
        NotoItem("noto_brahmi", "Noto Sans Brahmi", "𑀅𑀲𑁄𑀓", "Ancient India (3rd C. BCE)", "𑀤𑁂𑀯𑀸𑀦𑀁𑀧𑀺𑀬𑁂𑀦 𑀧𑀺𑀬𑀤𑀲𑀺𑀦 𑀮𑀸𑀚𑀺𑀦", scriptType = ScriptCategory.HISTORICAL),
        NotoItem("noto_egyptian", "Noto Sans Egyptian Hieroglyphs", "𓀀𓁐𓅃", "Ancient Egypt (3200 BCE)", "𓇓𓏏𓊵𓏙 𓊹𓊹𓊹 𓈖 𓎡𓄿 𓈖", scriptType = ScriptCategory.HISTORICAL),
        NotoItem("noto_cuneiform", "Noto Sans Cuneiform", "𒀭 𒂗 𒆤", "Ancient Mesopotamia", "𒈗 𒆗 𒂵 𒈗 𒋀 𒀊 𒆠 𒈠", scriptType = ScriptCategory.HISTORICAL),
        NotoItem("noto_runic", "Noto Sans Runic", "ᚠᚢᚦᚨᚱᚲ", "Ancient Northern Europe", "᛬ ᚱᚢᚾᛟ ᚱᛖᛁᛏ ᛬ ᚠᚨᚦᛁᚱ ᛬", scriptType = ScriptCategory.HISTORICAL),
        NotoItem("noto_phoenician", "Noto Sans Phoenician", "𐤀𐤋𐤐", "Ancient Mediterranean", "𐤀𐤍𐤊 𐤌𐤔𐤏 𐤁𐤍 𐤊𐤌𐤔", scriptType = ScriptCategory.HISTORICAL)
    )

    fun getAnimatedEmojis(): List<NotoEmojiItem> = listOf(
        NotoEmojiItem("emoji_sparkles", "Sparkles", "https://fonts.gstatic.com/s/e/notoemoji/latest/2728/lottie.json", "Celebration", "2728", "✨"),
        NotoEmojiItem("emoji_fire", "Fire", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f525/lottie.json", "Activity", "1f525", "🔥"),
        NotoEmojiItem("emoji_rocket", "Rocket", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f680/lottie.json", "Travel", "1f680", "🚀"),
        NotoEmojiItem("emoji_heart_fire", "Heart on Fire", "https://fonts.gstatic.com/s/e/notoemoji/latest/2764_fe0f_200d_1f525/lottie.json", "Emotion", "2764-1f525", "❤️‍🔥"),
        NotoEmojiItem("emoji_gem", "Gem Stone", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f48e/lottie.json", "Objects", "1f48e", "💎"),
        NotoEmojiItem("emoji_party", "Party Popper", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f389/lottie.json", "Celebration", "1f389", "🎉"),
        NotoEmojiItem("emoji_sunglasses", "Smiling Face with Sunglasses", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f60e/lottie.json", "Smileys", "1f60e", "😎"),
        NotoEmojiItem("emoji_glowing_star", "Glowing Star", "https://fonts.gstatic.com/s/e/notoemoji/latest/1f31f/lottie.json", "Nature", "1f31f", "🌟")
    )
}
