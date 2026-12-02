sudo podman compose \
  --project-directory . \
  --env-file database.env \
  --env-file common.env \
  --env-file takahome.env \
  down --remove-orphans