FROM openjdk:8

RUN ln -sf /usr/share/zoneinfo/America/Sao_Paulo /etc/localtime

RUN mkdir -p /game-business

WORKDIR /game-business

ADD ./game-business/target/game-business-1.0.0.jar ./

CMD java -jar game-business-1.0.0.jar --spring.profiles.active=test -Duser.timezone="America/Sao_Paulo"
