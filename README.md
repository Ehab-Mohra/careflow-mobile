# CareFlow Mobile

![CareFlow Mobile CI](https://github.com/Ehab-Mohra/careflow-mobile/actions/workflows/android-ci.yml/badge.svg)

A small Android app (Java) with the appointment booking rules of **CareFlow**, our hospital management and appointment booking system. It is used for the **Week 5 CI/CD homework** of the Practical Software Engineering course.

**Student:** Ehab Maher Ali Mohra (120259246)

The app contains:
- **SlotGenerator** – turns a doctor's working hours into time slots (User Story 4)
- **BookingService** – books a slot, prevents double booking, lists a patient's appointments and cancels them (User Stories 5, 6 and 9)
- **35 JUnit tests** for these rules

```
careflow-mobile/
├── .github/
│   ├── workflows/android-ci.yml     # the CI pipeline
│   └── scripts/check_coverage.py    # fails the build if coverage < 70%
├── app/
│   ├── build.gradle.kts             # Android, Lint and JaCoCo settings
│   └── src/
│       ├── main/java/com/careflow/mobile/          # MainActivity + booking package
│       └── test/java/com/careflow/mobile/booking/  # unit tests
├── docs/                            # screenshots of the pipeline
└── gradlew                          # Gradle wrapper (Gradle 8.11.1)
```

---

## CI/CD Pipeline

### Pipeline overview

The pipeline is a GitHub Actions workflow in `.github/workflows/android-ci.yml`. It runs automatically and checks every change in four ordered jobs. The jobs are linked with `needs`, so a job only starts when the job before it has passed.

```mermaid
flowchart LR
    A[Push or Pull Request] --> B[1. Lint]
    B --> C1[2. Unit tests + coverage<br/>JDK 17]
    B --> C2[2. Unit tests + coverage<br/>JDK 21]
    C1 --> D[3. Build debug APK]
    C2 --> D
    D --> E[4. Discord alert<br/>optional]
```

| Setting | Value |
|---|---|
| Triggers | `push` to `main` or `develop`, `pull_request` to `main`, and manual run (`workflow_dispatch`) |
| Runner | `ubuntu-latest` |
| Java | Temurin JDK 17 (and JDK 21 in the test matrix) |
| Cache | Gradle dependencies are cached by `actions/setup-java` (`cache: gradle`) |
| Matrix | Unit tests run on JDK 17 and JDK 21 at the same time |
| Concurrency | A new push to the same branch cancels the older run |

### Stage descriptions

| # | Job | What it does | The job fails when | Output (artifact) |
|---|---|---|---|---|
| 1 | **Lint** | Runs Android Lint (`./gradlew lintDebug`) to check code quality and Android best practices | Lint finds an error | `lint-report` (HTML + XML) |
| 2 | **Unit tests + coverage** | Runs the JUnit tests (`testDebugUnitTest`), creates a JaCoCo coverage report (`createDebugUnitTestCoverageReport`), then `check_coverage.py` checks the line coverage | A test fails, or line coverage is below **70%** | `test-report-jdk17/21`, `coverage-report-jdk17/21` |
| 3 | **Build debug APK** | Builds the app (`./gradlew assembleDebug`) | The app does not compile | `careflow-mobile-debug-apk` (`app-debug.apk`) |
| 4 | **Discord alert** | Sends the result of the run to a Discord channel | Never blocks the pipeline; it is skipped when no webhook secret is set | – |

The coverage percentage is also written to the **summary page** of each run.

### How to run locally

You need **JDK 17 or newer** and the **Android SDK** (Android Studio installs both).

**With Android Studio:** File → Open → choose the `careflow-mobile` folder, wait for Gradle sync, then press Run.

**From the terminal** (on Windows use `gradlew.bat` instead of `./gradlew`):

```bash
# 1. Code quality
./gradlew lintDebug

# 2. Unit tests + coverage report
./gradlew testDebugUnitTest createDebugUnitTestCoverageReport
python3 .github/scripts/check_coverage.py 70

# 3. Build the debug APK
./gradlew assembleDebug
```

If Gradle cannot find the Android SDK, create a `local.properties` file with `sdk.dir=<path to your Android SDK>` (this file is not committed).

| Report | Location |
|---|---|
| Lint | `app/build/reports/lint-results-debug.html` |
| Tests | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Coverage | `app/build/reports/coverage/test/debug/index.html` |
| APK | `app/build/outputs/apk/debug/app-debug.apk` |

### Secrets setup guide

**Golden rule: no password or key is ever written in the code.** Secrets are saved in GitHub and read by the workflow as `${{ secrets.NAME }}`.

The pipeline needs **no secrets to pass**. One optional secret is used:

| Secret | Used for | Required? |
|---|---|---|
| `DISCORD_WEBHOOK` | Sends the pipeline result to a Discord channel | No |

**How to add a secret:**
1. In GitHub open the repository → **Settings** → **Secrets and variables** → **Actions**
2. Click **New repository secret**
3. Enter the name (for example `DISCORD_WEBHOOK`) and the value, then click **Add secret**

**How to get the Discord webhook URL:** in Discord open the server → **Server Settings** → **Integrations** → **Webhooks** → **New Webhook** → choose the channel → **Copy Webhook URL**.

**For a future signed release APK** the same way would be used for `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Keystore files (`*.jks`, `*.keystore`) are listed in `.gitignore`, so they can never be committed by mistake.

---

## Results

All successful runs on `main`: [Actions → CareFlow Mobile CI](https://github.com/Ehab-Mohra/careflow-mobile/actions/workflows/android-ci.yml?query=branch%3Amain+is%3Asuccess)

**Successful pipeline**

![Successful pipeline](docs/pipeline-success.png)

**Test results**

![Test results](docs/test-results.png)

**Code coverage report**

![Code coverage](docs/coverage-report.png)
