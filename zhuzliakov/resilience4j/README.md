# Отказоустойчивый rest-сервис

новый rest-сервис на spring boot: GET /age?id= возвращает случайный возраст
от 1 до 100. на методе поставил две защиты из resilience4j - ratelimiter
и circuitbreaker, обе в контроллере AgeController.

## Как снимал

```
cd homeworks/hw-20-resilience4j
mvn package
java -jar target/hw-20-resilience4j-1.0-SNAPSHOT.jar
mvn test > mvn-test.log
```

## метод возраста

http://localhost:8081/age?id=1

![возраст по id](img/01-age.png)

## защита от перегрузки

два ratelimiter в AgeController, вызов идёт через оба: не больше 20 запросов
в секунду и не больше 30 в минуту.

## защита от ошибок

circuitbreaker в AgeController: окно 10 секунд по времени, при 50% неудачных
вызовов за окно цепь размыкается.

## тесты

AgeControllerTest, каждый тест вызывает метод напрямую на новом контроллере:

- notMoreThan20RequestsPerSecond: 50 вызовов подряд, прошло 20, отклонено 30
- notMoreThan30RequestsPerMinute: 4 пачки по 15 вызовов с паузой 1,1 секунды,
  прошло 30, отклонено 30
- notExecutedWhenHalfOfRequestsFailed: из 10 вызовов 5 падают, следующий вызов
  цепь отклоняет

итог прогона - в mvn-test.log: Tests run: 3, Failures: 0, Errors: 0, Skipped: 0.
