# Rating System - Final Project

## Program Description

This is a pure Spring-based backend of an independent rating system for sellers of in-game items.

The application supports 3 roles:

- Users (can be guest users) can visit seller profiles and leave comments with ratings. Additionally, they may submit a
  comment for an unregistered seller and specify additional seller info, which will create a new seller profile for that
  comment.
- Sellers can do everything users can, and are also allowed to create game objects. When a game object is
  created, the seller may link it to an existing game or create a new game. When a new game is created, the seller may
  assign one or more game categories (e.g. sports, fps, multiplayer), which can be selected from existing ones or
  created as needed.
- Admins can do everything users can, and are also responsible for verifying submitted profiles and comments.

The system calculates average seller ratings based on the approved comments left by other users. It is possible to get a
list of top N sellers, filter the sellers by min and max rating value, as well as by games or game categories that their
game objects belong to.

## Project Description

All the source files are located in `src/main`.

Test files (2 unit test files + 2 integration test files), as well as related configs and resources, are located in
`src/test`.

The `docs` directory contains the database schema diagram. Finally, `estimate.md` contains project phase estimates.

The `JpaConfig` and `CacheConfig` files have dev-profile versions. `DevJpaConfig` uses PostgreSQL, and `DevCacheConfig`
uses Ehcache. Similar test-version configs exist for testing. For a future production environment, `ProdJpaConfig` and
`ProdCacheConfig` may be created as needed with the required dependencies.

## Running the Program

Java 25 and Maven 3.9+ are required to run the program.

A dev PostgreSQL database needs to be created according to the `DevJpaConfig` specifications. Alternatively, a
`ProdJpaConfig` may be created with the necessary DB credentials.

Additionally, 3 environment variables are required:

- `JWT_SECRET`: a Base64-encoded secret key with a size of at least 256 bits for generating JWT tokens
- `SMTP_HOST`: SMTP server address
- `SMTP_PORT`: SMTP server port

Finally, `SMTP_USER` and `SMTP_PASS` environment variables may be set to provide SMTP server credentials.

Once the environment variables are set, run

```
mvn clean compile jetty:run
``` 

from the project's root directory. The application will run on the `8080` port.
