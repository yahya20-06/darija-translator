import base64
import json
import urllib.request

URL = "http://localhost:8080/darija-translator/api/translate"
TOKEN = base64.b64encode(b"student:darija123").decode("ascii")

payload = json.dumps({"text": "Where is the train station?", "sourceLang": "English"}).encode("utf-8")
req = urllib.request.Request(
    URL,
    data=payload,
    headers={
        "Content-Type": "application/json",
        "Authorization": f"Basic {TOKEN}",
    },
    method="POST",
)

with urllib.request.urlopen(req) as resp:
    data = json.loads(resp.read().decode("utf-8"))
    print("Darija:", data.get("darijaTranslation"))