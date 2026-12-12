package com.example.candysales.view.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

fun formatCnpj(cnpj: String): String {
    var masked = ""
    for (i in cnpj.indices) {
        if (i == 2 || i == 5) {
            masked += "."
        }
        if (i == 8) {
            masked += "/"
        }
        if (i == 12) {
            masked += "-"
        }
        masked += cnpj[i]
    }

    return masked
}

class CnpjVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val masked = formatCnpj(digits)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return masked.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                return digits.length
            }
        }

        return TransformedText(AnnotatedString(masked), offsetMapping)
    }
}
