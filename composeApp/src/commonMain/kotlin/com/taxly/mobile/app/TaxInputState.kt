package com.taxly.mobile.app

import com.taxly.mobile.tax.AgeGroup
import com.taxly.mobile.tax.AnnualTaxProfile
import com.taxly.mobile.tax.Deductions
import com.taxly.mobile.tax.ResidenceCity
import com.taxly.mobile.tax.SalaryIncome
import com.taxly.mobile.tax.UnsupportedIncomeSource

data class TaxInputState(
    val taxableSalaryInput: String = "1800000",
    val basicSalaryInput: String = "900000",
    val houseRentAllowanceInput: String = "360000",
    val employeeProvidentFundInput: String = "108000",
    val residenceCity: ResidenceCity = ResidenceCity.DELHI,
    val annualRentPaidInput: String = "240000",
    val taxpayerAgeGroup: AgeGroup = AgeGroup.BELOW_60,
    val parentsAreSeniorCitizens: Boolean = false,
    val savingsInterestIncomeInput: String = "15000",
    val section80CInvestmentsInput: String = "42000",
    val section80DForSelfAndFamilyInput: String = "20000",
    val section80DForParentsInput: String = "25000",
    val section80Ccd1BNpsInput: String = "50000",
    val selfOccupiedHomeLoanInterestInput: String = "0",
    val eligibleEducationLoanInterestInput: String = "0",
    val selectedUnsupportedSources: Set<UnsupportedIncomeSource> = emptySet(),
    val activeTab: FormTab = FormTab.SALARY,
) {
    fun toAnnualTaxProfile(): AnnualTaxProfile {
        return AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = taxableSalaryInput.toLongOrZero(),
                basicSalary = basicSalaryInput.toLongOrZero(),
                houseRentAllowance = houseRentAllowanceInput.toLongOrZero(),
                employeeProvidentFund = employeeProvidentFundInput.toLongOrZero(),
            ),
            residenceCity = residenceCity,
            annualRentPaid = annualRentPaidInput.toLongOrZero(),
            taxpayerAgeGroup = taxpayerAgeGroup,
            parentsAreSeniorCitizens = parentsAreSeniorCitizens,
            savingsInterestIncome = savingsInterestIncomeInput.toLongOrZero(),
            deductions = Deductions(
                section80CInvestments = section80CInvestmentsInput.toLongOrZero(),
                section80DForSelfAndFamily = section80DForSelfAndFamilyInput.toLongOrZero(),
                section80DForParents = section80DForParentsInput.toLongOrZero(),
                section80Ccd1BNationalPensionSystem = section80Ccd1BNpsInput.toLongOrZero(),
                selfOccupiedHomeLoanInterest = selfOccupiedHomeLoanInterestInput.toLongOrZero(),
                eligibleEducationLoanInterest = eligibleEducationLoanInterestInput.toLongOrZero(),
            ),
            unsupportedIncomeSources = selectedUnsupportedSources,
        )
    }

    companion object {
        fun preset(salary: Long): TaxInputState {
            val basic = (salary * 0.50).toLong()
            val hra = (salary * 0.20).toLong()
            val epf = (basic * 0.12).toLong()
            val rent = (hra * 0.80).toLong()
            val sec80c = (150000 - epf).coerceAtLeast(0)

            return TaxInputState(
                taxableSalaryInput = salary.toString(),
                basicSalaryInput = basic.toString(),
                houseRentAllowanceInput = hra.toString(),
                employeeProvidentFundInput = epf.toString(),
                annualRentPaidInput = rent.toString(),
                section80CInvestmentsInput = sec80c.toString(),
            )
        }
    }
}

enum class FormTab(val title: String, val icon: String) {
    SALARY("Salary", "💰"),
    RENT("Rent & HRA", "🏠"),
    DEDUCTIONS("Investments", "🛡️"),
    PROFILE("Profile", "⚙️"),
}

fun String.toLongOrZero(): Long = this.filter { it.isDigit() }.toLongOrNull() ?: 0L

fun formatInr(amount: Long): String {
    val isNegative = amount < 0
    val absAmount = kotlin.math.abs(amount).toString()
    if (absAmount.length <= 3) return "₹" + (if (isNegative) "-" else "") + absAmount

    val lastThree = absAmount.substring(absAmount.length - 3)
    val remaining = absAmount.substring(0, absAmount.length - 3)
    val formattedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()

    return "₹" + (if (isNegative) "-" else "") + "$formattedRemaining,$lastThree"
}
