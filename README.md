# SPO 2026/27 – Matic Klemenc

Rešitve domačih nalog pri predmetu Sistemska programska oprema (UL FRI).
Programi so napisani v zbirniku SIC/XE in preizkušeni v SicTools.

## Vsebina

### Naloga 1

V imeniku `ass1/` so programi v zbirniku SIC/XE:

| Program | Opis |
|---|---|
| `arith.asm` | vsota, razlika, zmnožek, kvocient in ostanek števil `x` in `y` (ukazi s pomnilnikom) |
| `arithr.asm` | isto z registrskimi ukazi; `x` in `y` prebere le enkrat, vsak rezultat zapiše le enkrat |
| `poly.asm` | vrednost polinoma x⁴ + 2x³ + 3x² + 4x + 5 v točki x = 2, vsak člen posebej (rezultat 57) |
| `horner.asm` | isti polinom po Hornerjevi metodi |
| `print.asm` | na napravo `AA` (datoteka `AA.dev`) zapiše niz `SIC/XE` in novo vrstico |
| `cat.asm` | kopira znake s standardnega vhoda na standardni izhod |
| `rec.asm` | bere števila iz naprave `FA` (`FA.dev`), za vsako rekurzivno izračuna fakulteto in jo izpiše na standardni izhod; konča se, ko prebere 0 |

#### Zagon

Iz imenika `ass1/`, da simulator najde datoteke `XX.dev`:

    java -cp sictools.jar sic.Sim ime.asm

Za `cat` je bolj priročen zagon brez grafičnega vmesnika (vhod tipkaš v terminal):

    java -cp sictools.jar sic.Asm cat.asm
    java -cp sictools.jar sic.VM cat.obj

### Naloga 2

V imeniku `ass2/`, vsebuje simulator računalnika SIC/XE v Javi. Izvaja objektne datoteke `.obj`, ki jih ustvari zbirnik SicTools.

#### Zagon

Potrebuješ Javo (JDK). Skripta `run.sh` simulator prevede in požene (na Windowsih jo poženi v Git Bash):

    ./run.sh program.obj        # ukazna vrstica
    ./run.sh -r program.obj     # samo poženi program

Datoteko `.obj` dobiš z zbirnikom SicTools:

    java -cp sictools.jar sic.Asm program.asm

#### Ukazi

| Ukaz | Opis |
|---|---|
| `step [n]` (`s`) | izvede en ukaz (ali n ukazov) in izpiše registre |
| `run` (`r`) | samodejno izvajanje |
| `stop` | ustavi samodejno izvajanje |
| `regs` | izpiše registre |
| `mem naslov [n]` | izpiše n bajtov pomnilnika od naslova (šestnajstiško) |
| `speed [kHz]` | izpiše ali nastavi hitrost |
| `load datoteka` | naloži nov program |
| `quit` (`q`) | izhod |

#### Podprto

- vsi registri, pomnilnik 1 MB, naprave (0 = stdin, 1 = stdout, 2 = stderr, ostale datoteke `XX.dev`)
- formati 1–4 in vsi načini naslavljanja (takojšnje, enostavno, posredno, indeksno, relativno na PC in bazo, SIC)
- aritmetični, bitni, primerjalni, skočni, load/store in V/I ukazi
- samodejno izvajanje (`start`, `stop`, `step`) z nastavljivo hitrostjo
- absolutni nalagalnik (zapisi H, T, E)

Ukazi s plavajočo vejico (razen `FIX` in `FLOAT`) ter sistemski ukazi niso implementirani.