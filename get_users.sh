#!/bin/sh
wget -qO /tmp/tk.json --post-data "grant_type=password&client_id=admin-cli&username=admin&password=admin" "http://keycloak:8080/realms/master/protocol/openid-connect/token"
TOKEN=$(cat /tmp/tk.json | sed 's/.*"access_token":"//' | sed 's/".*//')
wget -qO- --header "Authorization: Bearer $TOKEN" "http://keycloak:8080/admin/realms/rihlavolt/users"
