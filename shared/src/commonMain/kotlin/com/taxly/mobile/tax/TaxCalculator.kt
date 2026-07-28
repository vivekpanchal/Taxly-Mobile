package com.taxly.mobile.tax

import kotlin.math.abs

data class AnnualTaxProfile(
    val salary: SalaryIncome,
    val residenceCity: ResidenceCity = ResidenceCity.OTHER,
    val annualRentPaid: Long = 0,
    val taxpayerAgeGroup: AgeGroup = AgeGroup.BELOW_60,
    val parentsAreSeniorCitizens: Boolean = false,
    val savingsInterestIncome: Long = 0,
    val deductions: Deductions = Deductions(),
    val unsupportedIncomeSources: Set<UnsupportedIncomeSource> = emptySet(),
)

enum class UnsupportedIncomeSource {
    BUSINESS_OR_PROFESSIONAL,
    CAPITAL_GAINS,
    CRYPTO_ASSETS,
    FOREIGN,
    RENTAL,
}

data class SalaryIncome(
    val taxableSalary: Long,
    val basicSalary: Long,
    val houseRentAllowance: Long,
    val employeeProvidentFund: Long,
)

data class Deductions(
    val section80CInvestments: Long = 0,
    val section80DForSelfAndFamily: Long = 0,
    val section80DForParents: Long = 0,
    val section80Ccd1BNationalPensionSystem: Long = 0,
    val selfOccupiedHomeLoanInterest: Long = 0,
    val eligibleEducationLoanInterest: Long = 0,
)

enum class AgeGroup {
    BELOW_60,
    FROM_60_TO_79,
    OVER_80,
    ;

    val isSeniorCitizen: Boolean
        get() = this != BELOW_60
}

enum class ResidenceCity {
    DELHI,
    MUMBAI,
    CHENNAI,
    KOLKATA,
    OTHER,
    ;

    val qualifiesForMetroHraLimit: Boolean
        get() = this != OTHER
}

enum class TaxRegime {
    OLD,
    NEW,
}

data class RegimeTaxResult(
    val taxableIncome: Long,
    val taxBeforeCess: Long,
    val rebate: Long,
    val surcharge: Long,
    val marginalRelief: Long,
    val cess: Long,
    val taxPayable: Long,
    val appliedDeductions: AppliedDeductions,
)

data class AppliedDeductions(
    val standardDeduction: Long = 0,
    val hraExemption: Long = 0,
    val section80C: Long = 0,
    val section80D: Long = 0,
    val section80Ccd1B: Long = 0,
    val selfOccupiedHomeLoanInterest: Long = 0,
    val savingsInterest: Long = 0,
    val educationLoanInterest: Long = 0,
) {
    fun total(): Long =
        standardDeduction +
            hraExemption +
            section80C +
            section80D +
            section80Ccd1B +
            selfOccupiedHomeLoanInterest +
            savingsInterest +
            educationLoanInterest
}

data class TaxVerdict(
    val ruleProvenance: TaxRuleProvenance,
    val recommendedRegime: TaxRegime,
    val annualSavings: Long,
    val oldRegime: RegimeTaxResult,
    val newRegime: RegimeTaxResult,
)

sealed interface TaxCalculationOutcome {
    data class Calculated(
        val verdict: TaxVerdict,
    ) : TaxCalculationOutcome

    data class UnsupportedIncome(
        val sources: Set<UnsupportedIncomeSource>,
    ) : TaxCalculationOutcome
}

data class TaxRules(
    val provenance: TaxRuleProvenance,
    val standardDeduction: Long,
    val oldSlabs: List<TaxSlab>,
    val oldSeniorSlabs: List<TaxSlab>,
    val oldSuperSeniorSlabs: List<TaxSlab>,
    val newSlabs: List<TaxSlab>,
    val oldRegimeRebate: RebateRule,
    val newRegimeRebate: RebateRule,
    val oldRegimeSurchargeBands: List<SurchargeBand>,
    val newRegimeSurchargeBands: List<SurchargeBand>,
)

data class TaxRuleProvenance(
    val financialYear: String,
    val version: String,
    val source: String,
)

data class TaxSlab(
    val upperLimit: Long?,
    val rateBasisPoints: Int,
)

data class RebateRule(
    val taxableIncomeLimit: Long,
    val maximumAmount: Long,
)

data class SurchargeBand(
    val taxableIncomeThreshold: Long,
    val rateBasisPoints: Int,
)

val Fy2026_27Rules = TaxRules(
    provenance = TaxRuleProvenance(
        financialYear = "FY 2026-27",
        version = "2026.1",
        source = "Income-tax Act, 2025",
    ),
    standardDeduction = 75_000,
    oldSlabs = listOf(
        TaxSlab(250_000, 0),
        TaxSlab(500_000, 500),
        TaxSlab(1_000_000, 2_000),
        TaxSlab(null, 3_000),
    ),
    oldSeniorSlabs = listOf(
        TaxSlab(300_000, 0),
        TaxSlab(500_000, 500),
        TaxSlab(1_000_000, 2_000),
        TaxSlab(null, 3_000),
    ),
    oldSuperSeniorSlabs = listOf(
        TaxSlab(500_000, 0),
        TaxSlab(1_000_000, 2_000),
        TaxSlab(null, 3_000),
    ),
    newSlabs = listOf(
        TaxSlab(400_000, 0),
        TaxSlab(800_000, 500),
        TaxSlab(1_200_000, 1_000),
        TaxSlab(1_600_000, 1_500),
        TaxSlab(2_000_000, 2_000),
        TaxSlab(2_400_000, 2_500),
        TaxSlab(null, 3_000),
    ),
    oldRegimeRebate = RebateRule(
        taxableIncomeLimit = 500_000,
        maximumAmount = 12_500,
    ),
    newRegimeRebate = RebateRule(
        taxableIncomeLimit = 1_200_000,
        maximumAmount = 60_000,
    ),
    oldRegimeSurchargeBands = listOf(
        SurchargeBand(5_000_000, 1_000),
        SurchargeBand(10_000_000, 1_500),
        SurchargeBand(20_000_000, 2_500),
        SurchargeBand(50_000_000, 3_700),
    ),
    newRegimeSurchargeBands = listOf(
        SurchargeBand(5_000_000, 1_000),
        SurchargeBand(10_000_000, 1_500),
        SurchargeBand(20_000_000, 2_500),
    ),
)

class TaxCalculator(
    private val rules: TaxRules,
) {
    fun evaluate(profile: AnnualTaxProfile): TaxCalculationOutcome {
        if (profile.unsupportedIncomeSources.isNotEmpty()) {
            return TaxCalculationOutcome.UnsupportedIncome(profile.unsupportedIncomeSources)
        }

        return TaxCalculationOutcome.Calculated(calculate(profile))
    }

    fun calculate(profile: AnnualTaxProfile): TaxVerdict {
        val grossIncome = profile.salary.taxableSalary + profile.savingsInterestIncome
        val oldAppliedDeductions = calculateAppliedDeductions(profile, includeOldRegimeDeductions = true)
        val newAppliedDeductions = calculateAppliedDeductions(profile, includeOldRegimeDeductions = false)
        val newRegimeTaxableIncome = (grossIncome - newAppliedDeductions.total()).coerceAtLeast(0)
        val oldRegimeTaxableIncome = (grossIncome - oldAppliedDeductions.total()).coerceAtLeast(0)
        val oldRegime = calculateRegime(
            oldRegimeTaxableIncome,
            oldSlabsFor(profile.taxpayerAgeGroup),
            rules.oldRegimeRebate,
            rules.oldRegimeSurchargeBands,
            oldAppliedDeductions,
        )
        val newRegime = calculateRegime(
            newRegimeTaxableIncome,
            rules.newSlabs,
            rules.newRegimeRebate,
            rules.newRegimeSurchargeBands,
            newAppliedDeductions,
        )
        val recommendedRegime = if (oldRegime.taxPayable <= newRegime.taxPayable) TaxRegime.OLD else TaxRegime.NEW

        return TaxVerdict(
            ruleProvenance = rules.provenance,
            recommendedRegime = recommendedRegime,
            annualSavings = abs(oldRegime.taxPayable - newRegime.taxPayable),
            oldRegime = oldRegime,
            newRegime = newRegime,
        )
    }

    private fun calculateRegime(
        taxableIncome: Long,
        slabs: List<TaxSlab>,
        rebateRule: RebateRule,
        surchargeBands: List<SurchargeBand>,
        appliedDeductions: AppliedDeductions,
    ): RegimeTaxResult {
        val taxBeforeCess = calculateSlabTax(taxableIncome, slabs)
        val rebate = if (taxableIncome <= rebateRule.taxableIncomeLimit) {
            minOf(taxBeforeCess, rebateRule.maximumAmount)
        } else {
            0
        }
        val taxAfterRebate = taxBeforeCess - rebate
        val surchargeBand = surchargeBands.lastOrNull { taxableIncome > it.taxableIncomeThreshold }
        val surcharge = surchargeBand?.let { band ->
            taxAfterRebate * band.rateBasisPoints / BASIS_POINTS
        } ?: 0
        val taxWithSurcharge = taxAfterRebate + surcharge
        val marginalRelief = surchargeBand?.let { band ->
            calculateMarginalRelief(
                taxableIncome = taxableIncome,
                threshold = band.taxableIncomeThreshold,
                slabs = slabs,
                rebateRule = rebateRule,
                surchargeBands = surchargeBands,
                taxWithSurcharge = taxWithSurcharge,
            )
        } ?: 0
        val taxAfterMarginalRelief = taxWithSurcharge - marginalRelief
        val cess = taxAfterMarginalRelief * CESS_BASIS_POINTS / BASIS_POINTS

        return RegimeTaxResult(
            taxableIncome = taxableIncome,
            taxBeforeCess = taxBeforeCess,
            rebate = rebate,
            surcharge = surcharge,
            marginalRelief = marginalRelief,
            cess = cess,
            taxPayable = taxAfterMarginalRelief + cess,
            appliedDeductions = appliedDeductions,
        )
    }

    private fun calculateAppliedDeductions(
        profile: AnnualTaxProfile,
        includeOldRegimeDeductions: Boolean,
    ): AppliedDeductions {
        if (!includeOldRegimeDeductions) {
            return AppliedDeductions(standardDeduction = rules.standardDeduction)
        }

        return AppliedDeductions(
            standardDeduction = rules.standardDeduction,
            hraExemption = calculateHraExemption(profile),
            section80C = calculate80CDeduction(profile),
            section80D = calculate80DDeduction(profile),
            section80Ccd1B = calculate80Ccd1BDeduction(profile),
            selfOccupiedHomeLoanInterest = calculateSelfOccupiedHomeLoanInterestDeduction(profile),
            savingsInterest = calculateSavingsInterestDeduction(profile),
            educationLoanInterest = profile.deductions.eligibleEducationLoanInterest,
        )
    }

    private fun calculateMarginalRelief(
        taxableIncome: Long,
        threshold: Long,
        slabs: List<TaxSlab>,
        rebateRule: RebateRule,
        surchargeBands: List<SurchargeBand>,
        taxWithSurcharge: Long,
    ): Long {
        val taxAtThreshold = calculateTaxAfterRebate(threshold, slabs, rebateRule)
        val surchargeAtThreshold = taxAtThreshold * surchargeRateAt(threshold, surchargeBands) / BASIS_POINTS
        val maximumTaxWithSurcharge = taxAtThreshold + surchargeAtThreshold + (taxableIncome - threshold)

        return (taxWithSurcharge - maximumTaxWithSurcharge).coerceAtLeast(0)
    }

    private fun calculateTaxAfterRebate(
        taxableIncome: Long,
        slabs: List<TaxSlab>,
        rebateRule: RebateRule,
    ): Long {
        val tax = calculateSlabTax(taxableIncome, slabs)
        val rebate = if (taxableIncome <= rebateRule.taxableIncomeLimit) {
            minOf(tax, rebateRule.maximumAmount)
        } else {
            0
        }

        return tax - rebate
    }

    private fun surchargeRateAt(
        taxableIncome: Long,
        surchargeBands: List<SurchargeBand>,
    ): Long = surchargeBands.lastOrNull {
        taxableIncome > it.taxableIncomeThreshold
    }?.rateBasisPoints?.toLong() ?: 0

    private fun calculateHraExemption(profile: AnnualTaxProfile): Long {
        val salary = profile.salary
        if (profile.annualRentPaid == 0L || salary.houseRentAllowance == 0L) return 0

        val salaryLimit = salary.basicSalary * if (profile.residenceCity.qualifiesForMetroHraLimit) 50 else 40

        return minOf(
            salary.houseRentAllowance,
            salaryLimit / 100,
            (profile.annualRentPaid - salary.basicSalary / 10).coerceAtLeast(0),
        )
    }

    private fun oldSlabsFor(ageGroup: AgeGroup): List<TaxSlab> =
        when (ageGroup) {
            AgeGroup.BELOW_60 -> rules.oldSlabs
            AgeGroup.FROM_60_TO_79 -> rules.oldSeniorSlabs
            AgeGroup.OVER_80 -> rules.oldSuperSeniorSlabs
        }

    private fun calculate80CDeduction(profile: AnnualTaxProfile): Long =
        minOf(
            SECTION_80C_LIMIT,
            profile.salary.employeeProvidentFund + profile.deductions.section80CInvestments,
        )

    private fun calculate80DDeduction(profile: AnnualTaxProfile): Long {
        val selfAndFamilyLimit = if (profile.taxpayerAgeGroup.isSeniorCitizen) {
            SECTION_80D_SENIOR_LIMIT
        } else {
            SECTION_80D_STANDARD_LIMIT
        }
        val parentsLimit = if (profile.parentsAreSeniorCitizens) {
            SECTION_80D_SENIOR_LIMIT
        } else {
            SECTION_80D_STANDARD_LIMIT
        }

        return minOf(profile.deductions.section80DForSelfAndFamily, selfAndFamilyLimit) +
            minOf(profile.deductions.section80DForParents, parentsLimit)
    }

    private fun calculate80Ccd1BDeduction(profile: AnnualTaxProfile): Long =
        minOf(
            profile.deductions.section80Ccd1BNationalPensionSystem,
            SECTION_80CCD_1B_LIMIT,
        )

    private fun calculateSelfOccupiedHomeLoanInterestDeduction(profile: AnnualTaxProfile): Long =
        minOf(
            profile.deductions.selfOccupiedHomeLoanInterest,
            SELF_OCCUPIED_HOME_LOAN_INTEREST_LIMIT,
        )

    private fun calculateSavingsInterestDeduction(profile: AnnualTaxProfile): Long {
        val limit = if (profile.taxpayerAgeGroup == AgeGroup.BELOW_60) {
            SECTION_80TTA_LIMIT
        } else {
            SECTION_80TTB_LIMIT
        }

        return minOf(profile.savingsInterestIncome, limit)
    }

    private fun calculateSlabTax(taxableIncome: Long, slabs: List<TaxSlab>): Long {
        var lowerLimit = 0L
        var remainingIncome = taxableIncome
        var tax = 0L

        for (slab in slabs) {
            val taxableInSlab = slab.upperLimit
                ?.let { upperLimit -> minOf(remainingIncome, upperLimit - lowerLimit) }
                ?: remainingIncome

            tax += taxableInSlab * slab.rateBasisPoints / BASIS_POINTS
            remainingIncome -= taxableInSlab
            if (remainingIncome == 0L) break

            lowerLimit = slab.upperLimit ?: break
        }

        return tax
    }

    private companion object {
        const val BASIS_POINTS = 10_000L
        const val CESS_BASIS_POINTS = 400L
        const val SECTION_80C_LIMIT = 150_000L
        const val SECTION_80D_STANDARD_LIMIT = 25_000L
        const val SECTION_80D_SENIOR_LIMIT = 50_000L
        const val SECTION_80CCD_1B_LIMIT = 50_000L
        const val SELF_OCCUPIED_HOME_LOAN_INTEREST_LIMIT = 200_000L
        const val SECTION_80TTA_LIMIT = 10_000L
        const val SECTION_80TTB_LIMIT = 50_000L
    }
}
