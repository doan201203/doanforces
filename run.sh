#!/bin/bash

# load env từ file .env (nếu chưa có thì copy từ example)
if [ ! -f .env ]; then
  echo "Creating .env from .env.example..."
  cp .env.example .env
fi

# export env variables
export $(grep -v '^#' .env | xargs)

# run app
./gradlew bootRun
