package com.taxly.mobile.tax

import kotlin.test.Test
import kotlin.test.assertEquals

class TaxCalculatorTest {
    @Test
    fun `a salaried user receives a new regime verdict when it lowers tax`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(TaxRegime.NEW, verdict.recommendedRegime)
        assertEquals(343_200L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
        assertEquals(192_400L, verdict.annualSavings)
    }

    @Test
    fun `a user below the new regime rebate threshold owes zero tax`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_000_000,
                basicSalary = 400_000,
                houseRentAllowance = 200_000,
                employeeProvidentFund = 0,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(TaxRegime.NEW, verdict.recommendedRegime)
        assertEquals(0L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a Delhi renter receives the metro HRA exemption only under the old regime`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            residenceCity = ResidenceCity.DELHI,
            annualRentPaid = 264_000,
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(283_296L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a user receives one capped 80C deduction for EPF and investments`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 86_400,
            ),
            deductions = Deductions(
                section80CInvestments = 100_000,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(296_400L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a user can claim the senior-parent 80D limit independently of their own age`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            taxpayerAgeGroup = AgeGroup.BELOW_60,
            parentsAreSeniorCitizens = true,
            deductions = Deductions(
                section80DForSelfAndFamily = 25_000,
                section80DForParents = 50_000,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(319_800L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a senior citizen receives the senior old-regime slab threshold`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 900_000,
                basicSalary = 360_000,
                houseRentAllowance = 180_000,
                employeeProvidentFund = 0,
            ),
            taxpayerAgeGroup = AgeGroup.FROM_60_TO_79,
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(78_000L, verdict.oldRegime.taxPayable)
    }

    @Test
    fun `a super senior citizen receives the super-senior old-regime slab threshold`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 900_000,
                basicSalary = 360_000,
                houseRentAllowance = 180_000,
                employeeProvidentFund = 0,
            ),
            taxpayerAgeGroup = AgeGroup.OVER_80,
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(67_600L, verdict.oldRegime.taxPayable)
    }

    @Test
    fun `a user receives the 80CCD 1B NPS deduction capped at fifty thousand`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            deductions = Deductions(
                section80Ccd1BNationalPensionSystem = 70_000,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(327_600L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a user receives the self-occupied home-loan interest deduction capped at two lakh`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            deductions = Deductions(
                selfOccupiedHomeLoanInterest = 250_000,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(280_800L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a taxpayer below sixty receives the 80TTA savings-interest deduction capped at ten thousand`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            savingsInterestIncome = 20_000,
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(346_320L, verdict.oldRegime.taxPayable)
        assertEquals(154_960L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a senior citizen receives the 80TTB savings-interest deduction capped at fifty thousand`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            taxpayerAgeGroup = AgeGroup.FROM_60_TO_79,
            savingsInterestIncome = 70_000,
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(346_840L, verdict.oldRegime.taxPayable)
        assertEquals(165_360L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a user receives their eligible education-loan interest deduction under the old regime`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 1_800_000,
                basicSalary = 720_000,
                houseRentAllowance = 360_000,
                employeeProvidentFund = 0,
            ),
            deductions = Deductions(
                eligibleEducationLoanInterest = 240_000,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(268_320L, verdict.oldRegime.taxPayable)
        assertEquals(150_800L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a user just above the old-regime surcharge threshold receives marginal relief`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 5_076_000,
                basicSalary = 2_030_400,
                houseRentAllowance = 1_015_200,
                employeeProvidentFund = 0,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(1_366_040L, verdict.oldRegime.taxPayable)
    }

    @Test
    fun `a user just above the new-regime twenty-five-percent surcharge threshold receives marginal relief`() {
        val profile = AnnualTaxProfile(
            salary = SalaryIncome(
                taxableSalary = 20_076_000,
                basicSalary = 8_030_400,
                houseRentAllowance = 4_015_200,
                employeeProvidentFund = 0,
            ),
        )

        val verdict = TaxCalculator(Fy2026_27Rules).calculate(profile)

        assertEquals(6_674_720L, verdict.newRegime.taxPayable)
    }

    @Test
    fun `a verdict identifies the financial year and rule version used for its calculation`() {
        val verdict = TaxCalculator(Fy2026_27Rules).calculate(
            AnnualTaxProfile(
                salary = SalaryIncome(
                    taxableSalary = 1_800_000,
                    basicSalary = 720_000,
                    houseRentAllowance = 360_000,
                    employeeProvidentFund = 0,
                ),
            ),
        )

        assertEquals("FY 2026-27", verdict.ruleProvenance.financialYear)
        assertEquals("2026.1", verdict.ruleProvenance.version)
    }

    @Test
    fun `an old-regime result explains the deductions it applied`() {
        val verdict = TaxCalculator(Fy2026_27Rules).calculate(
            AnnualTaxProfile(
                salary = SalaryIncome(
                    taxableSalary = 1_800_000,
                    basicSalary = 720_000,
                    houseRentAllowance = 360_000,
                    employeeProvidentFund = 86_400,
                ),
                deductions = Deductions(
                    section80CInvestments = 100_000,
                    section80Ccd1BNationalPensionSystem = 60_000,
                ),
            ),
        )

        assertEquals(75_000L, verdict.oldRegime.appliedDeductions.standardDeduction)
        assertEquals(150_000L, verdict.oldRegime.appliedDeductions.section80C)
        assertEquals(50_000L, verdict.oldRegime.appliedDeductions.section80Ccd1B)
        assertEquals(0L, verdict.newRegime.appliedDeductions.section80C)
    }

    @Test
    fun `a profile with rental income receives an unsupported-income outcome instead of a tax verdict`() {
        val outcome = TaxCalculator(Fy2026_27Rules).evaluate(
            AnnualTaxProfile(
                salary = SalaryIncome(
                    taxableSalary = 1_800_000,
                    basicSalary = 720_000,
                    houseRentAllowance = 360_000,
                    employeeProvidentFund = 0,
                ),
                unsupportedIncomeSources = setOf(UnsupportedIncomeSource.RENTAL),
            ),
        )

        assertEquals(
            setOf(UnsupportedIncomeSource.RENTAL),
            (outcome as TaxCalculationOutcome.UnsupportedIncome).sources,
        )
    }
}
