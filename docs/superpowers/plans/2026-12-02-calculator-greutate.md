# Calculator Greutate — plan de implementare

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Aplicație Android (Kotlin, Compose) care calculează greutatea elementelor pentru 8 secțiuni, cu materiale editabile și listă de estimare, livrată ca .apk semnat din GitHub Actions.

**Architecture:** Două module Gradle. `core` = Kotlin JVM pur (formule, validări, materiale, listă, export, codec de stocare), testat cu JUnit 4 — rulează și local, printr-un harness fără Maven. `app` = Android/Compose, subțire: UI + ViewModel + SharedPreferences, consumă doar API-ul din `core`.

**Tech Stack:** Gradle 8.14.3 (wrapper), AGP 8.7.3, Kotlin 2.0.21 (+ plugin compose 2.0.21), Compose BOM 2024.12.01, Material 3, activity-compose 1.9.3, lifecycle-viewmodel-compose 2.8.7, JUnit 4.13.2, JDK 17 în CI.

**Spec:** `docs/superpowers/specs/2026-12-02-calculator-greutate-design.md`

## Global Constraints

- applicationId / pachet: `ro.rusu.greutate`; pachet core: `ro.rusu.greutate.core`.
- minSdk 26, targetSdk 35, compileSdk 35.
- Interfața în limba română, cu diacritice (ă, â, î, ș, ț).
- Unități: toate cotele și lungimea L în mm; densitate kg/m³; rezultat kg și kg/m.
- Afișare numere: virgulă zecimală, punct pentru mii (ex. `1.234,56`). Intrare: acceptă virgulă și punct.
- Fără internet: aplicația nu cere permisiunea INTERNET.
- Mediu local: Google Maven/Maven Central sunt blocate. `./gradlew` NU rulează local; compilarea Android și testele Gradle rulează doar în CI. Testele din `core` se rulează local cu `tools/localtest/run.sh`.
- Commit-urile se termină cu liniile:
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>` și
  `Claude-Session: https://claude.ai/code/session_014JxZ4rmyUTwqCJhyF3SojX`
- Push: `git -c push.negotiate=true push origin main`.

## Review Focus

1. Câmp gol sau „6,” la jumătatea tastării → niciun crash, niciun rezultat, fără mesaj de eroare agresiv (doar „Introdu o valoare mai mare decât 0” sub câmpul gol după ce a fost atins). Test: `parseNumber` în Task 3.
2. Virgulă zecimală („2,5”) și spații („ 80 ”) → acceptate. Test: Task 3.
3. Materialul editat sau șters după ce rânduri au fost adăugate în listă → rândurile își păstrează numele și densitatea. Test: Task 4 (`EstimateItem` stochează densitatea, nu id-ul).
4. Date salvate corupte sau dintr-o versiune veche → aplicația pornește cu materialele implicite / listă goală, fără crash. Test: Task 4 (`decode*` întoarce null).
5. Ștergerea materialului selectat în calculator → selecția trece pe primul material; lista de materiale nu poate rămâne goală (butonul de ștergere lipsește la ultimul). Test: `Materials.remove` în Task 3.

---

### Task 1: Schelet proiect, CI, semnare, harness local

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*` (generate cu `gradle wrapper --gradle-version 8.14.3 --offline` într-un dir temporar, apoi copiate), `.gitignore`
- Create: `core/build.gradle.kts` (plugin `org.jetbrains.kotlin.jvm`, jvmToolchain 17, testImplementation junit 4.13.2), `core/src/main/kotlin/ro/rusu/greutate/core/Version.kt` (`const val CORE_VERSION = "1"`), `core/src/test/kotlin/ro/rusu/greutate/core/SmokeTest.kt`
- Create: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/kotlin/ro/rusu/greutate/MainActivity.kt` (afișează `Text("Calculator Greutate")`), `app/src/main/res/values/strings.xml` (`app_name` = „Calculator Greutate”), `app/release.keystore`
- Create: `.github/workflows/build.yml`
- Create: `tools/localtest/run.sh`, `tools/localtest/shim/Junit.kt`, `tools/localtest/Runner.kt`, `tools/ci-status.sh`

**Interfaces:**
- Produces: comanda `tools/localtest/run.sh` (exit 0 = toate testele din `core/src/test` trec); `tools/ci-status.sh` (așteaptă ultimul run de pe `main`, tipărește `success` sau adnotările de eroare, exit ≠ 0 la eșec); artifact CI `calculator-greutate-apk`.

- [ ] **Step 1: Harness local.** `shim/Junit.kt` definește în pachetele `org.junit` exact: adnotarea `@Test` (RUNTIME, FUNCTION) și `object Assert` cu `assertEquals(expected: Any?, actual: Any?)`, `assertEquals(expected: Double, actual: Double, delta: Double)`, `assertTrue(c: Boolean)`, `assertFalse(c: Boolean)`, `assertNull(v: Any?)`, `assertNotNull(v: Any?)` (aruncă `AssertionError` cu mesaj). Funcțiile din `Assert` au `@JvmStatic`. Testele din `core` folosesc DOAR acestea, cu importuri explicite (`import org.junit.Test`, `import org.junit.Assert.assertEquals` etc. — fără `Assert.*`, pe care Kotlin nu îl permite pentru `object`), astfel încât aceleași surse compilează și cu shim-ul, și cu JUnit 4 real în CI. `Runner.kt` găsește prin reflecție toate clasele din dir-ul compilat care au metode cu `@org.junit.Test`, le instanțiază, rulează, tipărește `PASS/FAIL nume` și `N passed, M failed`, exit 1 la eșec. `run.sh` compilează cu compilatorul din `/opt/gradle/lib` (cp = toate `kotlin-*.jar`, `trove4j*`, `annotations-*`, `kotlinx-coroutines-core-jvm*`; `-no-stdlib -cp kotlin-stdlib-2.0.21.jar`) sursele `core/src/main` + `core/src/test` + shim + runner, apoi rulează runner-ul.
- [ ] **Step 2: SmokeTest** `fun coreVersionIsSet() { assertEquals("1", CORE_VERSION) }`. Rulează `tools/localtest/run.sh` → așteptat `1 passed, 0 failed`.
- [ ] **Step 3: Gradle.** `settings.gradle.kts`: pluginManagement cu `google()`, `mavenCentral()`, `gradlePluginPortal()`; `include(":core", ":app")`. `app` depinde de `project(":core")`; compose activat; `signingConfigs.release` cu `app/release.keystore`, alias `greutate`, parole citite din env `KEYSTORE_PASSWORD` cu fallback la `greutate-release` (aceeași pentru key și store); `buildTypes.release` semnat, `isMinifyEnabled = false`. `versionCode` = env `GITHUB_RUN_NUMBER` (fallback 1), `versionName` = `"1.0.<versionCode>"`.
- [ ] **Step 4: Keystore.** `keytool -genkeypair -keystore app/release.keystore -alias greutate -keyalg RSA -keysize 2048 -validity 10000 -storepass greutate-release -keypass greutate-release -dname "CN=Calculator Greutate, C=RO"`.
- [ ] **Step 5: Workflow** `build.yml`: pe push la `main` și pe tag `v*`; `actions/checkout@v4`, `actions/setup-java@v4` (temurin 17), `gradle/actions/setup-gradle@v4`; rulează `./gradlew :core:test :app:assembleRelease 2>&1 | tee build.log`, cu `set -o pipefail`; la eșec un pas care transformă liniile relevante în adnotări: `grep -E '^e: |FAILED|error:|Exception' build.log | head -40 | sed 's/^/::error::/'`; încarcă `app/build/outputs/apk/release/app-release.apk` ca artifact `calculator-greutate-apk`; pe tag `v*` creează GitHub Release cu apk-ul (`softprops/action-gh-release@v2`, `permissions: contents: write`).
- [ ] **Step 6: `tools/ci-status.sh`**: prin `curl` la `https://api.github.com/repos/CatalinRusu91/calculator-greutate/actions/runs?branch=main&per_page=1` așteaptă (poll 20 s, max 15 min) ca `head_sha` să fie `git rev-parse HEAD` și `status` = `completed`; tipărește `conclusion`; la eșec ia `check_suite_url` → check-runs → `/annotations` și tipărește mesajele. Parsare JSON cu `python3 -c`.
- [ ] **Step 7: Commit + push**, apoi `tools/ci-status.sh` → așteptat `success` și artifact prezent. La eșec: citește adnotările, corectează, repetă.

### Task 2: Secțiuni, arii și validări (`core`)

**Files:**
- Create: `core/src/main/kotlin/ro/rusu/greutate/core/Section.kt`
- Test: `core/src/test/kotlin/ro/rusu/greutate/core/SectionTest.kt`

**Interfaces:**
- Produces:
  - `enum class Dim(val symbol: String) { A("A"), B("B"), D("D"), H("H"), T("t"), TW("tw"), TF("tf") }`
  - `enum class SectionType(val label: String, val dims: List<Dim>)`: `PLATE("Placă", [B,T])`, `ROUND_BAR("Bară rotundă", [D])`, `ROUND_TUBE("Țeavă rotundă", [D,T])`, `RECT_TUBE("Țeavă rectangulară", [B,H,T])`, `ANGLE("Cornier", [A,B,T])`, `CHANNEL("Profil U", [H,B,T])`, `I_BEAM("Profil I", [H,B,TW,TF])`, `T_BEAM("Profil T", [B,H,TW,TF])`
  - `sealed interface AreaResult { data class Ok(val mm2: Double) : AreaResult; data class Invalid(val dim: Dim, val message: String) : AreaResult }`
  - `fun sectionArea(type: SectionType, dims: Map<Dim, Double?>): AreaResult`

- [ ] **Step 1: Teste** (delta 1e-6):
  - `plate`: B=100,t=5 → 500.0
  - `roundBar`: D=20 → 314.159265 (π·100)
  - `roundTube`: D=60,t=3 → π/4·(3600−2916) = 537.212344
  - `rectTube`: B=100,H=50,t=3 → 5000−94·44 = 864.0
  - `angleUnequal`: A=80,B=50,t=5 → 625.0
  - `channel`: H=100,B=50,t=3 → 3·(100+100−6) = 582.0
  - `iBeam`: H=200,B=100,tw=6,tf=10 → 2000+180·6 = 3080.0
  - `tBeam`: B=100,H=100,tw=8,tf=10 → 1000+90·8 = 1720.0
  - `missingDimIsInvalid`: ANGLE fără T → `Invalid(Dim.T, "Introdu o valoare mai mare decât 0")`; la fel pentru valoare 0 și negativă; se raportează prima cotă invalidă în ordinea `dims`.
  - Reguli geometrice, câte un test cu mesajul exact:
    - ROUND_TUBE 2t ≥ D → `Invalid(T, "Grosimea trebuie să fie mai mică decât D/2")`
    - RECT_TUBE 2t ≥ min(B,H) → `Invalid(T, "Grosimea trebuie să fie mai mică decât jumătate din latura mică")`
    - ANGLE t ≥ min(A,B) → `Invalid(T, "Grosimea trebuie să fie mai mică decât latura mică")`
    - CHANNEL 2t ≥ H sau t ≥ B → `Invalid(T, "Grosimea trebuie să fie mai mică decât H/2 și decât B")`
    - I_BEAM 2tf ≥ H → `Invalid(TF, "Talpa (tf) trebuie să fie mai mică decât H/2")`; tw > B → `Invalid(TW, "Inima (tw) nu poate fi mai lată decât B")`
    - T_BEAM tf ≥ H → `Invalid(TF, "Talpa (tf) trebuie să fie mai mică decât H")`; tw > B → același mesaj tw ca la I.
- [ ] **Step 2:** `tools/localtest/run.sh` → FAIL (nu compilează).
- [ ] **Step 3:** Implementează formulele din spec §7.1.
- [ ] **Step 4:** `tools/localtest/run.sh` → toate PASS.
- [ ] **Step 5:** Commit „feat(core): secțiuni, arii, validări”.

### Task 3: Materiale, greutate, numere (`core`)

**Files:**
- Create: `core/src/main/kotlin/ro/rusu/greutate/core/Material.kt`, `Weight.kt`, `Numbers.kt`
- Test: `core/src/test/kotlin/ro/rusu/greutate/core/MaterialTest.kt`, `WeightTest.kt`, `NumbersTest.kt`

**Interfaces:**
- Produces:
  - `data class Material(val id: String, val name: String, val densityKgM3: Double)`
  - `val DEFAULT_MATERIALS: List<Material>` — în ordine: Oțel S235/S355 7850; Inox 7900; Aluminiu 2700; Cupru 8960; Alamă 8500; Zinc-titan 7200; Fontă 7200; Beton armat 2500; Lemn rășinoase 500; Lemn stejar 700; PVC 1400; Sticlă 2500. id-uri: `otel, inox, aluminiu, cupru, alama, zinc-titan, fonta, beton, lemn-rasinoase, lemn-stejar, pvc, sticla`.
  - `object Materials { fun add(list: List<Material>, name: String, density: Double): List<Material>; fun update(list: List<Material>, m: Material): List<Material>; fun remove(list: List<Material>, id: String): List<Material> }` — `add` generează id `custom-<n>` unic; `remove` nu șterge ultimul material rămas (întoarce lista neschimbată).
  - `data class Weight(val kgPerM: Double, val totalKg: Double)`; `fun weightOf(areaMm2: Double, lengthMm: Double, densityKgM3: Double): Weight` (kg/m = A·1e-6·ρ; total = kg/m·L/1000)
  - `fun parseNumber(text: String): Double?` — trim, `,`→`.`, null la gol/invalid/NaN/infinit; „6,” → 6.0.
  - `fun formatNumber(v: Double, decimals: Int): String` — virgulă zecimală, punct la mii.
  - `fun formatDim(v: Double): String` — fără zerouri finale: 80.0→"80", 2.5→"2,5".
  - `fun formatKg(kg: Double): String` — `"20,10 kg"`; la ≥ 1000: `"1.234,56 kg (1,23 t)"`.
- [ ] **Step 1: Teste:** `DEFAULT_MATERIALS.size == 12`, primul `Material("otel","Oțel S235/S355",7850.0)`; `remove` pe listă cu 1 element → neschimbată; `remove("inox")` → 11, fără inox; `add` de două ori → id-uri diferite. `weightOf(625.0, 6000.0, 7850.0)` → kgPerM 4.90625, totalKg 29.4375. `parseNumber`: "2,5"→2.5, " 80 "→80.0, "6,"→6.0, ""→null, "abc"→null, "1e999"→null. `formatKg(20.1)`=="20,10 kg"; `formatKg(1234.561)`=="1.234,56 kg (1,23 t)"; `formatDim(80.0)`=="80"; `formatDim(2.5)`=="2,5".
- [ ] **Step 2:** run.sh → FAIL.
- [ ] **Step 3:** Implementează (formatare cu `DecimalFormat` și `DecimalFormatSymbols` cu `,` zecimal și `.` grupare, rotunjire HALF_UP).
- [ ] **Step 4:** run.sh → PASS.
- [ ] **Step 5:** Commit „feat(core): materiale, greutate, numere”.

### Task 4: Listă de estimare, export, codec stocare (`core`)

**Files:**
- Create: `core/src/main/kotlin/ro/rusu/greutate/core/Estimate.kt`, `Export.kt`, `StorageCodec.kt`
- Test: `core/src/test/kotlin/ro/rusu/greutate/core/EstimateTest.kt`, `ExportTest.kt`, `StorageCodecTest.kt`

**Interfaces:**
- Consumes: `SectionType`, `Dim`, `sectionArea`, `weightOf`, `formatDim`, `formatNumber`, `formatKg`, `Material`.
- Produces:
  - `data class EstimateItem(val id: Long, val section: SectionType, val dims: Map<Dim, Double>, val lengthMm: Double, val materialName: String, val densityKgM3: Double, val quantity: Int)` cu proprietăți `unitKg: Double`, `rowKg: Double`, `description: String` (format: `"Cornier 80×50×5, L=6000, Oțel S235/S355"` — cotele în ordinea `section.dims`, cu `formatDim`, separate prin `×`).
  - `data class Estimate(val items: List<EstimateItem> = emptyList())` cu `totalKg`, `fun add(section, dims, lengthMm, material: Material): Estimate` (id = max+1, quantity 1), `fun remove(id: Long)`, `fun setQuantity(id: Long, q: Int)` (q < 1 → 1), `fun clear()`.
  - `fun Estimate.toCsv(): String` — linii separate prin `\n`, separator `;`, antet `Nr;Element;Cantitate (buc);Greutate unitară (kg);Greutate totală (kg)`, apoi rânduri cu numere cu 2 zecimale (`formatNumber(x,2)`), ultima linie `TOTAL;;;;<total>`.
  - `fun Estimate.toShareText(): String` — titlu `Listă greutăți`, câte o linie `"<n>. <description> — <q> buc × <unit> = <row>"` (kg cu `formatKg`), apoi `"Total: <formatKg(total)>"`.
  - `object StorageCodec { fun encodeMaterials(list: List<Material>): String; fun decodeMaterials(s: String): List<Material>?; fun encodeEstimate(e: Estimate): String; fun decodeEstimate(s: String): Estimate? }` — format text pe linii, prima linie `v1`; câmpuri separate prin tab, map-ul de cote ca `A=80,B=50,t=5` cu `Dim.name`; decode întoarce null la orice eroare (versiune necunoscută, câmp lipsă, număr invalid, enum necunoscut).
- [ ] **Step 1: Teste:** add cornier 80×50×5 L6000 oțel → `description` exact ca mai sus, `unitKg` 29.4375; `setQuantity(id,3)` → `rowKg` 88.3125, `totalKg` 88.3125; `setQuantity(id,0)` → quantity 1; rândul păstrează `densityKgM3` 7850 chiar dacă materialul e apoi modificat (rândul nu referă materialul). CSV pentru acel rând cu q=3: linia 2 == `"1;Cornier 80×50×5, L=6000, Oțel S235/S355;3;29,44;88,31"`, ultima == `"TOTAL;;;;88,31"`. `toShareText()` se termină cu `"Total: 88,31 kg"`. Codec: round-trip materiale și estimare → egal cu originalul; `decodeEstimate("v9\n")` → null; `decodeMaterials("garbage")` → null; `decodeEstimate("v1\n1\tANGLE\tA=x\t...")` → null.
- [ ] **Step 2:** run.sh → FAIL.
- [ ] **Step 3:** Implementează.
- [ ] **Step 4:** run.sh → PASS.
- [ ] **Step 5:** Commit „feat(core): listă estimare, export, codec”.

### Task 5: Ecranul de calcul (app)

**Files:**
- Create: `app/src/main/kotlin/ro/rusu/greutate/ui/AppViewModel.kt`, `ui/SectionShapes.kt`, `ui/CalculatorScreen.kt`, `ui/theme/Theme.kt`, `ui/AppRoot.kt`
- Modify: `MainActivity.kt` (afișează `AppRoot()` în `GreutateTheme`)

**Interfaces:**
- Consumes: tot API-ul `core` din Task 2–4.
- Produces:
  - `class AppViewModel(app: Application) : AndroidViewModel(app)` cu `StateFlow`-uri: `materials: StateFlow<List<Material>>`, `estimate: StateFlow<Estimate>`; metode `addToEstimate(section, dims, lengthMm, material)`, `setQuantity(id, q)`, `removeItem(id)`, `clearEstimate()`, `addMaterial(name, density)`, `updateMaterial(m)`, `removeMaterial(id)`. Persistă după fiecare schimbare în SharedPreferences `"greutate"`, chei `"materials"` și `"estimate"`, prin `StorageCodec`; la pornire, `null` la decode → `DEFAULT_MATERIALS` / `Estimate()`.
  - `fun DrawScope.drawSection(type: SectionType, color: Color, labels: Boolean)` în `SectionShapes.kt` — contur + umplere 15% opacitate, după schița din discuție; cu `labels = true` desenează cote cu literele `Dim.symbol`.
  - `@Composable fun AppRoot(vm: AppViewModel = viewModel())` — `Scaffold` cu `NavigationBar` cu 3 tab-uri: „Calcul” (`Icons.Default.Home`), „Listă” (`Icons.AutoMirrored.Filled.List`, cu badge = nr. rânduri), „Materiale” (`Icons.Default.Settings`) — doar iconițe din material-icons-core, fără pachetul extended. Starea tab-ului cu `rememberSaveable`.
  - `@Composable fun CalculatorScreen(vm: AppViewModel)`.
- [ ] **Step 1:** CalculatorScreen: grilă 4×2 de pictograme (Canvas 40dp + etichetă `label`, selecția cu contur 2dp în culoarea primară); desen mare (180dp) cu cote; câte un `OutlinedTextField` numeric (`KeyboardType.Decimal`) pentru fiecare `Dim` din secțiune + „L (mm)”, valorile ținute per secțiune cu `rememberSaveable` (supraviețuiesc rotirii și schimbării secțiunii); `ExposedDropdownMenu` cu materialele „<nume> – <densitate> kg/m³”; dacă materialul selectat dispare, selecția trece pe primul. Rezultat live: `formatKg(total)` mare, sub el `"<kg/m> kg/m · Aria <mm²> mm²"`. Eroarea `AreaResult.Invalid` apare ca `supportingText` roșu doar sub câmpul `dim`, și doar după ce câmpul a fost editat; L invalid → „Introdu o valoare mai mare decât 0”. Buton „Adaugă în listă” activ numai cu rezultat valid; după apăsare, `Snackbar` „Adăugat în listă”.
- [ ] **Step 2:** `tools/localtest/run.sh` → PASS (core neschimbat); commit + push; `tools/ci-status.sh` → `success`.
- [ ] **Step 3:** Commit „feat(app): ecran calcul”.

### Task 6: Listă, partajare, materiale (app)

**Files:**
- Create: `app/src/main/kotlin/ro/rusu/greutate/ui/EstimateScreen.kt`, `ui/MaterialsScreen.kt`, `app/src/main/res/xml/file_paths.xml`
- Modify: `ui/AppRoot.kt` (leagă tab-urile), `AndroidManifest.xml` (`FileProvider` cu authority `ro.rusu.greutate.files`)

**Interfaces:**
- Consumes: `AppViewModel` (Task 5), `toCsv`, `toShareText`.
- Produces: `@Composable fun EstimateScreen(vm: AppViewModel)`, `@Composable fun MaterialsScreen(vm: AppViewModel)`.
- [ ] **Step 1: EstimateScreen.** Listă de rânduri cu borduri (nu carduri): `description`, sub ea `"<unitKg> / buc"`; dreapta: butoane −/+ pentru cantitate și greutatea rândului; swipe sau iconiță coș pentru ștergere. Jos, fix: „Total: <formatKg>”. Meniu sus: „Partajează text” (`Intent.ACTION_SEND`, `text/plain`, `toShareText()`), „Partajează CSV” (scrie `cacheDir/lista-greutati.csv` cu BOM UTF-8, trimite prin FileProvider, `text/csv`), „Golește lista” (cu `AlertDialog` de confirmare). Listă goală: titlu „Lista e goală”, text „Adaugă elemente din ecranul Calcul.”
- [ ] **Step 2: MaterialsScreen.** Rânduri „nume — densitate kg/m³”; apăsare → dialog editare (nume, densitate, validare > 0 cu `parseNumber`); buton „Adaugă material”; iconiță ștergere ascunsă când a rămas un singur material; „Restabilește implicitele” (cu confirmare) → `DEFAULT_MATERIALS`.
- [ ] **Step 3:** commit + push; `tools/ci-status.sh` → `success`.
- [ ] **Step 4:** Commit „feat(app): listă, partajare, materiale”.

### Task 7: Lansare v1.0

**Files:**
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`, `res/drawable/ic_launcher_foreground.xml` (vector: secțiune de cornier + simbol greutate), `res/values/colors.xml`
- Create: `README.md` (ce face, cum se descarcă .apk-ul din Releases, cum se instalează: permite „surse necunoscute”)

- [ ] **Step 1:** Pictograma aplicației și README.
- [ ] **Step 2:** `tools/localtest/run.sh` → PASS; push; `tools/ci-status.sh` → `success`.
- [ ] **Step 3:** `git tag v1.0.0 && git push origin v1.0.0`; verifică prin `https://api.github.com/repos/CatalinRusu91/calculator-greutate/releases/latest` că există asset `app-release.apk`.
- [ ] **Step 4:** Raportează utilizatorului linkul Release-ului.
