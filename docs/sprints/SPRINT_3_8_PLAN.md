# Sprint 3.8 Plan — Android Release Readiness, R8/ProGuard Verification & Final Sign-Off

**Sprint:** 3.8  
**Title:** Android Release Readiness, R8/ProGuard Verification, Production Manifest Audit & Release Documentation  
**Branch:** `sprint/3.8-release-readiness` (branched from `v3.7-stable` / `c62b9b5c958352a94d69006306037d9d0edcd53c`)  
**Baseline:** `v3.7-stable` (`164/164` tests passing, `0` lint errors, DB `v14`, Backup Schema `14`)  
**Target:** Verified release build configuration, 0 fatal lint issues, complete R8 mapping and shrink verification, 168/168 passing tests, external backup `v3.8-stable`, and user release signing guide.

---

## 1. Objectives

1. **R8 Minification & Resource Shrinking Verification:**
   - Verify `isMinifyEnabled = true` and `isShrinkResources = true` in `app/build.gradle.kts`.
   - Audit `app/proguard-rules.pro` to ensure all Moshi generated adapters, Room database implementations, Media3 services, and entity models are preserved.
   - Execute `:app:minifyReleaseWithR8` and verify generated mapping and configuration outputs (`mapping.txt`, `seeds.txt`, `usage.txt`).
2. **Release Vital Lint Check:**
   - Execute `:app:lintVitalRelease` to verify 0 fatal issues for the release build variant.
3. **Automated Release Readiness Testing:**
   - Implement `Sprint38ReleaseReadinessTest.kt` verifying:
     - Android package ID (`com.aistudio.dinlipi.mxpqvr`), version code (`1`), version name (`1.0`), AppConfig invariants.
     - Room schema completeness (all 14 schema files `1.json` through `14.json` exist and are valid).
     - Privacy audit (share cards never leak `privateNote`, `gratitudeNote`, or `moodLevel`; backup validation strictly rejects out-of-bound data).
     - Authentic Islamic content completeness (114 Surahs, 28 verified Masnun Duas, authentic Jannah archetypes, 64 Bangladesh districts).
4. **Comprehensive Test Suite & Quality Gates:**
   - Execute `:app:testDebugUnitTest` (all 22 test suites, target 168/168 passing).
   - Execute `:app:lintDebug` (0 errors).
   - Execute `:app:assembleDebug` (verified APK).
5. **Release Artifacts & Documentation:**
   - Document Stop Condition #1 (release keystore / credentials required for signed release APK/AAB).
   - Document Stop Condition #3 (physical device manual QA checklist).
   - Create external backup ZIP `dinlipi-sprint-3.8-stable.zip` and manifest.
