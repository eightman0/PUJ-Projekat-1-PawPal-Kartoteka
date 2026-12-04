# PawPal Kartoteka

Desktop aplikacija (Java Swing + MongoDB) za vođenje kartoteke pasa u skloništu PawPal.
Projekat 1 – Programiranje u Javi 2026/2027.

## Zahtjevi
- JDK 11 ili noviji
- MongoDB Atlas cluster (besplatni M0 je dovoljan)
- MongoDB Java Sync Driver 4.11.3 (JAR-ovi su u `lib/`)

## Setup
1. U `src/controllers/MongoDBController.java` upiši svoj Atlas connection string u konstantu `CONNECTION_STRING` (Atlas → Connect → Drivers).
2. Pokreni aplikaciju:
   ```bash
   ./build.sh
   ```
   (`./build.sh --no-run` samo kompajlira.) U IntelliJ-u: otvori folder kao Java projekat, `src` označi kao Sources root, a JAR-ove iz `lib/` dodaj u Dependencies, pa pokreni `Main`.

Podaci se čuvaju u bazi `paw_pal`, kolekciji `Psi`. Ako Atlas odbija konekciju, u Atlasu provjeri Network Access (IP adresa mora biti dozvoljena).

## Struktura
| Datoteka | Uloga |
|---|---|
| `models/Dog.java` | Model psa (ime, dob, pasmina, status, veličina) s validacijom |
| `controllers/MongoDBController.java` | Singleton za konekciju na Atlas (po primjeru s predavanja) |
| `models/DogDAO.java` | CRUD, udomljavanje i početni podaci nad kolekcijom `Psi` |
| `service/ExportService.java` | Generisanje TXT izvještaja |
| `service/ActivityLogger.java` | Dnevnik aktivnosti (bonus) |
| `ui/MainFrame.java` | Swing GUI |
| `Main.java` | Ulazna tačka |

Jedan pas = jedan dokument (`ime`, `dob`, `pasmina`, `status`, `velicina`).

## Korištenje
- **Upiši psa** – popuni polja i klikni dugme; tabela se osvježava.
- **Ažuriraj** – odaberi red (polja se popune), promijeni podatke, klikni "Ažuriraj". Zapis se ažurira po `_id`.
- **Briši** – odaberi red i potvrdi dijalog. Služi za pogrešno upisanog psa.
- **Udomi psa** – odaberi red i potvrdi; status postaje "Udomljen", zapis ostaje u bazi.
- **Export** – sprema izvještaj (ukupno, po statusu, po veličini) u TXT datoteku.
- **Očisti polja** – poništava odabir i prazni polja.

Padajući popisi: Status (U skloništu, Udomljen, Na liječenju) i Veličina (Mali, Srednji, Veliki).

## Početni podaci
Ako je kolekcija prazna pri pokretanju, upisuju se Rex (3, Mješanac), Luna (2, Labrador), Boris (7, Mješanac) i Zara (1, Husky), svi u statusu "U skloništu".

## Dnevnik aktivnosti
Svaka akcija nad bazom (upis, ažuriranje, brisanje, udomljavanje, export) upisuje se u `pawpal.log` s vremenskom oznakom:
```
[2026-12-01 13:55:48] UDOMLJAVANJE: Rex [id=...]
```
