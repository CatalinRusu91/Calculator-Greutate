# Calculator Greutate

Aplicație Android care calculează greutatea unui element din dimensiunile secțiunii,
lungime și material.

- 8 secțiuni: placă, bară rotundă, țeavă rotundă, țeavă rectangulară, cornier
  (laturi egale sau inegale), profil U, profil I, profil T
- toate cotele și lungimea în mm; rezultat în kg și kg/m
- 12 materiale predefinite, editabile, plus materiale proprii
- listă de elemente cu cantități și total, partajabilă ca text sau CSV
- funcționează fără internet

Calculul e geometric (colțuri drepte, fără raze de racordare). La profilele laminate
standard, greutatea din catalog poate diferi cu câteva procente.

## Instalare pe telefon

1. Deschide pe telefon pagina **Releases** a acestui depozit și descarcă `app-release.apk`
   din ultima versiune.
2. Deschide fișierul descărcat. Android va cere permisiunea de a instala aplicații din
   această sursă (browser sau Fișiere): permite-o.
3. Apasă **Instalează**.

Versiunile noi se instalează peste cea veche, fără să pierzi lista sau materialele.

## Dezvoltare

- `core/` — logica de calcul (Kotlin pur), cu teste JUnit 4.
- `app/` — interfața Android (Jetpack Compose).
- Fiecare push pe `main` rulează testele și construiește .apk-ul în GitHub Actions
  (artifact `calculator-greutate-apk`). Un tag `v*` publică și un Release.
- `tools/localtest/run.sh` rulează testele din `core` fără Gradle (când Maven nu e accesibil).
- Specificația: `docs/superpowers/specs/`, planul: `docs/superpowers/plans/`.
