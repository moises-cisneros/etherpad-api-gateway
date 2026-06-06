#!/usr/bin/env bash

echo -n "$(openssl rand -hex 32)" > apikey.txt
echo "Api key generated and added to apikey.txt"