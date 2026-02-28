Hallo! Hier eine kurze Anleitung, wie ihr unser Projekt baut und startet.

Schritte:
1. Geht in den Docker-Ordner:
   cd Implementierung/backend/app/Docker

2. Fahrt die Container hoch (baut auch direkt alles neu):
   docker compose up --build

3. SonarQube starten:
   cd Implementierung/backend/app
   docker compose -f docker-compose.sonar.yml up -d




Wichtig für Mac-User (M1/M2) oder falls Docker meckert:
Unsere Images (MariaDB, Java, etc.) sollten eigentlich überall laufen. Falls es trotzdem kracht, schaut bitte in den Docker-Einstellungen, ob "Rosetta" an ist, oder tragt "platform: linux/amd64" beim passenden Service im docker-compose.yml ein.

Zugriff auf die App:
Einfach im Browser aufrufen: http://localhost/#landing

Zugriff auf die Sonarqube App:
Einfach im Browser aufrufen: http://localhost:9000 
login: admin
password: Adminadmin&26

Zugriff auf die SMTP4Dev App:
Einfach im Browser aufrufen: http://127.0.0.1:5000/    

Zugangsdaten (Admin):
E-Mail: admin@test.de oder manager@test.de oder user@test.de    
Passwort für alle : password 


Sal_Poli Gruppe
Beste Grüße und wir Hoffen auf eine gute Bewertung :) .
