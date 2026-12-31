package com.monetcarlos.monetsu.manager.tools

import com.monetcarlos.monetsu.manager.BuildConfig
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test

class DeveloperApiSourceTest {
    private val main = listOf(File("src/main"), File("manager/src/main")).first { it.resolve("res").isDirectory }

    @Test fun checkoutAndDocumentsFollowTheBuiltVersion() {
        val template = main.resolve("assets/developer-api/checkout.sh.txt").readText()
        for (source in listOf(DeveloperApiSource(), DeveloperApiSource("12.34.0056"))) {
            val checkout = source.checkout(template)
            assertTrue(checkout.contains("--branch ${source.tag} "))
            assertFalse(checkout.contains("@MONETSU_TAG@"))
            assertTrue(source.guide.contains("/blob/${source.tag}/README.en.md#"))
            assertTrue(source.security.endsWith("/blob/${source.tag}/docs/security-recommendations.md"))
        }
        assertEquals("v${BuildConfig.VERSION_NAME}", DeveloperApiSource().tag)
    }

    @Test fun everyLanguageUsesTheSharedTag() {
        val files = main.resolve("res").walkTopDown().filter { it.name == "monetsu_developer_api_strings.xml" }.toList()
        assertTrue(files.size >= 12)
        val xml = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val source = DeveloperApiSource()
        for (file in files) {
            val nodes = xml.parse(file).getElementsByTagName("string")
            val format = (0 until nodes.length).map { nodes.item(it) }.single {
                it.attributes.getNamedItem("name").nodeValue == "ms_developer_api_source"
            }.textContent
            assertFalse(file.path, Regex("v[0-9]+[.][0-9]+[.][0-9]+").containsMatchIn(format))
            assertTrue(file.path, format.format(Locale.ROOT, source.tag).contains(source.tag))
        }
    }
}
