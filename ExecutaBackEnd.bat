@ECHO OFF
set JAVA_HOME=C:\Desenv\JavaProjects\ASSUNEB\associacao_spring_boot_20251208\openJdk-25

REM cd /d "c:\Desenv\JavaProjects\ASSUNEB\associacao_spring_boot_20251208"
REM mvnw.cmd clean install
cd /d "c:\Desenv\JavaProjects\ASSUNEB\associacao_spring_boot_20251208" && .\mvnw.cmd clean package -DskipTests && C:\Desenv\JavaProjects\ASSUNEB\associacao_spring_boot_20251208\openJdk-25\bin\java.exe -jar target\associacao-0.0.1-SNAPSHOT.jar

