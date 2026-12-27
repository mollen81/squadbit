set -euo pipefail

create_service_db() {
    local db_name="$1"
    local db_user="$2"
    local db_pass="$3"

    echo "Initializing database '$db_name' for user '$db_user'..."
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
        -v db_name="$db_name" \
        -v db_user="$db_user" \
        -v db_pass="$db_pass" <<'EOSQL'
CREATE ROLE :"db_user" LOGIN PASSWORD :'db_pass';
CREATE DATABASE :"db_name" OWNER :"db_user";
REVOKE ALL ON DATABASE :"db_name" FROM PUBLIC;
GRANT ALL PRIVILEGES ON DATABASE :"db_name" TO :"db_user";
EOSQL
}

create_service_db "auth_db"  "auth_user"  "${AUTH_USER_PASS}"
create_service_db "user_db"  "user_user"  "${USER_USER_PASS}"
create_service_db "clan_db"  "clan_user"  "${CLAN_USER_PASS}"
create_service_db "event_db" "event_user" "${EVENT_USER_PASS}"
create_service_db "stats_db" "stats_user" "${STATS_USER_PASS}"
create_service_db "deployment_db" "deployment_user" "${DEPLOYMENT_USER_PASS}"
create_service_db "payment_db" "payment_user" "${PAYMENT_USER_PASS}"
