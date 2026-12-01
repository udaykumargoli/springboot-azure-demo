# Employee Service - Spring Boot + Azure Container Apps

A small Java 21 / Spring Boot REST API for practicing GitHub Actions, Docker, GitHub Container Registry (GHCR), Azure Container Apps and Postman.

## Endpoints

- `GET /api/health` - health message
- `GET /api/employees` - list employees
- `GET /api/employees/{id}` - get employee (404 if missing)
- `POST /api/employees` - add employee (201; 409 if ID exists)
- `GET /actuator/health` - Spring Boot Actuator health

Data is stored in memory and resets when the container restarts. This is a learning sample, not a production database-backed service.

## Requirements

- Java 21 and Maven (optional for local build; GitHub Actions builds it)
- GitHub account
- Azure subscription with permission to create Container Apps resources
- Postman

## Local run (optional)

```bash
mvn clean verify
mvn spring-boot:run
```

Open `http://localhost:8080/api/health`.

## GitHub upload

Create a repository, for example `springboot-azure-employee-demo`, and upload the CONTENTS of this folder (not the outer folder). Ensure `.github/workflows/deploy.yml` is included.

## Azure resources expected by the workflow

Create a resource group named `rg-springboot-demo` and a Container App named `employee-service-app` before running the workflow. The Container App must have external ingress enabled and target port 8080.

For the first deployment, create the Container App using a public placeholder image such as `mcr.microsoft.com/k8se/quickstart:latest`, with external ingress and target port 80. The workflow updates the target port to 8080 and deploys the app image. The app image is published to GHCR. Set the GHCR package visibility to Public so Container Apps can pull it without registry credentials.

## GitHub repository secret

Create repository secret `AZURE_CREDENTIALS` containing the complete JSON output from `az ad sp create-for-rbac --json-auth`, scoped to the resource group. Do not commit this JSON to source control.

## Workflow

On every push to `main`, GitHub Actions:
1. Checks out the repository.
2. Sets up Java 21 and Maven cache.
3. Runs `mvn clean verify`.
4. Builds a Docker image.
5. Pushes it to `ghcr.io/<owner>/<repository>:<commit-sha>`.
6. Logs into Azure and updates the Container App.

## Postman requests

Replace `YOUR_APP_FQDN` with the hostname shown in the Azure Container App Overview. Include `https://`.

```http
GET https://YOUR_APP_FQDN/api/health
GET https://YOUR_APP_FQDN/api/employees
GET https://YOUR_APP_FQDN/api/employees/1
GET https://YOUR_APP_FQDN/actuator/health
```

POST `https://YOUR_APP_FQDN/api/employees`, Body > raw > JSON:

```json
{
  "id": 4,
  "name": "Uday",
  "department": "Development",
  "salary": 75000
}
```

## Troubleshooting

- GitHub Actions: repository > Actions > select run > expand failed step.
- Container App: Azure Portal > Container App > Monitoring > Log stream.
- Revisions: Azure Portal > Container App > Application > Revisions and replicas.
- If image pull fails, verify the GHCR package is Public and image name is lowercase.
- If requests fail, verify ingress is enabled and target port is 8080.
