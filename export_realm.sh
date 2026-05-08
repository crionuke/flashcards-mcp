#!/bin/bash
docker exec -it keycloak /opt/keycloak/bin/kc.sh export --file /tmp/starters-realm.json --users same_file --realm starters
docker exec -it keycloak cat /tmp/starters-realm.json > starters-realm.json