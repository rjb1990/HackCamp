To run the application please utilise the command below in your terminal window.

$env:JAVA_HOME = 'C:\Program Files\Java\jdk-27'
cd "HackCamp\broker\monitoring"
.\start.ps1
cd "HackCamp\broker"
.\mvnw.cmd spring-boot:run