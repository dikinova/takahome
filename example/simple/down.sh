set -euo pipefail

set -a
source database.env
source common.env
source takahome.env
set +a

#sudo() {
#    command sudo -E "$@"
#}


#  --project-directory . \
sudo podman compose \
  --env-file database.env \
  --env-file common.env \
  --env-file takahome.env \
  down --remove-orphans