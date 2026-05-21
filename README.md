# Rate Limiter

Token bucket rate limiter built with Java 21, Spring Boot, and Redis. Multi-tier (FREE, PREMIUM, ENTERPRISE), JWT auth, returns 429 with `Retry-After` when you're over the limit.

## Run it

```bash
docker compose up -d

# One-time key generation
docker run --rm -v "$(pwd)/keys:/keys" alpine/openssl \
    genpkey -algorithm RSA -out /keys/private.pem -pkeyopt rsa_keygen_bits:2048
docker run --rm -v "$(pwd)/keys:/keys" alpine/openssl \
    rsa -pubout -in /keys/private.pem -out /keys/public.pem

mvn spring-boot:run
```

Mint a token and hit the API:

```bash
mvn test-compile exec:java \
    -Dexec.mainClass=com.sprint.ratelimiter.util.TokenMinter \
    -Dexec.classpathScope=test \
    -Dexec.args="alice FREE"

curl -H "Authorization: Bearer <token>" http://localhost:8080/api/ping -v
```

## Tiers

| Tier       | Capacity | Refill         |
|------------|----------|----------------|
| FREE       | 10       | 0.5 tok/sec    |
| PREMIUM    | 100      | 10 tok/sec     |
| ENTERPRISE | 1000     | 100 tok/sec    |

## Design notes

**Lua over Redis transactions.** WATCH/MULTI/EXEC is optimistic and retries on conflict. Lua runs atomically in one round trip, no client-side retry loop.

**RSA for JWT.** The limiter only has the public key, so it can verify tokens but not mint them. Private key stays with the issuer.

**Fail-open by default.** If Redis is down, requests still go through. A rate-limiter outage shouldn't take down the API. Configurable via `ratelimit.failure-mode`.

**Key is `rl:user:<id>`, not `user:tier`.** Tier changes apply on next refill instead of resetting the bucket. Upgrades don't get punished by a stale low bucket.

## Tests

```bash
mvn test
```

The main one fires 500 concurrent threads at a capacity-100 bucket and checks that roughly 100 get through. If the Lua isn't atomic the count goes way over.
