# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Ө.Зоригтбаатар
- Оюутны код: B242270078

## Орчин

java -version:
```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
```

mvn -version:
```
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-43-generic", arch: "amd64", family: "unix"
```

## Хэсэг A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignored (false)
    IDLE --> IDLE : turnCrank / ignored (false)
    IDLE --> IDLE : refill(n>0) / gumballs += n (true)

    READY --> READY : insertCoin / extra coin returned (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense gumball (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense gumball (true)
    READY --> READY : refill(n>0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / coin returned (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignored (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignored (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs += n (true)
```

## Хэсэг C: Мини bounded model checker

Checker-ийн гаралт (results/checker-bug.txt):

```
гүн 0: шалгасан=3, зөрчилтэй=0
гүн 1: шалгасан=12, зөрчилтэй=0
гүн 2: шалгасан=48, зөрчилтэй=1
гүн 3: шалгасан=192, зөрчилтэй=7
гүн 4: шалгасан=768, зөрчилтэй=35
гүн 5: шалгасан=3072, зөрчилтэй=153
Шалгасан нийт дараалал (хоосонтой) = 4095
Хоосон дарааллыг хасвал = 4092
Зөрчилтэй дарааллын тоо = 196
ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: эхний бохь=1, дараалал=[insertCoin, turnCrank], зөрчсөн инвариант=I3 (hasCoin <=> READY), төлөв=SOLD_OUT, hasCoin=true, gumballs=0
```

**Хамгийн богино сөрөг жишээ:** эхний бохь = 1, дараалал `[insertCoin, turnCrank]` (2 алхам). Сүүлийн бохь гарсны дараа төлөв SOLD_OUT болсон ч `hasCoin = true` хэвээр үлдэж, I3 (hasCoin <=> READY) зөрчигдөнө.

**Хэсэг B яагаад үүнийг алдсан бэ:** `t08_ready_turnCrank_lastGumball_goesSoldOut` тест яг энэ дарааллыг (`new GumballMachine(1)`, `insertCoin`, `turnCrank`) ажиллуулсан. Гэвч assert нь зөвхөн төлөв, буцаах утга, үлдэгдэл бохь, `dispensed`-ийг шалгасан бөгөөд `hasCoin`-г шалгаагүй. Тест алдаатай замаар явсан ч алдаатай талбарыг хараагүй тул ногоон хэвээр үлдсэн. Харин checker дарааллын төгсгөл бүрт I1-I3-ийг автоматаар шалгадаг тул `hasCoin`-ийг нэрлэж асуугаагүй ч алдааг барьсан.

