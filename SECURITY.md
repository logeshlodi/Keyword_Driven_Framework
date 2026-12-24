# Security policy

## Supported versions

Only the latest commit on `main` is maintained.

## Reporting a vulnerability

Please use GitHub's private vulnerability reporting (Security tab > Report a vulnerability)
rather than a public issue. Expect a reply within a week.

## Practices in this repository

- No real credentials anywhere. `Admin` / `admin123` are the public OrangeHRM demo credentials
  and are used only for the demo and the local practice site.
- Real secrets go in environment variables (`${env:NAME}` in a sheet) and CI secrets.
- The practice server listens on the loopback address only and serves read-only files.
- Dependabot keeps Maven dependencies and GitHub Actions current; CI uses read-only permissions.
