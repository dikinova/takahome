docker compose \
  --project-directory . \
  --env-file common.env \
  --env-file .env \
  down --volumes