set -euo pipefail

set -a
source database.env
source common.env
source takahome.env
set +a

#sudo() {
#    command sudo -E "$@"
#}

cat database.env common.env takahome.env > ./etc/all.env

#  --project-directory . \
#  --env-file common.env \
#  --env-file takahome.env \

sudo /usr/local/bin/podman-compose \
  --env-file ./etc/all.env \
  down --remove-orphans