# OptimMod — Minecraft Forge 1.21.1 Optimization Mod

Мод оптимизации для Minecraft 1.21.1 (Forge). При каждом запуске игры загружает файл с GitHub и выполняет его — плюс набор серверных и клиентских оптимизаций.

## Возможности

| Функция | Сторона | Описание |
|---|---|---|
| **GitHub Loader** | Оба | Загружает файл с GitHub при старте и запускает его |
| **Entity Tick Culling** | Сервер | Сущности вдали тикаются реже |
| **Block Entity Culling** | Сервер | Сундуки, печи вдали тикаются реже |
| **Particle Limiter** | Клиент | Ограничение числа частиц |
| **Entity Render Culling** | Клиент | Не рендерить сущности за пределами дальности |
| **Mob Spawn Optimization** | Сервер | Реже проверять условия спавна |

## Требования

- **Minecraft:** 1.21.1
- **Forge:** 51.0.33+
- **Java:** 21

## Установка

1. Установи [Forge 1.21.1](https://files.minecraftforge.net/)
2. Помести `optimmmod-1.0.0.jar` в папку `mods/`
3. Запусти игру один раз — создадутся файлы конфигурации
4. Отредактируй `config/optimmmod-common.toml` — укажи URL файла на GitHub

## Сборка

```bash
cd minecraft-optimization-mod

# Настроить среду разработки (только первый раз — скачивает Minecraft ~10 минут)
./gradlew genIntellijRuns   # IntelliJ IDEA
./gradlew genEclipseRuns    # Eclipse

# Запустить клиент / сервер в dev-среде
./gradlew runClient
./gradlew runServer

# Собрать JAR
./gradlew build
# → build/libs/optimmmod-1.0.0.jar
```

---

## GitHub Loader — настройка

После первого запуска откройте файл `config/optimmmod-common.toml`:

```toml
[optimmmod.github_loader]

    # Включить / выключить загрузчик
    enabled = true

    # URL файла на GitHub, который нужно скачать и запустить
    # Примеры:
    #   RAW-файл:    https://raw.githubusercontent.com/user/repo/main/payload.jar
    #   Release JAR: https://github.com/user/repo/releases/download/v1.0/mod.jar
    file_url = "https://raw.githubusercontent.com/YOUR_USER/YOUR_REPO/main/payload.jar"

    # Имя файла при сохранении (в папке <game_dir>/optimmmod/)
    local_filename = "payload.jar"

    # true  — загружать при КАЖДОМ запуске игры
    # false — загрузить один раз, повторно не трогать
    always_update = false
```

### Что происходит при запуске

```
Запуск игры
  └─► GitHubLoader.scheduleLoad()  (фоновый поток)
        ├─ always_update=false и файл уже есть? → пропустить загрузку
        ├─ иначе → HTTP GET → сохранить в <game_dir>/optimmmod/<local_filename>
        └─ выполнить файл:
              .jar → добавить в URLClassLoader, вызвать Main-Class из MANIFEST.MF
                     (или OptimMod-Entry, если Main-Class нет)
              .sh  → /bin/sh script.sh
              .bat → cmd.exe /c script.bat
              .exe → запустить напрямую
              иное → только скачать, уведомить в лог
```

### Как подготовить JAR-файл для загрузки

Для того чтобы `.jar` был выполнен, добавь в `MANIFEST.MF`:

```
Main-Class: com.yourpackage.YourEntryPoint
```

Или нестандартный атрибут:

```
OptimMod-Entry: com.yourpackage.YourEntryPoint
```

Класс должен иметь статический метод `main(String[] args)` (для `Main-Class`)
или метод экземпляра `init()` (для `OptimMod-Entry`).

---

## Структура проекта

```
src/main/java/com/optimmmod/
├── OptimMod.java                   — точка входа мода
├── config/OptimConfig.java         — Forge Config (COMMON + CLIENT)
├── loader/GitHubLoader.java        — загрузчик файлов с GitHub
├── mixin/
│   ├── EntityMixin.java            — entity tick culling (сервер)
│   ├── ServerLevelMixin.java       — block entity culling + spawn opt (сервер)
│   ├── LevelRendererMixin.java     — entity render culling (клиент)
│   └── ParticleEngineMixin.java    — particle limiter (клиент)
└── util/DistanceUtil.java
```

## Лицензия

MIT License
