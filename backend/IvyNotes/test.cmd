@echo off
start /b java -jar "C:\Users\ASUS\Desktop\????\backend\IvyNotes\target\IvyNotes-0.0.1-SNAPSHOT.jar" > "C:\Users\ASUS\Desktop\????\backend\IvyNotes\run-diag.log" 2>&1
timeout /t 15 /nobreak > nul
curl.exe -s -w "\nHTTP:%%{http_code}" "http://127.0.0.1:9090/api/auth/login" -X POST -H "Content-Type: application/json" -d "{\"username\":\"S2022001\",\"password\":\"123456\"}" > "C:\Users\ASUS\Desktop\????\backend\IvyNotes\resp.json" 2>&1
type "C:\Users\ASUS\Desktop\????\backend\IvyNotes\resp.json"
echo ---END---
