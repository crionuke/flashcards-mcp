#!/bin/bash
set -e

docker exec -it keycloak /opt/keycloak/bin/kc.sh export \
  --file /tmp/flashcards-mcp.json --users same_file --realm flashcards-mcp
docker exec -it keycloak cat /tmp/flashcards-mcp.json > src/main/resources/keycloak/flashcards-mcp.json
