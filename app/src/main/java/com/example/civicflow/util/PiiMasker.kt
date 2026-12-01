
package com.example.civicflow.util

// Utility object to hide sensitive personal information (PII)
// such as phone numbers, email addresses and Aadhaar numbers.
object PiiMasker {

    // Finds Indian mobile numbers starting with 6, 7, 8 or 9.
    // Also supports the optional +91 country code.
    private val phoneRegex = Regex("""(?:\+91[\s-]?)?[6-9]\d{9}""")

    // Finds email addresses in the input text.
    private val emailRegex = Regex("""[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+""")

    // Finds 12-digit Aadhaar numbers, with optional spaces.
    private val aadhaarRegex = Regex("""\b\d{4}\s?\d{4}\s?\d{4}\b""")

    // Takes text as input and returns it with sensitive details hidden.
    fun mask(input: String): String {

        // Initially, keep the original text.
        var masked = input

        // Find phone numbers and hide their middle digits.
        // Example: 9876543210 -> 98XXXXXX10
        masked = phoneRegex.replace(masked) { matchResult ->

            // Removes spaces and country code, keeping only digits.
            val number = matchResult.value.filter { it.isDigit() }

            if (number.length >= 10) {
                // Keep the first 2 and last 2 digits visible.
                val start = number.take(2)
                val end = number.takeLast(2)

                "${start}XXXXXX${end}"
            } else {
                // If the number is invalid, leave it unchanged.
                matchResult.value
            }
        }

        // Find email addresses and hide most of the username.
        // Example: test@example.com -> t***@example.com
        masked = emailRegex.replace(masked) { matchResult ->

            val email = matchResult.value

            // Split the email into username and domain.
            val parts = email.split("@")

            if (parts.size == 2 && parts[0].isNotEmpty()) {

                // Keep the first character visible and hide the rest.
                "${parts[0].first()}***@${parts[1]}"

            } else {
                // If the email format is invalid, leave it unchanged.
                email
            }
        }

        // Find Aadhaar numbers and hide the first 8 digits.
        // Example: 1234 5678 9012 -> XXXX-XXXX-9012
        masked = aadhaarRegex.replace(masked) { matchResult ->

            // Remove spaces to get all 12 digits together.
            val digits = matchResult.value.filter { it.isDigit() }

            // Keep only the last 4 digits visible.
            "XXXX-XXXX-${digits.takeLast(4)}"
        }

        // Return the final text after masking all sensitive information.
        return masked
    }
}
