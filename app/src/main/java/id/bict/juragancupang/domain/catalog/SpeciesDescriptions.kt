package id.bict.juragancupang.domain.catalog

import id.bict.juragancupang.domain.model.SpeciesDef

data class SpeciesInfoEntry(
    val summary: String,
    val careTip: String
)

object SpeciesDescriptions {

    val ENTRIES: Map<String, SpeciesInfoEntry> = mapOf(
        // === DOMESTIC SHOW MORPHS ===
        "splendens_halfmoon" to SpeciesInfoEntry(
            "Varian kontes ikonik dengan bukaan ekor simetris 180° berbentuk huruf D serta gradasi warna merah crimson dan biru royal yang kontras.",
            "Latih dengan cermin (ngedok) secara berkala agar bukaan sirip 180° tetap kencang dan tidak melipat."
        ),
        "splendens_rosetail" to SpeciesInfoEntry(
            "Mutasi percabangan tulang ekor ekstrem (OHM/Rosetail) yang membentuk lipatan berombak menyerupai kelopak bunga mawar emas-platinum.",
            "Sirip sangat berat sehingga butuh air bersih berarus tenang dan pakan berprotein tinggi agar tidak fin-rot."
        ),
        "splendens_koi_plakat" to SpeciesInfoEntry(
            "Plakat berekor pendek lincah dengan pola belang marmer menyerupai ikan koi dan bintik sisik galaksi metalik.",
            "Sangat aktif berenang; cocok dipelihara di aquascape berarus lembut dengan daun ketapang untuk mempertajam pigmen."
        ),
        "splendens_nemo_candy" to SpeciesInfoEntry(
            "Varian HMPK populer dengan kombinasi warna oranye terang, merah, putih, dan sentuhan biru metalik seperti ikan badut.",
            "Warna marmernya dapat bermutasi seiring usia; jaga kualitas air tetap stabil agar kontras oranyenya menyala."
        ),
        "splendens_samurai" to SpeciesInfoEntry(
            "Cupang plakat berlapis sisik naga putih-perak tebal di atas tubuh hitam pekat, menyerupai zirah samurai.",
            "Gunakan pakan cacing sutra atau kutu air untuk menjaga ketebalan sisik naga dan kilau metaliknya."
        ),
        "splendens_crowntail" to SpeciesInfoEntry(
            "Cupang Serit asli Indonesia dengan membran sirip terbelah dalam sehingga jari-jari sirip menjulur tajam bak mahkota.",
            "Sensitif terhadap pH rendah berlebihan atau air kotor; jaga kualitas air >80% agar serit tidak keriting."
        ),
        "splendens_halfsun" to SpeciesInfoEntry(
            "Persilangan Halfmoon dan Crowntail (Combtail) yang memadukan bukaan ekor lebar 180° dengan ujung jari sirip bergerigi rapi.",
            "Ideal untuk kontes kelas kombinasi; persilangan dengan Crowntail akan memperkuat karakter seritnya."
        ),
        "splendens_doubletail" to SpeciesInfoEntry(
            "Memiliki dua lobus ekor terpisah dari pangkal dan sirip punggung (dorsal) selebar sirip anal berwarna emas menyala.",
            "Tubuhnya lebih pendek dan rentan kembung; beri pakan porsi pas dan rutin ganti air."
        ),
        "splendens_veiltail" to SpeciesInfoEntry(
            "Cupang klasik abadi dengan ekor panjang menjuntai lembut seperti tirai dan daya tahan tubuh paling tangguh.",
            "Sangat ramah bagi pemula dan ideal sebagai indukan awal untuk belajar genetika warna dasar."
        ),
        "splendens_delta" to SpeciesInfoEntry(
            "Bukaan ekor lebar berbentuk kipas segitiga (120°–160°) dengan warna biru turquoise berkilau dan tepian putih bersih.",
            "Silangkan dengan Halfmoon untuk meningkatkan sudut bukaan ekor keturunan F1."
        ),
        "splendens_dumbo" to SpeciesInfoEntry(
            "Keunikan utama terletak pada sirip pektoral (telinga) berukuran raksasa berwarna putih platinum yang berkibar lebar saat berenang.",
            "Hindari dekorasi tajam dan arus deras agar sirip telinga lebarnya tidak mudah robek."
        ),
        "splendens_avatar" to SpeciesInfoEntry(
            "Karya seni genetik bertubuh hitam legam dengan taburan bintik sisik hijau-biru berkilau bak bintang di langit malam.",
            "Tambahkan ekstrak daun ketapang untuk memaksimalkan kontras tubuh hitam dan pendar starlight-nya."
        ),
        "splendens_giant" to SpeciesInfoEntry(
            "Cupang raksasa berukuran hingga 1,3x cupang biasa dengan perpaduan sisik tembaga metalik dan aksen hitam samurai.",
            "Butuh ruang gerak lebih luas dan porsi pakan lebih banyak dibanding varian standar."
        ),
        "splendens_hellboy" to SpeciesInfoEntry(
            "Plakat kontes bertubuh kekar dengan dominasi warna merah menyala, topeng gelap, dan kilau sisik tembaga metalik.",
            "Mental tarungnya tinggi; sangat responsif saat latihan cermin untuk menonjolkan flare insang."
        ),
        "splendens_black_orchid" to SpeciesInfoEntry(
            "Crowntail berwarna hitam anggrek dengan seratan biru royal elektrik di sepanjang jari-jari siripnya.",
            "Sangat diminati kolektor; jaga suhu air stabil untuk mempertahankan warna hitam pekat tanpa stres."
        ),
        "splendens_koi_copper" to SpeciesInfoEntry(
            "Perpaduan langka antara sirip telinga Dumbo Halfmoon dan pola koi oranye-tembaga metalik.",
            "Kombinasi fitur ganda membuatnya bernilai jual tinggi di Kios dan kuat di kelas kontes."
        ),

        // === ALIEN HYBRIDS ===
        "alien_emerald" to SpeciesInfoEntry(
            "Hibrida laboratorium hasil persilangan B. splendens dan B. smaragdina dengan jaring sisik hijau zamrud berpendar penuh.",
            "Memiliki refleks lincah ala cupang alam dan ekor sekop (spadetail); sangat unggul jika dipijah dengan Katalis Bio-Lab."
        ),
        "alien_royal" to SpeciesInfoEntry(
            "Varian Alien bertopeng hitam dengan jaring sisik biru royal metalik yang memantulkan cahaya dari kepala hingga ujung ekor.",
            "Suka air sedikit asam (ketapang sedang) dan pakan hidup seperti jentik nyamuk."
        ),
        "alien_mahachai_cobalt" to SpeciesInfoEntry(
            "Hibrida introgresi rawa payau Mahachaiensis dengan pendar biru kobalt elektrik yang sangat langka.",
            "Tangguh terhadap fluktuasi air, namun tetap butuh perawatan rutin agar kilau biolum-cyan tetap prima."
        ),

        // === WILD BUBBLE NESTERS ===
        "wild_splendens" to SpeciesInfoEntry(
            "Nenek moyang seluruh cupang hias modern dari dataran Thailand Tengah, bertubuh ramping dengan garis merah-turquoise alami.",
            "Perenang cepat dan gesit; sangat menyukai jentik nyamuk dan lingkungan bervegetasi rimbun."
        ),
        "wild_imbellis" to SpeciesInfoEntry(
            "Dikenal sebagai 'Peaceful Betta' dari Sumatra & Malaysia, bercorak bulan sabit merah di ujung ekor biru mengilap.",
            "Lebih tenang dibanding splendens liar; gunakan daun ketapang untuk meniru rawa gambut asalnya."
        ),
        "wild_smaragdina" to SpeciesInfoEntry(
            "Cupang hijau zamrud dari Cekungan Mekong dengan jaring sisik metalik penuh di pipi dan sirip berbentuk sekop.",
            "Membuat sarang busa rapat di permukaan; sangat bagus untuk proyek breeding hibrida Alien."
        ),
        "wild_mahachaiensis" to SpeciesInfoEntry(
            "Penghuni rawa nipah pesisir Thailand yang beradaptasi dengan air payau gelap, bersisik hijau zamrud di atas dasar hitam.",
            "Menyukai air gelap kaya tanin ketapang; memiliki daya tahan tubuh sangat kuat."
        ),
        "wild_stiktos" to SpeciesInfoEntry(
            "Spesies liar langka dari Kamboja dengan deretan titik gelap tegas di sirip punggung dan tubuh biru kehijauan.",
            "Jaga kebersihan air dan beri pakan hidup untuk memicu warna kawin terbaiknya."
        ),
        "wild_siamorientalis" to SpeciesInfoEntry(
            "Kerabat dekat Imbellis dari Thailand Timur dengan topeng gelap dan bulan sabit merah anggur yang halus.",
            "Responsif terhadap suhu hangat stabil dan air kaya ketapang."
        ),
        "wild_coccina" to SpeciesInfoEntry(
            "Permata rawa gambut Jambi berukuran mungil berwarna merah anggur pekat dengan kilau noktah hijau zamrud di sisi tubuh.",
            "Membutuhkan air lunak bersuasana gambut (ketapang tinggi) dan pakan berukuran halus."
        ),
        "wild_persephone" to SpeciesInfoEntry(
            "Spesies mini eksotis dari Johor berwarna hitam pekat dengan mata biru safir menyala yang memukau.",
            "Sangat sensitif terhadap kualitas air; hindari perubahan air mendadak dan jaga kadar ketapang."
        ),
        "wild_hendra" to SpeciesInfoEntry(
            "Endemik Palangka Raya, Kalimantan Tengah, dengan pendar hijau zamrud cerah berpadu merah anggur di siripnya.",
            "Habitat aslinya perairan hitam (blackwater) Kalimantan; sangat menyukai daun ketapang."
        ),
        "wild_brownorum" to SpeciesInfoEntry(
            "Cupang mungil dari Sarawak dengan warna merah bata hangat dan bintik bulat hijau-biru berkilau di tengah badan.",
            "Cenderung pemalu di awal; sediakan tanaman air sebagai tempat berlindung."
        ),
        "wild_rutilans" to SpeciesInfoEntry(
            "Penghuni rawa Anjungan, Kalbar, bertubuh ramping merah darah polos tanpa corak berlebih.",
            "Cocok di air tenang ber-pH rendah dengan pencahayaan teduh."
        ),
        "wild_livida" to SpeciesInfoEntry(
            "Permata Selangor dengan kilau hijau zamrud pada pipi dan sirip di atas tubuh merah anggur gelap.",
            "Spesies langka yang sensitif; prioritaskan kebersihan air dan ketapang."
        ),
        "wild_bellica" to SpeciesInfoEntry(
            "Cupang pembuat sarang busa bertubuh paling panjang dan ramping bak torpedo dengan sisik hijau metalik.",
            "Perenang sangat aktif dan pelompat ulung; butuh pakan berenergi tinggi."
        ),
        "wild_simorum" to SpeciesInfoEntry(
            "Kerabat dekat Bellica dari Jambi berbadan ramping memanjang dengan warna biru turquoise dan garis gelap.",
            "Sangat cocok di tank bervegetasi tinggi dengan air kaya tanin."
        ),
        "wild_uberis" to SpeciesInfoEntry(
            "Spesies rawa gambut Kubu, Kalbar, berwarna merah rubi gelap dengan pendar biru kehijauan di tepi sirip.",
            "Menyukai air gelap lembut dan pakan jentik atau cacing halus."
        ),
        "wild_burdigala" to SpeciesInfoEntry(
            "Endemik Kepulauan Bangka dengan tubuh mungil merah terang dan bintik-bintik biru-hijau berkilau di sirip.",
            "Perlu perhatian ekstra pada kestabilan suhu dan kebersihan air."
        ),

        // === WILD MOUTHBROODERS ===
        "wild_macrostoma" to SpeciesInfoEntry(
            "Raja cupang alam legendaris dari Brunei & Sarawak bermulut lebar, corak pipi oranye-hitam tegas, dan metode eram mulut.",
            "Pengeram mulut (mouthbrooder) tanpa sarang busa; butuh air sejuk-bersih dan pakan bernutrisi tinggi."
        ),
        "wild_unimaculata" to SpeciesInfoEntry(
            "Cupang raksasa sungai berarus di Kalimantan Timur dengan corak totol khas di pangkal ekor dan rahang kokoh.",
            "Pengeram mulut bertubuh besar; jaga oksigenasi dan kebersihan air tetap tinggi."
        ),
        "wild_patoti" to SpeciesInfoEntry(
            "Cupang harimau asal Balikpapan dengan garis-garis vertikal gelap di tubuh tembaga keemasan.",
            "Tangguh dan agresif saat berburu pakan hidup; pengeram mulut sejati."
        ),
        "wild_albimarginata" to SpeciesInfoEntry(
            "Dikenal sebagai 'Strawberry Betta' dari Sebuku, Kaltim, berwarna merah stroberi dengan tepi sirip putih bersih.",
            "Jantan mengerami telur di mulut selama beberapa hari; jaga suasana tank tenang agar tidak stres."
        ),
        "wild_channoides" to SpeciesInfoEntry(
            "Mirip ikan gabus mini (Snakehead Betta) dari Samarinda dengan warna merah marun dan pinggiran sirip putih salju.",
            "Pengeram mulut berukuran mungil yang sangat populer; cocok di air jernih berketapang ringan."
        ),
        "wild_rubra" to SpeciesInfoEntry(
            "Endemik Aceh dan Danau Toba dengan pola belang hitam-merah menyala yang sangat kontras.",
            "Pengeram mulut yang menghargai air bersih berarus lembut dan pakan cacing/jentik."
        ),
        "wild_foerschi" to SpeciesInfoEntry(
            "Penghuni sungai hutan Kalimantan Tengah dengan tubuh gelap berbilah merah anggur dan kilau biru turquoise.",
            "Suka bersembunyi di balik kayu apung dan dedaunan ketapang."
        ),
        "wild_pugnax" to SpeciesInfoEntry(
            "Cupang hutan klasik Malaysia & Riau bertubuh kokoh dengan sisik biru baja kehijauan dan ekor sekop.",
            "Sangat adaptif dan mudah dipelajari sebagai pengantar spesies pengeram mulut."
        ),
        "wild_picta" to SpeciesInfoEntry(
            "Cupang alam asli Pulau Jawa dengan corak bintik halus serta garis biru-tembaga di sirip.",
            "Lebih menyukai air jernih netral dengan suhu sejuk-sedang."
        ),
        "wild_simplex" to SpeciesInfoEntry(
            "Endemik perairan kapur (karst) Krabi, Thailand, dengan kilau turquoise keemasan yang bersih.",
            "Berbeda dari cupang gambut, spesies ini menyukai air jernih bermineral netral."
        ),
        "wild_akarensis" to SpeciesInfoEntry(
            "Berasal dari Sungai Akar, Kalimantan, bertubuh besar dengan sirip ekor sekop runcing dan garis pipi tajam.",
            "Pengeram mulut aktif; beri pakan cacing atau pelet protein tinggi."
        ),
        "wild_waseri" to SpeciesInfoEntry(
            "Salah satu cupang alam terbesar dari Pahang, Malaysia, berwarna emas kecokelatan dengan pola tenggorokan hitam khas.",
            "Butuh ruang lega dan air bersih agar tampil gagah di akuarium."
        ),
        "wild_dimidiata" to SpeciesInfoEntry(
            "Penghuni Kapuas, Kalbar, yang unik karena ujung siripnya memanjang seperti benang halus (threadfin) biru-merah.",
            "Sirip halusnya rentan rusak jika air kotor; jaga kualitas air tetap prima."
        ),
        "wild_spilotogena" to SpeciesInfoEntry(
            "Cupang endemik Pulau Bintan dengan sisik tembaga-biru gelap dan bercak pipi yang menjadi ciri khasnya.",
            "Menyukai air sedikit asam dan suasana tenang bervegetasi."
        ),
        "wild_gladiator" to SpeciesInfoEntry(
            "Cupang aliran sungai berbatu di Lembah Maliau, Sabah, bersisik biru elektrik dan tepian sirip oranye menyala.",
            "Pengeram mulut berkarakter gagah; sangat suka air bersih dan kaya oksigen."
        )
    )

    fun getInfo(sp: SpeciesDef): SpeciesInfoEntry =
        ENTRIES[sp.id] ?: SpeciesInfoEntry(
            "Spesies ${sp.sci} asal ${sp.origin} dengan karakter sirip ${sp.tail.lowercase()} dan kadar iridesen ${(sp.irid * 100).toInt()}%.",
            "Jaga kualitas air tetap bersih serta beri pakan sesuai kesukaan ikan."
        )
}
