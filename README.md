# RPS Knockout Circuit

**A networked multiplayer desktop game built with Java Swing and TCP sockets.**

Join a room from the desktop client, lock in a move before the timer expires, and watch the server resolve a circuit of head-to-head matchups. Players earn points from their matchups and advance according to the selected elimination rules. Friends can join as spectators to follow the game.

[Watch the project demo](https://youtu.be/wZ1RwFznigs)

## What you can do

| Feature | How it works |
| --- | --- |
| Desktop client | Connect to a host, choose a username, find or create a room, and make moves through a Swing interface. |
| Multiplayer rooms | Several clients connect to the same Java server. Each game room manages its own players, settings, and match state. |
| Timed rounds | Players ready up, then pick a move during a timed round. The server validates choices and sends countdowns and phase changes to clients. |
| Scoring and elimination | The server awards points, posts the scoreboard, and broadcasts elimination updates. Play continues until one player remains or the game ends in a tie. |
| Spectator mode | Join in watch-only mode and follow the room without taking a player slot in the round. |
| Optional move cooldown | When enabled, the server rejects picking the same move twice in a row. |

### Game modes

| Mode | Moves | Elimination |
| --- | --- | --- |
| Classic RPS | Rock, Paper, Scissors | Lowest scorers are eliminated. |
| RPS Five | Rock, Paper, Scissors, Lizard, Spock | Only the highest scorers advance. |
| Bird, Water, Stone | Bird, Water, Stone | Lowest scorers are eliminated. |

Players face off around the room in a circuit. With three players, the matchups are A vs. B, B vs. C, and C vs. A. A complete scoring tie ends the session as a draw.

## Run locally

You need a **JDK** with `java` and `javac` on your PATH and a desktop environment for Swing. Use Bash on macOS or Linux, or Git Bash on Windows.

From the repository root, build the final project:

```bash
bash build.sh Project
```

Start the server in the same terminal. It listens on TCP port **3000** by default. Pass a different port as the first argument if needed.

```bash
java -cp . Project.Server.Server
```

Open two more terminals in the repository root and run the desktop client in each:

```bash
java -cp . Project.Client.ClientUI
```

1. In both windows, use host `127.0.0.1` and port `3000`, then connect with different usernames.
2. Create a named room in one client and join that room in the other.
3. Ready up and make a move when the round starts. Launch a third client and select **Join as Spectator (watch only)** to see the spectator experience.

For a LAN game, run the server on one computer and have the other clients enter that computer’s local IP address and the server port. The host’s firewall needs to allow incoming connections on that port.

## How the code is organized

| Component | Responsibility |
| --- | --- |
| [`Project/Client/ClientUI.java`](Project/Client/ClientUI.java) and [`Views/`](Project/Client/Views) | Swing entry point, connection screens, room browser, and game interface. |
| [`Project/Client/Client.java`](Project/Client/Client.java) | Opens the TCP connection, sends player actions, and dispatches server updates to UI listeners. |
| [`Project/Server/Server.java`](Project/Server/Server.java) and [`ServerThread.java`](Project/Server/ServerThread.java) | Accept client connections and route messages and game actions to the appropriate room. |
| [`Project/Server/GameRoom.java`](Project/Server/GameRoom.java) | Owns the round timers, move validation, scoring, elimination, and game-mode logic. |
| [`Project/Common/`](Project/Common) | Shared payload classes, game settings, and types used by the client and server. |

The client and server exchange Java payload objects over TCP. A move starts as a button click in Swing, becomes a pick payload on the socket, and reaches the server’s game room for validation. The server resolves the round and sends the resulting state back to the connected clients.

---

Built by **Aagam Ambavi** for **NJIT IT114**. The final application is in [`Project/`](Project); the other milestone folders and [project proposal](proposal.md) document its development.
