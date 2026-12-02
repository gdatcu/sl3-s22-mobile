# SL3 – Sesiunea 22 (Bonus): Testare automată mobilă cu Appium (hapifyMe Android)

Proiect Maven de testare **mobilă** (Appium + TestNG) pentru aplicația Android **hapifyMe**
(`com.qualiadept.hapifyme`), folosit în **Curs 22 – Material auxiliar, Capitolul 4 (Bonus)**.
Aplicația vorbește cu același API testat în `sl3-s22-practice`: `https://apps.qualiadept.eu/hapifyme/api/v1`.

- Aplicația sub test (APK): [hapifyMe Android v1.0.0 (Build 2)](https://github.com/gdatcu/hapifyMe/releases/tag/mobile-v1.0.0)
- Codul sursă al aplicației: [gdatcu/hapifyMe → `mobile/`](https://github.com/gdatcu/hapifyMe/tree/test-hapifyme/mobile)

## Structura proiectului

```
sl3-s22-mobile/
├── pom.xml                          (Appium java-client 10.1.1 + TestNG 7.8.0, Java 21)
├── .github/
│   └── workflows/
│       └── mobile-regression.yml    (GitHub Actions + emulator Android – Capitolul 4.9)
├── apps/
│   └── README.md                    (aici pui APK-ul – nu intră în Git)
└── src/test/java/ro/hapifyme/mobile/
    ├── base/
    │   └── BaseMobileTest.java      (sesiunea Appium + screenshot la eșec)
    ├── screens/                     (Screen Object Model)
    │   ├── LoginScreen.java
    │   └── FeedScreen.java
    └── tests/
        ├── LoginMobileTest.java
        ├── SessionMobileTest.java
        └── PostMobileTest.java
```

| Test | Grup TestNG | Ce verifică | Are nevoie de credențiale? |
|------|-------------|-------------|----------------------------|
| `LoginMobileTest.validLoginOpensFeed` | smoke, regression | Login valid → apare tab-ul **Feed** | **Da** |
| `LoginMobileTest.emptyFieldsShowValidationMessage` | regression | **Sign In** fără date → mesaj de validare | Nu |
| `LoginMobileTest.wrongPasswordKeepsUserOnLogin` | regression | Parolă greșită → rămânem pe Login | **Da** (userul) |
| `SessionMobileTest.userStaysLoggedInAfterRestart` | regression | Token-ul JWT rezistă la restartul aplicației | **Da** |
| `PostMobileTest.userCanPublishTextPost` | smoke, regression | Publicare postare → *Your post was published!* | **Da** |

## Pregătirea mediului (o singură dată)

1. **Android Studio** → SDK Manager: *Platform-Tools*, *Android Emulator*, o platformă recentă.
2. **Device Manager** → emulator **Pixel 8, API 35, Google APIs, x86_64** (pe Apple Silicon: `arm64-v8a`).
3. Variabila `ANDROID_HOME` (Windows: `C:\Users\<user>\AppData\Local\Android\Sdk`) și în `Path`:
   `%ANDROID_HOME%\platform-tools`, `%ANDROID_HOME%\emulator`. Verifică: `adb devices`.
4. **Node.js 22** + Appium 3 și driverul Android:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   appium driver doctor uiautomator2
   ```
5. Descarcă APK-ul în `apps/`:
   [`hapifyMe-v1.0.0-build2.apk`](https://github.com/gdatcu/hapifyMe/releases/download/mobile-v1.0.0/hapifyMe-v1.0.0-build2.apk)

## Rulare locală

Pornește emulatorul și, într-un terminal separat, serverul Appium (`appium` → `http://127.0.0.1:4723`).
Credențialele **nu** se scriu niciodată în cod – le dai prin variabile de mediu (același user ca la testele API).

**PowerShell (Windows):**
```powershell
$env:HAPIFY_USER="userul_tău"; $env:HAPIFY_PASS="parola_ta"; mvn clean test -Dgroups=smoke
```

**Bash (Linux / macOS):**
```bash
HAPIFY_USER="userul_tău" HAPIFY_PASS="parola_ta" mvn clean test -Dgroups=regression
```

**IntelliJ:** Run → Edit Configurations… → Environment variables:
`HAPIFY_USER=userul_tău;HAPIFY_PASS=parola_ta`

Parametri utili:

| Parametru | Implicit | Exemplu |
|-----------|----------|---------|
| `-Dgroups` | toate testele | `smoke`, `regression` |
| `-Dapp.path` | `apps/hapifyMe-v1.0.0-build2.apk` | `-Dapp.path=apps/hapifyMe-v1.0.1-build3.apk` (build nou) |
| `-Dappium.url` | `http://127.0.0.1:4723` | un server Appium de pe altă mașină |

La un test picat, captura de ecran ajunge în `target/screenshots/<numeTest>.png`.

## GitHub Actions (Capitolul 4.9)

1. Settings → Secrets and variables → Actions → **New repository secret**:
   `HAPIFY_USER` și `HAPIFY_PASS`.
2. **push** pe `main` → rulează grupul `smoke`; în fiecare noapte (03:00 UTC) sau din
   Actions → *hapifyMe Mobile Regression* → **Run workflow** → rulează grupul `regression`.
3. Workflow-ul pornește un emulator Android (API 34, Pixel 6) cu
   [`reactivecircus/android-emulator-runner`](https://github.com/ReactiveCircus/android-emulator-runner),
   instalează Appium + UiAutomator2 și descarcă APK-ul din Releases.
4. La final, descarcă artefactul `mobile-test-results`: rapoartele surefire, capturile de ecran și `appium.log`.

> Fără secrete, testele care fac login pică – singurul test care trece este cel cu câmpuri goale
> (grupul `regression`).

## Note pentru tester 🕵️

- **Locatori:** build-ul 1.0.0 nu are `testID` / `accessibilityLabel` pe elemente, așa că folosim
  `UiSelector` pe clasă + index și pe textul vizibil. Verifică-i în **Appium Inspector** și cere
  dezvoltatorilor identificatori stabili (ajută și accesibilitatea / TalkBack).
- **Arhitectură APK:** build-ul conține doar biblioteci **ARM** (`arm64-v8a`, `armeabi-v7a`).
  Pe emulatoare `x86_64` cu **API 30+** (Google APIs) rulează prin traducere, dar mai lent;
  pe imagini mai vechi apare `INSTALL_FAILED_NO_MATCHING_ABIS`.
- **Fără `Thread.sleep`:** în CI emulatorul e mai lent – mărește timeout-ul din `WebDriverWait`.
