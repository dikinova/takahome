set -e

fish ./etc/_init.fish
ret=$?

echo "step26819 _init.fish exit code: $ret"

exit "$ret"


