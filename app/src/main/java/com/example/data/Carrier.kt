package com.example.data

enum class Carrier(
    val displayName: String,
    val ussdCode: String,
    val badgeCode: String
) {
    MTN(displayName = "MTN", ussdCode = "*312#", badgeCode = "MTN"),
    AIRTEL(displayName = "Airtel", ussdCode = "*312#", badgeCode = "AIR"),
    GLO(displayName = "Glo", ussdCode = "*312#", badgeCode = "GLO"),
    NINE_MOBILE(displayName = "9mobile", ussdCode = "*312#", badgeCode = "9MB");

    companion object {
        fun fromName(value: String): Carrier {
            return entries.firstOrNull {
                it.displayName.equals(value, ignoreCase = true) ||
                    it.name.equals(value, ignoreCase = true)
            } ?: MTN
        }

        fun detectFromPhone(rawPhone: String): Carrier? {
            val digits = rawPhone.filter { it.isDigit() }
            val normalized = when {
                digits.startsWith("234") && digits.length >= 13 -> "0" + digits.drop(3)
                digits.startsWith("0") -> digits
                else -> return null
            }
            if (normalized.length < 4) return null
            val prefix4 = normalized.take(4)
            val prefix5 = normalized.take(5)

            val mtnPrefixes = setOf(
                "0803", "0806", "0703", "0706", "0810", "0813", "0814",
                "0816", "0903", "0906", "0913", "0916", "0704"
            )
            val airtelPrefixes = setOf(
                "0802", "0808", "0701", "0708", "0812", "0901", "0902",
                "0904", "0907", "0912"
            )
            val gloPrefixes = setOf(
                "0805", "0807", "0705", "0811", "0815", "0905", "0915"
            )
            val nineMobilePrefixes = setOf(
                "0809", "0817", "0818", "0908", "0909"
            )

            return when {
                prefix5 == "07025" || prefix5 == "07026" -> MTN
                prefix4 in mtnPrefixes -> MTN
                prefix4 in airtelPrefixes -> AIRTEL
                prefix4 in gloPrefixes -> GLO
                prefix4 in nineMobilePrefixes -> NINE_MOBILE
                else -> null
            }
        }
    }
}
