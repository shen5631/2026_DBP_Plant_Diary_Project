"""프론트 확인용 간단한 웹 서버.

사용:  python serve.py          (기본 5500번 포트)
       python serve.py 5173     (포트를 바꾸고 싶을 때)

python -m http.server 는 Windows 설정에 따라 css, js, svg 파일의 형식을 잘못 알려줘서
화면이 스타일 없이 보이거나 아이콘이 깨질 수 있다. 이 서버는 형식을 직접 지정해서 그 문제를 막는다.
백엔드 CORS가 허용하는 포트(5500, 5173, 3000, 8000)로 열어야 API 호출이 된다.
"""
import http.server
import os
import socketserver
import sys

PORT = int(sys.argv[1]) if len(sys.argv) > 1 else 5500


class Handler(http.server.SimpleHTTPRequestHandler):
    extensions_map = {
        **http.server.SimpleHTTPRequestHandler.extensions_map,
        ".html": "text/html; charset=utf-8",
        ".css": "text/css; charset=utf-8",
        ".js": "application/javascript; charset=utf-8",
        ".svg": "image/svg+xml",
        ".json": "application/json; charset=utf-8",
    }

    def end_headers(self):
        self.send_header("Cache-Control", "no-cache")      # 수정한 파일이 바로 반영되도록
        super().end_headers()


os.chdir(os.path.dirname(os.path.abspath(__file__)))       # 이 파일이 있는 폴더(frontend)를 연다
socketserver.TCPServer.allow_reuse_address = True
with socketserver.TCPServer(("", PORT), Handler) as server:
    print(f"http://localhost:{PORT} 에서 열려 있어요. 끄려면 Ctrl+C")
    server.serve_forever()
