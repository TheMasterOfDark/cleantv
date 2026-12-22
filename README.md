# CleanTV — чистый лаунчер для Android TV

[![Build APK](https://github.com/TheMasterOfDark/cleantv/actions/workflows/build.yml/badge.svg)](https://github.com/TheMasterOfDark/cleantv/actions/workflows/build.yml)
[![Latest release](https://img.shields.io/github/v/release/TheMasterOfDark/cleantv)](https://github.com/TheMasterOfDark/cleantv/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**→ [Скачать APK (Releases)](https://github.com/TheMasterOfDark/cleantv/releases/latest) ←**

Минималистичный home-лаунчер для телевизоров и ТВ-приставок на Android: только
ваши приложения, никаких рекламных баннеров и предустановленного мусора от
производителя.

Возможности, ради которых он писался:

- **Фильтр рекламы и сторонних приложений** — по умолчанию из дока убираются
  рекламные псевдо-приложения прошивки (баннерные виджеты, «рекомендации»),
  см. `AppFilter.java`. Фильтр можно отключить в настройках.
- **Ручное скрытие приложений** — любой установленный пакет можно спрятать с
  главного экрана галочкой в настройках («Скрытые приложения»).
- **Свой интерфейс** — обои/темы, часы с датой и приветствием, погода для
  любого города (Open-Meteo, город выбирается в настройках, ничего не зашито),
  заставка с часами, гирлянда и снег (новогоднее оформление опционально).

## Скриншоты

_Будут добавлены._ (скриншоты с ТВ-приставки)

## Возможности

| Раздел | Что есть |
|---|---|
| Док приложений | горизонтальная строка или сетка 6 колонок, D-pad-навигация |
| Фильтр рекламы | эвристика по пакетам/меткам (`AppFilter`), вкл/выкл |
| Скрытие приложений | чекбокс-менеджер всех LEANBACK-приложений |
| Погода | Open-Meteo (текущая погода + геокодинг города), кэш 30 мин |
| Темы | 8 фонов с цветной вуалью, живое превью в настройках |
| Заставка (Daydream) | большие часы, дата, погода, снег |
| Новогоднее оформление | гирлянда сверху + падающий снег, плотность/скорость/пульсация |
| Часы | 12/24-часовой формат, затемнение фона |

## Сборка

Требования: JDK 17, Android SDK (platforms;android-34, build-tools;34.0.0),
Gradle 8.7 (или встроенный wrapper после `gradle wrapper`).

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Локальный `local.properties` с путём `sdk.dir` создаст Gradle сам, либо
укажите его вручную (в репозитории его нет).

## Установка на ТВ

1. Включите «Отладку по сети» (или USB-отладку) на телевизоре/приставке.
2. `adb install app-debug.apk`
3. Нажмите HOME — система предложит выбрать лаунчер по умолчанию, выберите
   CleanTV (либо `cmd package set-home-activity com.cleantv.home/.MainActivity`).

## Настройки

Кнопка ⚙ в правом верхнем углу или кнопка MENU на пульте.

## Приватность

- Приложение не собирает и не отправляет никаких данных.
- Единственный сетевой запрос — погода с `api.open-meteo.com` и
  `geocoding-api.open-meteo.com` (бесплатный открытый API, без ключей).
- Никакой аналитики, рекламы и трекеров — зависимостей у проекта ноль.

## Структура

```
app/src/main/java/com/cleantv/home/
  MainActivity.java       — главный экран: часы, погода, док
  AppFilter.java          — эвристика рекламных/сторонних приложений
  SettingsActivity.java   — настройки (темы, док, город, скрытия)
  WeatherFetcher.java     — Open-Meteo forecast + geocoding
  CleanDreamService.java  — заставка (DreamService)
  DreamPreviewActivity.java — предпросмотр заставки
  SnowView.java           — гирлянда + снегопад (Canvas)
  Prefs.java              — SharedPreferences-обёртка
```

## Поддержка

Нашли баг или нужна фича?

- **Баг** → [Issues → Bug report](https://github.com/TheMasterOfDark/cleantv/issues/new?template=bug_report.yml) — там форма: модель ТВ, версия Android, шаги воспроизведения.
- **Идея** → [Issues → Feature request](https://github.com/TheMasterOfDark/cleantv/issues/new?template=feature_request.yml)
- **Вопрос/обсуждение** → [Discussions](https://github.com/TheMasterOfDark/cleantv/discussions)

## Лицензия

MIT — см. [LICENSE](LICENSE).
