package com.charan.officetracker.finance.domain

import com.charan.officetracker.finance.model.Direction
import com.charan.officetracker.finance.model.TxnType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

enum class Product(val label: String) { BANK_ACCOUNT("Bank account"), CREDIT_CARD("Credit card"), DEBIT_CARD("Debit card") }

enum class PaymentMethod(val label: String) {
    UPI("UPI"), IMPS("IMPS"), NEFT("NEFT"), RTGS("RTGS"), NET_BANKING("Online transfer"), CREDIT_CARD("Credit card"),
    DEBIT_CARD("Debit card"), ATM("ATM"), CHEQUE("Cheque"), AUTO_DEBIT("Auto debit / NACH"),
}

/** Why a message was not treated as a completed transaction. */
enum class IgnoreReason { OTP, PROMOTIONAL, FAILED, NOT_COMPLETED, NO_TRANSACTION, NO_AMOUNT }

/**
 * Everything that could be read from one SMS. Null means "not present in the message" — the parser never guesses.
 * [counterpartyType]/[counterpartyNumber] come from narrations like "TO ONL TRF: SB 0740…" or "BY ONL TRF: RD 5008…".
 */
data class ParsedSms(
    val sender: String,
    val bankName: String?,
    val accountSuffix: String?,
    val cardSuffix: String?,
    val product: Product?,
    val amount: Long,
    val direction: Direction,
    val date: LocalDate?,
    val time: String?,
    val merchant: String?,
    val paymentMethod: PaymentMethod?,
    val upiRef: String?,
    val reference: String?,
    val narration: String?,
    val availableBalance: Long?,
    val counterpartyType: String?,
    val counterpartyNumber: String?,
    val isRefund: Boolean,
    val isReversal: Boolean,
    val isSalary: Boolean,
    val isInterest: Boolean,
    val isCardPayment: Boolean,
) {
    val counterparty: String? get() = if (counterpartyType != null && counterpartyNumber != null) "$counterpartyType $counterpartyNumber" else null

    /** A type suggestion from the message alone; account / rule matching may refine it. */
    fun suggestedType(): TxnType = when {
        product == Product.CREDIT_CARD && direction == Direction.IN -> when {
            isRefund -> TxnType.REFUND
            isReversal -> TxnType.REVERSAL
            isCardPayment -> TxnType.CREDIT_CARD_PAYMENT
            else -> TxnType.REFUND
        }
        product == Product.CREDIT_CARD -> TxnType.EXPENSE
        counterpartyType == "RD" || counterpartyType == "FD" || counterpartyType == "TD" -> TxnType.INVESTMENT
        isRefund && direction == Direction.IN -> TxnType.REFUND
        isReversal && direction == Direction.IN -> TxnType.REVERSAL
        isInterest && direction == Direction.IN -> TxnType.INTEREST_CREDIT
        isCardPayment && direction == Direction.OUT -> TxnType.CREDIT_CARD_PAYMENT
        direction == Direction.IN -> TxnType.INCOME
        else -> TxnType.EXPENSE
    }
}

sealed interface SmsResult {
    data class Transaction(val parsed: ParsedSms) : SmsResult
    data class Ignored(val reason: IgnoreReason) : SmsResult
}

/**
 * Offline, rule-based parser for Indian bank / card transaction SMS. No network, no AI services.
 * Pipeline: [detect] (is this a completed transaction?) → [extract] (read only what the text states).
 */
object SmsParser {
    private const val I = "(?i)"
    private const val NUM = """([0-9][0-9,]*(?:\.[0-9]{1,2})?)"""

    private val AMOUNT = Regex("""$I(?<![A-Za-z])(?:rs\.?|inr|₹)\s*:?\s*$NUM""")
    private val BALANCE = Regex("""$I\b(?:avl\.?|avail(?:able)?\.?|clr\.?|closing|net\s+avail(?:able)?)?\s*bal(?:ance)?\b\.?\s*(?:is|:|-|of)?\s*(?:rs\.?|inr|₹)?\s*:?\s*$NUM""")
    private val LIMIT_WORDS = Regex("""$I(limit|lmt|bal|balance)\W*$""")

    private val PAST_VERB = Regex("""$I\b(credited|debited|spent|withdrawn|received|deposited|paid|sent|transferred|refunded|refund|reversed|purchase|purchased|charged|deducted|txn of|transaction of)\b""")
    private val CREDIT_VERB = Regex("""$I\b(credited|received|deposited|refunded|refund|reversed|reversal)\b""")
    private val DEBIT_VERB = Regex("""$I\b(debited|spent|withdrawn|paid|sent|purchase|purchased|charged|deducted|transferred|txn of|transaction of)\b""")
    private val FUTURE = Regex("""$I\b(will be|to be|shall be|would be)\s+(debited|credited|deducted|paid|charged|reversed|refunded)\b""")
    private val FUTURE_NOTICE = Regex("""$I\b(is due|due on|due by|due date|payment due|minimum amount due|requested|collect request|request money|mandate (?:is )?(?:created|registered)|upcoming|reminder)\b""")

    private val OTP_WORD = Regex("""$I\b(otp|one[\s-]?time\s+pass(?:word|code)|verification\s+code|security\s+code)\b""")
    // "OTP is 123456", "OTP for txn of Rs.2,000 ... is 774411", "123456 is your OTP".
    private val OTP_STRICT = Regex("""$I(\b(otp|verification\s+code)\b[^\n]{0,90}?\b(?:is|:)\s*:?\s*\d{4,8}\b)|(\b\d{4,8}\b\s+is\s+(?:your|the)\s+(?:otp|one[\s-]?time|verification))""")
    private val FAILED = Regex("""$I\b(failed|declined|unsuccessful|rejected|could not be (?:processed|completed)|not been processed|insufficient (?:funds|balance))\b""")
    private val COMPLETED_REVERSAL = Regex("""$I(\b(?:has|have)\s+been\s+(?:reversed|refunded|credited)\b)|(\breversed\s+(?:to|in|into)\b)""")
    private val PROMO = Regex("""$I\b(offer|pre-?approved|apply now|click|https?://|www\.|win|winner|congratulations|limited period|avail now|eligible|upto|up to|discount|coupon|voucher|t&c|hurry|lowest)\b""")

    private val CARD = Regex("""$I\b(credit|debit)?\s*card\s*(?:no\.?|number)?\s*(?:ending\s*(?:with|in)?)?\s*[:\-]?\s*(?:[x*]+|\.{2,})?\s*(\d{4})\b""")
    private val ACCOUNT = Regex("""$I\b(?:a/?c|acct|account|savings(?:\s+(?:a/?c|account))?|sb\s*a/?c|current\s+a/?c)\s*(?:no\.?|number)?\s*[:\-]?\s*(?:[x*]+|\.{2,})\s*(\d{2,6})\b""")
    private val GENERIC_MASK = Regex("""$I(?<![A-Za-z0-9])[x*]{2,}(\d{2,6})\b""")
    private val COUNTERPARTY = Regex("""$I\b(RD|SB|FD|TD|CA|LOAN)\s*[:#\-]?\s*(\d{6,20})(?::(\d{1,8}))?""")
    private val NARRATION_TOWARDS = Regex("""$I\btowards\s+(.+?)\s+on\s+\d""")
    private val NARRATION_INFO = Regex("""$I\b(?:info|narration|desc|remarks?)\s*[:\-]\s*([^.;]+)""")

    private val UPI_REF = Regex("""$I\bupi(?:\s*(?:ref(?:erence)?|txn|transaction))?(?:\s*(?:no|id|#))?\.?\s*[:.\-/]?\s*(?:p2[mp]/)?(\d{9,16})""")
    private val REFERENCE = Regex("""$I\b(?:ref(?:erence)?\.?\s*(?:no|number|#|id)?|txn\s*(?:id|no|#)|transaction\s*(?:id|no)|utr\s*(?:no)?|rrn|imps\s*ref(?:\s*no)?)\s*[:.\-]?\s*([A-Za-z0-9]{6,22})""")

    private val DATE_NAMED = Regex("""\b(\d{1,2})[-/ ]([A-Za-z]{3,9})[-/ ,]*(\d{2,4})\b""")
    private val DATE_NUMERIC = Regex("""\b(\d{1,2})[-/.](\d{1,2})[-/.](\d{2,4})\b""")
    private val DATE_ISO = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
    private val TIME = Regex("""\b(\d{1,2}):(\d{2})(?!\d)(?::(\d{2}))?\s*(am|pm|AM|PM|hrs|HRS|IST)?""")

    private val MERCHANT_SEMICOLON = Regex(""";\s*([A-Za-z0-9][A-Za-z0-9&.'\- ]{1,40}?)\s+credited""")
    private val MERCHANT_LEADING = Regex("""$I^\s*(?:dear\s+customer,?\s*)?([A-Za-z0-9][A-Za-z0-9&.'\- ]{1,30}?)\s+(?:refund|reversal|cashback)\b""")
    private val MERCHANT_AT = Regex("""$I\b(?:at|to|towards|on|info)\s+([A-Za-z][A-Za-z0-9&.'@\- ]{1,40}?)(?=\s+(?:on|via|using|ref|upi|for|avl|avail|txn|from|thru|through|\d)\b|[.,;]|$)""")
    private val MERCHANT_FROM = Regex("""$I\bfrom\s+([A-Za-z][A-Za-z0-9&.'@\- ]{1,40}?)(?=\s+(?:on|via|ref|upi|thru|through|\d)\b|[.,;]|$)""")
    private val VPA = Regex("""\b([A-Za-z0-9.\-_]{3,}@[A-Za-z]{3,})\b""")
    private val MERCHANT_STOP = Regex("""$I\b(your|you|a/c|ac|acct|account|card|avl|bal|balance|rs|inr|bank|savings|customer|mobile|sb|ca|rd|fd)\b""")

    private val MONTHS = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
    private val MONTH_FULL = listOf("january", "february", "march", "april", "may", "june", "july", "august", "september", "october", "november", "december")

    private val BODY_BANKS = listOf(
        "ICICI" to "ICICI Bank", "HDFC" to "HDFC Bank", "State Bank of India" to "SBI", "\\bSBI\\b" to "SBI",
        "Axis" to "Axis Bank", "Kotak" to "Kotak Mahindra Bank", "Canara" to "Canara Bank", "\\bPNB\\b" to "Punjab National Bank",
        "Punjab National" to "Punjab National Bank", "Bank of Baroda" to "Bank of Baroda", "\\bBOB\\b" to "Bank of Baroda",
        "Union Bank" to "Union Bank of India", "IDFC" to "IDFC FIRST Bank", "IndusInd" to "IndusInd Bank", "Yes Bank" to "Yes Bank",
        "Federal Bank" to "Federal Bank", "Indian Overseas" to "Indian Overseas Bank", "\\bIOB\\b" to "Indian Overseas Bank",
        "Indian Bank" to "Indian Bank", "Bank of India" to "Bank of India", "Central Bank" to "Central Bank of India",
        "\\bUCO\\b" to "UCO Bank", "AU Small Finance|AU Bank" to "AU Small Finance Bank", "\\bRBL\\b" to "RBL Bank",
        "South Indian Bank" to "South Indian Bank", "Karur Vysya|\\bKVB\\b" to "Karur Vysya Bank", "City Union" to "City Union Bank",
        "Bandhan" to "Bandhan Bank", "\\bDBS\\b" to "DBS Bank", "Standard Chartered" to "Standard Chartered", "\\bHSBC\\b" to "HSBC",
        "\\bCiti" to "Citibank", "Equitas" to "Equitas Small Finance Bank", "Paytm Payments" to "Paytm Payments Bank",
        "Airtel Payments" to "Airtel Payments Bank", "Federal" to "Federal Bank",
    ).map { (pattern, name) -> Regex("(?i)$pattern") to name }

    /** DLT sender header codes (the part after "VM-", "AD-", etc.). */
    private val SENDER_BANKS = listOf(
        "ICICI" to "ICICI Bank", "HDFC" to "HDFC Bank", "SBI" to "SBI", "CBSSBI" to "SBI", "AXIS" to "Axis Bank",
        "KOTAK" to "Kotak Mahindra Bank", "CANBNK" to "Canara Bank", "PNB" to "Punjab National Bank", "BOB" to "Bank of Baroda",
        "UNION" to "Union Bank of India", "UBOI" to "Union Bank of India", "IDFC" to "IDFC FIRST Bank", "INDUS" to "IndusInd Bank",
        "YESBNK" to "Yes Bank", "FEDBNK" to "Federal Bank", "IOB" to "Indian Overseas Bank", "INDBNK" to "Indian Bank",
        "BOIIND" to "Bank of India", "CENTBK" to "Central Bank of India", "UCOBNK" to "UCO Bank", "AUBANK" to "AU Small Finance Bank",
        "RBL" to "RBL Bank", "SIBSMS" to "South Indian Bank", "KVB" to "Karur Vysya Bank", "CUB" to "City Union Bank",
        "BANDHN" to "Bandhan Bank", "DBS" to "DBS Bank", "SCB" to "Standard Chartered", "HSBC" to "HSBC", "CITI" to "Citibank",
    )

    fun parse(sender: String, body: String): SmsResult {
        detect(body)?.let { return SmsResult.Ignored(it) }
        val parsed = extract(sender, body) ?: return SmsResult.Ignored(IgnoreReason.NO_AMOUNT)
        return SmsResult.Transaction(parsed)
    }

    /** Stage 1: returns why the message is not a completed transaction, or null if it is one. */
    fun detect(body: String): IgnoreReason? {
        val text = body.replace(FUTURE, " ")
        val hasPastVerb = PAST_VERB.containsMatchIn(text)
        val hasMask = CARD.containsMatchIn(body) || ACCOUNT.containsMatchIn(body) || GENERIC_MASK.containsMatchIn(body)
        if (OTP_STRICT.containsMatchIn(body) || (OTP_WORD.containsMatchIn(body) && !hasPastVerb)) return IgnoreReason.OTP
        if (FAILED.containsMatchIn(body) && !COMPLETED_REVERSAL.containsMatchIn(body)) return IgnoreReason.FAILED
        if (PROMO.containsMatchIn(body) && !hasMask) return IgnoreReason.PROMOTIONAL
        if (!hasPastVerb) {
            return if (FUTURE.containsMatchIn(body) || FUTURE_NOTICE.containsMatchIn(body)) IgnoreReason.NOT_COMPLETED else IgnoreReason.NO_TRANSACTION
        }
        if (!AMOUNT.containsMatchIn(body)) return IgnoreReason.NO_AMOUNT
        return null
    }

    /** Stage 2: extracts every field the message actually contains. */
    fun extract(sender: String, body: String): ParsedSms? {
        val text = body.trim()
        val balanceMatch = BALANCE.find(text)
        val balanceRange = balanceMatch?.groups?.get(1)?.range
        val amount = AMOUNT.findAll(text).firstOrNull { m ->
            val numRange = m.groups[1]!!.range
            val overlapsBalance = balanceRange != null && numRange.first <= balanceRange.last && balanceRange.first <= numRange.last
            val before = text.substring((m.range.first - 20).coerceAtLeast(0), m.range.first)
            !overlapsBalance && !LIMIT_WORDS.containsMatchIn(before)
        }?.let { toPaise(it.groupValues[1]) }?.takeIf { it > 0 } ?: return null

        val withoutFuture = text.replace(FUTURE, " ")
        val credit = CREDIT_VERB.find(withoutFuture)?.range?.first
        val debit = DEBIT_VERB.find(withoutFuture)?.range?.first
        val direction = when {
            credit != null && (debit == null || credit < debit) -> Direction.IN
            debit != null -> Direction.OUT
            else -> return null
        }

        val card = CARD.find(text)
        val cardIsCredit = card?.groupValues?.get(1)?.equals("credit", ignoreCase = true) == true ||
            Regex("(?i)credit\\s+card").containsMatchIn(text)
        val cardSuffix = card?.groupValues?.get(2)
        val accountSuffix = ACCOUNT.find(text)?.groupValues?.get(1)
            ?: if (card == null) GENERIC_MASK.find(text)?.groupValues?.get(1) else null
        val product = when {
            cardSuffix != null && cardIsCredit -> Product.CREDIT_CARD
            cardSuffix != null -> Product.DEBIT_CARD
            accountSuffix != null -> Product.BANK_ACCOUNT
            cardIsCredit -> Product.CREDIT_CARD
            else -> null
        }

        val counterparty = COUNTERPARTY.find(text)
        val narration = NARRATION_TOWARDS.find(text)?.groupValues?.get(1)?.trim()
            ?: NARRATION_INFO.find(text)?.groupValues?.get(1)?.trim()
        val upiRef = UPI_REF.find(text)?.groupValues?.get(1)
        val reference = upiRef
            ?: REFERENCE.find(text)?.groupValues?.get(1)?.takeIf { it.any(Char::isDigit) }
            ?: counterparty?.value?.trim()

        val isRefund = Regex("(?i)\\brefund").containsMatchIn(text)
        val isReversal = Regex("(?i)\\brevers(?:ed|al)\\b").containsMatchIn(text)
        return ParsedSms(
            sender = sender,
            bankName = bankName(sender, text),
            accountSuffix = accountSuffix,
            cardSuffix = cardSuffix,
            product = product,
            amount = amount,
            direction = direction,
            date = date(text),
            time = time(text),
            merchant = merchant(text, direction),
            paymentMethod = paymentMethod(text, product),
            upiRef = upiRef,
            reference = reference,
            narration = narration,
            availableBalance = balanceMatch?.groupValues?.get(1)?.let(::toPaise),
            counterpartyType = counterparty?.groupValues?.get(1)?.uppercase(),
            counterpartyNumber = counterparty?.groupValues?.get(2),
            isRefund = isRefund,
            isReversal = isReversal,
            isSalary = Regex("(?i)\\bsal(?:ary)?\\b").containsMatchIn(text),
            isInterest = Regex("(?i)\\b(int\\.?\\s*(?:pd|paid|cr|credit)|interest)\\b").containsMatchIn(text),
            isCardPayment = Regex("(?i)(payment\\s+(?:of\\s+)?(?:rs\\.?|inr|₹)?[\\s0-9,.]*\\s*(?:has been\\s+)?received|card\\s+(?:bill\\s+)?payment|payment\\s+towards\\s+(?:your\\s+)?(?:credit\\s+)?card)").containsMatchIn(text),
        )
    }

    fun toPaise(number: String): Long? = runCatching {
        BigDecimal(number.replace(",", "")).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    }.getOrNull()

    private fun bankName(sender: String, text: String): String? {
        BODY_BANKS.firstOrNull { it.first.containsMatchIn(text) }?.let { return it.second }
        val code = sender.uppercase().substringAfterLast('-')
        return SENDER_BANKS.firstOrNull { code.contains(it.first) }?.second
    }

    private fun date(text: String): LocalDate? {
        val candidates = buildList {
            DATE_NAMED.findAll(text).forEach { m ->
                val token = m.groupValues[2].lowercase()
                val month = when {
                    token.length == 3 -> MONTHS.indexOf(token)
                    token == "sept" -> 8
                    else -> MONTH_FULL.indexOf(token)
                }
                if (month >= 0) add(m.range.first to safeDate(year(m.groupValues[3]), month + 1, m.groupValues[1].toInt()))
            }
            DATE_NUMERIC.findAll(text).forEach { m ->
                // Indian banks write day first.
                add(m.range.first to safeDate(year(m.groupValues[3]), m.groupValues[2].toInt(), m.groupValues[1].toInt()))
            }
            DATE_ISO.findAll(text).forEach { m ->
                add(m.range.first to safeDate(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt()))
            }
        }
        return candidates.filter { it.second != null }.minByOrNull { it.first }?.second
    }

    private fun year(s: String): Int = s.toInt().let { if (s.length == 2) 2000 + it else it }

    private fun safeDate(y: Int, m: Int, d: Int): LocalDate? =
        if (y !in 2000..2100) null else runCatching { LocalDate.of(y, m, d) }.getOrNull()

    private fun time(text: String): String? {
        val m = TIME.find(text) ?: return null
        var hour = m.groupValues[1].toInt()
        val minute = m.groupValues[2].toInt()
        val suffix = m.groupValues[4].lowercase()
        if (suffix == "pm" && hour < 12) hour += 12
        if (suffix == "am" && hour == 12) hour = 0
        if (hour > 23 || minute > 59) return null
        return "%02d:%02d".format(hour, minute)
    }

    private fun merchant(text: String, direction: Direction): String? {
        val candidates = sequence {
            MERCHANT_SEMICOLON.find(text)?.let { yield(it.groupValues[1]) }
            MERCHANT_LEADING.find(text)?.let { yield(it.groupValues[1]) }
            if (direction == Direction.OUT) {
                MERCHANT_AT.findAll(text).forEach { yield(it.groupValues[1]) }
            } else {
                MERCHANT_FROM.findAll(text).forEach { yield(it.groupValues[1]) }
            }
            VPA.find(text)?.let { yield(it.groupValues[1]) }
        }
        return candidates.map { it.trim().trimEnd('.', '-') }.firstOrNull { c ->
            c.length >= 2 && c.any(Char::isLetter) && !MERCHANT_STOP.containsMatchIn(c) &&
                MONTHS.none { c.equals(it, ignoreCase = true) } && !c.equals("a", ignoreCase = true)
        }
    }

    private fun paymentMethod(text: String, product: Product?): PaymentMethod? {
        fun has(p: String) = Regex("(?i)$p").containsMatchIn(text)
        return when {
            has("\\bupi\\b|\\bvpa\\b|@ok[a-z]+|@ybl|@paytm|@apl|@axl|@ibl") -> PaymentMethod.UPI
            has("\\bimps\\b") -> PaymentMethod.IMPS
            has("\\bneft\\b") -> PaymentMethod.NEFT
            has("\\brtgs\\b") -> PaymentMethod.RTGS
            has("\\batm\\b|cash withdrawal|withdrawn") -> PaymentMethod.ATM
            has("\\b(chq|cheque|clg)\\b") -> PaymentMethod.CHEQUE
            has("\\b(nach|ecs|e-?mandate|auto-?pay|autodebit|auto debit|standing instruction)\\b") -> PaymentMethod.AUTO_DEBIT
            product == Product.CREDIT_CARD -> PaymentMethod.CREDIT_CARD
            product == Product.DEBIT_CARD || has("\\bpos\\b") -> PaymentMethod.DEBIT_CARD
            has("\\bonl\\b|online|net\\s*banking|\\binb\\b|\\btrf\\b|\\bfund transfer\\b") -> PaymentMethod.NET_BANKING
            else -> null
        }
    }
}
