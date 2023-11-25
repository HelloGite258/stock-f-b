#!/bin/bash

bash deploy/pull.sh
bash deploy/package.sh
bash deploy/build.sh
docker stop game-business
docker rm game-business
docker run -itd -m 512m --memory-reservation=256m -p 9090:9090 --name game-business game-business:test
docker logs -f game-business