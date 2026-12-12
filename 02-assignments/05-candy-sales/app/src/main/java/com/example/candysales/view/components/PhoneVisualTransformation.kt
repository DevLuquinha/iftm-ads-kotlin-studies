package com.example.candysales.view.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

fun formatPhone(phone: String): String {
    var masked = ""
    for (i in phone.indices) {
        if (i == 0) {
            masked += "("
        }
        if (i == 2) {
            masked += ") "
        }
        if (phone.length <= 10 && i == 6) {
            masked += "-"
        }
        if (phone.length == 11 && i == 7) {
            masked += "-"
        }
        masked += phone[i]
    }

    return masked
}

class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val masked = formatPhone(digits)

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
