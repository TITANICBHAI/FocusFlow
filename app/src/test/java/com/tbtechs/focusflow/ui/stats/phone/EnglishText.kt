package com.tbtechs.focusflow.ui.stats.phone

import com.tbtechs.focusflow.R
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The app's English strings.xml as a [TextSource], so the text builders can be tested without Android.
 * Ids are mapped to names through R.string, then looked up in values/strings.xml.
 */
internal object EnglishText : TextSource {
    private val res: File = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }

    private val names: Map<Int, String> by lazy {
        R.string::class.java.fields.filter { it.type == Int::class.javaPrimitiveType }.associate { it.getInt(null) to it.name }
    }

    private val values: Map<String, String> by lazy {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(res, "values/strings.xml"))
        val nodes = doc.getElementsByTagName("string")
        (0 until nodes.length).associate { i ->
            val el = nodes.item(i) as org.w3c.dom.Element
            el.getAttribute("name") to el.textContent.replace("\\'", "'").replace("\\\"", "\"").replace("\\n", "\n")
        }
    }

    override fun text(id: Int, vararg args: Any): String {
        val name = names[id] ?: error("Unknown string id $id")
        val raw = values[name] ?: error("No English string named $name")
        return String.format(Locale.ENGLISH, raw, *args)
    }
}

/** A formatter that writes English, with US-style dates and 12-hour times. */
internal fun englishFmt(): PhoneFmt = PhoneFmt(EnglishText, Locale.ENGLISH)
