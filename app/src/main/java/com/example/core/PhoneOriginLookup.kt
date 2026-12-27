package com.example.core

/**
 * Strictly on-device caller origin lookup for unknown numbers.
 * Uses real ITU-T country calling codes, emoji flags, and well-known regional
 * area-code / telecom-circle prefixes (zero network calls, zero fake names).
 */
data class PhoneOriginInfo(
    val flagEmoji: String,
    val countryName: String,
    val stateOrRegion: String?,
    val senderKind: String,
    val callingCode: String?,
    val entityName: String? = null,
    val entityCategory: String? = null
) {
    val summaryLine: String
        get() = buildString {
            if (!entityName.isNullOrBlank()) {
                append(entityName)
                if (!entityCategory.isNullOrBlank()) {
                    append(" • ")
                    append(entityCategory)
                }
                return@buildString
            }
            if (flagEmoji.isNotBlank()) {
                append(flagEmoji)
                append(' ')
            }
            append(countryName)
            if (!stateOrRegion.isNullOrBlank()) {
                append(" • ")
                append(stateOrRegion)
            }
        }
}

object PhoneOriginLookup {

    private val dltHeaderRegex = Regex("^[A-Za-z]{2}[-_][A-Za-z0-9]{3,12}$")
    private val hasAlphaRegex = Regex("[A-Za-z]")
    private val nonDigitRegex = Regex("[^0-9]")

    private data class CountryPrefix(
        val code: String,
        val flag: String,
        val name: String
    )

    // Ordered longest-first so 3-digit codes match before 2-digit or 1-digit codes.
    private val countryPrefixes = listOf(
        CountryPrefix("971", "🇦🇪", "United Arab Emirates"),
        CountryPrefix("966", "🇸🇦", "Saudi Arabia"),
        CountryPrefix("974", "🇶🇦", "Qatar"),
        CountryPrefix("965", "🇰🇼", "Kuwait"),
        CountryPrefix("968", "🇴🇲", "Oman"),
        CountryPrefix("973", "🇧🇭", "Bahrain"),
        CountryPrefix("977", "🇳🇵", "Nepal"),
        CountryPrefix("880", "🇧🇩", "Bangladesh"),
        CountryPrefix("234", "🇳🇬", "Nigeria"),
        CountryPrefix("254", "🇰🇪", "Kenya"),
        CountryPrefix("351", "🇵🇹", "Portugal"),
        CountryPrefix("353", "🇮🇪", "Ireland"),
        CountryPrefix("358", "🇫🇮", "Finland"),
        CountryPrefix("380", "🇺🇦", "Ukraine"),
        CountryPrefix("420", "🇨🇿", "Czechia"),
        CountryPrefix("852", "🇭🇰", "Hong Kong"),
        CountryPrefix("886", "🇹🇼", "Taiwan"),
        CountryPrefix("91", "🇮🇳", "India"),
        CountryPrefix("92", "🇵🇰", "Pakistan"),
        CountryPrefix("94", "🇱🇰", "Sri Lanka"),
        CountryPrefix("90", "🇹🇷", "Turkey"),
        CountryPrefix("86", "🇨🇳", "China"),
        CountryPrefix("82", "🇰🇷", "South Korea"),
        CountryPrefix("81", "🇯🇵", "Japan"),
        CountryPrefix("84", "🇻🇳", "Vietnam"),
        CountryPrefix("66", "🇹🇭", "Thailand"),
        CountryPrefix("65", "🇸🇬", "Singapore"),
        CountryPrefix("64", "🇳🇿", "New Zealand"),
        CountryPrefix("63", "🇵🇭", "Philippines"),
        CountryPrefix("62", "🇮🇩", "Indonesia"),
        CountryPrefix("61", "🇦🇺", "Australia"),
        CountryPrefix("60", "🇲🇾", "Malaysia"),
        CountryPrefix("55", "🇧🇷", "Brazil"),
        CountryPrefix("54", "🇦🇷", "Argentina"),
        CountryPrefix("52", "🇲🇽", "Mexico"),
        CountryPrefix("49", "🇩🇪", "Germany"),
        CountryPrefix("48", "🇵🇱", "Poland"),
        CountryPrefix("47", "🇳🇴", "Norway"),
        CountryPrefix("46", "🇸🇪", "Sweden"),
        CountryPrefix("45", "🇩🇰", "Denmark"),
        CountryPrefix("44", "🇬🇧", "United Kingdom"),
        CountryPrefix("43", "🇦🇹", "Austria"),
        CountryPrefix("41", "🇨🇭", "Switzerland"),
        CountryPrefix("39", "🇮🇹", "Italy"),
        CountryPrefix("34", "🇪🇸", "Spain"),
        CountryPrefix("33", "🇫🇷", "France"),
        CountryPrefix("32", "🇧🇪", "Belgium"),
        CountryPrefix("31", "🇳🇱", "Netherlands"),
        CountryPrefix("27", "🇿🇦", "South Africa"),
        CountryPrefix("20", "🇪🇬", "Egypt"),
        CountryPrefix("7", "🇷🇺", "Russia / Kazakhstan"),
        CountryPrefix("1", "🇺🇸", "United States / Canada")
    )

    // India major STD / landline city-state prefixes (after +91 or leading 0).
    private val indiaStdRegions = listOf(
        "11" to "Delhi NCR",
        "22" to "Mumbai, Maharashtra",
        "33" to "Kolkata, West Bengal",
        "44" to "Chennai, Tamil Nadu",
        "40" to "Hyderabad, Telangana",
        "80" to "Bengaluru, Karnataka",
        "20" to "Pune, Maharashtra",
        "79" to "Ahmedabad, Gujarat",
        "141" to "Jaipur, Rajasthan",
        "522" to "Lucknow, Uttar Pradesh",
        "172" to "Chandigarh",
        "484" to "Kochi, Kerala",
        "674" to "Bhubaneswar, Odisha",
        "612" to "Patna, Bihar",
        "755" to "Bhopal, Madhya Pradesh",
        "731" to "Indore, Madhya Pradesh",
        "261" to "Surat, Gujarat",
        "265" to "Vadodara, Gujarat",
        "712" to "Nagpur, Maharashtra",
        "120" to "Noida, Uttar Pradesh",
        "124" to "Gurugram, Haryana",
        "422" to "Coimbatore, Tamil Nadu",
        "821" to "Mysuru, Karnataka",
        "361" to "Guwahati, Assam",
        "194" to "Srinagar, Jammu & Kashmir"
    )

    // India DLT SMS Header carrier/circle suffixes (1st/2nd letter before hyphen).
    private val dltCircleCodes = mapOf(
        'D' to "Delhi NCR",
        'M' to "Mumbai",
        'K' to "Kolkata",
        'T' to "Tamil Nadu",
        'A' to "Andhra / Telangana",
        'B' to "Maharashtra & Goa",
        'G' to "Gujarat",
        'H' to "Haryana",
        'J' to "Jammu & Kashmir",
        'L' to "Kerala",
        'N' to "North East",
        'O' to "Odisha",
        'P' to "Punjab",
        'R' to "Rajasthan",
        'U' to "Uttar Pradesh (East)",
        'W' to "West Bengal",
        'X' to "Karnataka",
        'Y' to "Uttar Pradesh (West)",
        'Z' to "Madhya Pradesh"
    )

    // Known US/Canada NANP area codes -> State/Province.
    private val nanpAreaCodes = mapOf(
        "212" to "New York, NY", "315" to "New York, NY", "646" to "New York, NY", "718" to "New York, NY", "917" to "New York, NY",
        "213" to "Los Angeles, CA", "310" to "Los Angeles, CA", "323" to "Los Angeles, CA", "415" to "San Francisco, CA",
        "408" to "San Jose, CA", "510" to "Oakland, CA", "619" to "San Diego, CA", "650" to "Silicon Valley, CA",
        "312" to "Chicago, IL", "773" to "Chicago, IL", "630" to "Illinois",
        "214" to "Dallas, TX", "469" to "Dallas, TX", "512" to "Austin, TX", "713" to "Houston, TX", "281" to "Houston, TX",
        "305" to "Miami, FL", "407" to "Orlando, FL", "786" to "Miami, FL", "813" to "Tampa, FL",
        "404" to "Atlanta, GA", "678" to "Atlanta, GA",
        "206" to "Seattle, WA", "425" to "Bellevue, WA",
        "617" to "Boston, MA", "202" to "Washington, DC", "215" to "Philadelphia, PA",
        "303" to "Denver, CO", "602" to "Phoenix, AZ", "702" to "Las Vegas, NV",
        "416" to "Toronto, Canada", "647" to "Toronto, Canada", "604" to "Vancouver, Canada", "514" to "Montreal, Canada"
    )

    private val ukAreaCodes = listOf(
        "20" to "London",
        "121" to "Birmingham",
        "161" to "Manchester",
        "131" to "Edinburgh",
        "141" to "Glasgow",
        "151" to "Liverpool",
        "113" to "Leeds",
        "117" to "Bristol"
    )

    // Real verified sender-header tokens -> (Official Name, Entity Category)
    private val knownBusinessDirectory = listOf(
        // Food Delivery & Dining
        "ZOMATO" to ("Zomato" to "Food Delivery"),
        "SWIGGY" to ("Swiggy" to "Food Delivery"),
        "DOMINO" to ("Domino's Pizza" to "Food Delivery"),
        "PIZAHU" to ("Pizza Hut" to "Food Delivery"),
        "PZZHUT" to ("Pizza Hut" to "Food Delivery"),
        "KFCIND" to ("KFC India" to "Food Delivery"),
        "MCDIND" to ("McDonald's" to "Food Delivery"),
        "BRGKIN" to ("Burger King" to "Food Delivery"),
        "STRBCK" to ("Starbucks" to "Food Delivery"),
        "EATSUR" to ("EatSure" to "Food Delivery"),
        "MAGICP" to ("Magicpin" to "Food Delivery"),
        // Grocery & Shops / E-Commerce
        "BLINKT" to ("Blinkit" to "Grocery / Delivery"),
        "BLNKIT" to ("Blinkit" to "Grocery / Delivery"),
        "ZEPTO" to ("Zepto" to "Grocery / Delivery"),
        "BIGBSK" to ("BigBasket" to "Grocery / Delivery"),
        "BBBSKT" to ("BigBasket" to "Grocery / Delivery"),
        "INSTAM" to ("Swiggy Instamart" to "Grocery / Delivery"),
        "AMZN" to ("Amazon" to "Shop / E-Commerce"),
        "AMAZON" to ("Amazon" to "Shop / E-Commerce"),
        "FLPKRT" to ("Flipkart" to "Shop / E-Commerce"),
        "FLIPKT" to ("Flipkart" to "Shop / E-Commerce"),
        "MYNTRA" to ("Myntra" to "Shop / Fashion"),
        "MEESHO" to ("Meesho" to "Shop / E-Commerce"),
        "NYKAA" to ("Nykaa" to "Shop / Beauty"),
        "AJIO" to ("AJIO" to "Shop / Fashion"),
        "TATACL" to ("Tata CLiQ" to "Shop / E-Commerce"),
        "JIOMRT" to ("JioMart" to "Shop / Grocery"),
        "SNAPDL" to ("Snapdeal" to "Shop / E-Commerce"),
        "LENSKT" to ("Lenskart" to "Shop / Eyewear"),
        "DECATH" to ("Decathlon" to "Shop / Sports"),
        "CROMAR" to ("Croma" to "Shop / Electronics"),
        "RELNCE" to ("Reliance Retail" to "Shop / Retail"),
        "DMART" to ("DMart" to "Shop / Grocery"),
        "SHOPIF" to ("Shopify Store" to "Shop / E-Commerce"),
        // Banks, Finance & Payments
        "HDFCBK" to ("HDFC Bank" to "Bank / Finance"),
        "HDFCCC" to ("HDFC Card" to "Bank / Finance"),
        "SBIBNK" to ("State Bank of India" to "Bank / Finance"),
        "SBIINB" to ("State Bank of India" to "Bank / Finance"),
        "SBIUPI" to ("SBI UPI" to "Bank / Finance"),
        "ICICIB" to ("ICICI Bank" to "Bank / Finance"),
        "AXISBK" to ("Axis Bank" to "Bank / Finance"),
        "KOTAKB" to ("Kotak Mahindra Bank" to "Bank / Finance"),
        "PNBSMS" to ("Punjab National Bank" to "Bank / Finance"),
        "BOBTXN" to ("Bank of Baroda" to "Bank / Finance"),
        "CANBNK" to ("Canara Bank" to "Bank / Finance"),
        "INDUSB" to ("IndusInd Bank" to "Bank / Finance"),
        "YESBNK" to ("Yes Bank" to "Bank / Finance"),
        "IDFCFB" to ("IDFC FIRST Bank" to "Bank / Finance"),
        "PAYTM" to ("Paytm" to "Payments / Wallet"),
        "PHONPE" to ("PhonePe" to "Payments / Wallet"),
        "PHONEP" to ("PhonePe" to "Payments / Wallet"),
        "GPAY" to ("Google Pay" to "Payments / Wallet"),
        "RZRPAY" to ("Razorpay" to "Payments / Gateway"),
        "CREDCL" to ("CRED" to "Finance / Payments"),
        "BAJAJF" to ("Bajaj Finserv" to "Finance / Lending"),
        "CHASES" to ("Chase Bank" to "Bank / Finance"),
        "CITIBK" to ("Citibank" to "Bank / Finance"),
        "AMEX" to ("American Express" to "Bank / Finance"),
        // Telecom Operators
        "JIOINF" to ("Jio" to "Telecom Operator"),
        "JIONET" to ("Jio" to "Telecom Operator"),
        "JIOPAY" to ("Jio" to "Telecom Operator"),
        "AIRTEL" to ("Airtel" to "Telecom Operator"),
        "AIRTL" to ("Airtel" to "Telecom Operator"),
        "VIIND" to ("Vi (Vodafone Idea)" to "Telecom Operator"),
        "VODAFN" to ("Vi (Vodafone Idea)" to "Telecom Operator"),
        "BSNL" to ("BSNL" to "Telecom Operator"),
        // Logistics & Couriers
        "BLUDRT" to ("Blue Dart" to "Courier / Logistics"),
        "DLHIVR" to ("Delhivery" to "Courier / Logistics"),
        "EKART" to ("Ekart Logistics" to "Courier / Logistics"),
        "FEDEX" to ("FedEx" to "Courier / Logistics"),
        "DHL" to ("DHL Express" to "Courier / Logistics"),
        "XPRESS" to ("XpressBees" to "Courier / Logistics"),
        "SHPRKT" to ("Shiprocket" to "Courier / Logistics"),
        "INDPST" to ("India Post" to "Postal / Courier"),
        // Rides, Travel & Entertainment
        "UBER" to ("Uber" to "Ride / Travel"),
        "OLACAB" to ("Ola" to "Ride / Travel"),
        "RAPIDO" to ("Rapido" to "Ride / Travel"),
        "IRCTC" to ("IRCTC" to "Travel / Railways"),
        "INDIGO" to ("IndiGo Airlines" to "Travel / Airline"),
        "AIRIND" to ("Air India" to "Travel / Airline"),
        "MMYT" to ("MakeMyTrip" to "Travel / Booking"),
        "GOIBIB" to ("Goibibo" to "Travel / Booking"),
        "BKMYSH" to ("BookMyShow" to "Entertainment"),
        "NETFLX" to ("Netflix" to "Streaming / Media"),
        // Tech & Platforms
        "GOOGLE" to ("Google" to "Technology Company"),
        "APPLE" to ("Apple" to "Technology Company"),
        "MSFT" to ("Microsoft" to "Technology Company"),
        "WHTSAP" to ("WhatsApp" to "Technology Company"),
        "META" to ("Meta" to "Technology Company"),
        "UIDAI" to ("UIDAI (Aadhaar)" to "Government Service"),
        "GOVTIN" to ("Government of India" to "Government Service"),
        "DIGILK" to ("DigiLocker" to "Government Service")
    )

    private fun resolveKnownEntity(rawHeader: String): Pair<String, String>? {
        val compact = rawHeader.uppercase()
            .substringAfter('-')
            .substringAfter('_')
            .filter { it.isLetterOrDigit() }
        if (compact.length < 3) return null
        return knownBusinessDirectory.firstOrNull { (token, _) ->
            compact.startsWith(token) || (token.length >= 5 && compact.contains(token))
        }?.second
    }

    fun lookup(rawAddress: String, isSavedContact: Boolean = false): PhoneOriginInfo {
        val trimmed = rawAddress.trim()
        if (trimmed.isEmpty()) {
            return PhoneOriginInfo("🌐", "Unknown", null, "Unknown sender", null, null, "Unknown")
        }

        // Alphanumeric / DLT Business headers
        if (dltHeaderRegex.matches(trimmed)) {
            val circleCode = trimmed[1].uppercaseChar()
            val circle = dltCircleCodes[circleCode]
            val entity = resolveKnownEntity(trimmed)
            return PhoneOriginInfo(
                flagEmoji = "🇮🇳",
                countryName = "India (DLT Business)",
                stateOrRegion = circle ?: "Verified Header Route",
                senderKind = entity?.second ?: "Company / Business Header",
                callingCode = null,
                entityName = entity?.first,
                entityCategory = entity?.second ?: "Company / Business"
            )
        }
        if (hasAlphaRegex.containsMatchIn(trimmed)) {
            val entity = resolveKnownEntity(trimmed)
            return PhoneOriginInfo(
                flagEmoji = "🏢",
                countryName = "Business Sender",
                stateOrRegion = "Alphanumeric ID",
                senderKind = entity?.second ?: "Company / Service Alert",
                callingCode = null,
                entityName = entity?.first,
                entityCategory = entity?.second ?: "Company / Service"
            )
        }

        val digits = nonDigitRegex.replace(trimmed, "")
        if (digits.isEmpty()) {
            return PhoneOriginInfo("🌐", "Unknown", null, "Unknown sender", null, null, "Unknown")
        }

        // Toll-free / telemarketing / shortcodes
        if (digits.length <= 6) {
            return PhoneOriginInfo(
                flagEmoji = "🏷️",
                countryName = "Shortcode",
                stateOrRegion = "Service / OTP Code",
                senderKind = "Automated Service",
                callingCode = null,
                entityName = null,
                entityCategory = "Automated / OTP"
            )
        }
        if (digits.startsWith("1800") || digits.startsWith("1860")) {
            return PhoneOriginInfo(
                flagEmoji = "🇮🇳",
                countryName = "India",
                stateOrRegion = "Toll-Free Business",
                senderKind = "Company / Support",
                callingCode = null,
                entityName = null,
                entityCategory = "Company / Support"
            )
        }
        if (digits.startsWith("140") || digits.startsWith("91140")) {
            return PhoneOriginInfo(
                flagEmoji = "🇮🇳",
                countryName = "India",
                stateOrRegion = "Telemarketing Series (140)",
                senderKind = "Promotional / Bulk Caller",
                callingCode = "+91",
                entityName = null,
                entityCategory = "Telemarketing / Business"
            )
        }

        // Explicit international prefix (+ or 00)
        val hasPlus = trimmed.startsWith("+")
        val intlDigits = when {
            hasPlus -> digits
            trimmed.startsWith("00") && digits.length > 4 -> digits.removePrefix("00")
            else -> null
        }

        if (intlDigits != null) {
            val match = countryPrefixes.firstOrNull { intlDigits.startsWith(it.code) }
            if (match != null) {
                val national = intlDigits.removePrefix(match.code)
                val region = resolveRegion(match.code, national)
                val kind = if (isSavedContact) "Saved Contact" else "Unknown Number"
                return PhoneOriginInfo(
                    flagEmoji = match.flag,
                    countryName = match.name,
                    stateOrRegion = region,
                    senderKind = kind,
                    callingCode = "+${match.code}",
                    entityName = null,
                    entityCategory = if (isSavedContact) "Saved Contact" else if (region?.contains("Toll-Free") == true) "Company / Support" else "Individual"
                )
            }
        }

        // Local 10-digit Indian mobile heuristic (6/7/8/9 prefix) when no '+' code
        val normalizedLocal = if (digits.length == 11 && digits.startsWith("0")) digits.drop(1) else digits
        if (normalizedLocal.length == 10 && normalizedLocal[0] in '6'..'9') {
            return PhoneOriginInfo(
                flagEmoji = "🇮🇳",
                countryName = "India",
                stateOrRegion = "Mobile (National)",
                senderKind = if (isSavedContact) "Saved Contact" else "Unknown Mobile",
                callingCode = "+91",
                entityName = null,
                entityCategory = if (isSavedContact) "Saved Contact" else "Individual"
            )
        }

        // 10-digit NANP fallback (e.g. 4155551234 without +1)
        if (normalizedLocal.length == 10 && nanpAreaCodes.containsKey(normalizedLocal.take(3))) {
            return PhoneOriginInfo(
                flagEmoji = "🇺🇸",
                countryName = "United States / Canada",
                stateOrRegion = nanpAreaCodes[normalizedLocal.take(3)],
                senderKind = if (isSavedContact) "Saved Contact" else "Unknown Number",
                callingCode = "+1",
                entityName = null,
                entityCategory = if (isSavedContact) "Saved Contact" else "Individual"
            )
        }

        return PhoneOriginInfo(
            flagEmoji = "🌐",
            countryName = "Unknown Region",
            stateOrRegion = "No country prefix",
            senderKind = if (isSavedContact) "Saved Contact" else "Unknown Number",
            callingCode = null,
            entityName = null,
            entityCategory = if (isSavedContact) "Saved Contact" else "Individual"
        )
    }

    private fun resolveRegion(countryCode: String, national: String): String? {
        return when (countryCode) {
            "91" -> {
                if (national.startsWith("140")) return "Telemarketing Series (140)"
                indiaStdRegions.firstOrNull { (prefix, _) -> national.startsWith(prefix) && national.length <= 10 }?.second
                    ?: if (national.length == 10 && national[0] in '6'..'9') "Mobile (India)" else "National"
            }
            "1" -> {
                val area = national.take(3)
                when {
                    area in listOf("800", "888", "877", "866", "855", "844", "833") -> "Toll-Free"
                    else -> nanpAreaCodes[area] ?: "Area Code $area"
                }
            }
            "44" -> {
                if (national.startsWith("7")) "UK Mobile"
                else ukAreaCodes.firstOrNull { (p, _) -> national.startsWith(p) }?.second ?: "United Kingdom"
            }
            "971" -> if (national.startsWith("5")) "Mobile (UAE)" else "UAE Landline"
            else -> null
        }
    }
}
