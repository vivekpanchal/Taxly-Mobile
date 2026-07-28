# Taxly Mobile

An offline-first Kotlin Multiplatform tax-calculation app for salaried Indian taxpayers. Android is the first release target; iOS follows from the shared codebase.

## Current status

The repository currently contains the tested shared tax-engine foundation. Android and iOS application shells, local scenario storage, Compose screens, and PDF sharing are planned next.

A shared Compose app shell is now present in `composeApp/` and compiles on the JVM. It renders a basic calculation verdict or unsupported-income state using the `shared` engine. Android and iOS targets will reuse this common UI once their platform toolchains are configured.

The engine currently supports FY 2026-27:

- Old versus new regime comparison and recommended regime.
- Standard deduction, slab tax, 4% cess, and 87A rebate behavior.
- Age-sensitive old-regime slabs for standard, senior, and super-senior taxpayers.
- Regime-specific surcharge bands, including the new regime's 25% cap, with marginal relief at surcharge thresholds.
- Rule provenance on every verdict: financial year, version, and source; each regime also reports its applied deductions.
- Explicit unsupported-income outcomes for business/professional, capital-gains, crypto, foreign, and rental income.
- HRA exemption under the old regime, with Delhi, Mumbai, Chennai, and Kolkata as the only metro cities.
- Combined EPF and 80C investment deductions, capped at Rs. 1.5 lakh.
- 80D deductions whose parent limit is based on the parents' senior-citizen status.
- 80CCD(1B) NPS, self-occupied home-loan interest, 80TTA/80TTB savings interest, and eligible education-loan-interest deductions under the old regime.

## Project structure

```text
shared/
  src/commonMain/  Shared tax domain and calculation engine
  src/commonTest/  Behavior-focused tax calculation tests
composeApp/
  src/commonMain/  Shared Compose app shell
```

`TaxCalculator` is a pure shared Kotlin API. It has no network, database, or UI dependency, so calculations remain available offline and can be reused by the Android and iOS apps.

## Open in Android Studio

1. Open `E:\PersonalProjects\Taxly-Mobile` in the latest stable Android Studio.
2. Allow Gradle to sync.
3. Run the shared engine tests from the Gradle panel, or use:

```powershell
.\gradlew.bat :shared:jvmTest
.\gradlew.bat :composeApp:compileKotlinJvm
```

The current development machine does not have an Android SDK configured, so the shared engine is validated through its JVM KMP target. Android and iOS targets will be added as the app-shell phase begins.

The Android launcher is wired behind a Gradle property to keep the JVM build usable on machines without an Android SDK. After configuring an SDK in Android Studio, enable it with:

```powershell
.\gradlew.bat -PenableAndroidTarget=true :composeApp:assembleDebug
```

## Development approach

Tax behavior is implemented test-first in small vertical slices. Tests assert observable calculation outcomes rather than private implementation details. Current coverage includes regime comparison, zero-tax rebate, HRA, 80C/EPF, and parent-age-aware 80D outcomes.

## Scope boundaries

The first release is local-only and does not include login, cloud sync, Form-16 upload, ITR filing, business/professional income, capital gains, rental income, foreign income, or crypto income.
