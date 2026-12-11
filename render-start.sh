#!/bin/sh

# Read the port assigned by Render
PORT="${PORT:-10000}"

echo "Starting Tomcat on port ${PORT}"

# Change Tomcat's default HTTP port (8080)
# to the port assigned by Render
sed -i "s/port=\"8080\"/port=\"${PORT}\"/" \
    "$CATALINA_HOME/conf/server.xml"

# Start Tomcat in the foreground
exec catalina.sh run
