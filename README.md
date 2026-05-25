# PharmaSys v2 — Fully Dynamic Pharmacy Management System

## What's dynamic (nothing hardcoded)
- Dashboard stats: total medicines, low stock count, expiring soon count, today's revenue/transactions — all live from DB
- Low stock list: pulled from DB with configurable threshold
- Expiring soon list: all medicines expiring within 30 days from DB
- Recent sales list: last 10 sales from DB
- Activity log: every action (add/edit/delete medicine, supplier, category, process sale) logged to DB and shown live
- Medicine dropdowns: category and supplier dropdowns populated from DB — add a new category/supplier and it appears immediately
- All tables: data loaded fresh from DB on every page load
- Search: live Ajax search across medicine names
- Stock validation in sales: checks actual DB stock before allowing checkout

## How to run

### Start backend (port 8080)
    cd backend
    mvn spring-boot:run

### Start frontend (port 8081) — separate terminal
    cd frontend
    mvn spring-boot:run

Open: http://localhost:8081

## Pages
| URL | Description |
|-----|-------------|
| / | Dashboard — live stats, alerts, recent sales, activity log |
| /medicines | Medicine list with live search + CRUD |
| /medicines/add | Add medicine (category & supplier from DB) |
| /medicines/edit/{id} | Edit medicine (pre-filled, dropdowns from DB) |
| /sales | POS checkout + recent sales history |
| /suppliers | Add/delete suppliers |
| /categories | Add/delete categories |

## Activity log actions tracked
- MEDICINE_ADDED, MEDICINE_UPDATED, MEDICINE_DELETED
- SUPPLIER_ADDED, SUPPLIER_UPDATED, SUPPLIER_DELETED
- CATEGORY_ADDED, CATEGORY_DELETED
- SALE_PROCESSED
- STOCK_LOW (auto-triggered when stock drops below 50)

## Swap to PostgreSQL
Change backend/src/main/resources/application.properties:
    spring.datasource.url=jdbc:postgresql://localhost:5432/pharmacydb
    spring.datasource.username=youruser
    spring.datasource.password=yourpass
    spring.jpa.hibernate.ddl-auto=update
And replace H2 dependency with postgresql in pom.xml.
