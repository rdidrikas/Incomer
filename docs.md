# Helpful docs

## Starting up the program
```bash
docker compose up -d
```

## Error Codes

| Code | Http Status Name | Http Status Code | Category | Meaning |
| ---- | ---------------  | ---------------- | -------- | ------- |
| `0` | `HttpStatus.INTERNAL_SERVER_ERROR` | `500` | System | Unexpected error/crash
| `1005` | `HttpStatus.UNAUTHORIZED`| `401` | Auth | Incorrect password 
| `1006` | `HttpStatus.CONFLICT` | `409` | Registration | Email already taken
| `1007` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Password does not meet the requirements
| `1008` | `HttpStatus.BAD_REQUEST` | `400` | Validation | @Valid validation error
| `1009` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Password is longer than 72 bytes in UTF-8
| `4001` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Unknown transaction type
| `4002` | `HttpStatus.BAD_REQUEST` | `400` | Validation | Category does not belong to the transaction type
| `4041` | `HttpStatus.NOT_FOUND` | `404` | Lookup | User not found
| `4042` | `HttpStatus.NOT_FOUND` | `404` | Lookup | Account not found
| `4045` | `HttpStatus.NOT_FOUND` | `404` | Lookup | Transaction not found