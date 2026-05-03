#!/bin/sh
# Vedat: her mikroservis kendi schema/db'sine yazsin diye baslangicta olusturulan veritabanlari.
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "postgres" <<-EOSQL
    CREATE DATABASE vedat_auth;
    CREATE DATABASE vedat_user;
    CREATE DATABASE vedat_product;
    CREATE DATABASE vedat_inventory;
    CREATE DATABASE vedat_cart;
    CREATE DATABASE vedat_order;
    CREATE DATABASE vedat_payment;
    CREATE DATABASE vedat_notification;
    CREATE DATABASE vedat_ai_copilot;
EOSQL
