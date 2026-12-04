
FROM tomcat:9.0.124-jdk17-temurin

# Copy the website files into Tomcat
COPY WebContent/ /usr/local/tomcat/webapps/RecipeHouse/

# Copy Java source files
COPY src/ /tmp/recipe-src/

# Compile all Java Servlets
RUN mkdir -p /usr/local/tomcat/webapps/RecipeHouse/WEB-INF/classes \
    && find /tmp/recipe-src -name "*.java" -print0 | xargs -0 javac \
       -encoding UTF-8 \
       -cp "$CATALINA_HOME/lib/servlet-api.jar" \
       -d /usr/local/tomcat/webapps/RecipeHouse/WEB-INF/classes \
    && rm -rf /tmp/recipe-src

EXPOSE 8080

# Use Render's assigned port
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" \"$CATALINA_HOME/conf/server.xml\" && catalina.sh run"]
