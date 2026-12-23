# Mini Manufacturing ERP
Java, Spring Boot, Spring Data JPA, MySQL, JavaScript.

## Features
- Product add, edit, delete
- Purchase adds raw material stock
- Production uses raw material and adds finished stock; blocked if stock is short
- Low-stock report

## Run
1. `CREATE DATABASE mini_erp;`
2. Set environment variables `DB_USER` and `DB_PASSWORD`
3. Run `MiniErpApplication`, then open http://localhost:8080
