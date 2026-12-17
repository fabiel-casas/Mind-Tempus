package virtus.synergy.journal.extensions

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import virtus.synergy.core.logError
import virtus.synergy.journal.screens.journal.details.Paragraph
import virtus.synergy.journal.screens.journal.details.newTextFieldValue

internal object NoteParagraphCodec {

    private val gson = Gson()

    fun encode(paragraphs: List<Paragraph>): String = gson.toJson(paragraphs)

    fun decode(rawNote: String): List<Paragraph> {
        if (rawNote.isEmpty()) {
            return listOf(
                Paragraph(
                    data = "",
                    isTitle = true,
                    textFieldValue = TextFieldValue(""),
                )
            )
        }
        return try {
            val type = object : TypeToken<List<Paragraph>>() {}.type
            val paragraphs: List<Paragraph> = gson.fromJson(rawNote, type)
            paragraphs.map { paragraph ->
                paragraph.copy(
                    textFieldValue = paragraph.newTextFieldValue(paragraph.textFieldValue.selection)
                )
            }
        } catch (error: JsonSyntaxException) {
            error.logError("Error parsing journal note")
            listOf(
                Paragraph(
                    data = rawNote,
                    textFieldValue = TextFieldValue(rawNote, TextRange(rawNote.length)),
                )
            )
        }
    }
}
