# Helpful docs

## Starting up the program
```bash
docker compose up -d
```

## Error Codes

| Code | Http Status Name | Http Status Code | Category | Meaning |
| ---- | ---------------  | ---------------- | -------- | ------- |
| `0` | `HttpStatus.INTERNAL_SERVER_ERROR` | `500` | System | Unexpected error/crash
| `1005` | `HttpStatus.UNAUTHORIZED`| `401` | Auth | Incorrect email or password 
| `1006` | `HttpStatus.CONFLICT` | `409` | Registration | Email already taken
| `1007` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Password does not meet the requirements
| `1008` | `HttpStatus.BAD_REQUEST` | `400` | Validation | @Valid validation error
| `1009` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Password is longer than 72 bytes in UTF-8
| `1010` | `HttpStatus.UNAUTHORIZED` | `401` | Auth | Not logged in, or the session has ended
| `1011` | `HttpStatus.FORBIDDEN` | `403` | Auth | CSRF token is missing or does not match the `XSRF-TOKEN` cookie
| `4001` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Unknown transaction type
| `4002` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Category does not belong to the transaction type
| `4003` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Request body is missing, is not valid JSON, or has a value of the wrong type
| `4004` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Required parameter or file is missing, or a parameter has the wrong type
| `4005` | `HttpStatus.BAD_REQUEST` | `400` | Import | CSV file is not a SEB export or has a row that cannot be read
| `4041` | `HttpStatus.NOT_FOUND` | `404` | Lookup | User not found
| `4045` | `HttpStatus.NOT_FOUND` | `404` | Lookup | Transaction not found