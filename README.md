# Incomer

## Running the app

Copy `.env.example` to `.env` in the repo root and fill in the values. Both ways below use it.

### Everything in Docker

```bash
docker compose up -d --build
```

The frontend runs on http://localhost:3000 and the backend on http://localhost:8080.

### Only MySQL in Docker, backend on the host

This needs Java 21. Run it from the repo root, because that is where the backend looks for `.env`:

```bash
docker compose stop backend   # both backends use port 8080
docker compose up -d --wait mysql
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

Use this for working on the API. The Vite proxy only works inside Docker, so a frontend started on the host cannot reach the API.

## Running the database

- run `docker compose up`
- in another terminal run `docker run --rm --network container:guide-mysql -it alpine`
- then you can use curl

### To search the db
- docker exec -it guide-mysql mysql -u root -p
- Enter the password
- `USE <name>`, with the value of `MYSQL_DATABASE` from `.env`
- You're in!

### Delete all rows in transactions
```sql
-- first select the database, as described above
delete from transactions;
```