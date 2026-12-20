package com.writeandlearn.app

import com.writeandlearn.app.domain.parser.TextImportParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextImportParserTest {

    @Test
    fun parseBilingualSrtSubtitles() {
        val srt = """
            1
            00:00:01,000 --> 00:00:03,500
            <i>Hope is a good thing, maybe the best of things.</i>
            希望是一件好事，也许是世间最美好的事。

            2
            00:00:04,000 --> 00:00:06,200
            And no good thing ever dies.
            而美好的事物永不消逝。
        """.trimIndent()

        val (_, items) = TextImportParser.parse(srt, "shawshank.srt")
        assertEquals(2, items.size)
        assertEquals("Hope is a good thing, maybe the best of things.", items[0].text)
        assertTrue(items[0].translation.contains("希望"))
    }

    @Test
    fun parsePlainEnglishArticleAndBilingualLines() {
        val text = """
            Practice makes progress. Keep writing neatly!
            deliverable | 可交付成果
        """.trimIndent()

        val (_, items) = TextImportParser.parse(text, "notes.txt")
        assertEquals(3, items.size)
        assertEquals("Practice makes progress.", items[0].text)
        assertEquals("Keep writing neatly!", items[1].text)
        assertEquals("deliverable", items[2].text)
        assertEquals("可交付成果", items[2].translation)
    }

    @Test
    fun parseCsvWithHeaderAndQuotes() {
        val csv = """
            word,translation,phonetic,example,cefr
            "resilient","有韧性的; 恢复力强的","/rɪˈzɪliənt/","Stay resilient, even under pressure.","B2"
            "concise","简明扼要的","/kənˈsaɪs/","Write concise emails.","B2"
        """.trimIndent()

        val (title, items) = TextImportParser.parse(csv, "my_vocab.csv")
        assertEquals("my_vocab", title)
        assertEquals(2, items.size)
        assertEquals("resilient", items[0].text)
        assertEquals("有韧性的; 恢复力强的", items[0].translation)
        assertEquals("/rɪˈzɪliənt/", items[0].phonetic)
        assertEquals("Stay resilient, even under pressure.", items[0].exampleSentence)
        assertEquals("B2", items[0].cefrLevel)
    }

    @Test
    fun parseJsonDeckWithOmittedOptionalFieldsDoesNotProduceNulls() {
        val json = """
            {
              "title": "日常高频双语短句（A1–A2 入门）",
              "category": "BASIC",
              "items": [
                {"text": "Good morning!", "translation": "早上好！", "note": "日常问候", "cefrLevel": "A1"}
              ]
            }
        """.trimIndent()

        val result = TextImportParser.parseDetailed(json, "01_Daily.json")
        assertEquals("日常高频双语短句（A1–A2 入门）", result.title)
        assertEquals("BASIC", result.category)
        assertEquals(1, result.items.size)
        assertEquals("", result.items[0].phonetic)
        assertEquals("", result.items[0].exampleSentence)
    }

    @Test
    fun parseNonChineseBilingualSrtSubtitles() {
        val srtFr = """
            1
            00:00:01,000 --> 00:00:03,000
            Practice makes progress.
            La pratique mène au progrès.

            2
            00:00:04,000 --> 00:00:06,500
            Für einen klaren Geist.
            For a clear mind.
        """.trimIndent()

        val (_, frDeItems) = TextImportParser.parse(srtFr, "movie.srt")
        assertEquals(2, frDeItems.size)
        assertEquals("Practice makes progress.", frDeItems[0].text)
        assertEquals("La pratique mène au progrès.", frDeItems[0].translation)
        assertEquals("For a clear mind.", frDeItems[1].text)
        assertEquals("Für einen klaren Geist.", frDeItems[1].translation)

        val srtHi = """
            1
            00:00:01,000 --> 00:00:03,000
            Stay curious every day.
            हर दिन जिज्ञासु बने रहें।
        """.trimIndent()

        val (_, hiItems) = TextImportParser.parse(srtHi, "hindi.srt")
        assertEquals(1, hiItems.size)
        assertEquals("Stay curious every day.", hiItems[0].text)
        assertTrue(hiItems[0].translation.contains("जिज्ञासु"))
    }
}
