================================================================================
GAMEFLIX - Video Game Subscription Management System
HCDD 412 Final Project
================================================================================

A Spring Boot application modeled on a game subscription service. It provides
account management, a browsable game catalog, subscription handling with three
plans, and administrative tools, behind JWT authentication with role-based
access control. The user interface is server-rendered with Thymeleaf.


================================================================================
1. REQUIRED SETUP - CREATE THE .env FILE (DO THIS FIRST)
================================================================================

Credentials are NOT stored in source control. The repository contains a template
called ".env.example". Before running the application you must copy it to ".env"
and fill in your own values.

    Windows (PowerShell), from the project folder:
        Copy-Item .env.example .env

    macOS / Linux:
        cp .env.example .env

Then open ".env" in a text editor and set the values. Example:

    DB_USERNAME=root
    DB_PASSWORD=choose-any-password
    DB_NAME=GameFlix
    DB_URL=jdbc:mysql://mysql:3306/dockergameflix
    JWT_SECRET=any-random-string-at-least-32-characters-long
    JWT_EXPIRATION_MS=3600000
    ADMIN_USERNAME=admin
    ADMIN_PASSWORD=choose-an-admin-password

IMPORTANT NOTES
  - Do NOT wrap values in quotes. Spring reads .env as a properties file and
    would treat the quote characters as part of the value.
  - JWT_SECRET must be at least 32 characters (the HS256 signing algorithm
    requires a 256-bit key).
  - If running with Docker (option A below), DB_PASSWORD can be any value you
    like - it is used to CREATE the database container's root password, so it
    cannot mismatch.
  - The application will not start without this file. That is deliberate: no
    credential is ever committed to the repository.


================================================================================
2. HOW TO RUN
================================================================================

--------------------------------------------------------------------------------
OPTION A - DOCKER (RECOMMENDED - NO MYSQL INSTALL NEEDED)
--------------------------------------------------------------------------------
Requires Docker Desktop. The database runs in a container, so nothing has to be
installed or configured locally.

    1. Create .env as described in section 1.
    2. From the project folder run:

           mvn clean package
           docker compose up --build

    3. Open http://localhost:8080/login

    To stop:  docker compose down

    NOTE: "mvn clean package" must be run first. The Dockerfile copies the jar
    from target/, it does not compile the source itself.

--------------------------------------------------------------------------------
OPTION B - RUN LOCALLY WITH IntelliJ / MAVEN
--------------------------------------------------------------------------------
Requires JDK 17 or newer and a running MySQL 8 server.

    1. Create .env as described in section 1, using YOUR local MySQL root
       password for DB_PASSWORD.
    2. Make sure the MySQL service is running. The "gameflix" database is
       created automatically on first start; you do not need to create it.
    3. Either open the project in IntelliJ and run GameflixApplication, or run:

           mvn spring-boot:run

    4. Open http://localhost:8080/login


================================================================================
3. LOGIN CREDENTIALS
================================================================================

ADMINISTRATOR
    Username: admin
    Password: whatever you set as ADMIN_PASSWORD in .env

    The administrator account is created automatically at first startup by
    DataSeeder. It cannot be created through the registration page: /register
    always creates a normal USER, so that nobody can register themselves as an
    administrator.

    If you change ADMIN_PASSWORD after the first run, the existing account is
    NOT updated - the seeder skips accounts that already exist. Delete the row
    from the users table and restart to re-create it.

REGULAR USER
    Register any account through the "Register here" link on the login page.
    New accounts always receive the USER role.

SAMPLE DATA
    Four sample games are added automatically on first start if the catalog is
    empty.


================================================================================
4. WHAT TO LOOK AT
================================================================================

    /login           Sign in
    /register        Create an account
    /catalog         Game catalog (carousel) - any signed-in user
    /subscriptions   View, choose, switch or cancel a plan
    /account         Account details and change password
    /admin           Add/edit/delete games and manage subscriptions - ADMIN only

REST API (usable from Postman with an "Authorization: Bearer <token>" header)

    POST   /register                  Create an account
    POST   /login                     Returns a signed JWT
    GET    /me                        Current user
    GET    /games                     List games (supports ?search= and ?genre=)
    GET    /games/{id}                One game
    POST   /admin/games               Create a game            (ADMIN)
    PUT    /admin/games/{id}          Update a game            (ADMIN)
    DELETE /admin/games/{id}          Delete a game            (ADMIN)
    GET    /subscriptions/me          Current user's subscription
    POST   /subscriptions?plan=BASIC  Subscribe or change plan
    POST   /subscriptions/cancel      Cancel
    GET    /admin/subscriptions       All subscriptions        (ADMIN)

    A request with no token returns 401 (identity unknown).
    A USER token on an /admin route returns 403 (identity known, not permitted).


================================================================================
5. RUNNING THE TESTS
================================================================================

    mvn test

    29 unit tests covering UserService, GameService, SubscriptionService and
    JwtService. They use Mockito mocks, so no database is required to run them.


================================================================================
6. EXTERNAL LIBRARIES
================================================================================

All dependencies are declared in pom.xml and downloaded automatically by Maven,
so no jar files need to be added to the project manually. Nothing is bundled
outside of Maven except the two font files described below.

    spring-boot-starter-web         REST controllers and the embedded Tomcat
                                    server
    spring-boot-starter-data-jpa    Database access through Hibernate
    spring-boot-starter-thymeleaf   Server-rendered HTML templates
    spring-boot-starter-security    Endpoint protection and role rules
    spring-security-crypto          BCrypt password hashing
    io.jsonwebtoken (jjwt) 0.12.6   Creating and verifying JSON Web Tokens
    mysql-connector-j               MySQL JDBC driver (runtime only)
    spring-boot-starter-test        JUnit 5 and Mockito (test scope only)

FONTS
    Two font files are included in src/main/resources/static/fonts:
    "Press Start 2P" and "Orbitron", both under the SIL Open Font License.
    They are served from the application itself rather than from Google Fonts,
    so the interface renders correctly with no internet connection.


================================================================================
7. TECHNICAL NOTES
================================================================================

  - Passwords are never stored in plain text. They are hashed with BCrypt, and
    logging in re-hashes the supplied password and compares it with the stored
    hash.

  - Authentication uses JSON Web Tokens. The token is returned by POST /login
    for API clients, and is also stored in an HttpOnly cookie so that ordinary
    browser navigation works (a browser cannot attach an Authorization header
    when following a link). HttpOnly prevents page JavaScript from reading it.

  - Authorization is declared in one place, SecurityConfig. Everything under
    /admin/** requires the ADMIN role, so every administrative route is covered
    by a single rule.

  - Hibernate creates and updates the database tables automatically from the
    entity classes (spring.jpa.hibernate.ddl-auto=update).

  - Known limitation: because JWTs are stateless, a token remains valid until it
    expires (one hour by default), including after a password change. There is
    no server-side session to invalidate.
