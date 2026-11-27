# Архитектура системы «Магазин строительных товаров»

## Описание системы

«Магазин строительных товаров» — веб-сервис для продажи стройматериалов. Покупатель просматривает каталог (цемент, кирпич, инструменты и т.д.), оформляет заказ и получает уведомление о его статусе. Администратор магазина управляет каталогом и остатками.

## Основной пользовательский сценарий

Покупатель открывает каталог → выбирает товары → оформляет заказ → оплачивает → получает уведомление о статусе заказа.

## C4 Level 1 — Context

![C4 Context](docs/architecture-context.png)

Кто пользуется системой и с чем она связана:

- **Покупатель** — смотрит каталог и оформляет заказы;
- **Администратор магазина** — управляет товарами и остатками;
- **Магазин строительных товаров** — наша система;
- **Платёжная система** — внешняя система для оплаты заказов.

## C4 Level 2 — Container

![C4 Container](docs/architecture-container.png)

Из каких крупных частей состоит система:

- **Клиент (Web Browser)** — интерфейс покупателя и администратора;
- **API Gateway (nginx)** — единая входная точка; маршрутизирует запросы: `/api/products` → catalog-service, `/api/orders` → orders-service, `/api/notifications` → notification-service;
- **catalog-service (Java 21, Spring Boot, порт 8081)** — каталог товаров, CRUD `/products`;
- **orders-service (Java 21, Spring Boot, порт 8082)** — заказы, CRUD `/orders`; по HTTP обращается к catalog-service (проверка товара и цены) и к notification-service (уведомление о заказе);
- **notification-service (Java 21, Spring Boot, порт 8083)** — приём уведомлений, запись в лог;
- **PostgreSQL 16** — основная база данных (таблицы `products`, `orders`), данные хранятся в volume `db_data`;
- **Object Storage (MinIO)** — дополнительный компонент: хранение фотографий товаров.

## C4 Level 3 — Component (внутри orders-service)

![C4 Component](docs/architecture-component.png)

Внутренние части orders-service:

- **OrderController** — REST-контроллер, принимает HTTP-запросы `/orders`;
- **OrderService** — бизнес-логика заказа: проверка товара, расчёт суммы, смена статуса;
- **OrderRepository** — доступ к таблице `orders` через Spring Data JPA;
- **CatalogClient** — HTTP-клиент к catalog-service (`GET /products/{id}`);
- **NotificationClient** — HTTP-клиент к notification-service (`POST /notifications`);
- **OrderRepository** обращается к **PostgreSQL** по JDBC.

## Пояснения по выбору компонентов

- **PostgreSQL** — обязательная реляционная база по заданию; подходит для каталога и заказов (транзакции, связь товар–заказ).
- **API Gateway (nginx)** — единая точка входа: клиенту не нужно знать адреса отдельных сервисов, gateway маршрутизирует запросы и в дальнейшем возьмёт на себя балансировку.
- **Object Storage (MinIO) вместо Redis** — по теме магазина главная дополнительная задача это хранение фотографий товаров; картинки не кладут в реляционную базу, поэтому выбрано файловое/object-хранилище, совместимое с S3 API. Кэш Redis здесь дал бы меньше пользы, чем хранилище изображений.

## Исходники схем

Редактируемый исходник всех трёх схем: `docs/architecture.drawio` (открывается в diagrams.net / draw.io, три вкладки: Context, Container, Component).

Экспорты для просмотра: `docs/architecture-context.png`, `docs/architecture-container.png`, `docs/architecture-component.png`.
