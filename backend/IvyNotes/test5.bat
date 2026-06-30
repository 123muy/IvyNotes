@echo off
chcp 65001 > nul
start /b java -jar "C:\Users\ASUS\Desktop\春藤笔记\backend\IvyNotes\target\IvyNotes-0.0.1-SNAPSHOT.jar" > C:\Users\ASUS\ivy-run.log 2>&1
timeout /t 15 /nobreak > nul
echo === noteId=100 (no comments) ===
curl.exe -s -w "\nHTTP:%%{http_code}\n" "http://127.0.0.1:9090/api/comments?noteId=100" -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI2IiwidXNlcm5hbWUiOiJTMjAyMjAwMSIsImlhdCI6MTc4MjgzNDAzNCwiZXhwIjoxNzgyOTIwNDM0fQ.V1kRQeO10TRb3UNSsQwG659ploODAXmwMR0M1Y8ILskRdtjwgsC2dlgoQUGaPlPRjj19RpRyS2KKJygIjMpcqw"
echo === noteId=999 (non-existent) ===
curl.exe -s -w "\nHTTP:%%{http_code}\n" "http://127.0.0.1:9090/api/comments?noteId=999" -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI2IiwidXNlcm5hbWUiOiJTMjAyMjAwMSIsImlhdCI6MTc4MjgzNDAzNCwiZXhwIjoxNzgyOTIwNDM0fQ.V1kRQeO10TRb3UNSsQwG659ploODAXmwMR0M1Y8ILskRdtjwgsC2dlgoQUGaPlPRjj19RpRyS2KKJygIjMpcqw"
echo === noteId=103 (has comments) ===
curl.exe -s -w "\nHTTP:%%{http_code}\n" "http://127.0.0.1:9090/api/comments?noteId=103" -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI2IiwidXNlcm5hbWUiOiJTMjAyMjAwMSIsImlhdCI6MTc4MjgzNDAzNCwiZXhwIjoxNzgyOTIwNDM0fQ.V1kRQeO10TRb3UNSsQwG659ploODAXmwMR0M1Y8ILskRdtjwgsC2dlgoQUGaPlPRjj19RpRyS2KKJygIjMpcqw"
echo DONE