# TvStream (local)

Показывает окно любой Windows-игры поверх Minecraft и передаёт ей нажатия клавиш.
Всё работает только на твоём клиенте: на сервер ничего не отправляется, плагин TvScreen не нужен.
Мод клиентский (Fabric 1.21.4, нужен Fabric API, Java 21).

## Управление (клавиши меняются в Настройки -> Управление -> TvStream)
- K — выбрать окно игры и запустить/остановить трансляцию
- J — режим управления: клавиши уходят в игру, Esc — вернуться в Minecraft
- U — размер картинки (30/50/75/100%)

## Сборка
    gradle wrapper --gradle-version 8.12   # один раз, если нет gradlew
    ./gradlew build                        # (gradlew.bat build на Windows)
Готовый мод: build/libs/TvStream-local-1.1.0-local.jar
Нужен JDK 21. Если версии зависимостей устарели, поправь gradle.properties.
