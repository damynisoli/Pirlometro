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
          ),
      ),
    )

  fun forScore(score: Int, random: Random = Random.Default): PirlometroVerdict {
    val clamped = score.coerceIn(1, 100)
    val template = tiers.first { clamped in it.range }
    val phrase = template.phrases[random.nextInt(template.phrases.size)]
    return PirlometroVerdict(
      tierLabel = template.tierLabel,
      title = template.title,
      phrase = phrase,
      severity = template.severity,
    )
  }
}
