# Calculator Greutate — document de proiectare

Data: 2026-12-02
Autor cerințe: Cătălin Rusu (inginer, execuție fațade)
Stare: draft pentru aprobare

Legendă: **[decis]** = stabilit de beneficiar în discuție; **[propunere]** = alegerea mea, poate fi corectată.

## 1. Scop și motivație

Aplicație Android care calculează **greutatea unui element anume** (în kg) pornind de la
forma secțiunii, dimensiuni, lungime și materialul (densitatea). [decis]

Două situații de folosire, ambele importante: [decis]

- **Pe șantier — verificare rapidă:** cât cântărește un element înainte de ridicare,
  transport sau montaj. Contează viteza: puține câmpuri, rezultat imediat.
- **Estimări — liste de elemente:** mai multe elemente cu cantități și total, pentru
  oferte, comenzi sau verificarea încărcărilor (ex. console și profile de fațadă).

Succes = inginerul obține greutatea corectă în câteva secunde, pe telefon, fără internet,
și poate strânge o listă cu total pe care o trimite mai departe.

## 2. Obiective

1. Calcul greutate pentru 8 tipuri de secțiuni, din dimensiuni introduse. [decis: calcul din
   dimensiuni este suficient — „până aici este ok așa”]
2. Fiecare secțiune are o **pictogramă**, iar desenul secțiunii arată ce înseamnă fiecare
   cotă (ex. cornier: laturile A și B, pot fi inegale, plus grosimea t). [decis]
3. Materiale cu densități predefinite, editabile, cu posibilitatea de a adăuga materiale
   proprii. [propunere]
4. Mod listă: adaugi elementul curent în listă cu o cantitate; vezi totalul. [decis]
5. Funcționează complet offline. [propunere]
6. Livrare ca fișier **.apk** instalabil, compilat automat prin GitHub Actions în depozitul
   `CatalinRusu91/Calculator-Greutate`. [decis — varianta 1]

## 3. Non-obiective (v1)

- Catalog de profile laminate standard (HEA, IPE, UPN, L din tabel). Diferența de câteva
  procente față de calculul din dimensiuni este acceptată. Poate veni într-o versiune
  ulterioară. [decis implicit]
- Elemente compuse cu greutate pe m² de la producător (panouri sandwich). [propunere: v2]
- Publicare în Google Play. Instalare manuală (sideload). [propunere]
- Conturi, sincronizare în cloud, mai mulți utilizatori.
- Calcul structural (momente de inerție, rezistențe).

## 4. Anti-obiective (ar face aplicația un eșec chiar dacă „merge”)

- Rezultate greșite fără avertizare (ex. grosime ≥ latură acceptată tăcut).
- Ecran aglomerat, greu de folosit cu o mână, pe șantier.
- Dependență de internet.

## 5. Constrângeri

- Android, telefon. Interfața în **limba română**. [propunere]
- Unități: dimensiuni în **mm**, lungime în **mm** [propunere], densitate în
  **kg/m³**, rezultat în **kg** și **kg/m**.
- Mediul în care lucrează Claude nu poate descărca Android SDK; compilarea se face doar
  pe GitHub Actions. Codul nu poate fi compilat local înainte de push.

## 6. Abordări analizate

| Variantă | Ce înseamnă | Compromis |
|---|---|---|
| **1. Nativ Kotlin + compilare GitHub Actions** | Aplicație Android nativă; CI produce .apk la fiecare push | .apk real, offline, actualizări simple; necesită GitHub (există) |
| 2. Aplicație web offline (PWA) → .apk prin PWABuilder | Pagină web instalabilă | Vizibilă imediat, dar un pas manual în plus și mai puțin nativă |
| 3. Proiect Android compilat local în Android Studio | Beneficiarul compilează | Instalare grea (câțiva GB), curbă de învățare |

**Aleasă: varianta 1** (de beneficiar), la recomandarea mea.

## 7. Ce s-a decis despre „cum”

### 7.1 Secțiuni și formule (aria A în mm²; greutate = A × L × ρ)

Toate formele sunt calculate geometric, fără raze de racordare. [decis: calcul din dimensiuni]
Parametrii pentru U, I și T sunt [propunere]:

| Secțiune | Parametri | Arie |
|---|---|---|
| Placă / platbandă | B (lățime), t | B·t |
| Bară rotundă | D | π·D²/4 |
| Țeavă rotundă | D (exterior), t | π/4·(D² − (D−2t)²) |
| Țeavă rectangulară / pătrată | B, H, t | B·H − (B−2t)(H−2t) |
| Cornier (laturi egale sau inegale) | A, B, t | t·(A + B − t) |
| Profil U (grosime uniformă, tip îndoit) | H (inimă), B (aripă), t | t·(H + 2B − 2t) |
| Profil I | H, B, tw (inimă), tf (talpă) | 2·B·tf + (H − 2tf)·tw |
| Profil T | B (talpă), H (total), tw, tf | B·tf + (H − tf)·tw |

Validări obligatorii (mesaj clar sub câmp, fără rezultat): valori > 0; țeavă rotundă
2t < D; țeavă rect. 2t < min(B,H); cornier t < min(A,B); U: 2t < H, t < B;
I: 2tf < H, tw ≤ B; T: tf < H, tw ≤ B.

### 7.2 Ecranul de calcul (mod rapid)

Conform schiței aprobate în discuție:

- Grilă de 8 pictograme (secțiunea selectată evidențiată).
- Desen mare al secțiunii cu cotele etichetate (literele corespund câmpurilor).
- Câmpuri numerice pentru cote + L; selector material.
- Rezultatul se actualizează pe loc: **greutate totală (kg)**, plus **kg/m** și aria (mm²).
- Buton „Adaugă în listă”.

### 7.3 Lista de elemente (mod estimare) [propunere pentru detalii]

- Fiecare rând: descriere automată (ex. „Cornier 80×50×5, L=6000, Oțel”), cantitate
  (bucăți, editabilă), greutate unitară, greutate rând.
- Total general în kg (și în tone peste 1000 kg).
- Șterge rând, golește lista. Lista se păstrează la închiderea aplicației.
- O singură listă activă în v1.
- **Export / partajare**: text simplu și CSV prin meniul standard Android „Partajează”
  (WhatsApp, e-mail, Drive). PDF lăsat pentru v2. [propunere]

### 7.4 Materiale [propunere]

Implicite: Oțel S235/S355 7850; Inox 7900; Aluminiu 2700; Cupru 8960; Alamă 8500;
Zinc-titan 7200; Fontă 7200; Beton armat 2500; Lemn rășinoase 500; Lemn stejar 700;
PVC 1400; Sticlă 2500 (kg/m³). Editabile; se pot adăuga/șterge; se păstrează local.

### 7.5 Tehnologie [propunere]

- Kotlin, Jetpack Compose, Material 3; minSdk 26 (Android 8), targetSdk curent.
- Logica de calcul într-un modul pur Kotlin, acoperit de teste unitare (rulează în CI).
- Stocare locală (listă, materiale): la alegerea constructorului (DataStore/JSON sau Room).
- GitHub Actions: la fiecare push pe `main` rulează testele și construiește un .apk
  release semnat; .apk-ul apare ca artifact descărcabil, iar pe tag-uri `v*` și ca
  GitHub Release.
- **Semnare:** o cheie de semnare fixă, ca actualizările să se instaleze peste versiunea
  veche fără dezinstalare. Locul cheii: vezi §8.

### 7.6 Decizii mărunte (alegerea mea)

- Câmpurile numerice acceptă atât virgulă, cât și punct zecimal.
- „Adaugă în listă” adaugă cu cantitate 1; cantitatea se editează în listă.
- Un rând din listă păstrează densitatea din momentul adăugării; editarea ulterioară a
  materialului nu schimbă rândurile existente.
- CSV cu separator „;” (se deschide corect în Excel cu setări românești).

## 8. Lăsate constructorului

- Arhitectura internă, structura pachetelor, stocarea locală.
- Aspectul exact (culori, tipografie), respectând: butoane mari, lizibil afară, temă
  luminoasă și întunecată.
- Formatul exact al descrierii rândurilor și al CSV-ului.
- Pictograma aplicației.
- Locul cheii de semnare: secret GitHub dacă se poate configura; altfel un keystore
  dedicat în depozit (acceptabil pentru o aplicație personală instalată manual).
