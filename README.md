# FoodBridge 🌉

> Connecting surplus food from restaurants and events to orphanages and shelters — coordinated via nearest NGO match.

## 🚨 Problem

Every day, restaurants and events discard surplus food while orphanages and shelters face food insecurity. Volunteers exist who want to help, but there's no system to coordinate them efficiently.

## 💡 Solution

FoodBridge is an open-source platform that:
- Lets **donors** (restaurants, individuals, event organizers) post surplus food with quantity and pickup window
- Matches the post to the **nearest NGO** using Haversine distance logic
- Allows **volunteers** to claim and deliver food
- Auto-expires unclaimed posts via scheduled jobs
- Rates both donors and volunteers for accountability

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3, Java 17 |
| Database | MySQL |
| Auth | JWT |
| Distance Logic | Haversine Algorithm |
| Scheduling | Spring Scheduler |
| API Docs | Swagger/OpenAPI |

## 🏗️ Project Status

🚧 **Active Development** — base structure in progress. Contributors welcome.

## 🤝 How to Contribute

1. Fork the repository
2. Check open [Issues](https://github.com/Mahalakshmi2101/FoodBridge/issues)
3. Comment on the issue you want to pick up
4. Submit a PR with your changes

Look for issues tagged `good first issue` to get started.

## 📌 Planned Features

- [ ] Donor registration and food post creation
- [ ] Volunteer claim system with conflict handling
- [ ] Haversine-based nearest NGO matching
- [ ] Scheduled expiry for unclaimed posts
- [ ] Rating system for donors and volunteers
- [ ] Volunteer dashboard
- [ ] NGO admin panel
- [ ] Email notifications on claim/expiry
- [ ] Map view of active food posts

## 📄 License

MIT License

## 📡 API Endpoints

### NGOs
| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/ngos` | Register an NGO/shelter with `totalResidents` and `mealsPerDay` |
| GET | `/api/ngos` | List all NGOs |
| GET | `/api/ngos/{id}` | Get one NGO with its daily meal requirement |
| PUT | `/api/ngos/{id}` | Update NGO details and capacity |
| GET | `/api/ngos/{id}/meal-tracking` | Meal tracking summary for an NGO |

### Food Posts
| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/food-posts` | Create a food post and auto-match it to nearby NGOs |
| GET | `/api/food-posts` | List all food posts |
| GET | `/api/food-posts/{id}` | Get one food post with its allocations |
| GET | `/api/food-posts/{id}/allocations` | List the NGO allocations for a post |

**Matching rules:** each NGO needs `totalResidents * mealsPerDay` meals per day. When a food post is created, NGOs are ordered by Haversine distance from the pickup point. If the quantity is enough for the nearest NGO's daily requirement, the whole quantity goes to that NGO. If not, the quantity is split across nearby NGOs (default radius 25 km, set by `foodbridge.matching.max-radius-km`) in proportion to each NGO's daily requirement.
