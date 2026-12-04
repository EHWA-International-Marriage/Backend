#!/bin/bash
set -o pipefail
umask 077
while true; do
  file="/backups/$(date +%Y%m%d-%H%M%S).sql.gz"
  if mariadb-dump -h mariadb -u "$DB_USERNAME" --single-transaction "$DB_NAME" | gzip > "$file.tmp"; then
    mv "$file.tmp" "$file"
    echo "backup done: $file"
    # 백업에 성공했을 때만 오래된 파일을 지운다
    find /backups -name '*.sql.gz' -mtime +14 -delete
  else
    rm -f "$file.tmp"
    echo "backup failed" >&2
  fi
  sleep 86400
done
