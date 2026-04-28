# 🥾 E-Commerce Sneaker Data Extraction System

An automated system that fetches and tracks sneaker listings from Google Shopping via SerpApi, stores structured data in PostgreSQL, and presents insights via a React dashboard.

## 🚀 Features
- Automated sneaker data fetching via SerpApi (Google Shopping)
- Scheduled scraping twice daily (8AM & 8PM)
- Retry mechanism for failed requests
- PostgreSQL database with timestamp tracking
- REST APIs for filtering by brand, price, rating
- React dashboard with charts and filters

## 🛠️ Tech Stack
| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2, Java 21 |
| Database | PostgreSQL 16 |
| Scraping | SerpApi (Google Shopping) |
| Frontend | React.js, Recharts, Axios |
| Security | Environment variables via .env |

## 📡 REST APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/sneakers/latest | Get latest 50 sneakers |
| GET | /api/sneakers/brand/{brand} | Filter by brand |
| GET | /api/sneakers/price?min=x&max=y | Filter by price range |
| GET | /api/sneakers/rating/{min} | Filter by minimum rating |
| POST | /api/sneakers/scrape | Trigger manual scrape |

## ⚙️ Setup Instructions

### Backend
```bash
cd sneaker-tracker/backend
echo "SERPAPI_KEY=your_key_here" > .env
source .env && mvn spring-boot:run
```

### Frontend
```bash
cd sneaker-tracker/frontend/sneaker-dashboard
npm install
npm start
```

## 🔐 Security
- API keys stored in `.env` (gitignored)
- Never commit `.env` to repository

## 📊 Dashboard Features
- Brand distribution pie chart
- Price range bar chart
- Filter by brand, max price, min rating
- Direct product links
- Real-time data refresh


## 👩‍💻 Author

Pragya Tomar— Java Full Stack Developer  
[LinkedIn](https://linkedin.com/in/pragya-tomar-640523348)  
[GitHub](https://github.com/Pragya-Tomar)