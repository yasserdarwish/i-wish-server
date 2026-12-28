# i-Wish Server

The i-Wish Server is the JavaFX desktop administration application and backend service for i-Wish. It manages the item catalog, stores application data in an Apache Derby database, and accepts client connections over TCP.

## Features

- Start and stop the client-facing server.
- Listen for client connections on TCP port `5005`.
- Initialize the Derby database and its schema when the application starts.
- View and manage the item catalog (add, update, and delete catalog items).
- Process client requests for authentication, friendships, wish lists, contributions, chats, and notifications.

## Requirements

- Java JDK 21 recommended (the Maven compiler is configured with Java release 11; the project uses JavaFX 21).
- Apache Maven 3.6 or newer.
- An available TCP port `5005` for client connections.
- An available local TCP port `5006` for the server application's single-instance lock.

## Run the server

1. Open a terminal in the server project's root directory (the directory containing `pom.xml`).
2. Build and launch the JavaFX administration application:

   ```bash
   mvn clean javafx:run
   ```

3. The **i-Wish Server Admin** window opens.
4. Click **Start**. The status should change to **Running · Port 5005**.
5. Keep this application running while clients are using the service.

The Maven JavaFX plugin is configured to launch `com.iwish.App`. The server socket is started by the Start button in the Item Catalog screen; launching the desktop application alone does not start the client-facing listener.

## Using the administration application

- **Start:** Starts the TCP server on port `5005` and enables catalog management.
- **Stop:** Stops accepting client connections and closes connected client handlers.
- **Item Catalog:** Add catalog items by entering an item name and price and selecting an image. Existing catalog entries can be updated or deleted using the available row actions.
- **Server status:** The status indicator shows whether the client-facing server is running.

Close the administration application or click **Stop** to stop the service. The application also stops its server when its window is closed.

## Database

The server uses Apache Derby. On application startup, `Database.initSchema()` prepares the database schema if the expected Users table is not already present.

The database directory is created relative to the server process's working directory:

```text
iwish-db/
```

The database connection settings in `src/main/java/com/iwish/Database/Database.java` currently use:

- Database path: `<working-directory>/iwish-db`
- Database user: `root`
- Database password: `root`
- Derby embedded connection with database creation enabled

The `iwish-db/` directory is runtime data and is listed in `.gitignore`. Back up this directory if you need to preserve the local database. Do not delete it unless you intend to discard the local database.

## Connecting the client

The client project's default connection is `localhost:5005`. Start this server and click **Start** before launching the client. For clients on other computers, configure the client to use the server machine's reachable IP address or hostname and allow inbound TCP port `5005` through the firewall.

Port `5006` is used locally by the server application to prevent multiple server-admin application instances from opening simultaneously; it is not the client connection port.

## Technologies

- Java
- JavaFX (Controls, FXML)
- Maven
- Apache Derby (embedded database)
- Gson for JSON request/response serialization
- TCP sockets

## Project structure

```text
src/main/java/com/iwish/
  controllers/   Admin and dialog controllers
  DAO/           Data access objects
  Database/      Derby connection and schema initialization
  model/         Domain and request/response models
  network/       Server socket, client handlers, and request routing
  service/       Backend business logic
  util/          JSON utilities
  App.java       JavaFX server-admin application entry point

src/main/resources/com/iwish/fxml/
  *.fxml         JavaFX view layouts
  *.css          View styling
```

## Team members

- Yasser Darwish
- Sama Khaled
- Malak Ahmed
- Youssef Ayman
