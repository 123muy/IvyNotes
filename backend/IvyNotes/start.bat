@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-17
set MAVEN_OPTS=-Dfile.encoding=UTF-8
set PATH=C:\Program Files\Java\jdk-17\bin;E:\apache-maven-3.9.16\bin;%PATH%
cd /d "C:\Users\ASUS\Desktop\????\backend\IvyNotes"
E:\apache-maven-3.9.16\bin\mvn.cmd spring-boot:run -DskipTests > startup.log 2>&1