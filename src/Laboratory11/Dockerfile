FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY ChatServer.java .
RUN javac -d out ChatServer.java
EXPOSE 5000
CMD ["java", "-cp", "out", "com.code.chat.server.ChatServer"]