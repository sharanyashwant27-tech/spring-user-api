# Security Policy

## Secret Handling

- Do not commit `.env`, `application-local.yml`, private keys, certificates, keystores, or credentials files.
- Keep `OPENAI_API_KEY`, `JWT_SECRET`, database passwords, and production configuration in environment variables or a secret manager.
- Use `.env.example` only as a placeholder template. It must not contain real values.
- If a secret is accidentally committed, rotate it immediately and remove it from git history before sharing the repository further.

## Reporting Issues

If you find a security issue, do not open a public issue with exploit details. Contact the repository owner privately first.
