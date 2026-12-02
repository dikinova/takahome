set -euo pipefail

set -a
source database.env
source common.env
source takahome.env
set +a

echo "TKH_HOME: $TKH_HOME"
echo "TKH_LAN_PORT:$TKH_LAN_PORT"

bash ./down.sh

sudo mkdir -p \
  "$TKH_SAVE" \
  "$TKH_HOME/share"  \
  "$TKH_HOME/alist_data"

sudo chown -R "$TKH_USER:$TKH_USER" \
  "$TKH_HOME" \
  "$TKH_SAVE"

sudo podman compose \
  --project-directory . \
  --env-file database.env \
  --env-file common.env \
  --env-file takahome.env \
  up -d

echo "TKH_HOME: $TKH_HOME"
echo "TKH_LAN_PORT:$TKH_LAN_PORT"






