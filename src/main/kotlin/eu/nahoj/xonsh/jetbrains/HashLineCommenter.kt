package eu.nahoj.xonsh.jetbrains

import com.intellij.lang.Commenter

/// For our `AbstractFileType`s. The platform derives a commenter from the `SyntaxTable` only for file types
/// loaded from the user's config, not for those declared with `<fileType>`: without this, theirs is null
/// and Comment with Line Comment does nothing.
object HashLineCommenter : Commenter {
    override fun getLineCommentPrefix(): String = "#"
    override fun getBlockCommentPrefix(): String? = null
    override fun getBlockCommentSuffix(): String? = null
    override fun getCommentedBlockCommentPrefix(): String? = null
    override fun getCommentedBlockCommentSuffix(): String? = null
}
