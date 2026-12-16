package com.example.data.backup

import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.data.repository.DatabaseSnapshot
import com.example.domain.FinanceCalculator
import com.example.domain.model.MonthComputed
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@JsonClass(generateAdapter = true)
data class NativeBackupDto(
    val formatVersion: Int = 2,
    val profile: BackupProfileDto,
    val salary: BackupSalaryDto,
    val months: List<BackupMonthDto>,
    val otEntries: List<BackupOtDto> = emptyList(),
    val loans: List<BackupLoanDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupProfileDto(
    val name: String = "",
    val employeeId: String = "",
    val section: String = "",
    val company: String = "",
    val languageCode: String = "en"
)

@JsonClass(generateAdapter = true)
data class BackupSalaryDto(
    val basic: Double = 0.0,
    val house: Double = 0.0,
    val medical: Double = 0.0,
    val travel: Double = 0.0,
    val food: Double = 0.0,
    val otRate: Double = 0.0,
    val defaultTiffin: Double = 0.0,
    val tiffinAfterHours: Double = 0.0,
    val defaultNight: Double = 0.0,
    val dutyStart: String = "",
    val dutyEnd: String = "",
    val salaryLagMonths: Int = 1,
    val countLoansInBalance: Boolean = true,
    val carryOverCash: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BackupMiscDto(
    val label: String,
    val amount: Double
)

@JsonClass(generateAdapter = true)
data class BackupMonthDto(
    val monthId: String,
    val manualOtHours: Double = 0.0,
    val attendanceBonus: Double = 0.0,
    val tiffinBonus: Double = 0.0,
    val absentDays: Double = 0.0,
    val receivedOverride: Double? = null,
    val openingOverride: Double? = null,
    val rent: Double = 0.0,
    val wife: Double = 0.0,
    val electricity: Double = 0.0,
    val gas: Double = 0.0,
    val internet: Double = 0.0,
    val food: Double = 0.0,
    val medical: Double = 0.0,
    val shopping: Double = 0.0,
    val misc: List<BackupMiscDto> = emptyList(),
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupOtDto(
    val date: String,
    val isAbsent: Boolean = false,
    val dayOtHours: Double = 0.0,
    val hasNightOt: Boolean = false,
    val nightOtHours: Double = 0.0,
    val nightBill: Double = 0.0,
    val hasTiffin: Boolean = true,
    val tiffinBill: Double = 0.0,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupLoanPaymentDto(
    val date: String,
    val amount: Double,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupLoanDto(
    val direction: String,
    val personName: String,
    val amount: Double,
    val date: String,
    val dueDate: String? = null,
    val monthlyInstallment: Double = 0.0,
    val note: String = "",
    val payments: List<BackupLoanPaymentDto> = emptyList()
)

// Legacy web backup DTOs (ss-finance-v1)
@JsonClass(generateAdapter = true)
data class LegacyWebBackupDto(
    val p: LegacyProfileDto? = null,
    val s: LegacySalaryDto? = null,
    val months: List<LegacyMonthDto>? = null,
    val ot: List<LegacyOtDto>? = null,
    val loans: List<LegacyLoanDto>? = null,
    val lang: String? = null
)

@JsonClass(generateAdapter = true)
data class LegacyProfileDto(
    val name: String = "",
    val id: String = "",
    val section: String = "",
    val company: String = ""
)

@JsonClass(generateAdapter = true)
data class LegacySalaryDto(
    val basic: Double = 0.0,
    val house: Double = 0.0,
    val med: Double = 0.0,
    val travel: Double = 0.0,
    val food: Double = 0.0,
    val rate: Double = 0.0,
    val tiffin: Double = 100.0,
    val tfAfter: Double = 10.0,
    val night: Double = 100.0,
    val ds: String = "08:00",
    val de: String = "16:00",
    val lag: Int = 1,
    val loanOn: Int = 1,
    val carry: Int = 1
)

@JsonClass(generateAdapter = true)
data class LegacyFixedDto(
    val rent: Double = 0.0,
    val wife: Double = 0.0,
    val elec: Double = 0.0,
    val gas: Double = 0.0,
    val net: Double = 0.0,
    val food: Double = 0.0,
    val med: Double = 0.0,
    val shop: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class LegacyMonthDto(
    val id: String,
    val ot: Double = 0.0,
    val att: Double = 0.0,
    val abs: Double = 0.0,
    val recv: Double? = null,
    val open: Double? = null,
    val fixed: LegacyFixedDto? = null,
    val misc: List<List<Any?>> = emptyList(),
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class LegacyOtDto(
    val date: String,
    val absent: Boolean = false,
    val hrs: Double = 0.0,
    val night: Boolean = false,
    val nHrs: Double = 0.0,
    val nightAmt: Double = 0.0,
    val tif: Boolean = true,
    val tifAmt: Double = 0.0,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class LegacyLoanPayDto(
    val date: String,
    val amt: Double = 0.0,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class LegacyLoanDto(
    val dir: String = "took",
    val person: String = "",
    val amt: Double = 0.0,
    val date: String = "",
    val due: String? = null,
    val inst: Double = 0.0,
    val note: String = "",
    val pays: List<LegacyLoanPayDto> = emptyList()
)

data class ValidatedBackupPayload(
    val config: UserConfigEntity,
    val months: List<MonthWithMisc>,
    val otEntries: List<OtEntryEntity>,
    val loans: List<LoanWithPayments>
)

object BackupManager {

    private const val MAX_BACKUP_CHARS = 5 * 1024 * 1024 // 5 MB safety cap
    private const val MAX_TEXT_LEN = 240
    private const val MAX_NOTE_LEN = 1200
    private val MONTH_ID_REGEX = Regex("^\\d{4}-(0[1-9]|1[0-2])$")
    private val DATE_REGEX = Regex("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$")
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(NativeBackupDto::class.java).indent("  ")
    private val legacyAdapter = moshi.adapter(LegacyWebBackupDto::class.java)

    fun exportToJson(snapshot: DatabaseSnapshot): String {
        val c = snapshot.config
        val dto = NativeBackupDto(
            formatVersion = 2,
            profile = BackupProfileDto(
                name = c.name,
                employeeId = c.employeeId,
                section = c.section,
                company = c.company,
                languageCode = c.languageCode
            ),
            salary = BackupSalaryDto(
                basic = c.basicSalary,
                house = c.houseAllowance,
                medical = c.medicalAllowance,
                travel = c.travelAllowance,
                food = c.foodAllowance,
                otRate = c.otRate,
                defaultTiffin = c.defaultTiffinBill,
                tiffinAfterHours = c.tiffinAfterHours,
                defaultNight = c.defaultNightBill,
                dutyStart = c.dutyStartTime,
                dutyEnd = c.dutyEndTime,
                salaryLagMonths = c.salaryLagMonths,
                countLoansInBalance = c.countLoansInBalance,
                carryOverCash = c.carryOverCash
            ),
            months = snapshot.months.sortedBy { it.month.monthId }.map { mwm ->
                val m = mwm.month
                BackupMonthDto(
                    monthId = m.monthId,
                    manualOtHours = m.manualOtHours,
                    attendanceBonus = m.attendanceBonus,
                    tiffinBonus = m.tiffinBonus,
                    absentDays = m.absentDays,
                    receivedOverride = m.receivedOverride,
                    openingOverride = m.openingBalanceOverride,
                    rent = m.rentExpense,
                    wife = m.wifeExpense,
                    electricity = m.electricityExpense,
                    gas = m.gasExpense,
                    internet = m.internetExpense,
                    food = m.foodExpense,
                    medical = m.medicalExpense,
                    shopping = m.shoppingExpense,
                    misc = mwm.miscExpenses.sortedBy { it.sortOrder }.map {
                        BackupMiscDto(it.label, it.amount)
                    },
                    note = m.note
                )
            },
            otEntries = snapshot.otEntries.sortedByDescending { it.date }.map { ot ->
                BackupOtDto(
                    date = ot.date,
                    isAbsent = ot.isAbsent,
                    dayOtHours = ot.dayOtHours,
                    hasNightOt = ot.hasNightOt,
                    nightOtHours = ot.nightOtHours,
                    nightBill = ot.nightBill,
                    hasTiffin = ot.hasTiffin,
                    tiffinBill = ot.tiffinBill,
                    note = ot.note
                )
            },
            loans = snapshot.loans.map { lwp ->
                val l = lwp.loan
                BackupLoanDto(
                    direction = l.direction,
                    personName = l.personName,
                    amount = l.amount,
                    date = l.date,
                    dueDate = l.dueDate,
                    monthlyInstallment = l.monthlyInstallment,
                    note = l.note,
                    payments = lwp.payments.map { p ->
                        BackupLoanPaymentDto(p.date, p.amount, p.note)
                    }
                )
            }
        )
        return backupAdapter.toJson(dto)
    }

    /**
     * Parses and strictly validates either native v2 backup JSON or legacy HTML web-app JSON.
     */
    fun parseAndValidateBackup(rawJson: String): Result<ValidatedBackupPayload> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.isNotEmpty() && trimmed.length <= MAX_BACKUP_CHARS) {
                "Backup payload is empty or exceeds maximum allowed size."
            }

            if (trimmed.contains("\"formatVersion\"") && trimmed.contains("\"salary\"")) {
                val dto = backupAdapter.fromJson(trimmed)
                    ?: throw IllegalArgumentException("Malformed backup JSON.")
                validateNativeDto(dto)
            } else {
                val legacy = legacyAdapter.fromJson(trimmed)
                    ?: throw IllegalArgumentException("Malformed backup JSON.")
                if (legacy.months != null && legacy.s != null) {
                    validateLegacyDto(legacy)
                } else {
                    throw IllegalArgumentException("Unrecognized backup schema.")
                }
            }
        }
    }

    private fun validateNativeDto(dto: NativeBackupDto): ValidatedBackupPayload {
        require(dto.months.isNotEmpty()) { "Backup must contain at least one month." }

        val config = UserConfigEntity(
            id = 1,
            name = cleanText(dto.profile.name, MAX_TEXT_LEN),
            employeeId = cleanText(dto.profile.employeeId, 64),
            section = cleanText(dto.profile.section, MAX_TEXT_LEN),
            company = cleanText(dto.profile.company, MAX_TEXT_LEN),
            basicSalary = nonNeg(dto.salary.basic),
            houseAllowance = nonNeg(dto.salary.house),
            medicalAllowance = nonNeg(dto.salary.medical),
            travelAllowance = nonNeg(dto.salary.travel),
            foodAllowance = nonNeg(dto.salary.food),
            otRate = nonNeg(dto.salary.otRate),
            defaultTiffinBill = nonNeg(dto.salary.defaultTiffin),
            tiffinAfterHours = nonNeg(dto.salary.tiffinAfterHours),
            defaultNightBill = nonNeg(dto.salary.defaultNight),
            dutyStartTime = validTimeOrDefault(dto.salary.dutyStart, ""),
            dutyEndTime = validTimeOrDefault(dto.salary.dutyEnd, ""),
            salaryLagMonths = if (dto.salary.salaryLagMonths == 0) 0 else 1,
            countLoansInBalance = dto.salary.countLoansInBalance,
            carryOverCash = dto.salary.carryOverCash,
            languageCode = if (dto.profile.languageCode == "bn") "bn" else "en",
            onboardingCompleted = true
        )

        val months = dto.months.distinctBy { it.monthId }.map { bm ->
            require(MONTH_ID_REGEX.matches(bm.monthId)) { "Invalid month ID: ${bm.monthId}" }
            val monthEntity = MonthRecordEntity(
                monthId = bm.monthId,
                manualOtHours = nonNeg(bm.manualOtHours),
                attendanceBonus = nonNeg(bm.attendanceBonus),
                tiffinBonus = nonNeg(bm.tiffinBonus),
                absentDays = nonNeg(bm.absentDays),
                receivedOverride = bm.receivedOverride?.let { finiteOrNull(it) },
                openingBalanceOverride = bm.openingOverride?.let { finiteOrNull(it) },
                rentExpense = nonNeg(bm.rent),
                wifeExpense = nonNeg(bm.wife),
                electricityExpense = nonNeg(bm.electricity),
                gasExpense = nonNeg(bm.gas),
                internetExpense = nonNeg(bm.internet),
                foodExpense = nonNeg(bm.food),
                medicalExpense = nonNeg(bm.medical),
                shoppingExpense = nonNeg(bm.shopping),
                note = cleanText(bm.note, MAX_NOTE_LEN)
            )
            val misc = bm.misc.mapIndexed { idx, item ->
                MiscExpenseEntity(
                    monthId = bm.monthId,
                    label = cleanText(item.label, MAX_TEXT_LEN),
                    amount = nonNeg(item.amount),
                    sortOrder = idx
                )
            }
            MonthWithMisc(monthEntity, misc)
        }

        val ots = dto.otEntries.filter { isValidIsoDate(it.date) }.distinctBy { it.date }.map { bo ->
            OtEntryEntity(
                date = bo.date,
                isAbsent = bo.isAbsent,
                dayOtHours = if (bo.isAbsent) 0.0 else nonNeg(bo.dayOtHours),
                hasNightOt = bo.hasNightOt && !bo.isAbsent,
                nightOtHours = if (bo.isAbsent || !bo.hasNightOt) 0.0 else nonNeg(bo.nightOtHours),
                nightBill = nonNeg(bo.nightBill),
                hasTiffin = bo.hasTiffin,
                tiffinBill = nonNeg(bo.tiffinBill),
                note = cleanText(bo.note, MAX_NOTE_LEN)
            )
        }

        val loans = dto.loans.mapNotNull { bl ->
            val person = cleanText(bl.personName, MAX_TEXT_LEN)
            val amt = nonNeg(bl.amount)
            if (person.isEmpty() || amt <= 0.0 || !isValidIsoDate(bl.date)) return@mapNotNull null
            val dir = if (bl.direction == "GAVE") "GAVE" else "TOOK"
            val due = bl.dueDate?.takeIf { isValidIsoDate(it) }
            val loanEntity = LoanEntity(
                direction = dir,
                personName = person,
                amount = amt,
                date = bl.date,
                dueDate = due,
                monthlyInstallment = nonNeg(bl.monthlyInstallment),
                note = cleanText(bl.note, MAX_NOTE_LEN)
            )
            val pays = bl.payments.mapNotNull { bp ->
                val pAmt = nonNeg(bp.amount)
                if (pAmt <= 0.0 || !isValidIsoDate(bp.date)) return@mapNotNull null
                LoanPaymentEntity(
                    loanId = 0,
                    amount = pAmt,
                    date = bp.date,
                    note = cleanText(bp.note, MAX_NOTE_LEN)
                )
            }
            LoanWithPayments(loanEntity, pays)
        }

        return ValidatedBackupPayload(config, months, ots, loans)
    }

    private fun validateLegacyDto(dto: LegacyWebBackupDto): ValidatedBackupPayload {
        val p = dto.p ?: LegacyProfileDto()
        val s = dto.s ?: LegacySalaryDto()
        val lang = if (dto.lang == "bn") "bn" else "en"

        val config = UserConfigEntity(
            id = 1,
            name = cleanText(p.name, MAX_TEXT_LEN),
            employeeId = cleanText(p.id, 64),
            section = cleanText(p.section, MAX_TEXT_LEN),
            company = cleanText(p.company, MAX_TEXT_LEN),
            basicSalary = nonNeg(s.basic),
            houseAllowance = nonNeg(s.house),
            medicalAllowance = nonNeg(s.med),
            travelAllowance = nonNeg(s.travel),
            foodAllowance = nonNeg(s.food),
            otRate = nonNeg(s.rate),
            defaultTiffinBill = nonNeg(s.tiffin),
            tiffinAfterHours = nonNeg(s.tfAfter).takeIf { it > 0.0 } ?: 10.0,
            defaultNightBill = nonNeg(s.night),
            dutyStartTime = validTimeOrDefault(s.ds, "08:00"),
            dutyEndTime = validTimeOrDefault(s.de, "16:00"),
            salaryLagMonths = if (s.lag == 0) 0 else 1,
            countLoansInBalance = s.loanOn != 0,
            carryOverCash = s.carry != 0,
            languageCode = lang,
            onboardingCompleted = true
        )

        val rawMonths = dto.months.orEmpty()
        val months = rawMonths.distinctBy { it.id }.map { bm ->
            require(MONTH_ID_REGEX.matches(bm.id)) { "Invalid month ID: ${bm.id}" }
            val fixed = bm.fixed ?: LegacyFixedDto()
            val monthEntity = MonthRecordEntity(
                monthId = bm.id,
                manualOtHours = nonNeg(bm.ot),
                attendanceBonus = nonNeg(bm.att),
                absentDays = nonNeg(bm.abs),
                receivedOverride = bm.recv?.let { finiteOrNull(it) },
                openingBalanceOverride = bm.open?.let { finiteOrNull(it) },
                rentExpense = nonNeg(fixed.rent),
                wifeExpense = nonNeg(fixed.wife),
                electricityExpense = nonNeg(fixed.elec),
                gasExpense = nonNeg(fixed.gas),
                internetExpense = nonNeg(fixed.net),
                foodExpense = nonNeg(fixed.food),
                medicalExpense = nonNeg(fixed.med),
                shoppingExpense = nonNeg(fixed.shop),
                note = cleanText(bm.note, MAX_NOTE_LEN)
            )
            val misc = bm.misc.mapIndexedNotNull { idx, pair ->
                if (pair.isEmpty()) return@mapIndexedNotNull null
                val label = cleanText(pair.getOrNull(0)?.toString().orEmpty(), MAX_TEXT_LEN)
                val amtNum = (pair.getOrNull(1) as? Number)?.toDouble()
                    ?: pair.getOrNull(1)?.toString()?.toDoubleOrNull()
                    ?: 0.0
                MiscExpenseEntity(
                    monthId = bm.id,
                    label = label,
                    amount = nonNeg(amtNum),
                    sortOrder = idx
                )
            }
            MonthWithMisc(monthEntity, misc)
        }
        require(months.isNotEmpty()) { "Backup contains no valid months." }

        val ots = dto.ot.orEmpty().filter { isValidIsoDate(it.date) }.distinctBy { it.date }.map { bo ->
            val absent = bo.absent
            val night = bo.night && !absent
            OtEntryEntity(
                date = bo.date,
                isAbsent = absent,
                dayOtHours = if (absent) 0.0 else nonNeg(bo.hrs),
                hasNightOt = night,
                nightOtHours = if (night) nonNeg(bo.nHrs) else 0.0,
                nightBill = nonNeg(bo.nightAmt),
                hasTiffin = bo.tif,
                tiffinBill = nonNeg(bo.tifAmt),
                note = cleanText(bo.note, MAX_NOTE_LEN)
            )
        }

        val loans = dto.loans.orEmpty().mapNotNull { bl ->
            val person = cleanText(bl.person, MAX_TEXT_LEN)
            val amt = nonNeg(bl.amt)
            if (person.isEmpty() || amt <= 0.0 || !isValidIsoDate(bl.date)) return@mapNotNull null
            val dir = if (bl.dir == "gave") "GAVE" else "TOOK"
            val due = bl.due?.takeIf { isValidIsoDate(it) }
            val entity = LoanEntity(
                direction = dir,
                personName = person,
                amount = amt,
                date = bl.date,
                dueDate = due,
                monthlyInstallment = nonNeg(bl.inst),
                note = cleanText(bl.note, MAX_NOTE_LEN)
            )
            val pays = bl.pays.mapNotNull { po ->
                val pAmt = nonNeg(po.amt)
                if (pAmt <= 0.0 || !isValidIsoDate(po.date)) return@mapNotNull null
                LoanPaymentEntity(
                    loanId = 0,
                    amount = pAmt,
                    date = po.date,
                    note = cleanText(po.note, MAX_NOTE_LEN)
                )
            }
            LoanWithPayments(entity, pays)
        }

        return ValidatedBackupPayload(config, months, ots, loans)
    }

    /**
     * Generates a safe CSV with formula-injection neutralization and RFC 4180 quoting.
     */
    fun exportCsv(months: List<MonthComputed>): String {
        val sb = StringBuilder()
        sb.append("Month,OT hours,OT pay,Received,Earned,Fixed,Misc,Expenses,Net,In hand\n")
        months.forEach { m ->
            sb.append(csvSafeField(m.record.monthId)).append(',')
            sb.append(FinanceCalculator.formatNumber(m.otHours, false, 2)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.otPay)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.income)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.earnedThisMonth)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.fixedTotal)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.miscTotal)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.totalExpenses)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.netSurplus)).append(',')
            sb.append(String.format(Locale.US, "%.2f", m.closingBalance)).append('\n')
        }
        return sb.toString()
    }

    fun csvSafeField(value: String): String {
        val neutralized = if (value.isNotEmpty() && value[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$value"
        } else {
            value
        }
        return if (neutralized.contains(',') || neutralized.contains('"') || neutralized.contains('\n')) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    private fun cleanText(s: String, maxLen: Int): String =
        s.trim().replace("\u0000", "").take(maxLen)

    private fun nonNeg(v: Double): Double =
        if (v.isFinite() && v >= 0.0) v else 0.0

    private fun finiteOrNull(v: Double): Double? =
        if (v.isFinite()) v else null

    private fun validTimeOrDefault(t: String, fallback: String): String =
        if (TIME_REGEX.matches(t.trim())) t.trim() else fallback

    private fun isValidIsoDate(date: String): Boolean {
        if (!DATE_REGEX.matches(date)) return false
        val parts = date.split("-")
        val y = parts[0].toIntOrNull() ?: return false
        val m = parts[1].toIntOrNull() ?: return false
        val d = parts[2].toIntOrNull() ?: return false
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            isLenient = false
            clear()
            set(y, m - 1, d)
        }
        return try {
            cal.timeInMillis
            true
        } catch (_: Exception) {
            false
        }
    }
}
