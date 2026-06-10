# Supermarché Web App

A full-stack Java-based web application for managing a supermarket system. It features both a client and an admin portal, connected to a custom Java-based HTTP REST API backend and a MySQL database.

## Features
- **Client & Admin Portals**: Separate login and interfaces for clients and administrators.
- **RESTful API**: Built entirely with plain Java (no bulky frameworks).
- **Database Integration**: JDBC-based connection to a MySQL database using DAO patterns.
- **Dynamic Frontend**: Vanilla HTML/JS frontend interacting dynamically with the backend API.

## Prerequisites
- **Java JDK 17** or higher
- **MySQL Database**

## Setup and Installation

1. **Clone the repository**
2. **Database Setup**
   - Import the provided `supermarcher/database.sql` into your MySQL instance.
3. **Configuration**
   - Create a `.env` file in the `supermarcher/` directory (you can copy `.env.example` as a starting point).
   - Configure your database credentials in the `.env` file.
4. **Run the Application**
   - Execute `run.bat` in the `supermarcher/` directory to compile and start the server.
   - The application will be accessible at `http://localhost:8081/`.
