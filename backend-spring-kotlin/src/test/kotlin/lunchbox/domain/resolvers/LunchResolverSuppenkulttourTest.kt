@file:Suppress("ktlint:standard:max-line-length")

package lunchbox.domain.resolvers

import io.mockk.mockk
import lunchbox.domain.models.LunchOffer
import lunchbox.domain.models.LunchProvider.SUPPENKULTTOUR
import lunchbox.util.date.DateValidator
import lunchbox.util.html.HtmlParser
import lunchbox.util.ocr.OcrClient
import org.amshove.kluent.shouldContain
import org.amshove.kluent.shouldHaveSize
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class LunchResolverSuppenkulttourTest {
  private val htmlParser = HtmlParser(mockk())
  private val ocrClient = mockk<OcrClient>()

  private fun resolver() = LunchResolverSuppenkulttour(DateValidator.alwaysValid(), htmlParser, ocrClient)

  private val providerId = SUPPENKULTTOUR.id

  @Nested
  inner class ResolveWochenplanImages {
    @Test
    fun `resolve Wochenplaene for website of 2026-08-10`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-08-10.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 1
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/08/Bildschirmfoto-2026-08-10-um-14.15.33.jpg"
    }

    @Test
    fun `resolve Wochenplaene for website of 2026-08-24`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-08-24.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 1
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/08/VorlagePlan.png"
    }

    @Test
    fun `resolve Wochenplaene for website of 2026-08-24 incl next week`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-08-24_incl-next-week.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 2
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/08/VorlagePlan.png"
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/08/Vorlageneu.png"
    }

    @Test
    fun `resolve Wochenplaene for website of 2026-08-31 incl next week`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-08-31_incl-next-week.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 2
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/08/Vorlageneu.png"
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/09/Wochenplan-07-11-09.png"
    }

    @Test
    fun `resolve Wochenplaene for website of 2026-09-14`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-09-14.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 1
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/09/Planaktuell.png"
    }

    @Test
    fun `resolve Wochenplaene for website of 2026-10-12`() {
      val url = javaClass.getResource("/menus/suppenkulttour/html/2026-10-12.html")

      val wochenplaene = resolver().resolveWochenplanImages(url)

      wochenplaene shouldHaveSize 1
      wochenplaene.map { it.toString() } shouldContain
        "https://suppenkult.com/wp-content/uploads/2026/10/Typografischer-Wochenplan-mit-Gerichten.png"
    }
  }

  @Nested
  inner class ParseOffers {
    @Test
    fun `resolve offers for week of 2026-08-10`() {
      assertOcrOffers(
        "2026-08-10",
        "2026-08-10_Bildschirmfoto-2026-08-10-um-14.15.33.jpg.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Süßkartoffel-Bohnen-Eintopf",
              "Rinderhack, Süßkartoffeln, grüne Bohnen, gelbe Bohnen, Kartoffeln, Tomaten, Thymian",
            ),
            ExpectedOffer(
              "Asiatische Gemüsebrühe",
              "Brokkoli, Blumenkohl, Edamame, Karotten, Pak Choi, Ingwer, Zitronengras, Sojasoße, Glasnudeln, Frühlingslauch, Sesam",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Goldene Kartoffel-Cremesuppe",
              "Kartoffeln, Karotten, Sellerie, Wirsing, weiße Bohnen, cremig, püriert mit Hafercuisine, Kurkuma-Curry-Note, wahlweise mit angebratener Wiener",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Pasta Ofengemüse & Hähnchen",
              "Tomatensoße, Zucchini, Paprika, Aubergine, Kürbis, Möhren, Hähnchen, Kräuter, Parmesan",
            ),
            ExpectedOffer(
              "Afrikanischer Erdnuss-Eintopf",
              "Süßkartoffeln, Kichererbsen, Spinat, Tomaten, Erdnussbutter, Chili, Limette, geröstete Erdnüsse",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Hühner-Frikassee",
              "Hähnchenfleisch, Erbsen, Champignons, Möhren, Kapern, Lorbeer, Sahen, Zitrone, wahlweise + Reis",
            ),
            ExpectedOffer(
              "Gyrossuppe",
              "Schweinegyros, mit Paprika, Kartoffeln & Rahm, Tomatenmark, Gewürze, kräftige Suppe mit Gyros und cremiger Soße, wahlweise + Brotcroütons",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-09-14`() {
      assertOcrOffers(
        "2026-09-14",
        "2026-09-14_Planaktuell.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Wrukeneintopf",
              "„Steckrübe - die Ananas des Nordens“, klarer Eintopf mit Wurzelgemüse, Kartoffeln, Kaßler",
            ),
            ExpectedOffer(
              "Rosenkohlcurry",
              "mit Rosenkohl, Süßkartoffeln, Kartoffeln, Möhren, Ingwer, Cous Cous, Kokosmilch, Koriander, Zitronengras",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer("Chili con Carne", "Hackfleisch, Mais, Paprika, Kidney, Tomatenwürfel, Reis, Prise Chili"),
            ExpectedOffer(
              "Pasta „Pomodori“",
              "Möhren, Zucchini, Cherrytomaten in einer cremigen Tomatensoße mit Mozzarella, Basilikum, Thymian, wahlweise + Huhn",
            ),
            ExpectedOffer(
              "Kürbis-Glückstopf",
              "mit Kürbis, Banane, Chili, Porree, Süßkartoffeln, Erbsen, Möhren, Curry",
              setOf("vegan"),
            ),
            ExpectedOffer("Soto Ayam", "Indonesischer Erdnuss-Hühncheneintopf mit Glasnudeln und Champignons"),
            ExpectedOffer(
              "Soljanka",
              "Bratwurst, Kassler, Wiener, Letscho, Sauerkraut, Gurken, Tomaten, Lorbeer, Schmand",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-10-12`() {
      assertOcrOffers(
        "2026-10-12",
        "2026-10-12_Typografischer-Wochenplan-mit-Gerichten.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Käse-Lauch-Suppe mit Hackfleisch",
              "gemischtes Hack, Porree, Karottenstifte, Kartoffelwürfel, Frischkäse, Schmelzkäse, Kräuter",
            ),
            ExpectedOffer(
              "Süßkartoffel-Curry",
              "Süßkartoffel, Kokosmilch, Kichererbsen, Gemüse, Curry, Limette, Koriander, wahlweise mit Hähnchen",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Kürbis-Maronen-Cremesuppe",
              "Hokkaido- & Butternut-Kürbis, Maronen, Kartoffeln, Möhren, Zwiebeln, Sahne, Muskat, Ingwer, Kürbiskerne, Kürbiskernöl",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Chicken Stroganoff“",
              "Hähnchenbrust, Champignons, Zwiebeln, Gewürzgurke, Paprika., Sahnesoße, Senf, Petersilie, Pfeffer, dazu Bio-Pasta",
            ),
            ExpectedOffer(
              "Kartoffeltopf",
              "Kartoffeln, Porree, weiße Bohnen, Möhren, Tomaten, Tomatenmark, Wurzelgemüse, Kräuter, Senf, Röstzwiebeln",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Koreanischer Hackfleisch-Nudeltopf",
              "Rinderhack, Chinakohl, Möhren, Frühlingszwiebeln, Nudeln, Soja, Ingwer, Knoblauch, Sesam",
            ),
            ExpectedOffer(
              "Enten-Rotkohl-Topf",
              "Geschmortes Entenfleisch, Rotkohl, Kartoffeln, Wurzelgemüse, Apfel, Gewürze",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-10-26`() {
      assertOcrOffers(
        "2026-10-26",
        "2026-10-26_Foto-22.10.26-07-52-24.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Hühner-Graupen-Topf",
              "kräftiger Eintopf mit zartem Hühnerfleisch, Graupen und Wurzelgemüse, mit Petersilie",
            ),
            ExpectedOffer(
              "Chili sin Carne",
              "herzhaftes Chili mit Kidneybohnen, Mais, Paprika und Quinoa, Dinkelschrot, in würziger Tomatensoße, abgerundet mit Kreuzkümmel und Limette",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Champignon-Kartoffel-Cremesuppe",
              "sämige Cremesuppe aus Champignons, Kartoffeln und Creme double, abgeschmeckt mit Thymian und Schnittlauch",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Chicken-ßrokkoli“",
              "Bio-Pasta mit Hähnchenbrust, Brokkoli und Möhren in cremiger Käse-Sahnesoße, abgeschmeckt mit Muskat & Petersilie.",
            ),
            ExpectedOffer(
              "Griechischer Zitronen-Reistopf",
              "sämiger Gemüseeintopf mit Reis, Blattspinat, Zucchini, Möhren, Blumenkohl und Staudensellerie, abgeschmeckt mit Zitrone, Dill und Petersilie",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Indonesischer Schweinefleischtopf „Babi Kecap“",
              "zart geschmortes Schweinefleisch mit Kartoffeln, Möhren, grünen Bohnen, Weißkohl und Zwiebeln in kräftiger, süß-würziger Sojabrühe mit Ingwer und Knoblauch, sämig abgerundet und mit Frühlingszwiebelh verfeinert.",
            ),
            ExpectedOffer(
              "Solianka",
              "klassischer Würsteintopf mit Wiener, Bratwurst, Kassler, Jagdwurst, Paprika, Gewürzgurken, Tomaten, Lorbeer & Zitrone",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-09-07`() {
      assertOcrOffers(
        "2026-09-07",
        "2026-09-07_Wochenplan-07-11-09.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Hühner-Gemüsetopf mit Graupen",
              "Hühnerfleisch, Perlgraupen, Kartoffeln, Möhren, Kohlrabi, Porree, Sellerie, Petersilie & Lorbeer",
            ),
            ExpectedOffer(
              "Bhat Tarkari",
              "Süßkartoffeln, Cous Cous, rote Linsen, Markerbsen, Kurkuma, Curry, Kokosmilch",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Altdeutsche Kartoffelsuppe",
              "püriert, Kartoffeln, Möhren, Lauch, Pastinaken, Wiener, Schinken, Schnittlauch",
            ),
            ExpectedOffer(
              "Pasta „Chicken Alfredo“",
              "Bio-Fusilli mit gebratener Hähnchenbrust, Brokkoli, Pariser Möhren, Champignons, in einer cremigen Parmesan-Sahnesoße, Petersilie & schwarzer Pfeffer",
            ),
            ExpectedOffer(
              "Mediterraner Ratatouille-Kartoffeltopf",
              "Zucchini, Aubergine, Paprika, Kartoffeln, Tomaten, Staudensellerie, gelbe Bohnen, mit Rosmarin, Thymian & frischem Basilikum, wahlweise + Rucolapesto",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Ramen-Suppe",
              "Frühlingszwiebeln, Edamame, halbes Ei Hühnerfleisch, Miso-Brühe, Ramen-Nudeln, Pak Choi, Chinakohl, Shiitake,",
            ),
            ExpectedOffer(
              "Pulled Pork „French Onion“ Soup",
              "‚geschmortes Hausschwein, Kartoffeln, kräftig geschmorte Zwiebeln und Möhren, in einer herzhaften Rinderbrühe, Thymian",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-09-28`() {
      assertOcrOffers(
        "2026-09-28",
        "2026-09-28_PekingSoup.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Hühnerfleischeintopf",
              "mit Hühnerbrust in Streifen, Kartoffeln, Möhren, Kohlrabi, Brechbohnen, Staudensellerie & Petersilie",
            ),
            ExpectedOffer(
              "Bohneneintopf Balkanart",
              "mit dicken weißen Bohnen, Kartoffelwürfeln, roter Paprika, Zucchini, bunten Möhren, Tomatenwürfeln & Ajvar",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Mecklenburgischer Wirsingtopf",
              "mit Rinderhackfleisch, Wirsing, Kartoffeln, Pariser Möhren, Porree, Majoran, einer Senfnote & Muskat",
            ),
            ExpectedOffer(
              "Pasta „Tuscan Chicken“",
              "Bio Spirelli mit gebratener Hühnchenbrust, Blattspinat, Cherrytomaten &, getrockneten Tomaten in einer cremigen Parmesan-Kräuter-Frischkäse-Soße",
            ),
            ExpectedOffer(
              "Kürbiseintopf",
              "Thymian & etwas Zitrone, mit Hokkaido- & Butternut-Kürbis, Süßkartoffeln, Karotten",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Peking Street Soup",
              "unsere Interpretation der klassischen Peking-Suppe - süß-säuerlich & pikant mit Hühnerfleisch, Chinakohl, Möhren, Bambus, Shiitake & Champignons, Glasnudeln, Ei, Ingwer, Sojasoße & Frühlingszwiebeln",
            ),
            ExpectedOffer(
              "Burgunder-Rindertopf",
              "zart geschmortes Rindfleisch mit Kartoffeln, Perlzwiebeln, Möhren, Champignons und Wurzelgemüse in kräftiger dunkler Brühe, mit Thymian & Lorbeer",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-10-05`() {
      assertOcrOffers(
        "2026-10-05",
        "2026-10-05_OktoberersteWoche.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Schmortopf",
              "Kräftiger Eintopf mit geschmortem Rindfleisch, Schweineschulter, Hühnchenbrust, Kartoffeln, Paprika und Wurzelgemüse, abgeschmeckt mit Majoran und geräucherter Paprika",
            ),
            ExpectedOffer(
              "Indischer DAL",
              "Linsen, Tomatenwürfel, Zucchini, Asa Foetida, wahlweise mit Joghurt",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Altdeutsche Kartoffelsuppe",
              "Pürierte Variante der Kartoffelsuppe mit Wurzelgemüse, etwas Sahne & Wiener",
            ),
            ExpectedOffer(
              "Pasta „Wild-Bolognese“",
              "Penne mit langsam geschmorter Wildhackfleischsoße (Hack aus eigener Herstellung), feinem Wurzelgemüse und Tomaten, abgerundet mit Rosmarin und einem Hauch Wacholder",
            ),
            ExpectedOffer(
              "Mie Nudelsuppe",
              "mit Kürbis, Möhren, Süßkartoffeln, Edamame und Mie Nudeln",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Rotes Thai-Curry",
              "mit Hühnchenbrust, rotem Curry, Thaigemüse, Bambus, Zitronengras, Limette und Reisnudeln",
            ),
            ExpectedOffer(
              "Köttbullar-Topf",
              "mit Kartoffeln, Möhren und Erbsen, Kohlrabi, Rahm, Hackbällchen und Petersilie, wahlweise mit Preiselbeeren",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-10-19`() {
      assertOcrOffers(
        "2026-10-19",
        "2026-10-19_Woechentlicher-deutscher-Cafeteria-Speiseplan.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Kanadischer „Maple Beef Stew“",
              "Rinderhackfleisch, Kartoffeln, Möhren, Steckrüben, Lauch, Sellerie, Kidneybohnen, Apfelwürfel, Tomatenmark, Dijon-Senf, Sahne, Ahornsirup, Rosmarin, Thymian, wahlweise + Cheddar",
            ),
            ExpectedOffer(
              "Kichererbsen-Mangold-Topf",
              "mit Kichererbsen, Mangold, Kirschtomaten, roten Linsen, Möhren, Tomatenpüree, Ingwer und Curry",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Ungarische Gulaschsuppe",
              "Rindergulasch, Schweinegulasch, Kartoffeln, Paprika, Gurken, Pilze, Zwiebeln, wahlweise + Schmand oder frische Petersilie",
            ),
            ExpectedOffer(
              "Pasta „Carne e Caprese“",
              "Tomaten-Hackfleischsoße mit Rinderhackfleisch, Basilikum, frischen Tomaten, Mozzarella, dazu Nudeln",
            ),
            ExpectedOffer(
              "Kürbiscreme",
              "Hokkaidokürbis, Butternut, Kartoffeln, Möhren, vegane Sahne, wahlweise + geröstete Kürbiskerne",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Koreanischer „Seoul Chicken Pot“",
              "Hähnchenbrust, Chinakohl, Pak Choi, Möhren, Champignons, Frühlingszwiebeln, Glasnudeln, Ingwer, Knoblauch, Sojasoße, Chili, Sesam, wahlweise + gerösteter Sesam",
            ),
            ExpectedOffer(
              "Deftiger Räuber-Kessel",
              "zartes Schweinegeschnetzeltes, Champignons, Paprika, Kartoffeln, Zwiebeln, Gewürzgurken, Tomatenmark, geräuchertes Paprikapulver, abgerundet mit einem Klecks Schmand, wahlweise + frische Petersilie und Röstzwiebeln",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-11-02`() {
      assertOcrOffers(
        "2026-11-02",
        "2026-11-02_WPNEU.png.html",
        weekly =
          listOf(
            ExpectedOffer(
              "Altdeutsche Kartoffelsuppe",
              "die fein pürierte Variante mit Kartoffeln, Wurzelgemüse, Möhren, Sellerie, Pastinaken, Porree, Wiener Würstchen, Bauernschinken, Sahne, Majoran, etwas Muskat und frischer Petersilie",
            ),
            ExpectedOffer(
              "Blumenkohl-Curry",
              "aromatisch-cremiger Eintopf mit Kartoffeln, Süßkartoffeln, Blumenkohl, Möhren, Kokosmilch, frischem Koriander, Kurkuma und Ingwer",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Rote-Bete-Powertopf",
              "kräftiger Eintopf mit zarten Rindfleischwürfeln, Roter Bete, Weißkohl, Kartoffelwürfeln",
            ),
            ExpectedOffer(
              "Pasta „Herbstliches Kürbis-Apfel-Hühnchen“",
              "Bio-Fusilli mit zarten Hühnchenbruststreifen in einer cremigen Kürbis-Apfel-Soße aus Hokkaido und Butternut, verfeinert mit Sahne, einem Hauch Curry, Muskat und frischer Petersilie",
            ),
            ExpectedOffer(
              "Afrikanischer Erdnusseintopf",
              "‚würzig-fruchtiger Eintopf mit Kichererbsen, Kidneybohnen, Lauch, roter Paprika, Weißkohl, Mangosaft, Erdnusspaste, Curry und frischem Ingwer",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Rotes Thai-Curry mit Hühnchen",
              "zarte Hühnchenbrust in cremiger roter Thai-Curry-Kokossoße mit buntem Thaigemüse, Möhren, Paprika, Bambussprossen, Zitronengras, Ingwer, frischem Koriander und Basmatireis",
            ),
            ExpectedOffer(
              "Schwedentopf „2.0“",
              "herzhaft angebratenes Hackfleisch vom Rind und Schwein mit Möhren, grünen Bohnen, Kartoffeln und Erbsen in einer cremigen Kräuter-Käsesoße, dazu Preiselbeerendip",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-11-09`() {
      assertOcrOffers(
        "2026-11-09",
        "2026-11-09_Plan11.11.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Chicken Tikka Masala",
              "Zartes Hühnchenfleisch mit Zucchini, Auberginen, jungen Möhren, Reis, Ingwer, Garam Masala und frischem Koriander, wahlweise mit Joghurt",
            ),
            ExpectedOffer(
              "Herbstlicher Kürbis-Karotten-Topf",
              "Gemüseeintopf mit Hokkaidokürbis, Karotten, Kartoffeln, Lauch, Pastinaken, frischer Petersilie und Muskat",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "American Beef Chili",
              "Herzhaftes Chili mit 100 % Rindfleisch, Mais, roten Kidneybohnen, Paprika und Tomaten, kräftig abgeschmeckt mit amerikanischen BBQ-Gewürzen",
            ),
            ExpectedOffer(
              "Pasta „Tuscan Chicken“",
              "Bio-Pasta mit Hähnchenbruststreifen, Blattspinat und Kirschtomaten in einer cremigen Tomaten-Parmesan-Soße & italienischen Kräutern",
            ),
            ExpectedOffer(
              "Mercimek Çorbası",
              "Türkische Linsensuppe aus roten Linsen, mit Ofengemüse, Kreuzkümmel, frischer Minze, Zitrone",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Hühnerfrikassee",
              "Hühnchen, Champignons, Erbsen, Möhren, Zitrone & Lorberr, Reis",
            ),
            ExpectedOffer(
              "Koreanischer Bulgogi-Nudeltopf",
              "Marinierte Rindfleischstreifen mit Chinakohl, Karotten, Champignons, Frühlingszwiebeln, Sojasoße, Ingwer, Knoblauch, Sesam und feinen Mie-Nudeln",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-11-16`() {
      assertOcrOffers(
        "2026-11-16",
        "2026-11-16_Foto-13.11.26-11-10-51.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Deftiger Wirsing-Hackfleisch-Topf",
              "Eintopf mit Rinderhackfleisch, Wirsing, Kartoffeln, Möhren, Porree, mit einer Senf-Sahne-Soße, Majoran und Muskat",
            ),
            ExpectedOffer(
              "Orientalischer Kichererbsen-Spinat-Topf",
              "Aromatischer Eintopf mit Kichererbsen, roten Linsen, Blattspinat, Süßkartoffeln, Tomaten und Möhren, verfeinert mit Kreuzkümmel, Ras el Hanout, Zitrone und frischer Petersilie",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Blumenkohl-Cheddar-Cremesuppe",
              "Samtige Cremesuppe aus Blumenkohl, Kartoffeln und würzigem Cheddar, abgerundet, mit Muskat und einem Hauch Senf, wahlweise mit Croutons und Sonnenblumenkernen",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Champignon-Rahm-Huhn“",
              "Bio-Fusilli mit zarten Hähnchenbruststreifen, gebratenen Champignons und Porree, in einer cremigen Kräuter-Rahmsoße, verfeinert mit Parmesan und frischer Petersilie",
            ),
            ExpectedOffer(
              "Mediterraner Bohnen-Gemüse-Topf",
              "Herzhafter Eintopf mit weißen Bohnen, Zucchini, Auberginen, Paprika, Tomaten und Kartoffelwürfeln, abgerundet mit Rosmarin, Thymian und frischem Basilikum",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Japanischer Teriyaki-Puten-Topf",
              "Putenbrust, Chinakohl, Karotten, Shiitake-Pilze, Bambussprossen, Bohnen, Paprika und Mie-Nudeln in einer aromatischen Teriyaki-Ingwer-Soße mit Sesam",
            ),
            ExpectedOffer(
              "Ungarischer Paprika-Gulaschtopf",
              "Geschmortes Rindfleisch und Schweinefleisch mit Paprika, Kartoffeln, Zwiebeln und Tomaten in einer leicht pikanten Paprika-Soße mit gemahlenem Kümmel und etwas Schmand",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-11-23`() {
      assertOcrOffers(
        "2026-11-23",
        "2026-11-23_Wochenplan_-Suppen-und-Tagesgerichte.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Pommersche Erbsensuppe",
              "Grüne Erbsen, Kassler, Wiener Würstchen, Thymian, Kartoffeln, Möhren und Lauch",
            ),
            ExpectedOffer(
              "Afrikanische Süßkartoffelsuppe",
              "Süßkartoffeln, Riesenbohnen, Kokos, frischer Ingwer, Erdnüsse und Paprika",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Grinse-Linse",
              "Rote und schwarze Linsen, Black Eyed Peas, Ingwerwürfel, Pfirsich, Madras-Curry und eine Prise Kardamom",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Pasta mit Ossi-Würstchengulasch",
              "Pasta mit Würstchengulasch, Letscho, Paprika und fruchtiger Tomatensoße",
            ),
            ExpectedOffer(
              "Cremiger Grünkern-Gemüseeintopf",
              "Herzhafter Grünkern mit Süßkartoffeln, Mangold, Porree und Tomaten, abgerundet mit Creme fraiche",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Soto Bihun-Indonesischer Glasnudeltopf",
              "Hühnerfleisch, Miso-Brühe, Glasnudeln, Ingwer, Champignons, Karotten, Sprossen, Sojasoße, Sherry",
            ),
            ExpectedOffer(
              "Cremige Cheddar-Hackfleischsuppe",
              "Rinderhackfleisch mit Kartoffeln, Möhren und Porree in einer cremigen Cheddar-Käse-Suppe, verfeinert mit frischen Kräutern",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-11-30`() {
      assertOcrOffers(
        "2026-11-30",
        "2026-11-30_Wochenplan_-Suppen-und-Tagesgerichte-1.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Cheesy Gärtnergulasch",
              "Käsecreme, Rinderhackfleisch, Kohlrabi, Gurken, Paprika, Tomaten und Zucchini",
            ),
            ExpectedOffer(
              "Karotten-Kürbis-Curry",
              "Gelbe und orangefarbene Möhren, Kürbis, Quinoa, rote Linsen, Kurkuma und Reis",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Cremige Kartoffel-Spargel-Suppe",
              "Kartoffeln, grüne Erbsen, Spargel, Möhren, Sahne und frische Petersilie — wahlweise mit Wiener Würstchen",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Tadschikischer Laghman“",
              "Pasta mit Hähnchenfleisch in einer orientalisch gewürzten Sauce aus Auberginen, Chinakohl, Paprika, Champignons, Möhren, Tomaten und frischem Koriander",
            ),
            ExpectedOffer(
              "Toskanischer Bohneneintopf",
              "Weiße Riesenbohnen, Fenchel, Blattspinat und Staudensellerie in einem fruchtigen Tomatensud mit Olivenöl, Knoblauch, Rosmarin und Thymian",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Französischer Hähnchentopf à la Dijon",
              "Zartes Hähnchenfleisch, Champignons, Lauch und Kartoffeln in einer cremigen Dijon-Senf-Sahnesauce mit Estragon",
            ),
            ExpectedOffer(
              "Indisches Hähnchen-Curry",
              "Hähnchenfleisch, Apfelwürfel, Mais, Paprika, Reis, Madras-Curry und frischer Ingwer",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-12-07`() {
      assertOcrOffers(
        "2026-12-07",
        "2026-12-07_07.12.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Alpenkäse-Hacktopf",
              "Rinderhackfleisch, Kartoffeln, Lauch, Möhren, Sellerie und gelbe Wachsbrechbohnen, verfeinert mit würzigem Bergkäse, Schmelzkäse, Frischkäse und einer Prise Muskat.",
            ),
            ExpectedOffer(
              "Indisches Blumenkohl-Curry",
              "Kartoffeln, Süßkartoffeln, Blumenkohl und Möhren in cremiger Kokosmilch, abgeschmeckt mit Kurkuma, Ingwer, Curry und frischem Koriander.",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Zucchini-Creme",
              "Cremig pürierte Zucchini und Kartoffeln, verfeinert mit Sahne, Muskat und Kürbiskernöl als Topping.",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Pollo Toscana“",
              "Zarte Hähnchenbrust mit getrockneten Tomaten, Blattspinat, Champignons und roten Zwiebeln in einer cremigen Tomaten-Frischkäse-Soße, verfeinert mit Knoblauch, italienischen Kräutern und Parmesan, dazu Pasta.",
            ),
            ExpectedOffer(
              "Persischer Kichererbsen-Topf",
              "Kichererbsen, Auberginen, rote Linsen, Möhren, Tomaten und Blattspinat, orientalisch, abgeschmeckt mit Kurkuma, Kreuzkümmel, getrockneten Limetten, frischer Petersilie und Koriander.",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Thai Coconut Chicken",
              "Zartes Hähnchenfleisch mit Paprika, Möhren, Zuckerschoten und Reis in einer cremigen Kokosbrühe mit rotem Thai-Curry, Ingwer und Limette.",
            ),
            ExpectedOffer(
              "Böhmischer Gulaschtopf",
              "Zart geschmortes Rind- und Schweinefleisch mit Kartoffeln, Paprika, Zwiebeln und Champignons, verfeinert mit Majoran, Kümmel und edelsüßem Paprika.",
            ),
          ),
      )
    }

    @Test
    fun `resolve offers for week of 2026-12-14`() {
      assertOcrOffers(
        "2026-12-14",
        "2026-12-14_wochenkarte-2026-12-14-1.png.html",
        middlePrice = "7.00",
        weekly =
          listOf(
            ExpectedOffer(
              "Oma’s Hühnersuppe",
              "klare Brühe mit Hühnchenfleisch, Pastinaken, Möhren, Lauch, Sellerie, dazu wahlweise Nudeln (enthalten Gluten aus Weizen)",
            ),
            ExpectedOffer(
              "Soul Soup",
              "rote Linsen, Apfelstücke, mildes Curry, Kurkuma und cremige Kokosmilch",
              setOf("vegan"),
            ),
          ),
        daily =
          listOf(
            ExpectedOffer(
              "Maronen-Kartoffel-Creme",
              "geröstete Maronen, Kartoffeln und Sahne, verfeinert mit Muskat, Thymian und einem Hauch Orangenschale, wahlweise mit gerösteten Brotcroutons (enthalten Gluten aus Weizen)",
              setOf("vegetarisch"),
            ),
            ExpectedOffer(
              "Pasta „Carbonara Nuova“",
              "Penne mit Schinkenwürfeln und Champignons in einer cremigen Käse-Sahne-Soße, verfeinert mit Parmesan, schwarzem Pfeffer und frischer Petersilie",
            ),
            ExpectedOffer(
              "Süßkartoffel-Erdnusstopf",
              "Süßkartoffeln, Kichererbsen, schwarze Linsen, geröstete Erdnüsse, Kartoffeln und Paprika, abgeschmeckt mit Curry, Ingwer und Kokosmilch",
              setOf("vegan"),
            ),
            ExpectedOffer(
              "Thai Sweet Chili Pork",
              "zartes Schweinefleisch, Kartoffeln, Möhren, Paprika, Bambussprossen und grüne Bohnen, in einer süßlich-pikanten Brühe, abgeschmeckt mit Ingwer, Sojasoße, Sweet Chili und Limette",
            ),
            ExpectedOffer(
              "Philly Cheesesteak Soup",
              "saftige Rindfleischstreifen, gebratene Champignons, Paprika, Kartoffeln und geschmorte Zwiebeln in einer cremigen Cheddar-Käsesoße, abgeschmeckt mit schwarzem Pfeffer und einem Hauch geräucherter Paprika",
            ),
          ),
      )
    }
  }

  private data class ExpectedOffer(
    val name: String,
    val description: String,
    val tags: Set<String> = emptySet(),
  )

  private fun assertOcrOffers(
    monday: String,
    resource: String,
    weekly: List<ExpectedOffer>,
    daily: List<ExpectedOffer>,
    middlePrice: String = "6.50",
  ) {
    val offers = resolver().parseOffers(readFileContent("/menus/suppenkulttour/ocr/$resource"))
    val week = weekOf(monday)

    offers shouldHaveSize daily.size + weekly.size * week.lunchDays.size
    offers shouldHaveSize daily.size + weekly.size * week.lunchDays.size
    daily.forEachIndexed { index, expected ->
      offers shouldContain
        LunchOffer(
          0,
          expected.name,
          expected.description,
          week.lunchDays[index],
          euro(middlePrice),
          expected.tags + "Tagessuppe",
          providerId,
        )
    }
    for (weekday in week.lunchDays) {
      weekly.forEach { expected ->
        offers shouldContain
          LunchOffer(
            0,
            expected.name,
            expected.description,
            weekday,
            euro(middlePrice),
            expected.tags,
            providerId,
          )
      }
    }
  }

  private fun readFileContent(path: String): String {
    val url = javaClass.getResource(path)
    return url.readText(Charsets.UTF_8)
  }

  // --- old implementation ---

  @Test
  fun `resolve offers for week of 2019-01-14`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-01-14.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 40

    var week = weekOf("2019-01-14")
    for (weekday in week.lunchDays) {
      offers shouldContain
        LunchOffer(
          0,
          "Berliner Kartoffelsuppe",
          "mit Kartoffeln, Wiener, Wurzelgemüse, Majoran",
          weekday,
          euro("4.70"),
          emptySet(),
          providerId,
        )
      offers shouldContain
        LunchOffer(
          0,
          "Hühnersuppe",
          "Huhn, Porree, Sellerie, Möhren, Pastinaken",
          weekday,
          euro("4.70"),
          emptySet(),
          providerId,
        )
      offers shouldContain
        LunchOffer(
          0,
          "afrikanischer Erdnusseintopf",
          "Erdnusspaste, Kichererbsen, Kidneybohnen, Lauch, rote Paprika, Weißkohl, Mangosaft",
          weekday,
          euro("4.70"),
          setOf("vegan"),
          providerId,
        )
    }
    offers shouldContain
      LunchOffer(
        0,
        "Schnüsch",
        "der bekannte Norddeutsche Gemüseeintopf, Kartoffeln, Bohnen, Kohlrabi, Möhren, Sellerie, Sahne, Kräuter",
        week.monday,
        euro("4.70"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Pasta mit „Ossi-Würstchengulasch“",
        "Nudeln mit Tomatensoße, Wiener, sauren Gurken, Letschow",
        week.tuesday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Blumenkohl-Süßkartoffel-Curry",
        "mit Blumenkohl, Süßkartoffeln, Kichererbsen, roten Linsen, Madras Curry, Kurkuma, Ingwer",
        week.wednesday,
        euro("4.70"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Sweet-Chili-Lemon-Chicken",
        "knackiges Gemüse, Sprossen, mariniertes Huhn, Limette, Zitronengras, Reis",
        week.thursday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Schmorgurken",
        "mit Rinderhackfleisch, Gurken, Tomatenmark, Sahne, Dill wahlweise + Röstzwiebeln",
        week.friday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )

    week = weekOf("2019-01-21")
    for (weekday in week.lunchDays) {
      offers shouldContain
        LunchOffer(
          0,
          "Grüne Bohnen Eintopf",
          "mit grünen Bohnen, Kartoffeln, Möhren, Kasslerschulter, Bohnenkraut",
          weekday,
          euro("4.70"),
          emptySet(),
          providerId,
        )
      offers shouldContain
        LunchOffer(
          0,
          "Hackfleischsuppe Mexico",
          "Rinderhackfleisch,Mais, weiße Bohnen, Tomaten",
          weekday,
          euro("4.70"),
          emptySet(),
          providerId,
        )
      offers shouldContain
        LunchOffer(
          0,
          "Magische Kohlsuppe",
          "Weißkohl, Möhren, Paprika, Sellerie,Tomaten, Petersilie",
          weekday,
          euro("4.70"),
          setOf("vegan"),
          providerId,
        )
    }
    offers shouldContain
      LunchOffer(
        0,
        "altdeutsche Kartoffelsuppe",
        "pürierte Variante, mit Schinken, Wiener, Möhren, Pastinaken, Lauch, Kartoffeln, Sahne, Muskat",
        week.monday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Pasta Panna",
        "Nudeln mit Käse-Sahnesoße, Champignons, Kochschinken, Pfirsich",
        week.tuesday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Tomatensuppe",
        "Fond aus vielen, frischen Tomaten mit Feta, Wildreis & Kräutern",
        week.wednesday,
        euro("4.70"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Karotten-Linsensuppe",
        "mit Karotten, Süßkartoffeln, roten Linsen, Kurkuma, Ingwer, Kokos, Madras Curry",
        week.thursday,
        euro("4.70"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Rote Beete Powertopf",
        "Rote Beete, mageres Rindfleisch, Weißkohl, wahlweise + Meerrettich",
        week.friday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-02-18`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-02-18.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 40

    var week = weekOf("2019-02-18")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4
    offers shouldContain
      LunchOffer(
        0,
        "Süßkartoffel- Erdnusscremesuppe",
        "mit Süßkartoffeln, Erdnusspaste,Weißkohl, Curry, Ingwer, Kokos",
        week.monday,
        euro("4.70"),
        setOf("vegan"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Metaxasuppe",
        "marinierte Schweinefiletstreifen, Reis, Paprika, Tomaten in leckerer Metaxasoße - wie beim Lieblingsgriechen",
        week.thursday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )

    week = weekOf("2019-02-25")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4
    offers shouldContain
      LunchOffer(
        0,
        "Birnen-Linsen-DAL",
        "mit roten Linsen, Möhren, Kokosmilch, Birnen, frischem Ingwer, Kurkuma, Curry",
        week.monday,
        euro("4.70"),
        setOf("vegan"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Kurkuma-Käsesuppe",
        "mit Möhren & Zucchini, Schmelzkäse, Kurkuma",
        week.monday,
        euro("4.70"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-06-10`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-06-10.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-06-10")
    offers.filter { it.day == week.monday } shouldHaveSize 0
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Pasta „Pollo“",
        "Huhn, Möhren, Zucchini, Cherrytomaten in einer cremigen Tomatensoße, verfeinert mit Olivenöl, Frischkäse, Mozzarella, Basilikum, Thymian",
        week.tuesday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "veganer Kartoffel-Kohlrabi- Eintopf",
        "mit Kartoffeln, Kohlrabi, Möhren, Petersilie, wahlweise + Schinkenwürfel",
        week.tuesday,
        euro("4.70"),
        setOf("vegan"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-08-26`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-08-26.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-08-26")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Quark-Kartoffelsuppe",
        "(enthält i,g,1,2) cremige Suppe, Kartoffeln, Champignons, Wiener, Brokkoli, Kerbel, Schnittlauch, Quark",
        week.friday,
        null,
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-09-09`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-09-09.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-09-09")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Möhren - Käse - Suppe",
        "Käsesuppe, Kurkuma, Juliennegemüsestreifen, wahlweise + mit Huhn",
        week.monday,
        euro("4.70"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Soupe au Pistou",
        "Gemüsesuppe aus der Provence - grüne Bohnen, weiße Bohnen, Zucchini, Kartoffel, Lauch, Tomaten, wahlweise + Ruccolapesto",
        week.monday,
        null,
        setOf("vegan"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-09-30`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-09-30.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-09-30")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 0
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Hühnersuppe",
        "klare Brühe, Hühnchenbrust, Wurzelgemüse, wahlweise + Nudeln",
        week.friday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-10-07`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-10-07.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-10-07")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Fenchel-Karottensuppe",
        "mit Fenchel, Möhrchen,Kokosmilch, Curry wahlweise + Zitronenhühnchen",
        week.monday,
        euro("4.50"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Pasta Tomestra",
        "Tomaten-Estragonssoße mit Hühnchen, Strauchtomaten wahlweise + geriebenem Hartkäse",
        week.tuesday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Möhren-Kartoffeleintopf",
        "Karotten, Kartoffeln, Wirsing, Porree, Petersilie",
        week.wednesday,
        euro("4.70"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Hähnchengulasch",
        "Low Carb - Hähnchen, Paprika, Tomaten, Lauch",
        week.thursday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Soljanka",
        "Wiener, Kassler, Bratwurst, Sauerkraut, Letscho, Zitrone, Schmand, Saure Gurken",
        week.friday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2019-10-28`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2019-10-28.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2019-10-28")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 0
    offers.filter { it.day == week.friday } shouldHaveSize 4

    offers shouldContain
      LunchOffer(
        0,
        "Soljanka",
        "Wiener, Kassler, Bratwurst, Sauerkraut, Letscho, Zitrone, Schmand, Saure Gurken",
        week.friday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Kürbis-Kokos-Suppe (enthält i,e,f,j,k) vegan",
        "mit roten Linsen, Staudensellerie, Kürbis, roter Paprika, Kokosmilch, Kurkuma, Ingwer",
        week.friday,
        euro("4.70"),
        setOf("vegan"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2020-01-02`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2020-01-02.html")

    val offers = resolver().resolveOld(url)

    var week = weekOf("2019-12-23")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers shouldContain
      LunchOffer(
        0,
        "Oma´s Grüne Bohnen Eintopf",
        "Brechbohnen, Kartoffeln, Möhren, Kassler, Bohnenkraut",
        week.monday,
        euro("4.70"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Gärtnergulasch",
        "mit Rinderhackfleisch, Zucchini, Tomaten, Kohlrabi, rote Paprika, Gurke",
        week.monday,
        euro("4.70"),
        emptySet(),
        providerId,
      )

    week = weekOf("2020-01-02")
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4
    offers shouldContain
      LunchOffer(
        0,
        "Süßkartoffel-Erbsencurry",
        "grüne & gelbe Erbsen, Karotten, Süßkartoffeln, Kokosmilch, Ingwer, Kurkuma",
        week.thursday,
        euro("4.70"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Schnüsch",
        "der bekannte Norddeutsche Gemüseeintopf, Kartoffeln, Bohnen, Kohlrabi, Möhren, Sellerie, Sahne, Kräuter",
        week.friday,
        euro("4.70"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2020-03-23`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2020-03-23.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2020-03-23")
    offers shouldHaveSize 20
    offers shouldContain
      LunchOffer(
        0,
        "Gemüsegeschnetzeltes",
        "mit Reis, Karotten, Kohlrabi, Zucchini, Pastinaken, Tomaten, in einer fruchtigen Sahnesoße",
        week.thursday,
        euro("4.70"),
        setOf("Tagessuppe", "vegetarisch"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for Corona easter week of 2020-04-06`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2020-04-06.html")

    val offers = resolver().resolveOld(url)

    var week = weekOf("2020-04-06")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 0

    week = weekOf("2020-04-13")
    offers.filter { it.day == week.monday } shouldHaveSize 0
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2020-05-18`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2020-05-18.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2020-05-18")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 0
    offers.filter { it.day == week.friday } shouldHaveSize 0
  }

  @Test
  fun `resolve offers for week of 2020-11-23`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2020-11-23.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2020-11-23")
    offers.filter { it.day == week.monday } shouldHaveSize 4
    offers.filter { it.day == week.tuesday } shouldHaveSize 4
    offers.filter { it.day == week.wednesday } shouldHaveSize 4
    offers.filter { it.day == week.thursday } shouldHaveSize 4
    offers.filter { it.day == week.friday } shouldHaveSize 4
  }

  @Test
  fun `resolve offers for week of 2022-04-04`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2022-04-04.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2022-04-04")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2022-06-27`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2022-06-27.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2022-06-27")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2023-01-09`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-01-09.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2023-01-09")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2023-01-30`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-01-30.html")

    val offers = resolver().resolveOld(url)

    val week = weekOf("2023-01-30")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2023-02-13`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-02-13.html")

    val offers = resolver().resolveOld(url)

    println(offers)

    val week = weekOf("2023-02-13")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2023-03-20`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-03-20.html")

    val offers = resolver().resolveOld(url)

    println(offers)

    val week = weekOf("2023-03-20")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
  }

  @Test
  fun `resolve offers for week of 2023-05-29 - Pfingsten`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-05-29.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 12
    val week = weekOf("2023-05-29")
    offers.filter { it.day == week.monday } shouldHaveSize 0
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "pommersche Erbsensuppe",
        "Der Klassiker ! Erbsen mit Möhren, Kartoffeln, Porree, Pastinaken, Wiener, Thymian",
        week.tuesday,
        euro("5.50"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Spinat-Kartoffel-Topf",
        "mit Blattspinat, Kartoffel-und Süßkartoffelwürfel, Möhren, Cous Cous, Kokosmilch, rotem Curry",
        week.tuesday,
        euro("5.50"),
        setOf("vegan"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Pasta „Ossi-Würstchen-Gulasch“",
        "Nudeln in Tomatensoße mit Würstchen, Paprika, sauren Gurken",
        week.tuesday,
        euro("5.50"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Curry",
        "mit roten Linsen, Möhren, Markerbsen, Birne, Kokosmilch, Curry, Ingwer, Lemongras,",
        week.wednesday,
        euro("5.50"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Chicken Tikka Masala",
        "mit Hühnchen, Zucchini, Auberginen, Tomaten, Möhren Reis, Ingwer, Garam Masala, Koriander, wahlweise Joghurt",
        week.thursday,
        euro("5.50"),
        setOf("Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Soljanka",
        "Wiener, Kassler, Knacker, Paprika, Letschow, saure Gurken, Sauerkraut, Schmand, Zitrone",
        week.friday,
        euro("5.50"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2023-06-12`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2023-06-12.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 30
    val week = weekOf("2023-06-12")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "Cheesy Gärtnergulasch",
        "mit Rinderhackfleisch & Käsecreme, Zucchini, Kohlrabi, Paprika, Gurke, Tomaten, Kräuter, Tomatenmark",
        week.wednesday,
        euro("5.50"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Linsen DAL",
        "rote Linsen, Möhren, Zuccini, Ingwer, Kokosmilch, Koriander, Curry, schwarzer Sesam",
        week.wednesday,
        euro("5.50"),
        setOf("vegan"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "fruchtige Tomatencremesuppe",
        "mit Mozzarella, Gnocchi und Basilikum",
        week.wednesday,
        euro("5.50"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2024-10-14`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2024-10-14.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 30
    val week = weekOf("2024-10-14")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "Omas Hühnersuppe",
        "mit Huhn, Wurzelgemüse, Petersilie, Nudeln",
        week.monday,
        euro("6.40"),
        emptySet(),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2025-06-23`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2025-06-23.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 15
    val week = weekOf("2025-06-23")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "veganes Dinkel-Kokoscurry",
        "angeröstetes Dinkelvollkornschrot, Sesam, Karotten, Zucchini, Paprika, Brokkoli, Kichererbsen, Reisnudeln, Tomatenpüree, rotes Curry, Kafir-Limettenblätter, Sojasoße, Kokosmilch",
        week.wednesday,
        euro("6.50"),
        setOf("vegan", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Kasseler-Bohnen-Eintopf",
        "mit zartem Kasseler, grünen Bohnen, Kartoffeln, Möhren, Majoran und einem Schuss Apfelessig für die Frische",
        week.friday,
        euro("6.50"),
        setOf("Tagessuppe"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2025-08-11`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2025-08-11.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 15
    val week = weekOf("2025-08-11")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "Gurken-Kartoffel-Cremesuppe",
        "mit frischen Salatgurken, Kartoffeln, Dill, Zitronensaft, Crème fraîche, wahlweise mit Croutons oder gebratene Wiener",
        week.monday,
        euro("6.50"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Rheinischer Linseneintopf",
        "mit Tellerlinsen, Möhren, Kartoffeln, Lauch, Sellerie, gebratene Mettenden & Speck, Lorbeer, Petersilie",
        week.monday,
        euro("6.50"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Kokos-Curry mit Süßkartoffel & Spinat",
        "Süßkartoffeln, Karotten, Babyspinat, Kokosmilch, grüne Currypaste, Zitronengras, Ingwer, Kurkuma & frischer Limettensaft, ein fein-cremiger, asiatisch gewürzter Eintopf",
        week.monday,
        euro("6.50"),
        setOf("vegan"),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2025-08-18`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2025-08-18.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 15
    val week = weekOf("2025-08-18")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "Frischkäse-Mangosuppe i,g,vegetarisch",
        "mit Mango, Frischkäse, Frühlingszwiebeln, wahlweise + Sesam oder Hühnchenbrust",
        week.monday,
        euro("6.50"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Karibisches Curry i,e,f,j,k",
        "herzhaftes Curry mit kräftigem Geschmack, Beef, Pork & Chicken, Karotten, Kartoffeln, Paprika, gelbes Curry, Limetten, Kokos, Koriander, Reis",
        week.monday,
        euro("6.50"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "italienische Tomatensuppe mit Basilikum a,g,1,2",
        "mit Parmesanspänen und gerösteten Brotwürfeln",
        week.monday,
        euro("6.50"),
        emptySet(),
        providerId,
      )
  }

  @Test
  fun `resolve offers for week of 2026-01-26`() {
    val url = javaClass.getResource("/menus/suppenkulttour/html_old/2026-01-26.html")

    val offers = resolver().resolveOld(url)

    offers shouldHaveSize 15
    val week = weekOf("2026-01-26")
    offers.filter { it.day == week.monday } shouldHaveSize 3
    offers.filter { it.day == week.tuesday } shouldHaveSize 3
    offers.filter { it.day == week.wednesday } shouldHaveSize 3
    offers.filter { it.day == week.thursday } shouldHaveSize 3
    offers.filter { it.day == week.friday } shouldHaveSize 3
    offers shouldContain
      LunchOffer(
        0,
        "Brokkoli-Cashew-Cremesuppe",
        "Brokkolicremesuppe mit Cashewmus, Sahne, Muskat, Radieschensprossen",
        week.monday,
        euro("6.50"),
        setOf("vegetarisch", "Tagessuppe"),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Förster-Frimel-Topf",
        "kräftiger Eintopf mit Gyrosfleisch, Wurzelgemüse, Champignons, Waldpilzen, Graupen, Kräuter und einem Hauch Wacholder",
        week.monday,
        euro("6.50"),
        emptySet(),
        providerId,
      )
    offers shouldContain
      LunchOffer(
        0,
        "Rosenkohlcurry",
        "mit Rosenkohl, Süßkartoffeln, Kartoffeln, Möhren, Ingwer, Cous Cous, Kokosmilch, Koriander, Zitronengras",
        week.monday,
        euro("6.50"),
        setOf("vegan"),
        providerId,
      )
  }
}
