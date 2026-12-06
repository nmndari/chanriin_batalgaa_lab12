# Лаборатори №12: Mutation testing — PIT-ээр тестийн чанараа хэмжих

- **Оюутны нэр:** Б. Намуундарь
- **Оюутны код:** B232270037

## Орчин

JUnit 5.10.2, JaCoCo 0.8.12 (`pom.xml`-д заасан).

`java -version`:

```
openjdk version "17.0.17" 2025-10-21
OpenJDK Runtime Environment Homebrew (build 17.0.17+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.17+0, mixed mode, sharing)
```

`mvn -version`:

```
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /opt/homebrew/Cellar/maven/3.9.12/libexec
Java version: 17.0.17, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.17/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "15.6", arch: "aarch64", family: "mac"
```

## Хэсэг A: FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / нэмэлт зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, gumballs--, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, gumballs--, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Диаграмд 13 шилжилт, эхлэх цэгээс гарах 2 сум бий. READY төлөвөөс `turnCrank` хийхэд үлдэгдлийн guard-аар хоёр шилжилтэд сална.

`refill(n <= 0)` бүх төлөвт өөрчлөлтгүй, `false` буцаана:

| Event / guard | Төлөв | Үр дүн |
|---|---|---|
| `refill(n)` `[n <= 0]` | IDLE, READY, эсвэл SOLD_OUT | Төлөв ба үлдэгдэл өөрчлөгдөхгүй; `false` |

## Хэсэг B: Шилжилтийн 100% хамралтын тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| I1 | `[*]` | `new GumballMachine(n)` | `n > 0` | IDLE | `constructor_withPositiveGumballs_startsIdle` |
| I2 | `[*]` | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `constructor_withZeroGumballs_startsSoldOut` |
| T1 | IDLE | `insertCoin` | — | READY | `idle_insertCoin_movesToReady` |
| T2 | IDLE | `ejectCoin` | — | IDLE | `idle_ejectCoin_isIgnored` |
| T3 | IDLE | `turnCrank` | — | IDLE | `idle_turnCrank_isIgnored` |
| T4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idle_refill_addsGumballsAndStaysIdle` |
| T5 | READY | `insertCoin` | — | READY | `ready_insertCoin_returnsExtraCoin` |
| T6 | READY | `ejectCoin` | — | IDLE | `ready_ejectCoin_returnsCoinAndMovesToIdle` |
| T7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `ready_turnCrank_withMoreThanOneGumball_movesToIdle` |
| T8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `ready_turnCrank_withOneGumball_movesToSoldOut` |
| T9 | READY | `refill(n)` | `n > 0` | READY | `ready_refill_addsGumballsAndStaysReady` |
| T10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOut_insertCoin_returnsCoinAndStaysSoldOut` |
| T11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOut_ejectCoin_isIgnored` |
| T12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOut_turnCrank_isIgnored` |
| T13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOut_refill_addsGumballsAndMovesToIdle` |

`mvn clean test` үр дүн: 15 тестээс 14 амжилттай, 1 унасан (`results/mvn-test-B.txt`). `ready_turnCrank_withOneGumball_movesToSoldOut` тестийн `assertFalse(machine.hasCoin())` assert унаж, `false` хүлээсэн ч `true` авсан; бусад assert-ууд, тухайлбал `SOLD_OUT`, `gumballs == 0`, `dispensed == 1` амжилттай. Энэ нь I3 инвариантын зөрчлийг илрүүллээ. Кодыг засалгүй Хэсэг C-д шилжинэ.

## Хэсэг C: Bounded model checker

`ExplorerTest` нь `[insertCoin, ejectCoin, turnCrank, refill(2)]` event-үүдийн 0–5 урттай бүх дарааллыг `[0, 1, 3]` эхний бохьтой тус бүр ажиллуулж, төгсгөлийн төлөвт I1–I3-ыг шалгана. Давхардалгүй 1,365 event дарааллыг 3 эхлэлтэй хослуулж, хоосон дарааллыг оролцуулан нийт 4,095 гүйцэтгэл шалгасан. `results/checker-bug.txt` дахь ажиллуулалтаар 196 гүйцэтгэл (196 ялгаатай event дараалал) инвариант зөрчсөн.

Хамгийн богино сөрөг жишээ: эхний бохь `1`, дараалал `[insertCoin, turnCrank]`, зөрчил `I3 (hasCoin == (state == READY))`. Хэсэг B-ийн `ready_turnCrank_withOneGumball_movesToSoldOut` тестийн `assertFalse(machine.hasCoin())` энэ жишээг мөн барьсан; тиймээс Section B-д уг зөрчил алдагдаагүй.

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

D1-д `lastGumballTurn_clearsCoinFlagAndMovesToSoldOut` регресс тестийг засварын өмнө нэмсэн. `results/mvn-test-regression-red.txt`-д 16 тестээс 2 унасан; `ready_turnCrank_withOneGumball_movesToSoldOut` болон регресс тестийн аль аль нь `hasCoin()`-ийг `false` гэж шалгахад `true` авсан. D2-д амжилттай `turnCrank`-ийн дараа төлөв сонгохоос өмнө `hasCoin`-ийг `false` болгов.

Засварын дараах `results/checker-clean.txt`-д гүн 0–5-ын 4,095 гүйцэтгэл, 0 зөрчил бүртгэгдсэн. `results/mvn-test-final.txt`-ийн `mvn clean test` бүх 17 тестийг амжилттай ажиллуулсан.

Гүн 5 хүртэл зөрчилгүй байгаа нь энэ машин бүх нөхцөлд алдаагүй гэдгийг батлахгүй; зөвхөн сонгосон орон зайд I1–I3 зөрчөөгүйг харуулна. Checker нь эхний бохь `[0, 1, 3]`, дөрвөн event (`refill(2)`-ийг оролцуулан), урт нь 5 хүртэлх дарааллыг л шалгасан. Өөр үлдэгдэл, өөр refill утга, урт дараалал болон загварт ороогүй үйлдлүүд баталгаажаагүй.
