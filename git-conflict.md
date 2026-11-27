# Описание конфликта и его решения

## Где возник конфликт

Конфликт возник в файле `README.md`, в разделе «Основной пользовательский сценарий».

## Причина

Одна и та же строка была изменена в двух ветках:

- в `main` (коммит `docs: extend user scenario in README (main version)`) в конец строки было добавлено: «Заказ можно оплатить онлайн или при получении».
- в `fix/conflict-demo` (коммит `docs: mention delivery options in README (conflict-demo version)`) в конец той же строки было добавлено: «Доступна доставка по городу и самовывоз со склада».

При выполнении `git merge fix/conflict-demo` в `main` Git не смог автоматически объединить изменения и показал маркеры конфликта:

```
<<<<<<< HEAD
... оплатить онлайн или при получении.
=======
... доставка по городу и самовывоз со склада.
>>>>>>> fix/conflict-demo
```

## Как был решён

Конфликт исправлен вручную: обе версии объединены в одну строку, содержащую информацию и об оплате, и о доставке. Маркеры `<<<<<<<`, `=======`, `>>>>>>>` удалены.

Результат зафиксирован отдельным коммитом:
`fix: resolve merge conflict in README (combine payment and delivery info)`.

## Команды

```bash
git checkout -b fix/conflict-demo
# изменение README.md в ветке
git add README.md
git commit -m "docs: mention delivery options in README (conflict-demo version)"
git checkout main
git merge fix/conflict-demo        # <- конфликт
# ручное исправление README.md
git add README.md
git commit -m "fix: resolve merge conflict in README (combine payment and delivery info)"
```

## Граф веток

Граф веток доступен в GitHub Network по ссылке:
https://github.com/ROHEXgg/building-materials-store/network

(вкладка **Insights → Network** в репозитории).
