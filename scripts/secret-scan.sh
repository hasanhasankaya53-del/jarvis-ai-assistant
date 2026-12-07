#!/usr/bin/env bash
# Depoda API anahtarı / token benzeri değer varsa hata verir.
set -u
PATTERN='(sk-[A-Za-z0-9_-]{20,}|AIza[0-9A-Za-z_-]{30,}|gh[pousr]_[A-Za-z0-9]{30,}|xox[baprs]-[A-Za-z0-9-]{10,}|-----BEGIN [A-Z ]*PRIVATE KEY-----|(API_KEY|ACCESS_TOKEN|SECRET|CREDENTIAL|PASSWORD)[A-Z_]*=[A-Za-z0-9_./+-]{16,})'
if grep -rInE "$PATTERN" . --exclude-dir=.git --exclude-dir=node_modules --exclude=secret-scan.sh; then
  echo "HATA: Olası gizli değer bulundu (yukarıda)." >&2; exit 1
fi
echo "Gizli değer taraması temiz."
