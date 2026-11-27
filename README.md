# Магазин строительных товаров

Проектная тема по дисциплине «Введение в DevSecOps».

## Описание

Веб-сервис для магазина строительных товаров: каталог товаров (цемент, кирпич, инструменты, краски и т.д.), оформление заказов и уведомления о статусе заказа.

## Основной пользовательский сценарий

Покупатель открывает каталог, выбирает строительные материалы, оформляет заказ и получает уведомление о его статусе. Заказ можно оплатить онлайн или при получении. Доступна доставка по городу и самовывоз со склада.

## Целевая аудитория

- Розничные покупатели, которые делают ремонт.
- Прорабы и небольшие строительные бригады.

## Структура проекта

- `README.md` — описание проекта;
- `project-notes.md` — рабочие заметки;
- `api-plan.md` — план API;
- `git-conflict.md` — описание merge-конфликта и его решения;
- `architecture.md` + `docs/` — архитектура системы (C4);
- `src/` — исходный код API (Java 21, Spring Boot);
- `Dockerfile` — сборка образа API;
- `docker-compose.yml` — запуск API вместе с PostgreSQL;
- `checks/` — текстовые выводы проверок (docker, curl).

## API

- `GET /health` — состояние сервиса;
- `GET /products` — список товаров;
- `GET /products/{id}` — товар по id;
- `POST /products` — добавить товар;
- `PUT /products/{id}` — обновить товар;
- `DELETE /products/{id}` — удалить товар.

## Сборка и запуск в Docker

```bash
docker build -t store-api .
docker run -d -p 8080:8080 --name store-api store-api
```

Текстовый вывод проверки контейнера: `checks/container-check.txt`.

## Запуск через Docker Compose (API + PostgreSQL)

```bash
docker compose up -d --build
docker compose ps
```

Проверка CRUD и сохранения данных:

```bash
curl http://localhost:8080/products
curl -X POST http://localhost:8080/products -H "Content-Type: application/json" --data-binary @checks/product.json
docker compose down && docker compose up -d   # данные сохраняются за счёт volume db_data
docker compose logs
```

Текстовый вывод проверки: `checks/compose-check.txt`.
