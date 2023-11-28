#!/bin/bash

bash deploy/package.sh
bash deploy/build.sh
docker stop game-business
docker rm game-business
docker run -itd -m 512m --memory-reservation=256m -p 8090:8090 -p 58090:58090 --name game-business game-business:test
docker logs -f game-business