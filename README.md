# Leonbets Parser

A console-based Java application designed to fetch betting data from the Leonbets API. The application filters top sporting leagues and displays the nearest upcoming events with their associated odds.

## 🛠 Tech Stack

* **Java 21** (Core logic, HttpClient, Async support)
* **Maven** (Dependency management & Build lifecycle)
* **Jackson** (JSON Serialization/Deserialization)
* **JUnit 5 & Mockito** (Unit & Integration testing)
* **Java.util.concurrent** (Asynchronous processing via `CompletableFuture` & `ExecutorService`)

## 🚀 Key Features

1.  **Advanced League Filtering:**
    * Retrieves the full sport tree structure.
    * Implements custom business logic to identify "Top Leagues":
        * **Official Top:** flagged as `top=true` or `topOrder > 0`.
        * **High Priority:** filtered by `weight > 1000` (allows capturing major leagues like NHL/NBA that might not have the "top" flag).
2.  **Event Parsing:**
    * Fetches matches for the selected leagues.
    * Sorts events chronologically by kickoff time.
    * Limits the output to the **first 2 upcoming events** per league.
3.  **Performance & Architecture:**
    * Uses a **Fixed Thread Pool** (3 threads) to handle multiple HTTP requests concurrently without overloading the API.
    * Implements a non-blocking asynchronous pipeline (`Sport` -> `League` -> `Event` -> `Market`).
4.  **Data Presentation:**
    * Formatted console output displaying League Name, Match Title, Date (UTC), and Event IDs.
    * Parses and displays available markets (Winner, Handicap, Totals) with current odds.

## ⚙️ Prerequisites

* **Java SDK 21** (Required due to the use of modern Java features).
* **Maven 3.8+**.
* **Internet Access** (VPN is likely required, see below).

## ⚠️ Important: Geo-Blocking & VPN

The Leonbets API (`api-2/betline/...`) implements geo-restrictions for certain regions (including Ukraine).
If you encounter **HTTP 302 Redirects** or receive empty responses:

1.  Enable a **VPN**.
2.  Select a location such as **Germany**, **Netherlands**, or **Canada**.
3.  Restart the application.

## 📦 Installation & Execution

1.  **Clone the repository:**
    ```bash
    git clone <your-repo-url>
    cd leon-parser
    ```

2.  **Build the project:**
    ```bash
    mvn clean install
    ```

3.  **Run the application:**
    You can run the `Main` class via your IDE or use the Maven exec plugin:
    ```bash
    mvn exec:java -Dexec.mainClass="com.leon.parser.Main"
    ```

## ✅ Testing

The project is covered by Unit tests using JUnit 5 and Mockito. The tests ensure the reliability of:
* League filtering logic (`SportService`).
* Event sorting and limiting (`EventService`).
* JSON parsing stability.

**Run tests:**
```bash
mvn test