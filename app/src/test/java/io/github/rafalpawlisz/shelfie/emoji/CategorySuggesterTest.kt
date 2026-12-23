package io.github.rafalpawlisz.shelfie.emoji

import io.github.rafalpawlisz.shelfie.model.ProductCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategorySuggesterTest {

    @Test
    fun `matches a plain name to its store section`() {
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("mleko"))
        assertEquals(ProductCategory.BREAD, CategorySuggester.suggest("chleb"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("marchewka"))
        assertEquals(ProductCategory.HOME, CategorySuggester.suggest("żarówka"))
    }

    @Test
    fun `inflected forms reach the same entry`() {
        // The whole point of the stemmer: nobody types the dictionary form.
        val apple = CategorySuggester.suggest("jabłko")
        assertEquals(apple, CategorySuggester.suggest("jabłka"))
        assertEquals(apple, CategorySuggester.suggest("jabłkach"))
        assertEquals(CategorySuggester.suggest("pomidor"), CategorySuggester.suggest("pomidory"))
        assertEquals(CategorySuggester.suggest("ser"), CategorySuggester.suggest("sera"))
        assertEquals(CategorySuggester.suggest("ryż"), CategorySuggester.suggest("ryżu"))
    }

    @Test
    fun `irregular plurals are listed rather than derived`() {
        // "jajek" is not reachable from "jajko" by stripping an ending, so the
        // dictionary carries it; the test exists so removing it gets noticed.
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("jajka"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("jajek"))
    }

    @Test
    fun `diacritics and case are optional on input`() {
        assertEquals(CategorySuggester.suggest("masło"), CategorySuggester.suggest("maslo"))
        assertEquals(CategorySuggester.suggest("ogórek"), CategorySuggester.suggest("ogorek"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("MLEKO"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("  Mleko!  "))
    }

    @Test
    fun `the head noun wins in a multi-word name`() {
        // Polish leads with the noun: oat milk is milk, yellow cheese cheese.
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("mleko owsiane"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("ser żółty"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("sok pomarańczowy"))
    }

    @Test
    fun `a phrase beats its own words`() {
        // Pickled things live in the jar aisle, not among the vegetables; the
        // single-word answers are still there for the plain ones.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("ogórki kiszone"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("ogórki"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("kapusta kiszona"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("kapusta"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("masło orzechowe"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("masło"))
        // A loaf is bread even though the sweets aisle owns the word "baton".
        assertEquals(ProductCategory.BREAD, CategorySuggester.suggest("baton chleb"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("baton"))
    }

    @Test
    fun `the longer phrase wins over a phrase inside it`() {
        // Frozen fish sticks are in the freezer, plain ones at the fish
        // counter. Dictionary order cannot decide this — the longer phrase has
        // to, or the specific entry is unreachable.
        assertEquals(ProductCategory.FROZEN, CategorySuggester.suggest("paluszki rybne mrożone"))
        assertEquals(ProductCategory.FISH, CategorySuggester.suggest("paluszki rybne"))
    }

    @Test
    fun `a parcel is not a doughnut`() {
        // "paczka" stems onto the bakery's "paczki", so the word is left out of
        // the dictionary rather than kept as an entry that answers "bread".
        assertEquals(ProductCategory.HOME, CategorySuggester.suggest("przesyłka"))
        assertEquals(ProductCategory.BREAD, CategorySuggester.suggest("pączki"))
    }

    @Test
    fun `a real shopping list lands in the right aisles`() {
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("śmietana 18%"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("budyń waniliowy"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("buraki"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("szczypiorek"))
        assertEquals(ProductCategory.MEAT, CategorySuggester.suggest("mięso mielone"))
        assertEquals(ProductCategory.FISH, CategorySuggester.suggest("paluszki rybne"))
        assertEquals(ProductCategory.BREAD, CategorySuggester.suggest("bagietka"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("kasza gryczana"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("cukier puder"))
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("olej rzepakowy"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("czekolada"))
        assertEquals(ProductCategory.ALCOHOL, CategorySuggester.suggest("wino czerwone"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("papier toaletowy"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("płyn do naczyń"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("podpaski"))
        assertEquals(ProductCategory.PHARMACY, CategorySuggester.suggest("witaminy"))
        assertEquals(ProductCategory.FROZEN, CategorySuggester.suggest("pizza"))
    }

    @Test
    fun `cleaning gloves reach the cleaning aisle in every form`() {
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("rękawiczki nitrylowe"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("nitrylowe rękawiczki"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("rękawiczki"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("rękawiczek"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("rękawice gumowe"))
    }

    @Test
    fun `napkins and dental floss found their aisles`() {
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("serwetki"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("serwetka"))
        // "nić" is three letters, so the stemmer leaves it alone and the
        // dictionary has to carry that exact shape.
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("nić dentystyczna"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("nic dentystyczna"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("nici dentystyczne"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("dentystyczna nić"))
    }

    @Test
    fun `mouthwash outranks the cleaning aisle's plyn`() {
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("płyn dentystyczny"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("płyn do płukania ust"))
        assertEquals(
            ProductCategory.HYGIENE,
            CategorySuggester.suggest("płyn do płukania jamy ustnej"),
        )
        // The fabric softener keeps the shorter phrase it is named by.
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("płyn do płukania"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("płyn do naczyń"))
    }

    @Test
    fun `a supplement is medicine, whatever it is made of`() {
        // The miss that put this here: scanning left to right takes the first
        // word it recognises, so an unknown head noun handed the decision to
        // the ingredient — and red yeast rice went to the pasta aisle.
        assertEquals(
            ProductCategory.PHARMACY,
            CategorySuggester.suggest("suplement z czerwonego ryżu"),
        )
        assertEquals(ProductCategory.PHARMACY, CategorySuggester.suggest("suplementy"))
        assertEquals(ProductCategory.PHARMACY, CategorySuggester.suggest("probiotyk"))
        // The plain foodstuff keeps its own aisle.
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("ryż"))
    }

    @Test
    fun `mushrooms picked by name reach the vegetable aisle`() {
        // Reported from real shopping: "kurki" matched nothing. The stem is
        // "kurk" — one letter short of the spice shelf's "kurkuma" ("kurkum"),
        // which is exactly the kind of near-collision worth pinning down.
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("kurki"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("kurka"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("podgrzybki"))
        // The spice keeps its own shelf, in every ending it is written in.
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("kurkuma"))
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("kurkumy"))
    }

    @Test
    fun `the batch of names that had no section at all`() {
        // Reported together. Each was filed beside something already in the
        // dictionary rather than somewhere new: the dried fruit for the
        // freeze-dried, the stock for the bouillon. (kimchi and mirin left
        // this batch for the world-food aisle when it arrived — the aisle's
        // own test holds them now.)
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("owoce liofilizowane"))
        // The limit of the left-to-right rule, recorded rather than papered
        // over: "owoce" is not a word here, so the adjective decides — but name
        // an actual fruit and the fruit wins, snack packet or not. Fixing that
        // would mean letting a modifier outrank a head noun, which is the very
        // thing that sent red yeast rice to the pasta.
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("truskawki liofilizowane"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("liczi"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("pulpa z marakui"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("pulpa z papai"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("specjał mięsny"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("bulion drobiowy"))
    }

    @Test
    fun `a head noun keeps the modifier from deciding`() {
        // The four head nouns above earn their keep on names nobody has bought
        // yet — which is the whole reason for preferring them to phrases.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("pulpa z mango"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("specjał drobiowy"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("bulion warzywny"))
        // Without them the modifier would have won, as it still does for the
        // plain fruit and vegetables.
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("mango"))
    }

    @Test
    fun `a paste follows what it is made of, not the noodles`() {
        // "pasta" was a word here, so it decided first and sent almond butter to
        // the noodles. Dropping it hands the name to "migdałów", which is the
        // one word in it that says anything.
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("pasta z prażonych migdałów"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("migdały"))
        // What the removal costs, and what it does not: bare "pasta" now means
        // nothing on its own, which is honest — it is three different products.
        // Toothpaste is a phrase and never depended on the word.
        assertNull(CategorySuggester.suggest("pasta"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("pasta do zębów"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("makaron świderki"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("penne"))
    }

    @Test
    fun `paper you eat is not paper you clean with`() {
        // Here the general word is worth keeping — "papier" alone really is the
        // paper aisle — so the exception is a phrase, not a removal. The eating
        // paper is sold in the world-food aisle; the cleaning cupboard keeps
        // the plain word.
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("papier do sajgonek"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("papier ryżowy"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("papier"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("papier toaletowy"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("papier do pieczenia"))
    }

    @Test
    fun `the world-food aisle owns the soy sauce and the oriental jars`() {
        // The reassignment that shipped with the section: soy, mirin and rice
        // paper had sat with the spices and the baking, kimchi and the oriental
        // jars with the Polish preserves — three aisles splitting products that
        // share one. The spice mix and the plain rice stayed behind: "curry" is
        // still the seasonings, and only the jarred-paste phrase names this
        // aisle.
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("sos sojowy"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("sos sojowy jasny"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("mirin"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("kimchi"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("tahini"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("ajvar"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("pesto"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("ramen"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("soba"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("udon"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("wasabi"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("sriracha"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("hoisin"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("teriyaki"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("pasta curry"))
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("mleczko kokosowe"))
        // The sibling spelling on the can, or the dairy's "mleko" decides.
        assertEquals(ProductCategory.WORLD_FOODS, CategorySuggester.suggest("mleko kokosowe"))
        // What stayed on the old shelves.
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("curry"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("ryż"))
        assertEquals(ProductCategory.DRY_GOODS, CategorySuggester.suggest("kuskus"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("ogórki kiszone"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("pulpa z marakui"))
        // The phrases had to outrank the word that otherwise decides first:
        // "curry" alone is the spice mix, "mleczko" the furniture polish,
        // "mleko" the dairy shelf.
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("mleko"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("mleczko"))
    }

    @Test
    fun `a cream is told apart by what follows it, not by a greedy phrase`() {
        // "krem z" was a phrase, and phrases match as substrings — so sunscreen
        // went to the jars aisle behind the soups. The word "krem" already sent
        // the soups there, so the phrase bought nothing and cost this.
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem z filtrem"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem nawilżający"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem do twarzy"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem pod oczy"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem do rąk"))
        // The edible ones stay where they were: the soup and the spread.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krem z pieczarek"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krem czekoladowy"))
    }

    @Test
    fun `cooking fat is filed with the oils, however it is packaged`() {
        // Reported from real shopping: "tłuszcz w sprayu" matched nothing at
        // all — unlike the other misses this was a plain gap, not a wrong hit;
        // no word in the name was known.
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("tłuszcz w sprayu"))
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("tłuszcz"))
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("tłuszczu"))
        // The packaging says nothing on its own: a spray is a can, and glass
        // cleaner comes in one too. Left unknown on purpose.
        assertNull(CategorySuggester.suggest("spray do szyb"))
        // Rendered fat is a cold cut, and keeps its counter.
        assertEquals(ProductCategory.MEAT, CategorySuggester.suggest("smalec"))
    }

    @Test
    fun `a ferment is filed by what it is, not by what it is made of`() {
        // Reported from real shopping: "zakwas z buraka" wore a carrot and sat
        // among the fresh vegetables. "zakwas" was unknown, so scanning left to
        // right handed the decision to "buraka" — the same shape as the red
        // yeast rice supplement.
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("zakwas z buraka"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("zakwas buraczany"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("zakwas"))
        // The soup starter is the same word on another shelf; a phrase outranks
        // a single word, which is what keeps the two apart.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("zakwas na żurek"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("zakwas żytni"))
        // The plain vegetable keeps its own aisle.
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("buraki"))
    }

    @Test
    fun `electrolytes reach the medicine cabinet in every case ending`() {
        // Reported from real shopping on 2026-08-04: "elektrolity" fell through
        // to no section at all. All three forms ride one entry via the stemmer.
        assertEquals(ProductCategory.PHARMACY, CategorySuggester.suggest("elektrolity"))
        assertEquals(ProductCategory.PHARMACY, CategorySuggester.suggest("elektrolit"))
        assertEquals(
            ProductCategory.PHARMACY,
            CategorySuggester.suggest("opakowanie elektrolitów"),
        )
    }

    @Test
    fun `snacks reach the sweets shelf and crosswords the stationery corner`() {
        // Reported from real shopping: both matched nothing at all. The singular
        // rides the same stem as the plural.
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("przekąski"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("przekąska"))
        assertEquals(ProductCategory.HOME, CategorySuggester.suggest("krzyżówki"))
        assertEquals(ProductCategory.HOME, CategorySuggester.suggest("krzyżówka"))
    }

    @Test
    fun `an unknown name suggests nothing`() {
        assertNull(CategorySuggester.suggest("zgrzeblarka"))
        assertNull(CategorySuggester.suggest(""))
        assertNull(CategorySuggester.suggest("   "))
        assertNull(CategorySuggester.suggest("xyz"))
    }

    @Test
    fun `the same name always gives the same section`() {
        // Duplicate keywords across entries are resolved by dictionary order,
        // so a suggestion cannot flicker between renders.
        repeat(5) { assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("serek")) }
        repeat(5) { assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("zupa")) }
    }

    @Test
    fun `short words are not stemmed into nothing`() {
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("sok"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("ser"))
        assertEquals(ProductCategory.SPICES, CategorySuggester.suggest("sól"))
    }

    @Test
    fun `disposable tableware is filed beside the napkins`() {
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("talerzyki na grilla"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("kubeczki"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("serwetki"))
        // The family word answers for the rest of the picnic.
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("sztućce jednorazowe"))
        // The diminutives are what went in, and only they: real crockery is a
        // cupboard rather than an aisle, and the stemmer keeps the pairs apart.
        assertNull(CategorySuggester.suggest("talerze"))
        assertNull(CategorySuggester.suggest("kubek"))
        // And where "jednorazowe" would be wrong, the head noun leads and the
        // first known word wins before it is ever reached.
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("pieluchy jednorazowe"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("maszynki jednorazowe"))
    }

    @Test
    fun `the shaving shelf answers for everything used on it`() {
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("pianka do golenia"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("żel do golenia"))
        // Where the phrase earns its keep over the word form that was missing:
        // these two lead with words that mean somewhere else entirely.
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("krem do golenia"))
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("płyn po goleniu"))
        // Which is where those same words still take a name without the
        // shaving in it.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krem czekoladowy"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("płyn do naczyń"))
    }

    @Test
    fun `intimate hygiene is a bathroom shelf, not the cleaning cupboard`() {
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("płyn do higieny intymnej"))
        // The phrase names the shelf rather than one bottle on it, so it
        // answers for the rest of it too.
        assertEquals(ProductCategory.HYGIENE, CategorySuggester.suggest("żel do higieny intymnej"))
        assertEquals(
            ProductCategory.HYGIENE,
            CategorySuggester.suggest("chusteczki do higieny intymnej"),
        )
        // And why it could only be a phrase: both names lead with a word that
        // means the cleaning cupboard, and the first known word wins.
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("płyn do naczyń"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("chusteczki"))
    }

    @Test
    fun `a tin is filed by the tin, whatever is inside it`() {
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krojone pomidory w puszce"))
        // Earns its keep on tins nobody has bought yet — that is why it went in
        // as the packaging rather than as this one name.
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("kukurydza w puszce"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("tuńczyk w puszce"))
        // The fresh ones are still fresh: only the tin moves a name here.
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("pomidory"))
        assertEquals(ProductCategory.PRODUCE, CategorySuggester.suggest("kukurydza"))
    }

    @Test
    fun `condensed milk is a tin, and only a phrase can say so`() {
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("mleko zagęszczone"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("mleko skondensowane"))
        // Why a phrase and not a word for the adjective: "mleko" leads the name
        // and the first known word wins, so a word would never get its turn.
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("mleko"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("mleko owsiane"))
    }

    @Test
    fun `a pistachio paste reaches the nuts through its adjective`() {
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("pasta pistacjowa"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("pistacje"))
        // The stemmer is why the adjective had to go in on its own: these two
        // words never meet, however alike they look.
        assertNotEquals(
            CategorySuggester.suggest("pistacjowa"),
            CategorySuggester.suggest("pistacjowego"),
        )
        // And a head noun still leads, so the adjective decides only when
        // nothing better has spoken: ice cream is frozen, a spread is a jar.
        assertEquals(ProductCategory.FROZEN, CategorySuggester.suggest("lody pistacjowe"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krem pistacjowy"))
    }

    @Test
    fun `the hot shelf and the cold aisle are two different stops`() {
        assertEquals(ProductCategory.COFFEE_TEA, CategorySuggester.suggest("kawa mielona"))
        assertEquals(ProductCategory.COFFEE_TEA, CategorySuggester.suggest("herbata czarna"))
        assertEquals(ProductCategory.COFFEE_TEA, CategorySuggester.suggest("napar z pokrzywy"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("woda mineralna"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("sok pomarańczowy"))
        // What the split must not drag along with it. Biscuits are not tea,
        // however alike the two words start; cocoa is as much a baking
        // ingredient as a drink; and coffee cream was always dairy — a phrase,
        // so it outranks the word "kawa" wherever that word now lives.
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("herbatniki"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("kakao"))
        assertEquals(ProductCategory.DAIRY, CategorySuggester.suggest("śmietanka do kawy"))
    }

    @Test
    fun `demineralised water is household chemicals, not a drink`() {
        // Reported from real shopping: "woda" leads the name, so the word won
        // and filed water for irons and batteries with the drinks. Only the
        // phrase outranks it; mineral water keeps its aisle.
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("woda demineralizowana"))
        assertEquals(ProductCategory.CLEANING, CategorySuggester.suggest("Woda demineralizowana"))
        assertEquals(
            ProductCategory.CLEANING,
            CategorySuggester.suggest("woda demineralizowana do żelazek"),
        )
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("woda mineralna"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("woda"))
    }

    @Test
    fun `the mountain water names the drinks aisle on its own`() {
        // The brand went in as a word, so the brand alone must reach the aisle;
        // "woda" was already there to carry the full name.
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("muszynianka"))
        assertEquals(ProductCategory.DRINKS, CategorySuggester.suggest("woda muszynianka"))
    }

    @Test
    fun `a branded biscuit keeps the sweets shelf by name alone`() {
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("oreo"))
    }

    @Test
    fun `speculoos is a biscuit on the sweets shelf`() {
        // Reported from real shopping: the name matched nothing at all — a
        // plain gap, since the word is the whole name. The spread still leads
        // with a word of its own and keeps the jar.
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("speculoos"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("Speculoos"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("pasta speculoos"))
        assertEquals(ProductCategory.SWEETS, CategorySuggester.suggest("ciastka speculoos"))
        assertEquals(ProductCategory.CANNED, CategorySuggester.suggest("krem speculoos"))
    }

    @Test
    fun `a branded aperitif reaches the alcohol shelf, later inflections included`() {
        // Reported from real shopping: "aperol" matched nothing at all. A plain
        // gap rather than a wrong hit — the name is the bottle and nothing in
        // it needed explaining, but no entry carried the word.
        assertEquals(ProductCategory.ALCOHOL, CategorySuggester.suggest("aperol"))
        assertEquals(ProductCategory.ALCOHOL, CategorySuggester.suggest("Aperol"))
        // Which is how the genitive is written on a list, and the stemmer
        // reaches the entry from it without a second form in the dictionary.
        assertEquals(ProductCategory.ALCOHOL, CategorySuggester.suggest("aperolu"))
        assertEquals(ProductCategory.ALCOHOL, CategorySuggester.suggest("aperol spritz"))
    }

    @Test
    fun `every category emoji is unique - it is the storage key`() {
        val emoji = ProductCategory.entries.map { it.emoji }
        assertEquals(emoji.size, emoji.toSet().size)
    }
}
