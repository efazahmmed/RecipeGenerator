FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY RecipeGenerator.java RecipeTest.java recipes.tsv index.html ./
RUN javac -encoding UTF-8 -d build RecipeGenerator.java RecipeTest.java && java -cp build RecipeTest

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/build ./build
COPY recipes.tsv index.html ./
ENV RECIPE_BIND=0.0.0.0
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-cp","build","RecipeGenerator"]
