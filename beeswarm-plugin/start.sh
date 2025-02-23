#!/bin/bash

#ssh -R [::1]:3435:127.0.0.1:3434 -L 3223:tower.c7x.dev:8587 -L 3224:mapserver.c7x.dev:25080 -L 3999:db2.hive.c7x.dev:27017 -L 3998:db3.hive.c7x.dev:27017 -L 3997:db4.hive.c7x.dev:27017 -i /home/matswuuu/Documents/ssh/pri matswuuu@new2b2t.dedi.c7x.dev

docker build -t server .
docker run -v "$SSH_AUTH_SOCK":"$SSH_AUTH_SOCK" -e SSH_AUTH_SOCK="$SSH_AUTH_SOCK" server
#    -v /home/matswuuu/Documents/ssh:/home/matswuuu/Documents/ssh \
#    -p 3435:3435 \
#    -p 3223:3223 \
#    -p 3224:3224 \
#    -p 3999:3999 \
#    -p 3998:3998 \
#    -p 3997:3997 \
#    server
