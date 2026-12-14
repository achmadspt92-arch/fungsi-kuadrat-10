package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PlumAccent
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.VioletAccent
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class AppDestination(
    val id: String,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color
) {
    HOME("home", "0", "Beranda", "Menu Utama", IndigoPrimary),
    COVER("sampul", "1", "Halaman Sampul", "Identitas Modul & Kelas X", IndigoPrimary),
    INTRO("pendahuluan", "2", "Pendahuluan", "Tujuan & Apersepsi Basket", TealSecondary),
    MATERIAL("materi", "3", "Uraian Materi", "Peta Konsep, Ringkasan & Contoh", VioletAccent),
    SIMULATION("simulasi", "4", "Pendalaman Materi", "Simulasi Grafik Dinamis", SunnyAmber),
    QUIZ("latihan", "5", "Latihan Soal", "Kuis Interaktif & Skor", RoseAccent),
    HOTS("hots", "6", "Studi Kasus & HOTS", "Tantangan Kontekstual", EmeraldAccent),
    REFLECTION("refleksi", "7", "Refleksi Belajar", "Jurnal & Evaluasi Diri", SkyAccent),
    CLOSING("penutup", "8", "Penutup", "Referensi & Pengembang", PlumAccent),
    TEACHER_DATA("kontrol_guru", "G", "Data & Durasi Siswa", "Kontrol Aktivitas Belajar", IndigoPrimary);

    companion object {
        val learningModules = listOf(COVER, INTRO, MATERIAL, SIMULATION, QUIZ, HOTS, REFLECTION, CLOSING)
    }
}

object QuadraticMathUtils {
    fun formatDuration(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return if (hours > 0L) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    fun formatNum(value: Float): String {
        val rounded = (value * 100f).roundToInt() / 100f
        return if (abs(rounded - rounded.roundToInt()) < 0.005f) {
            rounded.roundToInt().toString()
        } else if (abs(rounded * 10f - (rounded * 10f).roundToInt()) < 0.05f) {
            String.format("%.1f", rounded)
        } else {
            String.format("%.2f", rounded)
        }
    }

    fun formatEquation(a: Float, b: Float, c: Float): String {
        val sb = StringBuilder("f(x) = ")
        var hasTerm = false

        if (abs(a) > 0.001f) {
            val absA = abs(a)
            val prefix = if (a < 0f) "-" else ""
            val coef = if (abs(absA - 1f) < 0.001f) "" else formatNum(absA)
            sb.append("${prefix}${coef}x²")
            hasTerm = true
        }

        if (abs(b) > 0.001f) {
            val absB = abs(b)
            val sign = when {
                !hasTerm && b < 0f -> "-"
                !hasTerm -> ""
                b < 0f -> " - "
                else -> " + "
            }
            val coef = if (abs(absB - 1f) < 0.001f) "" else formatNum(absB)
            sb.append("${sign}${coef}x")
            hasTerm = true
        }

        if (abs(c) > 0.001f || !hasTerm) {
            val absC = abs(c)
            val sign = when {
                !hasTerm && c < 0f -> "-"
                !hasTerm -> ""
                c < 0f -> " - "
                else -> " + "
            }
            sb.append("${sign}${formatNum(absC)}")
        }
        return sb.toString()
    }

    fun discriminant(a: Float, b: Float, c: Float): Float = b * b - 4f * a * c

    fun vertexX(a: Float, b: Float): Float = if (abs(a) < 0.001f) 0f else -b / (2f * a)

    fun vertexY(a: Float, b: Float, c: Float): Float {
        val xp = vertexX(a, b)
        return a * xp * xp + b * xp + c
    }

    fun xIntercepts(a: Float, b: Float, c: Float): List<Float> {
        if (abs(a) < 0.001f) return emptyList()
        val d = discriminant(a, b, c)
        return when {
            d < -0.0001f -> emptyList()
            abs(d) <= 0.0001f -> listOf(vertexX(a, b))
            else -> {
                val sqrtD = sqrt(d)
                listOf((-b - sqrtD) / (2f * a), (-b + sqrtD) / (2f * a)).sorted()
            }
        }
    }
}

data class ConceptNodeItem(
    val id: String,
    val title: String,
    val formula: String,
    val shortSummary: String,
    val detailedPoints: List<String>,
    val accent: Color,
    val previewA: Float,
    val previewB: Float,
    val previewC: Float
)

data class WorkedExampleItem(
    val id: String,
    val title: String,
    val problem: String,
    val steps: List<String>,
    val finalAnswer: String,
    val a: Float,
    val b: Float,
    val c: Float
)

data class QuizQuestionItem(
    val id: Int,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val graphA: Float? = null,
    val graphB: Float? = null,
    val graphC: Float? = null
)

data class HotsStepQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class HotsCaseItem(
    val id: String,
    val title: String,
    val category: String,
    val scenario: String,
    val formulaText: String,
    val hint: String,
    val a: Float,
    val b: Float,
    val c: Float,
    val maxX: Float,
    val minX: Float,
    val steps: List<HotsStepQuestion>
)

object QuadraticCurriculumData {
    val mascotTips = listOf(
        "Halo! Aku Kubi si Parabola. Jika a > 0, kurvaku tersenyum ke atas seperti diriku!",
        "Nilai c adalah titik potong kurva dengan sumbu-Y di koordinat (0, c)!",
        "Diskriminan D = b² - 4ac menentukan berapa kali parabola memotong sumbu-X.",
        "Sumbu simetri x = -b / (2a) selalu membelah parabola menjadi dua sisi simetris!",
        "Lemparan bola basket dan air mancur mengikuti lintasan fungsi kuadrat lho!",
        "Nilai ekstrem (maksimum/minimum) selalu terjadi tepat di titik puncak (xₚ, yₚ)!"
    )

    val conceptNodes = listOf(
        ConceptNodeItem(
            id = "bentuk_umum",
            title = "Bentuk Umum",
            formula = "f(x) = ax² + bx + c",
            shortSummary = "Syarat mutlak: a ≠ 0 agar pangkat tertingginya tetap 2.",
            detailedPoints = listOf(
                "a = koefisien x² (menentukan arah & kelengkungan parabola).",
                "b = koefisien x (memengaruhi pergeseran horizontal titik puncak).",
                "c = konstanta (titik potong grafik terhadap sumbu-Y di (0, c)).",
                "Domain alaminya adalah seluruh bilangan real (x ∈ ℝ)."
            ),
            accent = IndigoPrimary,
            previewA = 1f,
            previewB = 0f,
            previewC = -2f
        ),
        ConceptNodeItem(
            id = "peran_koefisien",
            title = "Peran a, b, c",
            formula = "a > 0 (∪)  |  a < 0 (∩)",
            shortSummary = "Nilai a menentukan terbuka ke atas/bawah dan lebar bukaan kurva.",
            detailedPoints = listOf(
                "Jika a > 0: parabola terbuka ke atas dan memiliki nilai minimum.",
                "Jika a < 0: parabola terbuka ke bawah dan memiliki nilai maksimum.",
                "Semakin besar |a|, kurva parabola semakin sempit/runcing.",
                "Jika a dan b bertanda sama, puncak berada di kiri sumbu-Y; jika berlawanan, di kanan sumbu-Y."
            ),
            accent = TealSecondary,
            previewA = -1f,
            previewB = 2f,
            previewC = 3f
        ),
        ConceptNodeItem(
            id = "diskriminan",
            title = "Diskriminan (D)",
            formula = "D = b² - 4ac",
            shortSummary = "Penentu jumlah titik potong parabola dengan sumbu-X.",
            detailedPoints = listOf(
                "D > 0 → memotong sumbu-X di 2 titik berbeda (dua akar real berbeda).",
                "D = 0 → menyinggung sumbu-X tepat di 1 titik (dua akar kembar).",
                "D < 0 → tidak memotong maupun menyinggung sumbu-X (definit positif/negatif)."
            ),
            accent = CoralTertiary,
            previewA = 1f,
            previewB = -4f,
            previewC = 4f
        ),
        ConceptNodeItem(
            id = "puncak_simetri",
            title = "Puncak & Simetri",
            formula = "xₚ = -b/2a , yₚ = -D/4a",
            shortSummary = "Garis cermin parabola dan titik tertingginya/terendahnya.",
            detailedPoints = listOf(
                "Sumbu simetri membagi parabola menjadi 2 bagian simetris: x = -b / (2a).",
                "Titik puncak (ekstrem): P(xₚ, yₚ) dengan yₚ = f(xₚ) = -D / (4a).",
                "Nilai maksimum atau minimum fungsi kuadrat adalah yₚ."
            ),
            accent = VioletAccent,
            previewA = 1f,
            previewB = -2f,
            previewC = -3f
        ),
        ConceptNodeItem(
            id = "menyusun_fungsi",
            title = "Menyusun Fungsi",
            formula = "f(x) = a(x - xₚ)² + yₚ",
            shortSummary = "Tiga cara menyusun persamaan fungsi kuadrat dari informasi grafik.",
            detailedPoints = listOf(
                "Diketahui titik puncak (xₚ, yₚ) & 1 titik lain: gunakan y = a(x - xₚ)² + yₚ.",
                "Diketahui 2 titik potong sumbu-X (x₁, 0), (x₂, 0) & 1 titik lain: y = a(x - x₁)(x - x₂).",
                "Diketahui 3 titik sembarang: substitusi ke y = ax² + bx + c lalu eliminasi/substitusi."
            ),
            accent = SunnyAmber,
            previewA = 0.5f,
            previewB = -2f,
            previewC = 0f
        )
    )

    val workedExamples = listOf(
        WorkedExampleItem(
            id = "ex1",
            title = "Contoh 1: Titik Puncak & Sumbu Simetri",
            problem = "Tentukan sumbu simetri, titik puncak, dan titik potong sumbu-Y dari f(x) = x² - 4x + 3!",
            steps = listOf(
                "Identifikasi koefisien: a = 1, b = -4, c = 3.",
                "Karena a = 1 > 0, parabola terbuka ke atas (puncak berupa titik minimum).",
                "Hitung sumbu simetri: xₚ = -b / (2a) = -(-4) / (2 · 1) = 4 / 2 = 2.",
                "Substitusi xₚ = 2 ke fungsi: yₚ = (2)² - 4(2) + 3 = 4 - 8 + 3 = -1.",
                "Titik potong sumbu-Y saat x = 0: f(0) = 3, sehingga titiknya (0, 3)."
            ),
            finalAnswer = "Sumbu simetri x = 2, Titik Puncak (2, -1), Potong sumbu-Y di (0, 3).",
            a = 1f,
            b = -4f,
            c = 3f
        ),
        WorkedExampleItem(
            id = "ex2",
            title = "Contoh 2: Menyusun Persamaan dari Puncak",
            problem = "Suatu fungsi kuadrat memiliki titik puncak (1, 4) dan melalui titik (3, 0). Tentukan persamaannya!",
            steps = listOf(
                "Gunakan bentuk puncak: f(x) = a(x - xₚ)² + yₚ.",
                "Substitusi puncak (1, 4): f(x) = a(x - 1)² + 4.",
                "Substitusi titik yang dilalui (3, 0): 0 = a(3 - 1)² + 4.",
                "Selesaikan untuk a: 0 = 4a + 4 → 4a = -4 → a = -1.",
                "Jabarkan kembali: f(x) = -1(x² - 2x + 1) + 4 = -x² + 2x + 3."
            ),
            finalAnswer = "f(x) = -x² + 2x + 3",
            a = -1f,
            b = 2f,
            c = 3f
        ),
        WorkedExampleItem(
            id = "ex3",
            title = "Contoh 3: Analisis Diskriminan",
            problem = "Selidiki posisi grafik f(x) = 2x² - 4x + 5 terhadap sumbu-X!",
            steps = listOf(
                "Identifikasi: a = 2, b = -4, c = 5.",
                "Hitung Diskriminan: D = b² - 4ac = (-4)² - 4(2)(5) = 16 - 40 = -24.",
                "Karena D = -24 < 0 dan a = 2 > 0, grafik tidak memotong sumbu-X dan selalu berada di atas sumbu-X (definit positif)."
            ),
            finalAnswer = "D = -24 < 0: Grafik terbuka ke atas dan melayang di atas sumbu-X.",
            a = 2f,
            b = -4f,
            c = 5f
        )
    )

    val quizQuestions = listOf(
        QuizQuestionItem(
            id = 1,
            topic = "Karakteristik Koefisien a",
            question = "Perhatikan grafik parabola berikut: f(x) = -x² + 2x + 3. Pernyataan manakah yang BENAR?",
            options = listOf(
                "Parabola terbuka ke atas dan punya nilai minimum",
                "Parabola terbuka ke bawah dan punya nilai maksimum",
                "Parabola memotong sumbu-Y di (0, -1)",
                "Parabola tidak memotong sumbu-X"
            ),
            correctIndex = 1,
            explanation = "Karena koefisien a = -1 (< 0), parabola terbuka ke bawah sehingga titik puncaknya merupakan nilai maksimum.",
            graphA = -1f,
            graphB = 2f,
            graphC = 3f
        ),
        QuizQuestionItem(
            id = 2,
            topic = "Sumbu Simetri",
            question = "Persamaan sumbu simetri dari fungsi kuadrat f(x) = 2x² - 8x + 5 adalah...",
            options = listOf("x = -2", "x = 2", "x = 4", "x = -4"),
            correctIndex = 1,
            explanation = "Sumbu simetri xₚ = -b / (2a) = -(-8) / (2 · 2) = 8 / 4 = 2.",
            graphA = 2f,
            graphB = -8f,
            graphC = 5f
        ),
        QuizQuestionItem(
            id = 3,
            topic = "Titik Puncak",
            question = "Koordinat titik puncak (ekstrem) dari grafik f(x) = x² - 6x + 5 adalah...",
            options = listOf("(3, -4)", "(-3, 4)", "(3, 4)", "(6, 5)"),
            correctIndex = 0,
            explanation = "xₚ = -(-6)/(2·1) = 3. Lalu yₚ = f(3) = 3² - 6(3) + 5 = 9 - 18 + 5 = -4. Jadi titik puncaknya (3, -4).",
            graphA = 1f,
            graphB = -6f,
            graphC = 5f
        ),
        QuizQuestionItem(
            id = 4,
            topic = "Diskriminan",
            question = "Nilai diskriminan D dari fungsi kuadrat f(x) = x² + 4x + 4 adalah...",
            options = listOf("D = 16 (2 titik potong)", "D = 0 (menyinggung sumbu-X)", "D = -16 (tidak memotong)", "D = 8 (2 titik potong)"),
            correctIndex = 1,
            explanation = "D = b² - 4ac = 4² - 4(1)(4) = 16 - 16 = 0. Karena D = 0, parabola menyinggung sumbu-X di 1 titik (-2, 0).",
            graphA = 1f,
            graphB = 4f,
            graphC = 4f
        ),
        QuizQuestionItem(
            id = 5,
            topic = "Titik Potong Sumbu-Y",
            question = "Grafik f(x) = 3x² - 5x - 6 memotong sumbu-Y pada koordinat...",
            options = listOf("(3, 0)", "(0, 3)", "(0, -6)", "(-5, 0)"),
            correctIndex = 2,
            explanation = "Titik potong sumbu-Y terjadi saat x = 0, sehingga f(0) = -6. Koordinatnya adalah (0, -6)."
        ),
        QuizQuestionItem(
            id = 6,
            topic = "Menyusun Fungsi Kuadrat",
            question = "Fungsi kuadrat yang memotong sumbu-X di (-1, 0) dan (3, 0) serta melalui (0, -3) adalah...",
            options = listOf(
                "f(x) = x² - 2x - 3",
                "f(x) = x² + 2x - 3",
                "f(x) = -x² + 2x - 3",
                "f(x) = 2x² - 4x - 3"
            ),
            correctIndex = 0,
            explanation = "f(x) = a(x + 1)(x - 3). Substitusi (0, -3): -3 = a(1)(-3) → a = 1. Jadi f(x) = (x + 1)(x - 3) = x² - 2x - 3.",
            graphA = 1f,
            graphB = -2f,
            graphC = -3f
        ),
        QuizQuestionItem(
            id = 7,
            topic = "Nilai Maksimum",
            question = "Nilai maksimum dari fungsi f(x) = -2x² + 8x + 1 adalah...",
            options = listOf("2", "7", "9", "11"),
            correctIndex = 2,
            explanation = "xₚ = -8 / (2 · (-2)) = 2. Nilai maksimum yₚ = f(2) = -2(4) + 8(2) + 1 = -8 + 16 + 1 = 9."
        ),
        QuizQuestionItem(
            id = 8,
            topic = "Definit Positif",
            question = "Agar grafik f(x) = x² - 2x + c selalu berada di atas sumbu-X (tidak memotong), syarat nilai c adalah...",
            options = listOf("c > 1", "c < 1", "c = 1", "c < 0"),
            correctIndex = 0,
            explanation = "Karena a = 1 > 0, syarat tidak memotong sumbu-X adalah D < 0: (-2)² - 4(1)(c) < 0 → 4 - 4c < 0 → c > 1."
        )
    )

    val hotsCases = listOf(
        HotsCaseItem(
            id = "hots_bola",
            title = "Kasus 1: Tendangan Bebas Melewati Pagar Betis",
            category = "Olahraga & Kinematika",
            scenario = "Dalam pertandingan futsal sekolah, Budi menendang bola dari titik (0, 0.5) dengan lintasan h(x) = -0.05x² + 1.2x + 0.5, di mana x adalah jarak mendatar (meter) dan h(x) adalah tinggi bola (meter). Di jarak x = 10 m berdiri pagar betis lawan setinggi 2.1 m.",
            formulaText = "h(x) = -0.05x² + 1.2x + 0.5",
            hint = "Substitusi x = 10 untuk tinggi saat di pagar betis, lalu cari xₚ = -b/(2a) untuk tinggi maksimum!",
            a = -0.05f,
            b = 1.2f,
            c = 0.5f,
            minX = -1f,
            maxX = 25f,
            steps = listOf(
                HotsStepQuestion(
                    prompt = "1. Berapakah ketinggian bola tepat saat berada di jarak x = 10 meter? Apakah melewati pagar betis 2.1 m?",
                    options = listOf(
                        "7.5 m — Jauh melewati pagar betis!",
                        "2.0 m — Gagal melewati pagar betis",
                        "5.5 m — Melewati pagar betis",
                        "1.8 m — Terbentur pagar betis"
                    ),
                    correctIndex = 0,
                    explanation = "h(10) = -0.05(10²) + 1.2(10) + 0.5 = -5 + 12 + 0.5 = 7.5 meter! Karena 7.5 m > 2.1 m, bola sukses melewati pagar betis."
                ),
                HotsStepQuestion(
                    prompt = "2. Pada jarak berapakah bola mencapai puncak tertingginya dan berapa tingginya?",
                    options = listOf(
                        "x = 12 m dengan tinggi 7.7 m",
                        "x = 10 m dengan tinggi 7.5 m",
                        "x = 24 m dengan tinggi 8.0 m",
                        "x = 6 m dengan tinggi 5.9 m"
                    ),
                    correctIndex = 0,
                    explanation = "xₚ = -1.2 / (2 · (-0.05)) = 1.2 / 0.1 = 12 m. Tinggi maksimum h(12) = -0.05(144) + 1.2(12) + 0.5 = -7.2 + 14.4 + 0.5 = 7.7 m."
                )
            )
        ),
        HotsCaseItem(
            id = "hots_bisnis",
            title = "Kasus 2: Strategi Laba Maksimum Bazar Kelas X",
            category = "Kewirausahaan & Ekonomi",
            scenario = "Tim kewirausahaan Kelas X memproduksi minuman boba untuk bazar sekolah. Keuntungan harian (dalam ribuan rupiah) dimodelkan oleh U(x) = -2x² + 120x - 1000, dengan x adalah jumlah gelas terjual.",
            formulaText = "U(x) = -2x² + 120x - 1000",
            hint = "Nilai keuntungan maksimum terjadi saat jumlah gelas terjual x = -b / (2a).",
            a = -2f,
            b = 120f,
            c = -1000f,
            minX = 0f,
            maxX = 60f,
            steps = listOf(
                HotsStepQuestion(
                    prompt = "1. Berapa gelas boba yang harus dijual agar keuntungan mencapai titik optimum?",
                    options = listOf("20 gelas", "30 gelas", "40 gelas", "60 gelas"),
                    correctIndex = 1,
                    explanation = "xₚ = -120 / (2 · (-2)) = -120 / -4 = 30 gelas."
                ),
                HotsStepQuestion(
                    prompt = "2. Berapakah keuntungan maksimum yang diperoleh panitia bazar saat menjual jumlah optimal tersebut?",
                    options = listOf("Rp 600.000", "Rp 800.000", "Rp 1.000.000", "Rp 1.200.000"),
                    correctIndex = 1,
                    explanation = "U(30) = -2(30²) + 120(30) - 1000 = -1800 + 3600 - 1000 = 800 (dalam ribuan) = Rp 800.000."
                )
            )
        ),
        HotsCaseItem(
            id = "hots_jembatan",
            title = "Kasus 3: Desain Terowongan Parabola",
            category = "Arsitektur & Teknik Sipil",
            scenario = "Sebuah terowongan jalan raya memiliki penampang berbentuk parabola dengan lebar dasar 12 meter (dari x = -6 hingga x = 6) dan tinggi puncak tepat di tengah 9 meter pada titik (0, 9).",
            formulaText = "y = -0.25x² + 9",
            hint = "Persamaan terowongan simetris di sumbu-Y: y = ax² + 9. Karena melalui (6, 0), maka 0 = 36a + 9 → a = -0.25. Truk selebar 4 m berada di x = -2 sampai x = 2!",
            a = -0.25f,
            b = 0f,
            c = 9f,
            minX = -7f,
            maxX = 7f,
            steps = listOf(
                HotsStepQuestion(
                    prompt = "1. Jika sebuah truk kontainer selebar 4 meter melintas tepat di tengah jalur (ujung sisi truk di x = 2 dan x = -2), berapa tinggi maksimum atap terowongan di tepi truk?",
                    options = listOf("7.0 meter", "8.0 meter", "8.5 meter", "6.5 meter"),
                    correctIndex = 1,
                    explanation = "Pada x = 2: y = -0.25(2²) + 9 = -1 + 9 = 8.0 meter."
                ),
                HotsStepQuestion(
                    prompt = "2. Bila truk tersebut memiliki tinggi 7.8 meter dengan lebar 4 meter, apakah aman melintasi terowongan?",
                    options = listOf(
                        "Aman, karena tinggi tepi terowongan 8.0 m > 7.8 m",
                        "Tidak aman, karena akan menyangkut atap",
                        "Aman hanya jika tinggi puncak 10 m",
                        "Tidak dapat ditentukan"
                    ),
                    correctIndex = 0,
                    explanation = "Di tepi truk (x = ±2), tinggi lengkungan adalah 8.0 m, masih tersisa ruang aman 0.2 m di atas atap truk 7.8 m."
                )
            )
        )
    )
}
