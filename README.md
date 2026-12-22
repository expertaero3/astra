# ASTRA CLIENT 1.0 (Fabric, Minecraft 1.21.4)

## Сборка .jar
Вариант A (GitHub, ничего не ставить): создайте репозиторий, загрузите всё содержимое этой папки
(включая скрытую .github), откройте Actions → build, скачайте артефакт astra-client.

Вариант B (на ПК): JDK 21 + Gradle 8.12, в папке проекта: `gradle build`. Результат в build/libs
(берите файл без "-sources").

## Установка
1. Установите Fabric Loader для 1.21.4 (fabricmc.net).
2. В %appdata%\.minecraft\mods положите astra-client-1.0.0.jar и Fabric API для 1.21.4.
3. Для FPS добавьте Sodium и Lithium.

## Статус в Discord
1. discord.com/developers/applications → New Application, имя ASTRA CLIENT.
2. Rich Presence → Art Assets: загрузите discord_logo.png с именем `logo`.
3. Скопируйте Application ID.
4. Запустите игру один раз, откройте и закройте меню модулей, выйдите из игры.
5. В .minecraft/config/astra.json впишите ID в "discordAppId" и запустите игру снова.

## Управление
Правый Shift: модули. C: приближение.
