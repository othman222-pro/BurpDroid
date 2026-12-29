# Tests Report

## Unit tests

| Module | Test file | Coverage |
|---|---|---|
| core:common | AppResultTest | Success/Failure paths |
| core:network-engine | HttpMethodTest | parse (GET, case-insensitive, unknown) |
| core:network-engine | HttpHeadersTest | add, get, set, remove, copy |
| core:network-engine | HttpParserTest | GET/POST/response/malformed |
| feature:intruder | IntruderEngineTest | countPositions, Sniper, Battering Ram |

**How to run**: Automatic via GitHub Actions.

## Not tested (honest)

- Proxy server runtime (socket testing)
- TLS MITM (cert validation in test env)
- Intercept pausing (concurrency)
- Scanner checks (real HTTP endpoints)
- UI (Compose)
- Room migrations
- DataStore

## Manual verification (required on device)

- [ ] Proxy starts on 8080
- [ ] HTTP requests appear in History
- [ ] Repeater sends requests
- [ ] Decoder Base64 works
- [ ] Scanner passive runs
- [ ] Scanner detects missing headers
- [ ] Intercept pauses request
- [ ] CA export works
