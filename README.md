# Магазин строительных товаров

Учебный проект по дисциплине «Введение в DevSecOps». Зафиксированная проектная тема: **магазин строительных товаров**.

## Описание системы

Веб-сервис магазина строительных товаров: каталог товаров (цемент, кирпич, инструменты, краски и т.д.), оформление заказов и уведомления о статусе заказа.

Основной пользовательский сценарий: покупатель открывает каталог → выбирает товар → оформляет заказ → получает уведомление о статусе.

## Веб-интерфейс (frontend)

Для ручной проверки API есть простой веб-интерфейс, задеплоенный на GitHub Pages:

**https://rohexgg.github.io/building-materials-store/**

Вкладки: каталог товаров (добавление/удаление), заказы (создание, смена статуса), уведомления (автообновление). Индикатор в шапке показывает доступность API. Интерфейс обращается к локально запущенной системе (`http://localhost:8080/api`), поэтому перед проверкой нужно поднять проект: `docker compose up -d --build`.

Исходник интерфейса — `frontend/index.html` (одна страница, без сборки), публикация — из ветки `gh-pages`.

## Архитектура

Система состоит из трёх микросервисов, API Gateway и базы данных:

```
Client -> API Gateway (nginx) -> catalog-service      -> PostgreSQL
                              -> orders-service       -> PostgreSQL
                              -> notification-service (логи)
```

- **gateway** (nginx, порт 8080) — единая входная точка, маршрутизация `/api/products`, `/api/orders`, `/api/notifications`;
- **catalog-service** (Java 21, Spring Boot, порт 8081) — каталог товаров, CRUD `/products`, хранит данные в PostgreSQL;
- **orders-service** (Java 21, Spring Boot, порт 8082) — заказы, CRUD `/orders`; при создании заказа по HTTP проверяет товар в catalog-service и отправляет уведомление в notification-service;
- **notification-service** (Java 21, Spring Boot, порт 8083) — приём уведомлений о заказах, вывод в лог (`docker compose logs notification`);
- **db** (PostgreSQL 16) — база `app`, данные сохраняются в volume `db_data`.

Схемы C4 (Context, Container, Component) и пояснения: [architecture.md](architecture.md), исходник — `docs/architecture.drawio`, экспорты — `docs/architecture-*.png`.

## Технологии

Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL 16, nginx, Docker, Docker Compose.

## Структура проекта

- `gateway/nginx.conf` — конфигурация API Gateway (маршрутизация + CORS для веб-интерфейса);
- `frontend/index.html` — веб-интерфейс для проверки API (GitHub Pages, ветка `gh-pages`);
- `services/catalog-service/` — сервис каталога (Dockerfile внутри);
- `services/orders-service/` — сервис заказов (Dockerfile внутри);
- `services/notification-service/` — сервис уведомлений (Dockerfile внутри);
- `docker-compose.yml` — запуск всей системы;
- `architecture.md`, `docs/` — архитектура C4;
- `checks/` — текстовые выводы проверок (контейнер, compose, финальный сценарий);
- `git-conflict.md` — описание merge-конфликта (контрольная точка Git);
- `project-notes.md`, `api-plan.md` — рабочие заметки и план API.

## Запуск

Требования: Docker Desktop / Docker Engine с Docker Compose.

```bash
docker compose up -d --build
docker compose ps
```

Все сервисы и база поднимаются одной командой. Наружу открыт только порт 8080 (API Gateway).

## Сборка и запуск отдельного сервиса (контрольная точка «Контейнер»)

Каждый сервис — самостоятельное приложение со своим Dockerfile:

```bash
docker build -t catalog-service ./services/catalog-service
docker run -d -p 8081:8081 --name catalog catalog-service
curl http://localhost:8081/health
docker ps
docker logs catalog
```

Текстовый вывод проверки контейнера: `checks/container-check.txt` (этап с одиночным API, см. историю коммитов).

## Проверка (минимальный сценарий)

```bash
# 1. Состояние системы
curl http://localhost:8080/api/health

# 2. Добавить товар в каталог
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  --data-binary @checks/product.json

# 3. Создать заказ (orders-service сам проверит товар в catalog-service
#    и отправит уведомление в notification-service)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d "{\"productId\": 1, \"quantity\": 2}"

# 4. Посмотреть заказы и уведомления
curl http://localhost:8080/api/orders
curl http://localhost:8080/api/notifications

# 5. Проверить сохранение данных после перезапуска
docker compose down && docker compose up -d
curl http://localhost:8080/api/orders   # данные на месте благодаря volume db_data
```

Текстовый вывод полной проверки: `checks/final-check.txt`. Более ранние этапы: `checks/container-check.txt`, `checks/compose-check.txt`.
