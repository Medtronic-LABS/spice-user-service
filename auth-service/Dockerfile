FROM eclipse-temurin:21-jdk-jammy
ARG GIT_SHA=unknown
LABEL org.opencontainers.image.revision=$GIT_SHA
ENV GIT_COMMIT=$GIT_SHA
ADD target/*.jar auth-service
ENTRYPOINT ["java", "-jar","auth-service"]
EXPOSE 80
