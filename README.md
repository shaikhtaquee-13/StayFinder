# StayFinder
## Hotel Booking Portal

StayFinder is a full-stack hotel booking portal developed as part of the **Thomas Cook Full Stack Development Assignment**. It allows users to explore hotels, check room availability, make reservations, manage bookings, and find alternative dates when their preferred stay is unavailable.

## Features

- Search hotels by city and travel dates.
- View hotel details, room types, amenities, and pricing.
- Check room availability for selected dates.
- Book hotel rooms with guest details.
- Generate unique booking references.
- Look up existing bookings using booking reference and email.
- Cancel existing bookings.
- Prevent overbooking through transactional inventory management.
- Suggest alternative available dates when the selected dates are unavailable.
- Validate booking details and stay dates.

## Technology Stack

| Component | Technologies |
|---|---|
| Frontend | Angular 21, TypeScript, HTML5, SCSS |
| Backend | Java 21, Spring Boot 4.2.0 |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL 8 |
| Database Migration | Flyway |
| Testing | JUnit 5, Spring Boot Test, H2 |
| Development Tools | VS Code, Git, GitHub, REST Client |

## Project Structure

```text
hotel-booking-portal/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   └── test/
│   ├── .env.example
│   ├── pom.xml
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   └── app/
│   │       ├── core/
│   │       ├── pages/
│   │       └── shared/
│   ├── angular.json
│   └── package.json
│
├── docs/
│   └── screenshots/
│
├── README.md
├── DESIGN.md
└── .gitignore
```

## Database Design

The application uses MySQL for storing hotel and booking information.

Main database tables:

- **hotels:** Stores hotel details such as name, location, description, and rating.
- **hotel_amenities:** Stores amenities associated with hotels.
- **room_types:** Stores room categories, capacity, and pricing information.
- **room_inventory:** Maintains room availability for individual dates.
- **bookings:** Stores guest details, booking references, stay dates, and booking status.

Flyway is used to manage database schema creation and initial data insertion.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/hotels` | Retrieve and search hotels |
| GET | `/api/hotels/{id}` | Retrieve hotel details |
| GET | `/api/hotels/{id}/alternatives` | Find alternative stay dates |
| GET | `/api/cities` | Retrieve available cities |
| POST | `/api/bookings` | Create a booking |
| POST | `/api/bookings/lookup` | Retrieve booking details |
| POST | `/api/bookings/cancel` | Cancel a booking |

## Booking and Inventory Management

The booking system uses database transactions to maintain accurate room availability.

- Checks room availability for every night of the selected stay.
- Updates room inventory only when sufficient rooms are available.
- Uses transactional processing to prevent partial bookings.
- Rolls back inventory changes if the complete booking cannot be fulfilled.
- Restores room availability when a booking is successfully cancelled.
- Prevents repeated cancellation of an already cancelled booking.

## Smart Alternative Date Suggestions

If rooms are unavailable for the selected dates, StayFinder suggests alternative dates for the same hotel.

The system checks room availability for alternative stays of the same duration and displays available options to help users plan their trip.

## Setup and Installation

### Prerequisites

- Java 21
- Node.js and npm
- MySQL 8
- Angular CLI
- Git

### 1. Clone the Repository

```bash
git clone <your-github-repository-url>
cd hotel-booking-portal
```

### 2. Configure the Database

Create the MySQL database:

```sql
CREATE DATABASE hotel_booking;
```

Navigate to the backend directory:

```bash
cd backend
```

Copy `.env.example` to `.env` and configure your local database username and password.

### 3. Run the Backend

From the `backend` directory, execute:

```bash
.\mvnw.cmd spring-boot:run
```

The Spring Boot backend will start at:

`http://localhost:8080`

Flyway automatically manages database migrations when the application starts.

### 4. Run the Frontend

Open a new terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install the dependencies:

```bash
npm install
```

Start the Angular development server:

```bash
ng serve
```

The frontend will be available at:

`http://localhost:4200`

## Testing

### Backend Tests

Navigate to the backend directory and run:

```bash
.\mvnw.cmd test
```

### Frontend Tests

Navigate to the frontend directory and run:

```bash
npm test
```

### Frontend Production Build

```bash
npm run build
```

## AI Assistance

AI tools were used during the development process for:

- Project planning and implementation guidance.
- Code suggestions and debugging.
- Preparing test cases.
- Code review and refactoring.
- Documentation preparation.

**AI Tools Used:** Claude and ChatGPT.

## Estimated Development Time

**Approximately 12–13 hours**

## Documentation

- `README.md` – Project overview, technologies, features, and setup instructions.
- `DESIGN.md` – System design and technical implementation details.
- `docs/screenshots/` – Application screenshots.

## Future Enhancements

- User registration and authentication.
- Online payment integration.
- Admin dashboard for managing hotels and bookings.
- Email notifications for booking confirmations and cancellations.
- Advanced hotel filtering and sorting.

---

**Project:** StayFinder – Hotel Booking Portal  
**Assignment:** Thomas Cook Full Stack Development Assignment