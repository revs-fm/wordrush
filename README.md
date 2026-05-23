# Word Rush

Word Rush is a desktop speed-typing arcade game built using JavaFX and powered by Supabase. Players must type falling words quickly and accurately in 1 minute to score points while tracking their personal performance over time.

---

## Core Requirements Implemented

This project fully implements the three core structural requirements:

### 1. Database Connectivity (Supabase)
The application connects to a live, cloud-hosted Supabase PostgreSQL instance using JDBC. The database actively manages user authentication and state persistent updates by tracking registration, logins, and matching long-term historical records for words destroyed, words missed, words-per-minute (WPM), and user score tallies.

### 2. Multi-Scene Navigation
The frontend layout implements modular, multi-page routing handled through an engineered SceneManager utility. The application fluidly cycles across four distinct FXML views based on player context:
* **Login/Registration View:** Validates database credentials before allowing dashboard entry.
* **Lobby View:** Configures game settings and displays individual top performance milestones.
* **Game View:** The live game loop arena running the real-time word animation and input listener.
* **History View:** A data-driven summary pane aggregating log parameters into a TableView alongside a performance progress LineChart.

### 3. Secured Environmental Credentials
The architecture implements strict security policies to protect cloud infrastructure access keys. Database URLs, usernames, and passwords are fully abstracted into a standalone, local `.env` file processed dynamically at runtime. This configuration file is explicitly locked via standard `.gitignore` rulesets to ensure proprietary credentials remain hidden and are never exposed to public version control or remote hosting nodes.

---

## Technical Specifications

* **Frontend:** JavaFX (FXML)
* **Database Engine:** Supabase / PostgreSQL (via JDBC Driver)
* **Build Configuration:** Maven Project Object Model (pom.xml)
