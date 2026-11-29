# Java backend

The backend is a Core Java HTTP server using `com.sun.net.httpserver.HttpServer`. The database uses SQLite through JDBC. For setup, database location, API details, build commands, verification, and limitations, see the project-level [README.md](../README.md).

Java source files in this directory implement the models, SQLite persistence, in-memory manager caches, input validation, JSON responses, API routes, and static file server. The supplied browser assets in the project root are retained.
