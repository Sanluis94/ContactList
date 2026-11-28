"""Local integration smoke check. Start the API or the Angular development proxy."""
import json
import sys
from urllib.error import HTTPError
from urllib.parse import urlsplit
from urllib.request import Request, urlopen

base = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080").rstrip("/")
if urlsplit(base).hostname not in {"127.0.0.1", "localhost", "::1"}:
    raise SystemExit("Run this smoke check only against a local demo.")
record_id = None
person = {
    "name": "Portfolio Smoke Test",
    "email": "smoke@example.invalid",
    "phone": "11999999999",
    "zipCode": "01001000",
    "address": "Example Street",
    "city": "Sao Paulo",
    "state": "SP",
    "active": True,
    "contactType": 1,
    "contacts": [{"contact": "11999999999", "contactType": 1}],
}


def request(method, path, expected, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = Request(base + path, data=data, method=method,
                  headers={"Content-Type": "application/json"})
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        status, body = response.status, response.read()
    if status != expected:
        raise RuntimeError(f"{method} {path}: expected {expected}, got {status}")
    return body


try:
    created = json.loads(request("POST", "/api/people", 201, person))
    record_id = created["id"]
    path = f"/api/people/{record_id}"
    assert json.loads(request("GET", path, 200))["contacts"][0]["personId"] == record_id
    person["active"] = False
    request("PUT", path, 200, person)
    assert json.loads(request("GET", path, 200))["active"] is False
    assert any(item["id"] == record_id for item in json.loads(request("GET", "/api/people", 200)))
finally:
    if record_id is not None:
        request("DELETE", f"/api/people/{record_id}", 200)
if record_id is not None:
    request("GET", f"/api/people/{record_id}", 404)
print("ContactList smoke check passed: create, read, update, list, delete, 404")
