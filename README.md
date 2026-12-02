# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Ө.Зоригтбаатар: Овог Нэр
- B242270078: Оюутны код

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

