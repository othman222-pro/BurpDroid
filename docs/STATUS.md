# Implementation Status

## Implemented ✅

| Feature | Status |
|---|---|
| HTTP Proxy | ✅ |
| HTTPS MITM | ✅ (needs CA) |
| TLS CA generation | ✅ |
| Intercept (req + resp) | ✅ |
| HTTP History | ✅ |
| Repeater | ✅ |
| Decoder | ✅ |
| Comparer | ✅ |
| Sequencer | ✅ |
| Target Scope UI | ✅ |
| Cookie Editor | ✅ |
| Match & Replace | ✅ (in-memory) |
| Intruder | ✅ |
| WebSocket detection | ✅ (recording) |
| API Tools | ✅ |

## Partially Implemented ⚠️

| Feature | Missing |
|---|---|
| Scanner Passive | Headers + Info Disclosure only |
| Scanner Active | Error-based SQLi, reflected XSS, Path Traversal, SSRF, Open Redirect. No Blind/Time-based/IDOR/CSRF |
| WebSocket Interception | Detection only (no MITM) |
| HTTP/2 | Basic |
| Match & Replace | No persistence |
| Cookie Editor | Read-only |
| Scope enforcement | Stored but not enforced by proxy |

## Not Implemented ❌

- Session Manager (full)
- Macros
- Extension API
- Certificate Pinning bypass
- IDOR/CSRF/Auth scanning
- Blind SQLi/Time-based
- DOM XSS

## BurpDroid is NOT

- ❌ Burp Suite replacement
- ❌ Full scanner
- ❌ Pinning bypass tool
