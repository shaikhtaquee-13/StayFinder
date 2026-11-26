# StayFinder Design
## Hotel Booking Portal

I designed StayFinder to provide a complete hotel search and booking experience as part of the Thomas Cook Full Stack Development Assignment. This document explains the application architecture, database design, API structure, booking workflow, important design decisions, and additional features implemented in the project.

## 1. Architecture

StayFinder follows a three-layer architecture consisting of an Angular frontend, a Spring Boot backend, and a MySQL database.

The Angular 21 frontend handles the user interface, hotel search, hotel details, booking forms, and booking management. It communicates with the backend through REST APIs.

The Spring Boot 4.2.0 backend, developed using Java 21, handles business logic, date validation, price calculation, room availability, booking creation, and cancellation. Spring Data JPA and Hibernate manage database operations, while Flyway handles version-controlled database migrations.

The application separates frontend responsibilities from backend business logic. The backend is responsible for validating booking requests and maintaining consistent room inventory.

**Main application flow:**

```text
        Angular Frontend
        (Port: 4200)
              |
              | REST API Requests
              |
              v
       Spring Boot Backend
        (Port: 8080)
              |
              | Spring Data JPA
              |
              v
          Hibernate
              |
              v
         MySQL Database
```

Flyway executes database migrations when the backend application starts.

## 2. Database Design

StayFinder uses MySQL 8 to store hotel information, room categories, daily room inventory, and booking records.

The database consists of five main tables:

- **hotels:** Stores hotel information such as hotel name, location, description, and other details.
- **hotel_amenities:** Stores the amenities associated with each hotel.
- **room_types:** Stores room categories, capacity, and pricing information for each hotel.
- **room_inventory:** Maintains the total and booked room counts for each room category on individual dates.
- **bookings:** Stores guest information, booking reference, selected room category, check-in and checkout dates, booking amount, and booking status.

### Table Relationships

- One hotel can have multiple amenities.
- One hotel can have multiple room types.
- Each room type can have inventory records for multiple dates.
- Each booking is associated with a selected room type.
- Foreign keys maintain relationships between the database tables.

The database schema is created using `V1__create_schema.sql`, while `V2__seed_data.sql` inserts the initial hotel, amenity, room, and inventory records.

The database uses primary keys, foreign keys, unique constraints, and check constraints to maintain data integrity. It also prevents invalid room counts, prices, and booking date ranges.

## 3. API Design

The Angular frontend communicates with the Spring Boot backend through REST APIs. The APIs use JSON for request and response data.

The following endpoints are implemented:

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/hotels` | Retrieve and search hotels, with optional city and stay dates |
| GET | `/api/hotels/{id}` | Retrieve detailed information about a hotel |
| GET | `/api/hotels/{id}/alternatives?checkIn=&checkOut=` | Find alternative available stay dates |
| GET | `/api/cities` | Retrieve available cities |
| POST | `/api/bookings` | Create a new hotel booking |
| POST | `/api/bookings/lookup` | Retrieve booking details using reference and email |
| POST | `/api/bookings/cancel` | Cancel an existing booking |

The backend uses appropriate HTTP status codes to communicate the result of API operations.

- **200 OK:** Request completed successfully.
- **201 Created:** Booking successfully created.
- **400 Bad Request:** Invalid input or booking details.
- **404 Not Found:** Requested hotel or booking does not exist.
- **409 Conflict:** Booking cannot be completed because of an availability or booking-status conflict.
- **500 Internal Server Error:** Unexpected server-side error.

POST requests are used for booking lookup and cancellation so that the guest's email address is not exposed in the URL.

## 4. Booking Logic

The booking process is handled by the backend to ensure that room availability and booking information remain consistent.

The booking workflow follows these steps:

1. The user selects a hotel, room type, check-in date, and checkout date.
2. The backend validates the booking dates and guest information.
3. The system calculates the number of nights between check-in and checkout.
4. The backend checks room availability for every night of the selected stay.
5. If sufficient rooms are available, the inventory is updated and the booking is created.
6. A unique booking reference is generated and returned to the user.
7. If availability is insufficient, the booking is rejected with an appropriate error response.

### Price Calculation

The total booking amount is calculated using the selected room type's price per night.

`Total Amount = Number of Nights × Price Per Night`

The backend performs the calculation to ensure that the booking amount is not dependent on a price supplied by the frontend.

### Booking Cancellation

When a user requests cancellation:

1. The system verifies the booking reference and guest email.
2. It checks whether the booking is eligible for cancellation.
3. The booking status is updated to `CANCELLED`.
4. The corresponding room inventory is restored.
5. The updated booking status is returned to the user.

An already cancelled booking cannot be cancelled again.

## 5. Design Decisions

Several design decisions were made to keep the application reliable, maintainable, and suitable for the assignment requirements.

**1. Angular for Frontend**

Angular provides a structured frontend framework for building reusable components, services, forms, and page layouts. It also makes communication with backend REST APIs easier.

**2. Spring Boot for Backend**

Spring Boot simplifies REST API development and provides support for dependency injection, validation, transaction management, and database integration.

**3. MySQL for Database**

MySQL provides relational data storage, foreign key relationships, database constraints, and transactional support.

**4. Spring Data JPA and Hibernate**

These technologies simplify database operations by mapping Java entities to database tables and reducing the need for manually written SQL queries.

**5. Flyway for Database Migrations**

Flyway maintains version-controlled SQL migration files. It automatically creates the required database structure and inserts initial data when the application starts.

**6. Daily Room Inventory**

Room availability is maintained separately for each room category and date. This allows the application to check and update availability for every night of a requested stay.

**7. Transaction Management**

Booking creation and inventory updates are performed within a transaction. This helps prevent incomplete bookings and maintains consistency if an operation fails.

## 6. Simultaneous Booking and Overbooking Prevention

One important requirement of a hotel booking system is preventing multiple users from booking the same remaining room availability.

StayFinder handles this using transactional inventory updates.

When a booking request is received, the backend attempts to update the inventory for each night of the selected stay. The inventory update is conditional: it is allowed only when the booked room count is still below the total room count.

The database ensures that competing updates to the same inventory record are handled safely. If another request has already taken the last available room, the conditional update will not succeed.

The booking operation follows these rules:

1. Start a database transaction.
2. Check and update room inventory for every night of the requested stay.
3. Create the booking only if all required inventory updates succeed.
4. If any night has insufficient availability, raise a booking conflict.
5. Roll back the transaction so that earlier inventory updates from the same request are not retained.

This approach prevents overbooking and partial inventory updates.

The cancellation process also uses transactional processing so that the booking status and room inventory remain consistent.

## 7. Additional Feature – Smart Alternative Date Suggestions

StayFinder includes a Smart Alternative Date Suggestions feature to improve the booking experience when the selected dates are unavailable.

Instead of displaying only an unavailable message, the application searches for alternative dates when rooms cannot be booked for the user's preferred stay.

The feature works as follows:

1. The user searches for a hotel using preferred check-in and checkout dates.
2. If the selected dates are unavailable, the frontend requests alternative dates from the backend.
3. The backend checks room availability for other possible stay dates.
4. Available alternatives are returned to the frontend.
5. The user can select an alternative stay and continue with the booking process.

The feature helps users find available dates without having to manually repeat their hotel search.

Alternative date suggestions do not reserve rooms. Availability is checked again when the user submits the actual booking request.

## 8. Testing

Testing was performed to verify the functionality and reliability of the application.

### Backend Testing

JUnit 5 and Spring Boot Test are used for backend testing. H2 is used as an in-memory database for integration tests.

The tests cover:

- Booking creation and validation.
- Room availability calculations.
- Booking cancellation.
- Invalid booking dates.
- Pricing calculations.
- API responses and error handling.
- Inventory availability and booking conflicts.

### Manual API Testing

The REST Client extension in VS Code was used to test the backend endpoints.

Manual testing covered successful bookings, booking lookup, cancellation, invalid requests, unavailable rooms, and overbooking prevention.

## 9. Limitations and Future Improvements

The current implementation focuses on the main hotel search and booking requirements of the assignment.

Some features that could be introduced in future versions include:

- User registration and authentication.
- Online payment gateway integration.
- Admin dashboard for managing hotels, rooms, and bookings.
- Email notifications for booking confirmations and cancellations.
- Advanced hotel filtering and sorting.
- Pagination for hotel search results.
- Detailed booking history for registered users.
- Integration with external hotel information and pricing services.

These improvements could make StayFinder more suitable for a larger real-world hotel booking platform.

---

**Project:** StayFinder – Hotel Booking Portal  
**Assignment:** Thomas Cook Full Stack Development Assignment