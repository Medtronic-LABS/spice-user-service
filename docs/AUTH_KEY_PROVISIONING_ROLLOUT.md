# UHIS-3462: provisioning the auth-service RSA key pair per environment

## What this key is

auth-service holds one RSA key pair that it uses on itself: `AuthenticationSuccess` mints the
JWE auth token with the public key, `AuthenticationValidation` and `LogoutSuccess` decrypt it with
the private key. No other service reads or verifies this token with this key pair (confirmed by
searching every repo for `app.public-key`/`app.private-key`/`public_key.der`/`private_key.der` —
only `auth-service` matches). It is unrelated to the ES256 `INTERNAL_ASSERTION_PRIVATE_KEY` pair
used for the cross-service `X-Internal-Assertion` header.

Until UHIS-3462, every environment ran on the **same** key pair, because it was a single file
baked into the `auth-service` artifact (`src/main/resources/{private_key.der,private_key.pem,public_key.der}`).
That file is being deleted from the repo; `AuthenticationSuccess`/`AuthenticationValidation`/`LogoutSuccess`
now read `app.public-key-path`/`app.private-key-path`, backed by `PUBLIC_KEY_PATH`/`PRIVATE_KEY_PATH`,
via `RsaKeyFileLoader`. **Every environment now needs its own key pair provisioned on disk (or as a
mounted Secret) before the new artifact is deployed there** — there is no longer a key shipped in
the jar to fall back on.

## Generating a key pair

See `GENERATE_AUTH_KEY.md` for the exact commands and why they're shaped this way. Short version:
`openssl genrsa` → `openssl pkcs8 -topk8` → `openssl rsa -pubout`, the same method the original
committed key was generated with, producing the PKCS8 private key / X.509 public key
`RsaKeyFileLoader` expects (`PKCS8EncodedKeySpec` / `X509EncodedKeySpec`). Do not substitute
`openssl genpkey -outform DER` for the first step — on this OpenSSL build it silently writes a
PKCS1 key instead of PKCS8 and fails `PKCS8EncodedKeySpec` at runtime (verified against the real
loader code). Always run that doc's sanity check on the result before shipping a key anywhere.

## Per-environment matrix

Every `auth-service` replica **within one environment must mount the identical key pair** — the
token is minted by whichever pod a login lands on and decrypted by whichever pod a later request
lands on, so a per-pod or per-deploy generated key breaks cross-replica logout/validation
intermittently. Generate once per environment, store once, mount everywhere.

| Environment | How auth-service gets the key today | Action needed |
|---|---|---|
| Local (docker-compose) | `docker-compose.yml` sets `PRIVATE_KEY_PATH`/`PUBLIC_KEY_PATH` to `/run/secrets/auth-key/*`, mounted from `${LOCAL_SECRETS_PATH}/auth` (`user-service/.env`) | Already done — `local-secrets/auth/{private_key.der,public_key.der}` exist and verified loadable |
| Dev (local override) | Same compose mechanism pointed at `local-secrets/dev/auth` | Already done — verified loadable |
| Training (local override) | Same compose mechanism pointed at `local-secrets/training/auth` | Already done — verified loadable |
| Dev (deployed K8s) | Currently the committed jar key, shared with every other environment | **Not provisioned** — generate a new pair, create a K8s Secret, mount it, set `PRIVATE_KEY_PATH`/`PUBLIC_KEY_PATH` in the deployment's env/ConfigMap |
| Training/UAT (deployed K8s) | Same committed jar key | **Not provisioned** — same as above, separate key from Dev |
| Staging/QA (deployed K8s) | Same committed jar key | **Not provisioned** — same as above, separate key |
| Production (deployed K8s) | Same committed jar key | **Not provisioned** — same as above, separate key. Generate last, right before the production cutover window |

This repo checkout has no K8s manifests (they live in the DevOps-owned deploy repo/pipeline), so the
exact Secret name, namespace and mount path for the deployed environments need confirming with
DevOps — follow the `local-secrets` layout as the reference shape: one `private_key.der` +
`public_key.der` pair per environment, mounted read-only at a path, referenced by
`PRIVATE_KEY_PATH`/`PUBLIC_KEY_PATH`.

Example K8s Secret + mount, mirroring the compose volume:

```sh
kubectl create secret generic auth-service-rsa-key \
  --from-file=private_key.der=./private_key.der \
  --from-file=public_key.der=./public_key.der \
  -n <namespace>
```

```yaml
# auth-service deployment
env:
  - name: PRIVATE_KEY_PATH
    value: /run/secrets/auth-key/private_key.der
  - name: PUBLIC_KEY_PATH
    value: /run/secrets/auth-key/public_key.der
volumeMounts:
  - name: auth-key
    mountPath: /run/secrets/auth-key
    readOnly: true
volumes:
  - name: auth-key
    secret:
      secretName: auth-service-rsa-key
```

## Rollout caution: this invalidates every active session, per environment, at cutover

Today all environments share one key, so a token minted in one is at least *structurally*
decryptable anywhere running the old jar. Once an environment deploys the UHIS-3462 build with its
own fresh key pair, every JWE token issued before that deploy becomes undecryptable the moment the
new pods take over (`AuthenticationValidation`/`LogoutSuccess` fail to decrypt, logging the user
out). Treat each environment's cutover like a forced global logout:

1. Generate and store that environment's key pair (above) **before** the deploy, confirm both
   files load with the sanity check.
2. Deploy during a low-traffic window; warn users in that environment to expect a forced re-login.
3. Confirm the new pods actually see the mounted Secret (`ls /run/secrets/auth-key` inside a pod,
   or check the loader doesn't log `EXCEPTION_DURING_TOKEN_UTIL`/`EXCEPTION_TOKEN_UTILS` on
   startup) before calling the environment done.
4. Smoke-test: login, logout, token refresh/validation, in that environment.

Do production last, and only after Dev/Training/Staging have each gone through this once without
surprises.

## Verification

Per-repo, after popping the UHIS-3462 stash and before pushing:

```sh
mvn -pl auth-service -Dtest=AuthenticationSuccessTest,AuthenticationValidationTest,LogoutSuccessTest test
```

After merge to `uhis-dev` in every repo (user-service, notification-service, common-service), per
the ticket's acceptance criteria:

```sh
git ls-tree -r origin/uhis-dev | grep -Ei 'private_key|\.pem|\.der'   # must print nothing
```
