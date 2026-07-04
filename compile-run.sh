#!/bin/bash
# Compile et lance UrgencesApp
JAR=$(ls /home/kevin/Téléchargements/mysql-connector-j*/**/mysql-connector-j-*.jar 2>/dev/null | head -1)
if [ -z "$JAR" ]; then
  JAR=$(ls lib/*.jar 2>/dev/null | head -1)
fi
mkdir -p bin
find src -name "*.java" > sources.txt
javac -cp "$JAR" -d bin -sourcepath src @sources.txt && \
java -cp "bin:resources:$JAR" cm.univyaounde.urgences.App
