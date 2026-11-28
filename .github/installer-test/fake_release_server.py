"""Fake of the GitHub release downloads + releases API for the installer tests (runs inside the test container).

  GET /latest/download/<name>       -> <root>/latest/<name>            (installer: COCKTAILPI_DOWNLOAD_URL)
  GET /releases?per_page=..&page=.. -> <root>/releases.json, paged     (updater / update check)
  GET /assets/<tag>/<name>          -> <root>/assets/<tag>/<name>      (release assets)
"""
import json
import os
import sys
from http.server import HTTPServer, SimpleHTTPRequestHandler
from urllib.parse import urlparse, parse_qs

ROOT = sys.argv[1] if len(sys.argv) > 1 else "/srv/fake"


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=ROOT, **kwargs)

    def do_GET(self):
        url = urlparse(self.path)
        if url.path.rstrip("/") == "/releases":
            query = parse_qs(url.query)
            per_page = int(query.get("per_page", ["30"])[0])
            page = int(query.get("page", ["1"])[0])
            with open(os.path.join(ROOT, "releases.json")) as f:
                releases = json.load(f)
            body = json.dumps(releases[(page - 1) * per_page:page * per_page]).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
            return
        if url.path.startswith("/latest/download/"):
            self.path = "/latest/" + url.path[len("/latest/download/"):]
        super().do_GET()


HTTPServer(("127.0.0.1", 8099), Handler).serve_forever()
