-- Create a dedicated MySQL database for Concert Ticket Hub.
-- Set DB_USERNAME and DB_PASSWORD in the runtime environment before launching
-- the application. Hibernate creates/updates tables from the Java entity model.
CREATE DATABASE IF NOT EXISTS ConcertTicketHub
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Example least-privilege account setup (replace the sample password first):
-- CREATE USER 'concert_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_PRIVATE_PASSWORD';
-- GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX
--     ON ConcertTicketHub.* TO 'concert_app'@'localhost';
-- FLUSH PRIVILEGES;

-- To use this database, set:
-- DB_URL=jdbc:mysql://localhost:3306/ConcertTicketHub
-- DB_USERNAME=concert_app
-- DB_PASSWORD=<the password you chose>
