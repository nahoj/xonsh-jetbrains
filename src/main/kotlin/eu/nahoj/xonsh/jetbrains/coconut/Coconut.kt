package eu.nahoj.xonsh.jetbrains.coconut

import com.intellij.ide.highlighter.custom.SyntaxTable
import com.intellij.lang.Commenter
import com.intellij.openapi.fileTypes.impl.AbstractFileType
import eu.nahoj.xonsh.jetbrains.HashLineCommenter
import eu.nahoj.xonsh.jetbrains.lsp.CommandLspServerFactory
import eu.nahoj.xonsh.jetbrains.lsp.StaticInitializationOptions
import eu.nahoj.xonsh.jetbrains.lsp.findExecutable

// Keyword lists from coconut/constants.py (keyword_vars, reserved_vars, const_vars,
// python_builtins, coconut_specific_builtins, coconut_exceptions).
private val KEYWORDS = listOf(
    "and", "as", "assert", "async", "await", "break", "class", "continue", "def", "del",
    "elif", "else", "except", "finally", "for", "from", "global", "if", "import", "in", "is",
    "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield",
    // Coconut
    "data", "match", "case", "cases", "where", "final", "addpattern", "then", "operator",
    "copyclosure", "lazy", "λ",
)
private val CONSTANTS = listOf("True", "False", "None", "Ellipsis", "NotImplemented")
private val PYTHON_BUILTINS = listOf(
    "abs", "aiter", "all", "anext", "any", "ascii", "bin", "bool", "breakpoint", "bytearray",
    "bytes", "callable", "chr", "classmethod", "compile", "complex", "delattr", "dict", "dir",
    "divmod", "enumerate", "eval", "exec", "filter", "float", "format", "frozenset", "getattr",
    "globals", "hasattr", "hash", "help", "hex", "id", "input", "int", "isinstance", "issubclass",
    "iter", "len", "list", "locals", "map", "max", "memoryview", "min", "next", "object", "oct",
    "open", "ord", "pow", "print", "property", "range", "repr", "reversed", "round", "set",
    "setattr", "slice", "sorted", "staticmethod", "str", "sum", "super", "tuple", "type", "vars",
    "zip", "__import__", "__name__", "__file__",
)
private val COCONUT_BUILTINS = listOf(
    "TYPE_CHECKING", "Expected", "reduce", "takewhile", "dropwhile", "tee", "count", "makedata",
    "consume", "process_map", "thread_map", "recursive_generator", "fmap", "starmap",
    "reiterable", "scan", "groupsof", "memoize", "zip_longest", "override", "flatten", "ident",
    "call", "safe_call", "flip", "const", "lift", "lift_apart", "all_equal", "collectby",
    "mapreduce", "multi_enumerate", "cartesian_product", "multiset", "cycle", "iterate", "unfold",
    "windowsof", "and_then", "and_then_await", "async_map", "reveal_type", "reveal_locals",
    "MatchError", "CoconutWarning",
)

/// The Coconut file type, as a "custom" file type (Settings → Editor → File Types): keywords,
/// comments, strings, numbers, brace matching and Comment with Line Comment.
class CoconutFileType : AbstractFileType(SyntaxTable().apply {
    lineComment = "#"
    startComment = "\"\"\""
    endComment = "\"\"\""
    hexPrefix = "0x"
    numPostfixChars = "jJ"
    isHasBraces = true
    isHasBrackets = true
    isHasParens = true
    isHasStringEscapes = true
    KEYWORDS.forEach(::addKeyword1)
    CONSTANTS.forEach(::addKeyword2)
    PYTHON_BUILTINS.forEach(::addKeyword3)
    COCONUT_BUILTINS.forEach(::addKeyword4)
}) {
    override fun getName(): String = NAME
    override fun getDescription(): String = "Coconut"
    override fun getDefaultExtension(): String = "coco"
    override fun getCommenter(): Commenter = HashLineCommenter

    companion object {
        const val NAME = "Coconut"
    }
}

private const val COCONUT_SPEC = "coconut[lsp]"

class CoconutLspServerFactory : CommandLspServerFactory(
    serverId = "coconut",
    serverName = "Coconut Language Server",
    defaultCommandName = "coconut --lsp",
    defaultOptions = StaticInitializationOptions(
        """
{
  // Note: this JSON is not updated on plugin upgrade. To reset it to the
  // latest default, set it to {} and restart the server.
  //
  // This JSON can use IDE macros such as ${'$'}PROJECT_DIR${'$'}.
  // See https://coconut.readthedocs.io/en/master/DOCS.html#language-server

  // Custom command for the Coconut language server.
  // This option is interpreted by the plugin and ignored by the server itself.
  //"serverCommand": ["/path/to/coconut", "--lsp"],

  // Python version to target.
  //"target": "sys",

  // --strict and --pure checks.
  //"strict": false,
  //"pure": false,

  // pyflakes linting.
  //"lint": true,

  // Type checking on open and save: true, false, or "auto" (pyright only: if installed).
  //"pyright": false,
  //"mypy": false,

  // In seconds.
  //"compileTimeout": 60,

  "_catchTrailingComma": ""
}
        """.trimIndent()
    ),
    defaultCommand = {
        findExecutable("coconut")
            ?.let { listOf(it, "--lsp") }
            ?: findExecutable("uvx")
                ?.let { listOf(it, "--from", COCONUT_SPEC, "coconut", "--lsp") }
            ?: findExecutable("pipx")
                ?.let { listOf(it, "run", "--spec", COCONUT_SPEC, "coconut", "--lsp") }
            ?: listOf("coconut", "--lsp")
    },
)
