package com.example.pirlometro

import kotlin.random.Random

enum class SeverityLevel {
  LOW,
  MEDIUM,
  HIGH,
}

data class PirlometroVerdict(
  val tierLabel: String,
  val title: String,
  val phrase: String,
  val severity: SeverityLevel,
  val phraseNumber: Int = 1,
)

object PirlometroVerdicts {

  private data class TierTemplate(
    val range: IntRange,
    val tierLabel: String,
    val title: String,
    val severity: SeverityLevel,
    val phrases: List<String>,
  )

  private val tiers =
    listOf(
      TierTemplate(
        range = 1..10,
        tierLabel = "LIVELLO 1–10 • IMMACOLATO",
        title = "Sospettosamente Lucido",
        severity = SeverityLevel.LOW,
        phrases =
          listOf(
            "Troppo sveglio per i miei circuiti: sicuro di non aver truccato il sensore?",
            "Pirlaggine quasi inesistente. Sei la persona a cui tutti chiedono di guidare al ritorno.",
            "Livello zen assoluto: non hai mai risposto 'altrettanto' al cameriere che ti augura buon appetito.",
            "Leggi davvero le istruzioni prima di montare i mobili dell'IKEA. Fai quasi paura.",
            "Riesci a collegare la chiavetta USB al primo tentativo. Non sei umano.",
            "Hai una lucidità illegale: ricordi perfino dove hai parcheggiato l'auto al centro commerciale.",
            "Zero gaffe rilevate: probabilmente metti anche le ciabatte allineate prima di dormire.",
            "Il sensore segnala calma piatta: non hai mai cercato il telefono mentre ci stavi parlando.",
            "Sei così sveglio che distingui subito la porta scorrevole da quella a spinta.",
            "Pirlaggine prossima allo zero: il tuo cervello ha il backup automatico sul cloud.",
          ),
      ),
      TierTemplate(
        range = 11..20,
        tierLabel = "LIVELLO 11–20 • QUASI INNOCUO",
        title = "Sbadataggine Controllata",
        severity = SeverityLevel.LOW,
        phrases =
          listOf(
            "Ogni tanto cerchi gli occhiali mentre li hai in testa, ma resti sotto la soglia di guardia.",
            "Un'ombra di pirlaggine c'è, ma si nota solo quando spingi una porta con scritto 'TIRARE'.",
            "Tutto nella norma: al massimo mandi un vocale da 3 minuti per dire 'va bene'.",
            "Entri in cucina deciso, apri la dispensa e dimentichi istantaneamente cosa stavi cercando.",
            "Ogni tanto saluti il corriere dicendo 'ciao, buon lavoro anche a te' alle nove di sera.",
            "Riesci a scambiare il telecomando con il cellulare, ma te ne accorgi entro dieci secondi.",
            "Hai già detto 'ci vediamo domani' il venerdì sera, ma l'hai recuperato con stile.",
            "Piccole sviste innocenti: scarti la caramella, butti la caramella e tieni la carta in mano.",
            "Ogni tanto rileggi tre volte un messaggio facilissimo per paura di aver frainteso.",
            "Un pizzico di distrazione c'è: controlli sempre se hai chiuso l'auto anche dopo il bip.",
          ),
      ),
      TierTemplate(
        range = 21..30,
        tierLabel = "LIVELLO 21–30 • BRIO LEGGERO",
        title = "Apprendista Distratto",
        severity = SeverityLevel.LOW,
        phrases =
          listOf(
            "Sei a un passo dal salutare con la mano chi stava salutando quello dietro di te.",
            "Pirlaggine frizzantina: apri il frigo tre volte sperando che cambi il contenuto.",
            "Prometti bene, ma probabilmente hai già messo il sale nel caffè almeno una volta.",
            "Quando qualcuno grida un nome comune in piazza, ti giri anche se non è il tuo.",
            "Scrivi 'sto arrivando' mentre sei ancora tranquillamente in accappatoio sul divano.",
            "Metti il telefono in carica tutta la notte dimenticandoti di attaccare la spina alla presa.",
            "Prepari la lista della spesa con grande cura e poi la lasci sul tavolo di casa.",
            "Dici 'ah sì, certo!' annuendo con convinzione anche quando non hai sentito una parola.",
            "Quando ti cade una posata a tavola, fissi il pavimento per cinque secondi come fosse colpa sua.",
            "Premi due volte il pulsante del semaforo già verde per sentirti partecipe.",
          ),
      ),
      TierTemplate(
        range = 31..40,
        tierLabel = "LIVELLO 31–40 • ZONA GIALLA",
        title = "Pirla Occasionale",
        severity = SeverityLevel.MEDIUM,
        phrases =
          listOf(
            "Hai quella scintilla negli occhi di chi dice 'fidati, so io la scorciatoia' prima di perdersi.",
            "Quando ti chiedono l'ora guardi il telefono, lo metti in tasca e non hai letto l'orario.",
            "Livello medio-sveglio, ma solo dopo il secondo caffè e con le istruzioni illustrate.",
            "Provi ad aprire la porta di casa con il telecomando del cancello dell'auto. E ci riprovi pure.",
            "Dici 'l'ho messo in un posto sicuro così non lo perdo': non lo ritroverai mai più.",
            "Ti metti le cuffiette per ascoltare musica e dopo mezz'ora scopri che non hai premuto play.",
            "Quando scatti una foto di gruppo, hai gli occhi chiusi nove volte su dieci.",
            "Sbagli il PIN del bancomat due volte di fila e alla terza sudano anche i circuiti del POS.",
            "Compri un oggetto scontato che non ti serve affatto solo perché 'era un affare'.",
            "Chiedi 'stai dormendo?' a qualcuno che sta chiaramente russando sul divano.",
          ),
      ),
      TierTemplate(
        range = 41..50,
        tierLabel = "LIVELLO 41–50 • EQUILIBRIO INSTABILE",
        title = "Metà Genio, Metà Disastro",
        severity = SeverityLevel.MEDIUM,
        phrases =
          listOf(
            "L'ago trema: potresti risolvere un'equazione o inciampare su un pavimento perfettamente liscio.",
            "Sei esattamente a metà scala: abbastanza furbo da cavartela, abbastanza pirla da complicartela.",
            "Rispondi 'presente' quando il corriere ti chiede la firma. Un classico senza tempo.",
            "Metti il latte in dispensa e i biscotti in frigo, poi fissi la scena cercando un colpevole.",
            "Ti lavi i denti con grande impegno usando la crema mani e te ne accorgi alla fine.",
            "Fai inversione in una strada a senso unico chiedendoti perché tutti ti stiano suonando.",
            "Sussurri al telefono per non farti sentire... dentro una stanza completamente vuota.",
            "Provi a zoomare una foto stampata su carta allargando le dita sopra il foglio.",
            "Dici 'questo lo sistemo in due minuti' e finisci con tre viti avanzate sul tavolo.",
            "Ordini con sicurezza al ristorante, poi guardi il piatto del vicino e dici 'volevo quello'.",
          ),
      ),
      TierTemplate(
        range = 51..60,
        tierLabel = "LIVELLO 51–60 • ALLERTA MODERATA",
        title = "Pirla in Carriera",
        severity = SeverityLevel.MEDIUM,
        phrases =
          listOf(
            "Qui si inizia a fare sul serio: fai la torcia col telefono per cercare il telefono stesso.",
            "Quando dici 'ci metto 5 minuti', gli scienziati misurano il tempo in ere geologiche.",
            "Il tuo talento naturale è mandare lo screenshot della chat alla stessa persona dello screenshot.",
            "Abbassi il volume dell'autoradio per vedere meglio i cartelli stradali quando parcheggi.",
            "Chiami tua madre sul telefono fisso di casa chiedendole 'dove sei?'.",
            "Fai la valigia con una settimana di anticipo e dimentichi comunque lo spazzolino.",
            "Entri al supermercato per prendere solo il pane ed esci con una friggitrice ad aria e zero pane.",
            "Inizi a raccontare una barzelletta ridendo così forte da dimenticarti il finale.",
            "Controlli nel cestino dell'umido se per caso ci hai buttato dentro le chiavi di casa.",
            "Metti la sveglia alle 7:00 di sera invece che di mattina e ti stupisci di aver dormito bene.",
          ),
      ),
      TierTemplate(
        range = 61..70,
        tierLabel = "LIVELLO 61–70 • PICCO DI SPIRITOSAGGINE",
        title = "Pirla Certificato ISO",
        severity = SeverityLevel.HIGH,
        phrases =
          listOf(
            "Il multimetro fuma leggermente: hai appena chiesto a Google se Google funziona.",
            "Hai l'istinto di soffiare sul gelato troppo freddo. Non serve aggiungere altro.",
            "Pirlaggine di qualità artigianale: riesci a far suonare l'allarme antifurto anche entrando in casa tua.",
            "Scendi dal treno convinto di essere arrivato e fissi la stazione sbagliata con aria fiera.",
            "Ti guardi allo specchio al mattino e pensi 'chi è questo?', poi realizzi che sei tu.",
            "Sbagli il tuo stesso numero di telefono quando lo detti a memoria davanti a tutti.",
            "Premi il pulsante dell'ascensore dieci volte di fila convinto che arrivi più veloce.",
            "Provi a pagare alla cassa automatica appoggiando la tessera della palestra sul lettore.",
            "Metti l'acqua per la pasta e dopo venti minuti ti accorgi che il fornello è spento.",
            "Saluti educatamente un manichino in vetrina dopo averlo sfiorato per sbaglio.",
          ),
      ),
      TierTemplate(
        range = 71..80,
        tierLabel = "LIVELLO 71–80 • ZONA ROSSA",
        title = "Maestro della Figuraccia",
        severity = SeverityLevel.HIGH,
        phrases =
          listOf(
            "Attenzione: concentrazione di pirlaggine superiore ai limiti consentiti dalla legge.",
            "Riesci a perdere a sasso-carta-forbici contro lo specchio. Risultato storico!",
            "Se esistesse la patente per fare figuracce, tu avresti già tutti i punti bonus.",
            "Rispondi 'grazie, anche a te!' all'addetto dell'aeroporto che ti augura buon volo.",
            "Cerchi di sbloccare il portone condominiale premendo il tasto di apertura dell'auto.",
            "Fai una foto a un tramonto spettacolare... con la fotocamera frontale sul tuo mento.",
            "Mandi un vocale di quattro minuti in cui si sente solo la tasca dei jeans che fruscia.",
            "Ti spaventi della tua stessa ombra sul marciapiede e le chiedi pure scusa.",
            "Metti la maglietta al contrario con l'etichetta davanti e sostieni sia il nuovo stile.",
            "Provi a spegnere la lampada da tavolo soffiandoci sopra come fosse una candela.",
          ),
      ),
      TierTemplate(
        range = 81..90,
        tierLabel = "LIVELLO 81–90 • SOVRACCARICO",
        title = "Pirla D.O.C. Riserva",
        severity = SeverityLevel.HIGH,
        phrases =
          listOf(
            "Le bobine del Pirlometro stanno chiedendo ferie. Hai mai provato a ricaricare una mela?",
            "Sei il motivo per cui sugli shampoo c'è scritto 'non ingerire' e sulle noccioline 'contiene noccioline'.",
            "Livello stratosferico: quando sbagli strada col navigatore, dai la colpa ai satelliti.",
            "Hai portato l'auto dal meccanico perché 'non parte' e avevi semplicemente finito la benzina.",
            "Cerchi di pagare un caffè con una tessera scaduta dal 2019 insistendo che 'ieri andava'.",
            "Ti sei lavato i capelli tenendo addosso gli occhiali da sole senza accorgertene.",
            "Chiedi al commesso quanto costa un articolo sotto il cartello gigante 'TUTTO A 1 EURO'.",
            "Sbatti contro la stessa porta a vetri due volte in una settimana e poi la fissi offeso.",
            "Fai l'occhiolino durante una telefonata convinto che dall'altra parte lo abbiano visto.",
            "Metti il telefono in modalità aereo e poi lo lanci sul divano aspettando che plani.",
          ),
      ),
      TierTemplate(
        range = 91..100,
        tierLabel = "LIVELLO 91–100 • FONDO SCALA!",
        title = "Leggenda Assoluta dei Pirla",
        severity = SeverityLevel.HIGH,
        phrases =
          listOf(
            "ALLARME ROSSO! Hai piegato l'ago del multimetro: la NASA vuole studiare il tuo caso!",
            "Massimo storico raggiunto! Probabilmente stai ancora cercando il tasto 'qualsiasi' sulla tastiera.",
            "Inchiniamoci tutti: hai sbloccato il titolo di Pirla Supremo Galattico ad honorem!",
            "Fuori scala totale: ti sei chiuso fuori casa andando a buttare la spazzatura in ciabatte e pigiama.",
            "Il Pirlometro chiede asilo politico: hai fatto uno screenshot allo schermo rotto per mostrarlo al tecnico.",
            "Record mondiale certificato: hai messo le pantofole in lavatrice e i calzini nella scarpiera.",
            "Sei l'unico essere vivente capace di perdersi dentro un ascensore con due soli piani.",
            "Livello mitologico: hai risposto 'bene grazie!' al messaggio automatico della segreteria telefonica.",
            "L'ago ha fatto il giro completo due volte: non avvicinarti alle prese elettriche senza casco.",
            "Capolavoro assoluto: hai cercato 'come si scrive Google' direttamente nella barra di Google.",
          ),
      ),
    )

  private val decksByTier = mutableMapOf<Int, MutableList<Int>>()
  private val lastIndexByTier = mutableMapOf<Int, Int>()

  val totalPhrasesCount: Int
    get() = tiers.sumOf { it.phrases.size }

  fun phrasesByTier(): Map<IntRange, List<String>> = tiers.associate { it.range to it.phrases }

  @Synchronized
  fun resetRotation() {
    decksByTier.clear()
    lastIndexByTier.clear()
  }

  /**
   * Exports per-tier rotation state as a compact string for SharedPreferences persistence.
   * Format: "tierIdx:lastIdx:i1,i2,...;..."
   */
  @Synchronized
  fun exportRotationState(): String =
    tiers.indices.joinToString(separator = ";") { tierIdx ->
      val lastIdx = lastIndexByTier[tierIdx] ?: -1
      val remaining = decksByTier[tierIdx]?.joinToString(separator = ",") ?: ""
      "$tierIdx:$lastIdx:$remaining"
    }

  @Synchronized
  fun importRotationState(serialized: String) {
    decksByTier.clear()
    lastIndexByTier.clear()
    if (serialized.isBlank()) return
    serialized.split(";").forEach { entry ->
      val parts = entry.split(":", limit = 3)
      if (parts.size != 3) return@forEach
      val tierIdx = parts[0].toIntOrNull() ?: return@forEach
      if (tierIdx !in tiers.indices) return@forEach
      val maxSize = tiers[tierIdx].phrases.size
      val lastIdx = parts[1].toIntOrNull()?.takeIf { it in 0 until maxSize }
      if (lastIdx != null) {
        lastIndexByTier[tierIdx] = lastIdx
      }
      val remaining =
        parts[2]
          .split(",")
          .mapNotNull { it.toIntOrNull() }
          .filter { it in 0 until maxSize }
          .distinct()
          .toMutableList()
      if (remaining.isNotEmpty()) {
        decksByTier[tierIdx] = remaining
      }
    }
  }

  @Synchronized
  fun forScore(score: Int, random: Random = Random.Default): PirlometroVerdict {
    val clamped = score.coerceIn(1, 100)
    val tierIdx = tiers.indexOfFirst { clamped in it.range }
    val template = tiers[tierIdx]

    val deck = decksByTier.getOrPut(tierIdx) { mutableListOf() }
    if (deck.isEmpty()) {
      val fresh = template.phrases.indices.toMutableList()
      fresh.shuffle(random)
      val previous = lastIndexByTier[tierIdx]
      // Prevent showing the exact same phrase back-to-back across shuffle cycle boundary
      if (previous != null && fresh.size > 1 && fresh.first() == previous) {
        val swapWith = 1 + random.nextInt(fresh.size - 1)
        val tmp = fresh[0]
        fresh[0] = fresh[swapWith]
        fresh[swapWith] = tmp
      }
      deck.addAll(fresh)
    }

    val chosenIdx = deck.removeAt(0)
    lastIndexByTier[tierIdx] = chosenIdx

    return PirlometroVerdict(
      tierLabel = template.tierLabel,
      title = template.title,
      phrase = template.phrases[chosenIdx],
      severity = template.severity,
      phraseNumber = chosenIdx + 1,
    )
  }
}
