A **database service** that provides access to filtering, viewing, organising
and managing the information about _birds, all of their possible names,
gallery of photos, audio records of their voices_ 
and various other user/host-specified information.

Backend for [nBirds](https://github.com/Asubuhi824lia/nBirds) web client.
A small hobbyist full-stack project.
Work-in-progress.

# Setting up

### 1. Download the source code (run `git clone ..` as usual)

### 2. Create a `.env` file with the required credentials:

```properties
# Profile may be 'test' or 'dev'
SPRING_PROFILE=test
# Database credentials and its name
DB_USER=sa
DB_PASSWORD=sa
DB_NAME=lilbird-db
# Server credentials (super admin)
SA_USER=admin
SA_PASSWORD=admin
```

The credentials may be changed. The only difference between `test` and `dev` profiles is that `test` doesn't use persistent storage (the database will be wiped after the server shutdown).

### 3. Create the image and run the container:

From the root directory of the project:

```bash
# Run once to (re)build the image
docker build -t lbird .
# Run each time to start the container
docker run --env-file .env -p 8080:8080 lbird
```

You only need to have the `docker` CLI tool installed; the JDK and other required tools will be downloaded automatically and cached for re-usage.

The `.env` file is not included into the image/container; you must provide it locally, during each start.

The app uses `8080` port; it is important to specify it during each start, too.

### 4. (Optionally) Delete the docker images, containers and cache: `docker system prune -af`

This will delete **everything** related to docker (including other containers and images). Therefore, run it **only if you have nothing important** there (I don't, so I use it, personally). This may free a lot of space (10+ Gb) sometimes.

# Trivia

The service is meant to be used along with `nBirds` client.

## To-do:
- The server's and the client's codebases are not synchronized yet (there's no interaction between them)
- The server may only be started in `test` mode (requires `liquibase` configuration updates to start in `dev` mode)
- Only `H2` database is supported
- The `docker compose` may be used later for a simpler container management
