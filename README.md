# Loci
Loci is a web-based platform for discovering and sharing geotagged photos on an interactive map.
Images are automatically enriched with EXIF metadata and displayed as location-based content.
---

## Run locally

### Backend
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm start
```
Frontend: http://localhost:4200  
Backend: http://localhost:8080

---

## Tech Stack

- Angular (Frontend)
- Spring Boot (Backend)
- H2 Database
- imgBB (image hosting)
- Gemini API (image tagging)

---

## Structure

```
/project-root
├── frontend
├── backend
```
---

## Documentation

See:
- [Frontend Documentation](frontend/README.md)
- [Backend Documentation](backend/README.md)
---

## Team

- Madita Flörl
- Simon Masooglu
- Simon Schwärzler 
- Florian Matthias Breuker 
- Mark-Anthony Estranero
- David Bizzaro 