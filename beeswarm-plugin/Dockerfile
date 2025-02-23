FROM amazoncorretto:21

RUN yum update -y && yum install -y net-tools

WORKDIR /app

COPY docker/ /app/

EXPOSE 3223

ENTRYPOINT bash ./start.sh