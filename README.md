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
