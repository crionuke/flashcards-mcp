#!/bin/bash
docker exec -it keycloak /opt/keycloak/bin/kc.sh export --file /tmp/flashcards-realm.json --users same_file --realm flashcards
docker exec -it keycloak cat /tmp/flashcards-realm.json > src/main/resources/flashcards-realm.json