# Deploy ELMS with a GitHub-style workflow

Railway is a good fit for this project because Railpack supports Java and Spring Boot and can build from a Maven `pom.xml`. It also provides MySQL, environment variables, GitHub deploys, and a generated public domain. The project does not need a separate JavaScript frontend or Dockerfile.

## 1. Keep credentials out of GitHub

- The application reads its database settings from `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
- For local development, copy `.env.example` to `.env` and fill in your own local values. Spring loads `.env` when it exists.
- `.env` and `.env.*` are ignored by Git. Before committing, run `git check-ignore -v .env` and confirm the file is ignored.
- Never paste a database or admin password into this guide, a source file, or a public repository.

## 2. Create and push a GitHub repository

This workspace currently has no Git repository. Create a **private** repository on GitHub, then open a terminal in the project folder and run:

```powershell
git init
git add .
git status --short
git check-ignore -v .env
git commit -m "Prepare ELMS for deployment"
git branch -M main
git remote add origin https://github.com/YOUR-NAME/YOUR-REPOSITORY.git
git push -u origin main
```

Replace the remote URL with the repository you created. Check `git status --short` before committing; `.env` must not appear as a staged file.

## 3. Create the Railway project

1. Sign in to Railway and create a project from the GitHub repository.
2. Add a MySQL database service to that same project.
3. Add or open the Spring Boot service and connect it to the repository's `main` branch.
4. Railpack can detect Java/Maven from `pom.xml`. This project uses Java 27, so set `RAILPACK_JDK_VERSION` to `27` in the app service's Variables.
5. If Railway does not detect commands automatically, set these in the app service settings:

   - Build command: `sh mvnw -B clean package -DskipTests`
   - Start command: `java -jar target/elearning-0.0.1-SNAPSHOT.jar`

The application reads Railway's injected `PORT` and uses `8080` as the local fallback.

## 4. Connect the app service to Railway MySQL

In the Spring Boot service's Variables, add these values. If the database service is named something other than `MySQL`, replace `MySQL` in the Railway references with its service name.

```text
DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
```

Also add:

```text
ELMS_ADMIN_EMAIL=your chosen administrator email
ELMS_ADMIN_PASSWORD=your own strong, unique password
```

The application creates the first administrator only when both admin variables are set. Public registration accepts student and instructor roles only. Keep these variables private in Railway's Variables panel.

## 5. Deploy and open the app

1. Deploy the service and inspect its build and runtime logs.
2. In the service's Settings under Networking, choose **Generate Domain**.
3. Open the generated Railway URL. The platform provides HTTPS for its generated domain.
4. Sign in with the administrator email and password you set as Railway variables. Register a student and instructor to try the portals.

After the first deploy, pushes to the connected branch can trigger redeploys. Railway documents GitHub autodeploys and generated domains in its [deployment guide](https://docs.railway.com/deploys) and [domain guide](https://docs.railway.com/networking/domains/working-with-domains).

## Cost and free-plan note

Railway currently documents a Free plan with $1 monthly resource credit and one-click databases limited to a 0.5 GB volume. Free services can sleep when idle and stop when the monthly usage credit is exhausted. Check the current [Free plan details](https://docs.railway.com/pricing/free-plan) before deploying; ask a parent or guardian for help if account setup asks for billing information or a paid plan.
