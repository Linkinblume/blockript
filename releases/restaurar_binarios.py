#!/usr/bin/env python3
"""Restaura APK, EXE e ícones a partir dos arquivos .b64 do repositório.

O EXE está dividido em Blockript.exe.b64.part01, part02, ... porque o
arquivo codificado inteiro é grande demais para um único envio.
"""
import base64
from pathlib import Path

root = Path(__file__).resolve().parent.parent

for encoded in sorted(root.rglob("*.b64")):
    target = encoded.with_name(encoded.name[:-4])
    target.write_bytes(base64.b64decode(encoded.read_text()))
    print("restaurado:", target.relative_to(root))

parts = sorted(root.glob("releases/Blockript.exe.b64.part*"))
if parts:
    text = "".join(part.read_text() for part in parts)
    target = root / "releases" / "Blockript.exe"
    target.write_bytes(base64.b64decode(text))
    print("restaurado:", target.relative_to(root), f"({len(parts)} partes)")
