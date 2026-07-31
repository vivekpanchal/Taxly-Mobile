# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Taxly Mobile is an offline-first Kotlin Multiplatform app that compares the Indian old vs. new income-tax regimes for salaried taxpayers and recommends the cheaper one. Android is the first release target; iOS will reuse the same shared code. The project is in an early, tax-engine-first phase: `shared/` has a tested calculation engine, and `composeApp/` has a Compose UI shell that consumes it. There is no persistence, network, auth, or PDF export yet.

## Module structure

- `shared/` — Kotlin Multiplatform module with no UI, network, or database dependency. `src/commonMain` holds the tax domain model and `TaxCalculator`; `src/commonTest` holds behavior-focused calculation tests. This module must stay a pure, side-effect-free Kotlin API so calculations work fully offline and are reusable from any platform target.
- `composeApp/` — Compose Multiplatform UI shell that depends on `:shared`. `src/commonMain` holds the shared Compose screens/components/theme; `src/androidMain` holds the Android `MainActivity` and manifest.

Both modules currently build a `jvm()` target unconditionally; the Android target is opt-in (see below).

## Common commands

The project uses the Gradle wrapper (`gradlew`/`gradlew.bat`). No Android SDK is assumed to be configured by default, so day-to-day development targets the JVM.

```bash
# Run the shared tax-engine test suite (primary feedback loop)
./gradlew :shared:jvmTest

# Run a single test class or method
./gradlew :shared:jvmTest --tests "com.taxly.mobile.tax.TaxCalculatorTest"
./gradlew :shared:jvmTest --tests "com.taxly.mobile.tax.TaxCalculatorTest.a salaried user receives a new regime verdict when it lowers tax"

# Compile the Compose UI shell against the JVM target (no SDK required)
./gradlew :composeApp:compileKotlinJvm
```

On Windows use `gradlew.bat` in place of `./gradlew`.

### Android target

`enableAndroidTarget=true` is set in `gradle.properties`, so the Android target/plugins are applied by default whenever an Android SDK is available (e.g. inside Android Studio). Both `build.gradle.kts` files gate all Android-specific configuration (the `androidTarget()` source set, `com.android.application`/`com.android.library` plugins, manifest/namespace/SDK config) behind this flag — `if (enableAndroidTarget) { ... }`. To build the Android app explicitly:

```bash
./gradlew -PenableAndroidTarget=true :composeApp:assembleDebug
```

If you add code that only makes sense with an Android SDK present, keep it behind this same flag pattern so the JVM-only build path keeps working on machines without an SDK configured.

## Architecture: the tax engine (`shared`)

All tax logic lives in `TaxCalculator.kt` and follows one shape:

1. **Input**: `AnnualTaxProfile` — salary breakdown, city, age group, deduction inputs, and any `UnsupportedIncomeSource`s (business/professional, capital gains, crypto, foreign, rental).
2. **Rules**: `TaxRules` is a plain data table (slabs, rebate, surcharge bands, standard deduction) for one financial year, with a `TaxRuleProvenance` (financial year, version, source) attached. `Fy2026_27Rules` is the current instance. Adding a new financial year means adding a new `TaxRules` value, not branching inside `TaxCalculator`.
3. **Evaluation**: `TaxCalculator.evaluate(profile)` returns a `TaxCalculationOutcome`, either `UnsupportedIncome` (if any unsupported income source is set — checked before any calculation) or `Calculated(TaxVerdict)`.
4. **Output**: `TaxVerdict` carries both regimes' full `RegimeTaxResult` (taxable income, tax, rebate, surcharge, marginal relief, cess, final tax payable, and `AppliedDeductions` actually used) plus the recommended regime and the annual savings from choosing it. Every verdict carries its `TaxRuleProvenance` so callers can tell which year/version of rules produced it.

Key mechanics to know before changing this file:

- Old and new regime deductions are computed independently (`calculateAppliedDeductions` with `includeOldRegimeDeductions` true/false) — the new regime only ever gets the standard deduction; all other deductions (HRA, 80C, 80D, 80CCD(1B), home loan interest, savings interest, education loan interest) are old-regime-only.
- Deduction limits are capped inline in their respective `calculate*Deduction` methods against the constants in the `companion object` (e.g. `SECTION_80C_LIMIT`, `SECTION_80D_SENIOR_LIMIT`). EPF and 80C investments share a single combined 80C cap.
- 80D uses independent limits for self/family vs. parents, each based on that group's own senior-citizen status — the taxpayer's own age group does not affect the parents' limit.
- Slab tax (`calculateSlabTax`), rebate, surcharge, and marginal relief are all computed generically from the `TaxRules` data rather than hardcoded per regime — `calculateRegime` is shared by both the old and new regime paths, parameterized by slabs/rebate/surcharge bands.
- Marginal relief is recomputed at the surcharge threshold (`calculateMarginalRelief`) to ensure post-surcharge tax growth never exceeds the increase in taxable income past the threshold.
- Money is represented as `Long` (integer rupees); percentages/rates are expressed as integer basis points (`rateBasisPoints`, `BASIS_POINTS = 10_000`) to avoid floating-point tax math.

## Architecture: the UI shell (`composeApp`)

- `TaxInputState` (in `composeApp`, not `shared`) holds raw string form inputs and converts them to a `shared` `AnnualTaxProfile` via `toAnnualTaxProfile()`. String inputs are sanitized with `String.toLongOrZero()` (strips non-digits). This is the seam between free-text UI fields and the strict `Long`-typed domain model — keep new form fields following this string-in/`Long`-out pattern.
- `TaxlyApp` is the composition root: it owns a `TaxInputState` as `remember { mutableStateOf(...) }`, recomputes `TaxCalculator(Fy2026_27Rules).evaluate(...)` whenever state changes, and renders either `HeroVerdictCard` or `UnsupportedIncomeCard` depending on the outcome, followed by preset selection, an optimization tip card, and the tabbed input form.
- `ui/components/` holds one composable per card/section (e.g. `HeroVerdictCard`, `DeductionOptimizationCard`, `TabbedFormSection`, `SalaryPresetsRow`). `TabbedFormSection` switches between `FormTab` values (`SALARY`, `RENT`, `DEDUCTIONS`, `PROFILE`) declared in `TaxInputState.kt`.
- `ui/theme/TaxlyTheme.kt` defines the color palette (indigo primary, emerald for savings, rose for old-regime, amber for tips) as top-level `Color` constants plus a `lightColorScheme` — reuse these constants rather than introducing new hardcoded colors.
- `formatInr()` (in `TaxInputState.kt`) formats rupee amounts with Indian-style digit grouping (last 3 digits, then groups of 2) — use it for any new rupee display rather than reimplementing formatting.

## Testing conventions

- Tests live in `shared/src/commonTest` and use `kotlin.test` (`@Test`, `assertEquals`) — no other test framework is wired in.
- Test names are backtick-quoted full sentences describing observable behavior (e.g. `` `a Delhi renter receives the metro HRA exemption only under the old regime` ``), not method-name-style. Follow this style for new tests.
- Tests assert on final `TaxVerdict`/`RegimeTaxResult` fields (e.g. `taxPayable`, `recommendedRegime`, `annualSavings`), not on private calculation internals. When adding a new tax rule or deduction, add a new behavior-focused test rather than unit-testing a private helper directly.
- Development is test-first in small vertical slices: land a failing test for one observable tax outcome, then implement it.

## Scope boundaries (do not implement without explicit direction)

The first release is intentionally local-only. Do not add login/auth, cloud sync, Form-16 upload, ITR filing, or support for business/professional income, capital gains, rental income, foreign income, or crypto income — these currently route through `UnsupportedIncomeSource` and must keep returning `TaxCalculationOutcome.UnsupportedIncome` rather than being calculated.
