set -euo pipefail

bash ./down.sh

set -a
source database.env
source common.env
source takahome.env
set +a

#sudo() {
#    command sudo -E "$@"
#}


echo "TKH_HOME: $TKH_HOME"
echo "TKH_LAN_PORT:$TKH_LAN_PORT"

sudo mkdir -p \
  "$TKH_SAVE" \
  "$TKH_HOME/share"  \
  "$TKH_HOME/alist_data"

sudo chown -R "$TKH_USER:$TKH_USER" \
  "$TKH_HOME" \
  "$TKH_SAVE"

#  --project-directory . \
sudo podman compose \
  --env-file database.env \
  --env-file common.env \
  --env-file takahome.env \
  up -d

echo "TKH_HOME: $TKH_HOME"
echo "TKH_LAN_PORT:$TKH_LAN_PORT"






