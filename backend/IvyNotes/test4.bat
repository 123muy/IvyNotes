@echo off
chcp 65001 > nul
echo === GET /api/comments?noteId=100 (should have no comments) ===
curl.exe -s -w "\nHTTP:%%{http_code}\n" "http://127.0.0.1:9090/api/comments?noteId=100" -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI2IiwidXNlcm5hbWUiOiJTMjAyMjAwMSIsImlhdCI6MTc4MjgzNDAzNCwiZXhwIjoxNzgyOTIwNDM0fQ.V1kRQeO10TRb3UNSsQwG659ploODAXmwMR0M1Y8ILskRdtjwgsC2dlgoQUGaPlPRjj19RpRyS2KKJygIjMpcqw"
echo === GET /api/comments?noteId=999 (non-existent note) ===
curl.exe -s -w "\nHTTP:%%{http_code}\n" "http://127.0.0.1:9090/api/comments?noteId=999" -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI2IiwidXNlcm5hbWUiOiJTMjAyMjAwMSIsImlhdCI6MTc4MjgzNDAzNCwiZXhwIjoxNzgyOTIwNDM0fQ.V1kRQeO10TRb3UNSsQwG659ploODAXmwMR0M1Y8ILskRdtjwgsC2dlgoQUGaPlPRjj19RpRyS2KKJygIjMpcqw"
echo DONE