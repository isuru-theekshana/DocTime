# Security notes

This repository is an educational portfolio project only.

- Do not use real patient, doctor, or account data.
- Do not reuse the synthetic demo passwords for any other service.
- The current application stores and compares passwords in plain text. This must be replaced with a secure password-hashing approach before any real deployment.
- The current file-based persistence and authorization approach are not suitable for production medical or personal data.
- If you discover a real credential or personal record in this repository's history, remove it from history where appropriate and rotate/revoke the credential. Deleting it from the latest file alone does not remove it from prior commits.

For security concerns, do not publish sensitive details in a public issue.
