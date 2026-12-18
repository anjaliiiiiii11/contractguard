# Deployment

Local services are defined in Docker Compose. Production deployment requirements include HTTPS, separate frontend/backend deployment, managed MySQL/Redis/RabbitMQ, S3-compatible object storage, health checks, migrations, backups, logging, and CI/CD. Production topology and secrets management are pending the production-readiness milestone. Never commit `.env` or real credentials.
