#!/bin/bash

docker rmi game-business:test
docker build -t game-business:test .