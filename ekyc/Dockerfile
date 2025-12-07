FROM registry.access.redhat.com/ubi8/openjdk-8-runtime
VOLUME /tmp
EXPOSE 8080
ARG JAR_FILE=target/ekyc-common-service-0.1.jar
ADD ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","app.jar"]
#ENTRYPOINT ["java", "-jar", "/opt/app.jar"]
