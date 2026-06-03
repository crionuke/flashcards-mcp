#!/bin/bash
set -e

docker exec -it keycloak /opt/keycloak/bin/kc.sh export \
  --file /tmp/flashcards.json --users same_file --realm flashcards
docker exec -it keycloak cat /tmp/flashcards.json > src/main/resources/keycloak/flashcards.json
