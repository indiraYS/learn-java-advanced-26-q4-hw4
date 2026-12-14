# Secret Provider

A small Spring Boot demo app for sending a one-time "secret" message and reading it back via a generated link.

## Features

- Send a message, get back a shareable `read` link containing a random UUID.
- Open the link once to read the message (it is removed from memory after being read).
- Simple form-based login secures all pages except `/login`, `/error`, `/css/**`, `/js/**`.

## Login credentials

The app ships with two in-memory users (see `SecurityConfig`):

| Username   | Password |
|------------|----------|
| `sender`   | `admin`  |
| `receiver` | `admin`  |

> These are demo/test credentials only — do not reuse this setup as-is in production.

## Important: the secret read URL is printed to the Spring Boot console

When a message is sent via the "Send Message" form, the generated one-time read URL (e.g. `http://localhost:8080/read/<uuid>`) is **logged to the application's stdout/console** via:

```java
log.info("Sending message [{}] to receiver", url);
```

Anyone with access to the application logs (console output, log files, aggregated logging systems, etc.) can read this URL and therefore the message, even without being the intended "receiver". Treat application logs as sensitive in this app, and be aware of this when running it anywhere logs might be collected, shipped, or viewed by third parties.

## Running locally (Maven)

```bash
mvn clean package
java -jar target/*.jar
```

The app starts on port `8080` by default. Visit `http://localhost:8080/login`.

## Running with Docker

Build the jar first, then build and run the image:

```bash
mvn clean package -DskipTests
docker build -t secret-provider .
docker run -p 8080:8080 secret-provider
```

To expose it on a different host port, remap at `docker run` time (no app changes needed):

```bash
docker run -p 9090:8080 secret-provider
```

## Usage flow

1. Log in as `sender` (or `receiver`), password `admin`.
2. On the home page, type a message in "Send Message" and submit.
3. Copy the generated read URL **from the app's console/log output** (see warning above).
4. Open that URL (as `receiver`, or any logged-in user) to read the message. The message is deleted from memory once read.
