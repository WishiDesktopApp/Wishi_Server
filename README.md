# Wishi Server

Backend TCP socket server, JavaFX admin console, and Apache Derby persistence layer for **Wishi**, a collaborative gift-wishlist and real-time social messaging platform.

## Team Members
- **Hesham Hatem Hassan**
- **Mohamed Ahmed Mohamed Afefe**
- **Buthaina Mahmoud Elbanna**

---

## Tech Stack & Dependencies

Configured in [wishiServer/pom.xml](wishiServer/pom.xml) and [module-info.java](wishiServer/src/main/java/module-info.java):

- **Language / Build:** Java 11 compilation target (`maven-compiler-plugin` `3.11.0`), Maven
- **Admin GUI:** OpenJFX `21.0.9` (`javafx-controls`, `javafx-fxml`, `javafx-graphics`) via `javafx-maven-plugin` `0.0.8`
- **Database & JDBC:** Apache Derby Network Client (`derbyclient` `10.9.1.0`, `java.sql`)
- **JSON Serialization:** Jakarta JSON-B (`jakarta.json.bind-api` `3.0.4`, `yasson` `3.0.5`, `org.eclipse.parsson`)

---

## Project Structure

```text
Wishi_Server/
├── Database/
│   ├── schema.sql                       # Core relational schema (12 tables)
│   └── migrate_item_image_to_blob.sql   # Migration adding ITEM.image_data BLOB
└── wishiServer/
    ├── pom.xml
    └── src/main/
        ├── java/
        │   ├── module-info.java
        │   └── com/mycompany/wishiserver/
        │       ├── App.java             # JavaFX admin app entry point & shutdown cleanup
        │       ├── Launcher.java        # Non-Application entry point for shaded JAR execution
        │       ├── controller/          # Admin UI controllers & table/list cells
        │       ├── dao/                 # JDBC Data Access Objects
        │       ├── database/            # DBConnection (Derby JDBC config)
        │       ├── handler/             # Domain action handlers for client requests
        │       ├── model/               # Domain entities & response DTOs
        │       ├── network/             # TCP server, ClientHandler, RequestHandler, PushManager
        │       ├── service/             # Business/service layer
        │       └── Utils/               # ServerLogger & DialogUtils
        └── resources/com/mycompany/wishiserver/
            ├── css/server-style.css     # Admin UI stylesheet
            ├── image/logo.png           # Brand logo
            └── view/                    # 4 FXML views & cell templates
```

---

## Architecture & Modules

### 1. Network & Real-Time Push (`network/`)
- **`Server`**: Listens on TCP port **`5005`** (`Server.PORT`). Detects the machine's active LAN IPv4 address (`getLocalIpAddress()`, skipping loopback, link-local, and virtual/tunnel adapters like Docker, WSL, VirtualBox, VMware, ZeroTier, Tailscale, etc.) for display in the admin UI. Marks all users offline on startup/shutdown and closes active client sockets gracefully on stop.
- **`ClientHandler` & `RequestHandler`**: Reads line-delimited JSON `Request` payloads per connected socket, routes actions (`Actions`), enforces authenticated sessions (`forLoggedInUser`), and sends `Response` objects back.
- **`PushManager` & `NotificationPusher`**: Tracks active authenticated sockets per `userId` and immediately pushes real-time events (`NEW_CHAT_MESSAGE`, `NEW_NOTIFICATION`, `FRIEND_REQUEST_RECEIVED`, `FRIEND_REQUEST_ACCEPTED`, `FRIEND_REMOVED`) to online recipients.

### 2. Action Handlers, Services & DAOs
| Domain | Handler | Service | DAO | Supported Actions (`Actions`) |
|---|---|---|---|---|
| **Auth & Profile** | `LoginActionHandler` | `UserService` | `UserDAO` | `LOGIN`, `REGISTER`, `UPDATE_PROFILE` |
| **Wishes** | `WishActionHandler` | `WishService` | `WishDAO` | `GET_MY_WISH`, `ADD_WISH`, `REMOVE_WISH`, `GET_FRIEND_WISHES`, `GET_FRIEND_WISH` |
| **Catalog** | `CatalogActionHandler` | `ProductService`, `CategoryService` | `ItemDAO`, `CategoryDAO` | `GET_CATALOG` |
| **Friends** | `FriendActionHandler` | `FriendService` | `FriendshipDAO` | `SEARCH_USERS`, `SEND_FRIEND_REQUEST`, `GET_RECEIVED_REQUESTS`, `GET_SENT_REQUESTS`, `UPDATE_REQUEST_STATUS`, `ACCEPT_FRIEND_REQUEST`, `DECLINE_FRIEND_REQUEST`, `GET_FRIENDS`, `CHECK_EXISTING_REQUEST`, `REMOVE_FRIEND` |
| **Contributions** | `ContributionActionHandler` | `ContributionService` | `ContributionDAO` | `ADD_CONTRIBUTION`, `GET_WISH_CONTRIBUTIONS` (creates `PURCHASE` row & owner/contributor notifications on fulfillment) |
| **Chats** | `ChatActionHandler` | `ChatService` | `ChatDAO` | `GET_MY_CHAT_ROOMS`, `OPEN_DIRECT_CHAT`, `OPEN_WISH_CHAT`, `GET_CHAT_MESSAGES`, `SEND_CHAT_MESSAGE`, `MARK_CHAT_READ`, `GET_UNREAD_CHAT_COUNT`, `GET_CHAT_TARGETS` |
| **Notifications** | `NotificationActionHandler` | `NotificationService` | `NotificationDAO` | `GET_NOTIFICATIONS`, `GET_UNREAD_NOTIFICATION_COUNT`, `MARK_NOTIFICATION_READ`, `MARK_ALL_NOTIFICATIONS_READ` |

### 3. Admin Dashboard (`controller/`)
- **Clients & Server Status (`ClientsStatusController` / `clients-status.fxml`):**
  - Start / Stop Server Gracefully toggle, dynamic `IP:5005` endpoint badge, and active connected client counter.
  - Registered Users table displaying ID, name, birth date, live Online/Offline status, and a cascading delete action (`DeleteUserCell`).
  - Live `ServerLogger` console showing server lifecycle and client request events.
- **Product & Category Management (`ProductCategoryController` / `product-category.fxml`):**
  - Create product categories, upload product images (stored as `BLOB` in `ITEM.image_data`), add catalog items, and filter catalog inventory by category.

### 4. Secret Wish Chat Rules (`ChatDAO`)
- **`DIRECT` rooms:** Allowed only between users with an `ACCEPTED` friendship.
- **`WISH_GROUP` rooms:** Attached to a friend's wish item; strictly excludes the wish owner and requires the viewer to have contributed plus at least **`3` distinct contributors** (`MIN_SECRET_CHAT_CONTRIBUTORS = 3`) before the room is unlocked or visible.
- **Unread Tracking:** Automatically ensures `CHAT_PARTICIPANT.last_read_message_id` exists and computes unread counts per room and total unread room badge counts.

---

## Database Setup (Apache Derby)

`DBConnection` ([DBConnection.java](wishiServer/src/main/java/com/mycompany/wishiserver/database/DBConnection.java)) connects to:
- **JDBC URL:** `jdbc:derby://localhost:1527/wishi`
- **Username:** `root`
- **Password:** `root`

### Live Database Schema (`wishi` — Verified)

| Table | Columns | Keys & Notes |
|---|---|---|
| `USERS` | `USER_ID`, `NAME`, `PASSWORD`, `BIRTH_DATE`, `STATUS` | PK `USER_ID` (identity); `STATUS INT DEFAULT 0 NOT NULL` (`0` = offline, `1` = online) |
| `CATEGORY` | `CATEGORY_ID`, `NAME` | PK `CATEGORY_ID` (identity) |
| `FRIENDSHIP` | `REQUESTER_ID`, `RECEIVER_ID`, `STATUS`, `REQUESTED_AT` | Composite PK `(REQUESTER_ID, RECEIVER_ID)`; FKs to `USERS(USER_ID)` |
| `ITEM` | `ITEM_ID`, `NAME`, `PRICE`, `DESCRIPTION`, `CATEGORY_ID`, `IMAGE_DATA` | PK `ITEM_ID` (identity); `IMAGE_DATA BLOB`; FK `CATEGORY_ID -> CATEGORY(CATEGORY_ID)` |
| `WISH_LIST` | `WISH_LIST_ID`, `NAME`, `DESCRIPTION`, `USER_ID` | PK `WISH_LIST_ID` (identity); unique FK `USER_ID -> USERS(USER_ID)` |
| `WISH` | `WISH_ID`, `STATUS`, `ADDED_AT`, `WISH_LIST_ID`, `ITEM_ID` | PK `WISH_ID` (identity); FKs to `WISH_LIST`, `ITEM` |
| `CONTRIBUTION` | `CONTRIBUTION_ID`, `AMOUNT`, `CONTRIBUTED_AT`, `CONTRIBUTOR_ID`, `WISH_ID` | PK `CONTRIBUTION_ID` (identity); FKs to `USERS`, `WISH` |
| `PURCHASE` | `WISH_ID`, `COMPLETED_AT` | PK & FK `WISH_ID -> WISH(WISH_ID)` |
| `NOTIFICATION` | `NOTIFICATION_ID`, `TYPE`, `MESSAGE`, `IS_READ`, `CREATED_AT`, `USER_ID`, `WISH_ID` | PK `NOTIFICATION_ID` (identity); `IS_READ SMALLINT DEFAULT 0 NOT NULL`; FKs to `USERS`, `WISH` |
| `CHAT_ROOM` | `ROOM_ID`, `ROOM_TYPE`, `CREATED_AT`, `WISH_ID` | PK `ROOM_ID` (identity); FK `WISH_ID -> WISH(WISH_ID)` (`NULL` for `DIRECT` rooms) |
| `CHAT_PARTICIPANT` | `ROOM_ID`, `USER_ID`, `LAST_READ_MESSAGE_ID` | Composite PK `(ROOM_ID, USER_ID)`; FKs to `CHAT_ROOM`, `USERS`; `LAST_READ_MESSAGE_ID INT DEFAULT 0 NOT NULL` |
| `MESSAGE` | `ROOM_ID`, `MESSAGE_ID`, `CONTENT`, `SENT_AT`, `SENDER_ID` | Composite PK `(ROOM_ID, MESSAGE_ID)`; FKs to `CHAT_ROOM`, `USERS` |

### Fresh Database Setup Steps
1. Start the **Apache Derby Network Server** on `localhost:1527` and create/open the `wishi` database (username `root`, password `root`).
2. Run [Database/schema.sql](Database/schema.sql) to create all 12 tables (including `USERS.status` and `CHAT_PARTICIPANT.last_read_message_id`).
   *(Note: If migrating an older `ITEM` table created before `image_data BLOB`, run [Database/migrate_item_image_to_blob.sql](Database/migrate_item_image_to_blob.sql).)*

---

## How to Run the Project

### Prerequisites
- **Java JDK / JRE 11+** (tested with OpenJDK 21)
- **Maven** (only if building or running from source)
- **Apache Derby Network Server** running on `localhost:1527` with the `wishi` database initialized (`root` / `root`) via [Database/schema.sql](Database/schema.sql)

---

### Option 1 — Run from a Release `.jar`
1. Download the `.jar` matching your OS (e.g., `wishiServer_linux.jar` for Linux or `wishiServer_win.jar` for Windows).
2. Ensure Apache Derby Network Server is running on `localhost:1527`.
3. Run:
   ```bash
   java -jar wishiServer_linux.jar
   ```
   *(On Windows, use `java -jar wishiServer_win.jar` or double-click the `.jar` if associated with Java.)*
4. Click **Start Server** (if stopped) in the admin dashboard and note the displayed **`IP:5005`** endpoint so `wishiClient` instances on the same machine or LAN can connect.
   - **LAN / Firewall note:** Make sure inbound TCP traffic on port **`5005`** is allowed through your OS firewall if clients connect from other devices.

---

### Option 2 — Build & Run from Source (Maven)
1. Run directly with Maven:
   ```bash
   cd wishiServer
   mvn clean javafx:run
   ```
2. Or package a standalone shaded `.jar` for your current OS (Linux or Windows):
   ```bash
   cd wishiServer
   mvn clean package
   ```
   This outputs `wishiServer/target/wishiServer-1.0-SNAPSHOT.jar` (configured via `Launcher.java` and `maven-shade-plugin`), which can be launched with:
   ```bash
   java -jar target/wishiServer-1.0-SNAPSHOT.jar
   ```
