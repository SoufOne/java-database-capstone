## Section 1: Architecture summary

This Spring Boot application combines MVC and REST controllers. The Admin and Doctor dashboards are rendered server-side with Thymeleaf, while the other modules communicate with the backend through REST APIs that exchange JSON.

All controllers pass requests to a shared service layer, which holds the business logic and calls the appropriate repositories. Data is split across two databases: MySQL stores patients, doctors, appointments and admins as JPA entities, while MongoDB stores prescriptions as documents.

## Section 2: Flow of data and control

1. A user interacts with the application, either through the Admin or Doctor dashboard or through a module such as Appointments.
2. The request is routed to the matching controller: a Thymeleaf (MVC) controller for dashboards, or a REST controller for API calls.
3. The controller reads the request data and calls the relevant method in the service layer.
4. The service layer applies the business rules and validation, then chooses the repositories it needs.
5. The repositories access the database: JPA repositories query MySQL, and MongoDB repositories query the prescription collection.
6. The retrieved data is mapped to Java objects (JPA entities for MySQL, document models for MongoDB) and returned through the service layer to the controller.
7. The controller sends the response: MVC controllers pass the data to a Thymeleaf template that renders an HTML page, while REST controllers return JSON to the client.
