package com.example.domain

import com.example.core.util.AppDate

data class ParsedCnr(
    val normalized: String,
    val stateCode: String,
    val establishmentCode: String,
    val courtCode: String,
    val serialNumber: String,
    val year: Int,
)

sealed class CnrValidationResult {
    data class Valid(val parsed: ParsedCnr) : CnrValidationResult()
    data class Invalid(val reason: String) : CnrValidationResult()
}

object CnrValidator {
    private val CNR_REGEX = Regex("^[A-Z]{2}[A-Z]{2}[0-9]{2}[0-9]{6}[0-9]{4}$")

    fun normalize(raw: String): String =
        raw.uppercase().replace(Regex("[^A-Z0-9]"), "")

    fun validate(raw: String, maxYear: Int = AppDate.currentYear() + 1): CnrValidationResult {
        val cnr = normalize(raw)
        if (cnr.length != 16) {
            return CnrValidationResult.Invalid(
                "CNR must be 16 characters (currently ${cnr.length}). Example: WBCC010045122024"
            )
        }
        if (!CNR_REGEX.matches(cnr)) {
            return CnrValidationResult.Invalid(
                "Expected 2-letter state + 2-letter establishment + 2-digit court + 6-digit serial + 4-digit year."
            )
        }
        val stateCode = cnr.substring(0, 2)
        val establishmentCode = cnr.substring(2, 4)
        val courtCode = cnr.substring(4, 6)
        val serial = cnr.substring(6, 12)
        val year = cnr.substring(12, 16).toIntOrNull()
            ?: return CnrValidationResult.Invalid("Invalid 4-digit year in CNR.")

        if (year < 1950 || year > maxYear) {
            return CnrValidationResult.Invalid("Case year $year must be between 1950 and $maxYear.")
        }

        return CnrValidationResult.Valid(
            ParsedCnr(
                normalized = cnr,
                stateCode = stateCode,
                establishmentCode = establishmentCode,
                courtCode = courtCode,
                serialNumber = serial,
                year = year,
            )
        )
    }
}
