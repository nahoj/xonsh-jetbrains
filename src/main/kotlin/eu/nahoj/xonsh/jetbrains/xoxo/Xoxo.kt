package eu.nahoj.xonsh.jetbrains.xoxo

import com.intellij.ide.highlighter.custom.SyntaxTable
import com.intellij.lang.Commenter
import com.intellij.openapi.fileTypes.impl.AbstractFileType
import eu.nahoj.xonsh.jetbrains.HashLineCommenter
import eu.nahoj.xonsh.jetbrains.lsp.CommandLspServerFactory
import eu.nahoj.xonsh.jetbrains.lsp.StaticInitializationOptions
import eu.nahoj.xonsh.jetbrains.lsp.findExecutable

/// The xoxo file type, as a "custom" file type (Settings → Editor → File Types): comments, strings,
/// numbers, brace matching and Comment with Line Comment. Colors come from xoxo-lsp's semantic tokens.
class XoxoFileType : AbstractFileType(SyntaxTable().apply {
    lineComment = "#"
    startComment = "\"\"\""
    endComment = "\"\"\""
    hexPrefix = "0x"
    numPostfixChars = ""
    isHasBraces = true
    isHasBrackets = true
    isHasParens = true
    isHasStringEscapes = true
}) {
    override fun getName(): String = NAME
    @Suppress("DialogTitleCapitalization")
    override fun getDescription(): String = "xoxo shell script"

    override fun getDefaultExtension(): String = "xo"
    override fun getCommenter(): Commenter = HashLineCommenter

    companion object {
        const val NAME = "xoxo"
    }
}

class XoxoLspServerFactory : CommandLspServerFactory(
    serverId = "xoxo",
    serverName = "xoxo Language Server",
    defaultCommandName = "xoxo-lsp",
    defaultOptions = StaticInitializationOptions(
        """
{
  // Note: this JSON is not updated on plugin upgrade. To reset it to the
  // latest default, set it to {} and restart the server.
  //
  // This JSON can use IDE macros such as ${'$'}PROJECT_DIR${'$'}.

  // Custom command for xoxo-lsp.
  // This option is interpreted by the plugin and ignored by xoxo-lsp itself.
  //"serverCommand": ["/path/to/xoxo-lsp"],

  // Complete arguments of commands with carapace, if installed.
  //"carapace": true,

  // Python completion after calls, subscripts and literals, hover, go to definition,
  // references, rename and signature help.
  //"jedi": true,

  "_catchTrailingComma": ""
}
        """.trimIndent()
    ),
    defaultCommand = { listOf(findExecutable("xoxo-lsp") ?: "xoxo-lsp") },
    requiredExecutable = "xoxo-lsp",
    installHint = "It comes with xoxo (github.com/nahoj/xoxo).",
)
