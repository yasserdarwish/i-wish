# i-Wish Client

The i-Wish Client is the JavaFX desktop application used by end users. It connects to the i-Wish Server over a TCP socket and provides account access, wish lists, friends, messaging, notifications, and gift contributions.

## Features

- Register an account and sign in.
- Create and manage your personal wish list.
- Find and connect with other users through friend requests.
- View friends' wish lists.
- Contribute toward a friend's wish.
- Use direct chats and secret gift/group chats.
- View and manage notifications.

## Requirements

- Java JDK 21 recommended (the Maven compiler is configured with Java release 11; the project uses JavaFX 21).
- Apache Maven 3.6 or newer.
- A running i-Wish Server reachable from the client.
- Network access to the server on TCP port `5005`.

## Run the client

1. Start the **i-Wish Server** first and make sure its server status is **Running · Port 5005**.
2. Open a terminal in the client project's root directory (the directory containing `pom.xml`).
3. Build and launch the JavaFX application:

   ```bash
   mvn clean javafx:run
   ```

4. The application opens on the Sign In screen. Register an account if you do not already have one, then sign in.

The Maven JavaFX plugin is configured to launch `com.iwish.App`.

## Using the application

- **Register / Sign in:** Create an account with a username, email, and password, then sign in.
- **My Wish List:** Add items from the available catalog and manage your wishes.
- **Friends:** Search for users, send or respond to friend requests, and open a friend's wish list.
- **Contributions:** Contribute an amount toward an eligible wish. Contributions are collected until the item's price is reached.
- **Chats:** Use direct conversations and gift-related group chats where available.
- **Notifications:** Review updates such as friend and wish-related activity.
- **Sign out:** Use the sign-out control in the application sidebar.

## Server connection

At startup, the client connects to `localhost` on port `5005` (as configured in `src/main/java/com/iwish/App.java`). Therefore, the server and client can run on the same computer using the default configuration.

If the server runs on another computer, update the host used by `NetworkManager.connect(...)` in the client's `App.java` to that server's reachable hostname or IP address. Ensure TCP port `5005` is allowed through the network firewall. The server listens on port `5005`.

If the client reports that it cannot reach the server, start the server first and verify the host, port, and network/firewall settings.

## Technologies

- Java
- JavaFX (Controls, FXML, Media)
- Maven
- Gson for JSON request/response serialization
- TCP socket communication

## Project structure

```text
src/main/java/com/iwish/
  controllers/   JavaFX screen and dialog controllers
  helper/        UI helpers and input validation
  model/         Domain and request/response models
  models/        Chat-related models
  network/       Client network connection and request types
  service/       Client-side service classes
  util/          JSON utilities and session state
  App.java       JavaFX application entry point

src/main/resources/com/iwish/fxml/
  *.fxml         JavaFX view layouts
  *.css          View styling
```

## Team members

- Yasser Darwish
- Sama Khaled
- Malak Ahmed
- Youssef Ayman
