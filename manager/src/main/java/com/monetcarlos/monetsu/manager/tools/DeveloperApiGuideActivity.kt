package com.monetcarlos.monetsu.manager.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R

/** The guide, copied checkout and both documents must refer to the same release. */
internal class DeveloperApiSource(versionName: String = BuildConfig.VERSION_NAME) {
    val tag = "v$versionName"
    private val root = "https://github.com/monetcarlos2026/MonetSU/blob/$tag"
    val guide = "$root/README.en.md#developer-guide-monetsu-authorization"
    val security = "$root/docs/security-recommendations.md"

    fun checkout(template: String) = template.replace("@MONETSU_TAG@", tag)
}

/**
 * Read-only integration tutorial. All code is shown as text or copied on request;
 * this page never contacts the service, requests app authorization, or executes samples.
 */
class DeveloperApiGuideActivity : SubpageActivity() {
    private val source = DeveloperApiSource()

    private enum class Sample(val filename: String, val label: String) {
        CHECKOUT("checkout.sh.txt", "git clone"),
        SETTINGS("settings.gradle.txt", "settings.gradle"),
        ROOT("root-build.gradle.txt", "build.gradle"),
        APP("app-build.gradle.txt", "app/build.gradle"),
        MANIFEST("AndroidManifest.xml.txt", "AndroidManifest.xml"),
        JAVA("MonetSUAuthorizationActivity.java.txt", "MonetSUAuthorizationActivity.java")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            Page(stringResource(R.string.ms_developer_api_title), ::returnToParent) {
                OptionNote(stringResource(R.string.ms_developer_api_overview))
                GuideSection(R.string.ms_developer_api_source_title,
                    stringResource(R.string.ms_developer_api_source, source.tag)) {
                    Sample.entries.take(4).forEach { CodeSample(it) }
                }
                GuideSection(R.string.ms_developer_api_provider_title, stringResource(R.string.ms_developer_api_provider)) {
                    CodeSample(Sample.MANIFEST)
                }
                GuideSection(R.string.ms_developer_api_permission_title, stringResource(R.string.ms_developer_api_permission)) {
                    CodeSample(Sample.JAVA)
                }
                GuideSection(R.string.ms_developer_api_identity_title, stringResource(R.string.ms_developer_api_identity))
                GuideSection(R.string.ms_developer_api_revoke_title, stringResource(R.string.ms_developer_api_revoke))
                GuideSection(R.string.ms_developer_api_compat_title, stringResource(R.string.ms_developer_api_compat))
                Block {
                    Line(stringResource(R.string.ms_developer_api_docs)) {
                        openWebLink(Uri.parse(source.guide), "MonetSU")
                    }
                    Rule()
                    Line(stringResource(R.string.ms_security)) {
                        openWebLink(Uri.parse(source.security), "MonetSU")
                    }
                }
            }
        }
    }

    @Composable
    private fun GuideSection(@StringRes title: Int, description: String,
                             content: @Composable ColumnScope.() -> Unit = {}) {
        Block {
            Column(Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Label(stringResource(title), 19, weight = FontWeight.SemiBold)
                Description(description)
                content()
            }
        }
    }

    @Composable
    private fun CodeSample(sample: Sample) {
        var expanded by remember(sample) { mutableStateOf(false) }
        val code = remember(sample) {
            runCatching {
                val text = assets.open("developer-api/${sample.filename}").bufferedReader().use { it.readText() }
                if (sample == Sample.CHECKOUT) source.checkout(text) else text
            }.getOrNull()
        }
        Label(sample.label, 15, weight = FontWeight.Medium)
        if (code == null) {
            Description(stringResource(R.string.ms_developer_api_sample_unavailable))
            return
        }
        Action(stringResource(if (expanded) R.string.ms_hide_details else R.string.ms_details), Modifier.fillMaxWidth()) {
            expanded = !expanded
        }
        if (expanded) {
            // Keep source code in logical left-to-right order in RTL languages.
            // Lines wrap rather than requiring horizontal scrolling.
            InputFrame {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    SelectionContainer {
                        BasicText(code, Modifier.fillMaxWidth().padding(12.dp),
                            style = TextStyle(color = ink(), fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp, lineHeight = 18.sp, textDirection = TextDirection.Ltr))
                    }
                }
            }
        }
        Action(stringResource(R.string.ms_tools_copy_code), Modifier.fillMaxWidth()) {
            val copied = runCatching {
                val clipboard = getSystemService(ClipboardManager::class.java) ?: return@runCatching false
                clipboard.setPrimaryClip(ClipData.newPlainText(sample.label, code))
                true
            }.getOrDefault(false)
            Toast.makeText(this@DeveloperApiGuideActivity,
                if (copied) R.string.ms_developer_api_copied else R.string.ms_developer_api_sample_unavailable,
                Toast.LENGTH_SHORT).show()
        }
    }
}
