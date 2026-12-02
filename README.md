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

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

Засварын diff (git diff Starter HEAD -- src/main):

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Регресс тест засварын өмнө (results/mvn-test-regression-red.txt):

```
[[1;31mERROR[m] [1;31mTests run: 17, Failures: 1, Errors: 0, Skipped: 0[m
```

Checker засварын дараа (results/checker-clean.txt):

```
гүн 0: шалгасан=3, зөрчилтэй=0
гүн 1: шалгасан=12, зөрчилтэй=0
гүн 2: шалгасан=48, зөрчилтэй=0
гүн 3: шалгасан=192, зөрчилтэй=0
гүн 4: шалгасан=768, зөрчилтэй=0
гүн 5: шалгасан=3072, зөрчилтэй=0
Шалгасан нийт дараалал (хоосонтой) = 4095
Хоосон дарааллыг хасвал = 4092
Зөрчилтэй дарааллын тоо = 0
Гүн 5 хүртэл зөрчилгүй
```

Бүх тест засварын дараа (results/mvn-test-final.txt):

```
[[1;34mINFO[m] [1;32mTests run: 18, Failures: 0, Errors: 0, Skipped: 0[m
```

**Алдаа:** `turnCrank()` дотор `hasCoin = false` нь зөвхөн `gumballs > 0` салбарт байсан. Сүүлийн бохь гарч SOLD_OUT болох үед `hasCoin` үнэн хэвээр үлддэг байсан. Засвар: `hasCoin = false`-ийг `if`-ээс өмнө гаргасан. Регресс тест засварын өмнө улаан, дараа нь ногоон болсон бөгөөд checker гүн 5 хүртэл зөрчилгүй болсон.

**«Гүн 5-д зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Checker зөвхөн хязгаарлагдмал орон зайг шалгана: гүн ≤ 5, эхний бохь {0, 1, 3}, `refill`-ийн ганц утга (2), зөвхөн I1-I3 инвариант. Гүн 6-аас дээш дараалал, өөр `refill` утга эсвэл эхний бохьтой үед гарах алдаа, мөн инвариантаар илэрхийлээгүй алдаа (жишээ нь буруу буцаах утга) энд олдохгүй. Иймд энэ нь алдаа олох хүчтэй арга боловч бүрэн нотолгоо биш, зөвхөн шалгасан хязгаар дотор алдаа байхгүй гэсэн нотолгоо юм.

## Дүгнэлт

Загвараас тест гаргах нь FSM-ийн шилжилт бүрийг тусад нь, тодорхой хүлээгдэх утгатай шалгаж, 13 шилжилтийн 100% хамралтыг системтэй өгсөн. Гэвч эдгээр тест нь тодорхой цэгүүдийг л шалгадаг тул assert-д ороогүй `hasCoin` талбар дээрх алдааг алдсан. Инвариант шалгалт эсрэгээрээ "ямар үед ч үнэн байх ёстой шинж чанар"-ыг тодорхойлж, бүх богино дараалал дээр автоматаар шалгаад 2 алхамтай сөрөг жишээ олсон. Тест "энэ оролтод энэ гаралт гарна" гэж асуудаг бол инвариант "аль ч үед юу үнэн байх ёстой вэ" гэж асуудаг тул хоёр арга бие биенээ нөхдөг. Гэхдээ тест нь зөвхөн бидний бичсэн жишээгээр, checker нь зөвхөн гүн 5 ба сонгосон эхлэлээр хязгаарлагдана. TLA+ шиг багаж Хэсэг C-г "том" болгодог: бидний энгийн checker дарааллыг бүгдийг нь дахин тоглуулдаг тул 4^гүн-ээр өснө, харин TLC төлөв бүрийг нэг л удаа шалгаж давхардлыг хасдаг тул хамаагүй том төлөвийн орон зайг дийлнэ. Мөн TLA+ зөвхөн богино дарааллыг бус бүх хүрч болох төлөвийг шалгаж, зөрчил олдвол яг тэр дарааллыг (trace) өгдөг. Түүнчлэн зэрэгцээ үйлдэл болон цагийн шинж чанарыг (liveness) загварчилж чаддаг нь манай жижиг checker-т байхгүй юм.
