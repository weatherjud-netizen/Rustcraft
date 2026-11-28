# Rustcraft Boost

**Автор: NapoleonJavaON**

Экстремальный буст FPS для Minecraft на Android и не только. Мод-«комбайн»: складывает несколько агрессивных оптимизаций в один тумблер.

## Что бустит (комбайн)
- **Entity culling** — мобы/предметы за пределами дистанции не рендерятся.
- **Редукция частиц** — часть новых частиц отбрасывается (меньше нагрузка).
- **Fast graphics** — принудительно, без теней сущностей и biome blend.
- **Туман/облака off** — меньше overdraw.
- **Dynamic render distance** — автоматически режет дальность при просадке FPS до целевых 60.

## Совместимость
Не конфликтует с **Sodium / Lithium** — трогает только ванильные `GameOptions` и собственные миксины (`EntityRenderer.shouldRender`, `ParticleManager.addParticle`), которые эти моды не используют.

## Установка
1. Поставь Fabric Loader 1.21.4 + Fabric API.
2. Положи `Rustcraft-Boost-1.0.0.jar` в папку `mods/`.
3. В Mod Menu появится иконка мода.

## Сборка
GitHub Actions собирает jar на каждый push и публикует релиз (jar + исходники).

## Лицензия
MIT. Автор: NapoleonJavaON.