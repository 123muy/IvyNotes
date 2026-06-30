@echo off
chcp 65001 > nul
start /b java -jar "C:\Users\ASUS\Desktop\春藤笔记\backend\IvyNotes\target\IvyNotes-0.0.1-SNAPSHOT.jar" > "C:\Users\ASUS\Desktop\春藤笔记\backend\IvyNotes\run-diag.log" 2>&1
timeout /t 15 /nobreak > nul
curl.exe -s -w "\nHTTP:%%{http_code}" -X POST "http://127.0.0.1:9090/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"S2022001\",\"password\":\"123456\"}"
echo DONE