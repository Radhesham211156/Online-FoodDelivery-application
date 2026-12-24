# Online Food Delivery architecture

```mermaid
flowchart LR
  B[HTML / CSS / JS] -->|JSON over REST| S[Spring Security] --> C[Controller] --> V[Service] --> R[Repository] --> D[(MySQL 8)]
```
Controllers exchange DTOs, services own transactions and price calculation, repositories handle data access.
Login uses a server session with CSRF protection, since pages and API share one origin.

## ER diagram
```mermaid
erDiagram
  roles ||--o{ users : has
  users ||--o{ restaurants : owns
  users ||--o{ addresses : saves
  users ||--o| carts : has
  users ||--o{ orders : places
  restaurants ||--o{ food_items : serves
  food_categories ||--o{ food_items : groups
  restaurants |o--o{ carts : "limits to"
  carts ||--o{ cart_items : contains
  food_items ||--o{ cart_items : in
  restaurants ||--o{ orders : receives
  coupons |o--o{ orders : discounts
  orders ||--|{ order_items : contains
  food_items ||--o{ order_items : sold_as
  orders ||--o| payments : paid_by
  orders ||--o| reviews : reviewed_in
```

## Frontend
Multi-page static site served by Spring Boot from `static/`.
- `css/base.css`: colors, type and shared components
- `js/api.js`: the one place that calls the backend (adds the CSRF header)
- `pages/`: one HTML file per screen, each with its own script in `js/`

## Build order
1. Foundation (this step) 2. Authentication and roles 3. Restaurants and menus
4. Cart and coupons 5. Orders and payments 6. Owner dashboard 7. Admin dashboard
