# URP — плагины для сервера CS2

Плагины для CS2-сервера на [CounterStrikeSharp](https://docs.cssharp.dev) (C#, .NET 10).

В репозитории:

| Плагин | Что делает |
| --- | --- |
| [`UrpEssentials`](src/UrpEssentials) | Приветствие новичков, правила сервера, объявления о заходе/выходе, статистика за карту, админское объявление в чат и центр экрана |

## Что нужно на сервере

1. Дедик CS2 (`game/csgo`).
2. [Metamod:Source](https://www.sourcemm.net/downloads.php/?branch=dev) (dev-ветка).
3. [CounterStrikeSharp](https://github.com/roflmuffin/CounterStrikeSharp/releases) — сборка **with runtime**, если .NET на машине не установлен.

Проверить, что CSS поднялся: в консоли сервера `meta list` — там должен быть CounterStrikeSharp.

## Сборка

Нужен .NET SDK 10 ([установка](https://dotnet.microsoft.com/download)).

```bash
dotnet build -c Release      # собрать всё
dotnet test -c Release       # прогнать юнит-тесты
./scripts/pack.sh            # собрать dist/urp-plugins.zip с готовой структурой папок
```

`scripts/pack.sh` раскладывает плагины так, как их ждёт CSS:

```
dist/addons/counterstrikesharp/plugins/UrpEssentials/UrpEssentials.dll
dist/addons/counterstrikesharp/plugins/UrpEssentials/lang/{en,ru}.json
```

## Установка

Скопировать содержимое `dist/` в `game/csgo/` на сервере и перезапустить его (или выполнить в консоли `css_plugins load UrpEssentials`).

Горячая перезагрузка после обновления DLL:

```
css_plugins reload UrpEssentials
```

## UrpEssentials

### Команды

| Чат / консоль | Кто может | Описание |
| --- | --- | --- |
| `!rules` / `css_rules` | все | Показать правила сервера |
| `!stats` / `css_stats` | игрок | Свои убийства, смерти, помощь, K/D и процент хедшотов за карту |
| `!top` / `css_top` | все | Топ-5 игроков текущей карты |
| `!announce <текст>` / `css_announce <текст>` | флаг `@css/chat` | Объявление в чат всем + текст в центре экрана |

Флаг для `!announce` меняется в конфиге (`AnnouncePermission`), сами админы задаются в `addons/counterstrikesharp/configs/admins.json`.

### Конфиг

При первом запуске CSS создаёт `addons/counterstrikesharp/configs/plugins/UrpEssentials/UrpEssentials.json`:

```json
{
  "ChatPrefix": "{green}[URP]{default}",
  "Welcome": {
    "Enabled": true,
    "DelaySeconds": 3.0,
    "ShowRulesHint": true
  },
  "Announcements": {
    "AnnounceConnect": true,
    "AnnounceDisconnect": true,
    "RulesReminderEveryRounds": 5
  },
  "Rules": {
    "Lines": []
  },
  "Stats": {
    "Enabled": true,
    "ShowSummaryOnMapEnd": true
  },
  "AnnouncePermission": "@css/chat",
  "ConfigVersion": 1
}
```

- `RulesReminderEveryRounds: 0` — выключить напоминание о правилах.
- `Rules.Lines` — если список не пустой, он полностью заменяет правила из языковых файлов. Удобно, когда правила у сервера свои и переводить их не нужно.
- `DelaySeconds` — задержка приветствия: клиент не готов принимать сообщения в чат в первый же кадр после подключения.

### Тексты и цвета

Все сообщения лежат в `lang/en.json` и `lang/ru.json`. Язык выбирается настройкой CSS `ServerLanguage` (либо языком клиента, если включён `FollowCS2ServerGuidelines`).

Цвета пишутся тегами, а не невидимыми управляющими символами: `{green}`, `{red}`, `{gold}`, `{lightblue}`, `{grey}`, `{default}` и остальные из `ChatColors`. Неизвестные теги и подстановки вида `{0}` остаются как есть — см. `ChatFormat`.

## Как добавить новый плагин

```bash
mkdir -p src/MyPlugin
# скопировать src/UrpEssentials/UrpEssentials.csproj как основу (важно: EnableDynamicLoading=true,
# ExcludeAssets="runtime" у CounterStrikeSharp.API, TargetFramework=net10.0)
dotnet sln add src/MyPlugin/MyPlugin.csproj
```

`scripts/pack.sh` и CI подхватят его автоматически — они собирают всё, что лежит в `src/*/`.

Минимальный каркас плагина:

```csharp
using CounterStrikeSharp.API.Core;
using Microsoft.Extensions.Logging;

public class MyPlugin : BasePlugin
{
    public override string ModuleName => "My Plugin";
    public override string ModuleVersion => "1.0.0";

    public override void Load(bool hotReload)
    {
        Logger.LogInformation("loaded");
    }
}
```

## Полезные ссылки

- [Документация CounterStrikeSharp](https://docs.cssharp.dev/)
- [Список игровых событий CS2](https://cs2.poggu.me/dumped-data/game-events/)
- [Схемы (свойства сущностей)](https://cs2.poggu.me/dumped-data/offsets/)
