# Gatcha Web API Project

This project is a complete Gatcha game system built with a microservices architecture. It includes several Spring Boot APIs for handling authentication, player data, monster management, summoning, and combat, all orchestrated with Docker Compose. A simple frontend is provided for user interaction.

## Architecture

The system consists of the following services:

- **Frontend (`gatcha-frontend`):** A static web interface served by Nginx on port `80`.
- **Authentication API (`api-authentication`):** Manages user registration and token-based authentication on port `8081`.
- **Player API (`api-player`):** Manages player profiles, including level, XP, and monster inventory on port `8082`.
- **Monster API (`api-monster`):** Manages all monster instances owned by players on port `8083`.
- **Summoner API (`api-summoners`):** Handles the logic for randomly summoning monsters on port `8084`.
- **Combat API (`api-combat`):** Simulates battles between two monsters on port `8085`.
- **Database (`gatcha-mongo`):** A MongoDB instance that provides persistence for all APIs, with separate databases for each service.

## Prerequisites

- [Docker](https://www.docker.com/get-started)
- [Docker Compose](https://docs.docker.com/compose/install/)

## How to Run

1.  **Clone the repository:**
    ```bash
    git clone <your-repository-url>
    cd gatcha_project
    ```

2.  **Build and Run with Docker Compose:**
    From the root directory of the project, run the following command. This will build the Docker images for all the Spring Boot applications and start all containers in detached mode.

    ```bash
    docker-compose up --build -d
    ```

3.  **Access the Application:**
    Once all containers are running, you can access the game's frontend by navigating to:
    `http://localhost`

## How to Use

1.  **Register a New User:** Use the "Register" button on the main page to create a new user account.
2.  **Login:** Log in with your new credentials.
3.  **Summon Monsters:** Use the "SUMMON MONSTER" button. You can only summon if your inventory has space (max monsters = your current level).
4.  **Add XP:** Use the "+10 XP" button to gain experience and level up, which increases your monster capacity.
5.  **Manage Inventory:** View your collected monsters in the "MY INVENTORY" tab, where you can also delete them.
6.  **Combat:** If you have at least two monsters, you can simulate a fight between them in the "COMBAT" section.

## API Endpoints

The APIs are accessible on `localhost` at their respective ports:

- **Authentication:** `http://localhost:8081/auth`
- **Player:** `http://localhost:8082/players`
- **Monster:** `http://localhost:8083/monsters`
- **Summoner:** `http://localhost:8084/summon`
- **Combat:** `http://localhost:8085/combat`

All protected endpoints require an `Authorization` header with the token obtained from the login endpoint.
# gatcha_project
# gatcha_project
# gatcha_project
# gatcha_project
