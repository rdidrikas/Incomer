# Incomer

## Running the database

- run `docker compose up`
- in another terminal run `docker run --rm --network container:guide-mysql -it alpine`
- then you can use curl

### To search the db
- docker exec -it guide-mysql mysql -u root -p
- Enter the password
- USE mydatabase
- You're in!

### Delete all rows in transactions
```sql
use main;
delete from expense_model;
delete from income_model;
```