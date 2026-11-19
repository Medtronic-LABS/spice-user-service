# Generating the auth-service RSA key pair (UHIS-3462)

Run this once per environment (local, dev, training, staging, prod — each gets its own, distinct
key pair). This follows the exact same method the original committed key was generated with —
confirmed by inspecting the still-live `uhis-dev` copy before it's deleted: a PKCS1 PEM from
`openssl genrsa`, converted to the PKCS8 DER `auth-service` actually loads
(`PKCS8EncodedKeySpec` in `RsaKeyFileLoader`), plus an X.509 DER public key derived from it.

```sh
# 1. Generate a 2048-bit RSA private key — classic PKCS1 PEM, same as the original key.
openssl genrsa -out private_key.pem 2048

# 2. Convert to PKCS8 DER — this is the file auth-service actually loads via PKCS8EncodedKeySpec.
openssl pkcs8 -topk8 -nocrypt -in private_key.pem -outform DER -out private_key.der

# 3. Derive the public key from the private key, as X.509 DER (what X509EncodedKeySpec expects).
openssl rsa -in private_key.pem -pubout -outform DER -out public_key.der

# 4. The PEM intermediate held the unencrypted private key in cleartext too — remove it,
#    only the two .der files should exist going forward.
shred -u private_key.pem

# 5. Sanity check both files load the way RsaKeyFileLoader loads them:
#    - "openssl pkey -check" fails loudly on a malformed key.
#    - asn1parse's 3rd line must be a SEQUENCE (the rsaEncryption AlgorithmIdentifier), not a
#      second INTEGER — a second INTEGER there means this is PKCS1, not PKCS8, and will throw
#      InvalidKeySpecException at runtime.
openssl pkey -in private_key.der -inform DER -noout -check
openssl asn1parse -in private_key.der -inform DER | head -4
```

Don't substitute `openssl genpkey -algorithm RSA ... -outform DER` for step 1 — on this OpenSSL
build that one-liner silently writes a PKCS1 key instead of PKCS8 and fails
`PKCS8EncodedKeySpec` at runtime (verified against the real loader code). `genrsa` has no such
ambiguity: it only ever writes PKCS1 PEM, which is why it's the safer, original choice here.

Result: `private_key.der` + `public_key.der`, ready to hand to whatever delivers them to the
running service for that environment (a mounted Kubernetes Secret for deployed environments, or
`local-secrets/<env>/auth/` for local docker-compose) — never commit these to the repo.
