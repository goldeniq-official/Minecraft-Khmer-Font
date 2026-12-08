"""Builds REPORT.pdf from REPORT.md: Markdown to HTML (Python-Markdown), then Microsoft Edge prints it.

python make-pdf.py            (needs: pip install markdown; Microsoft Edge on Windows)
"""
import pathlib
import subprocess
import markdown

here = pathlib.Path(__file__).resolve().parent
body = markdown.markdown((here / "REPORT.md").read_text(encoding="utf-8"), extensions=["tables"])
css = """
@page { size: A4; margin: 16mm 15mm; }
body { font-family: "Segoe UI", "Khmer UI", sans-serif; font-size: 10pt; line-height: 1.45; color: #1a1a1a; }
h1 { font-size: 19pt; margin: 0 0 8pt; }
h2 { font-size: 13pt; margin: 16pt 0 5pt; break-after: avoid; }
table { border-collapse: collapse; width: 100%; margin: 6pt 0 10pt; font-size: 9pt; break-inside: avoid; }
th { background: #dde3ea; text-align: left; }
th, td { padding: 4pt 6pt; vertical-align: top; }
tr:nth-child(even) td { background: #f1f3f6; }
img { max-width: 100%; max-height: 120mm; display: block; margin: 6pt auto 10pt; break-inside: avoid; }
code { font-family: Consolas, monospace; font-size: 8.5pt; background: #eef0f3; padding: 0 2pt; }
a { color: #1f4f8a; text-decoration: none; word-break: break-all; }
hr { border: 0; height: 1px; background: #ccc; margin: 14pt 0 6pt; }
"""
html = here / "REPORT.html"
html.write_text(f'<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>Khmer in Minecraft: report for Mojang Studios</title>'
                f"<style>{css}</style></head><body>{body}</body></html>", encoding="utf-8")
edge = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
subprocess.run([edge, "--headless", "--disable-gpu", "--no-pdf-header-footer",
                f"--print-to-pdf={here / 'REPORT.pdf'}", html.as_uri()], check=True)
html.unlink()
print("wrote", here / "REPORT.pdf")
