#!/bin/bash
# =============================================
# log4Rich Spring Boot Test Harness
# Run Script
# =============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=============================================${NC}"
echo -e "${BLUE}log4Rich Spring Boot Test Harness${NC}"
echo -e "${BLUE}=============================================${NC}"

# Directories
LOG4RICH_DIR="/home/richard/projects/log4Rich"
LOG4J2_BRIDGE_DIR="/home/richard/projects/log4j2-log4Rich"
TEST_HARNESS_DIR="/home/richard/projects/log4RichTest"

# Function to check if a Maven artifact exists in local repo
check_maven_artifact() {
    local group_path=$(echo "$1" | tr '.' '/')
    local artifact="$2"
    local version="$3"
    local jar_path="$HOME/.m2/repository/$group_path/$artifact/$version/$artifact-$version.jar"

    if [ -f "$jar_path" ]; then
        return 0
    else
        return 1
    fi
}

# Step 1: Install log4Rich to local Maven repository
echo ""
echo -e "${YELLOW}Step 1: Installing log4Rich to local Maven repository...${NC}"
cd "$LOG4RICH_DIR"

if check_maven_artifact "com.log4rich" "log4Rich" "1.0.4"; then
    echo -e "${GREEN}  log4Rich 1.0.4 already installed in local Maven repository${NC}"
    read -p "  Reinstall anyway? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        mvn clean install -DskipTests
    fi
else
    echo "  Building and installing log4Rich..."
    mvn clean install -DskipTests
fi

echo -e "${GREEN}  log4Rich installation complete!${NC}"

# Step 2: Install log4j2-log4Rich bridge to local Maven repository
echo ""
echo -e "${YELLOW}Step 2: Installing log4j2-log4Rich bridge to local Maven repository...${NC}"
cd "$LOG4J2_BRIDGE_DIR"

if check_maven_artifact "com.log4rich" "log4j2-log4Rich" "1.0.0"; then
    echo -e "${GREEN}  log4j2-log4Rich 1.0.0 already installed in local Maven repository${NC}"
    read -p "  Reinstall anyway? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        mvn clean install -DskipTests
    fi
else
    echo "  Building and installing log4j2-log4Rich bridge..."
    mvn clean install -DskipTests
fi

echo -e "${GREEN}  log4j2-log4Rich bridge installation complete!${NC}"

# Step 3: Check dependency tree for conflicts
echo ""
echo -e "${YELLOW}Step 3: Checking dependency tree for conflicts...${NC}"
cd "$TEST_HARNESS_DIR"

echo "  Analyzing dependencies (looking for log4j conflicts)..."
mvn dependency:tree -Dincludes=org.apache.logging.log4j 2>/dev/null | grep -E "log4j|INFO" || true

echo ""
echo "  Checking for duplicate classes..."
# This would show if log4j-api is being pulled in
mvn dependency:tree 2>/dev/null | grep -E "log4j-api|log4j-core" && {
    echo -e "${RED}  WARNING: Found log4j-api or log4j-core in dependencies!${NC}"
    echo -e "${RED}  This may conflict with log4j2-log4Rich bridge.${NC}"
} || {
    echo -e "${GREEN}  No conflicting log4j-api/log4j-core dependencies found.${NC}"
}

# Step 4: Build the test harness
echo ""
echo -e "${YELLOW}Step 4: Building the test harness...${NC}"
cd "$TEST_HARNESS_DIR"
mvn clean compile -DskipTests

echo -e "${GREEN}  Build successful!${NC}"

# Step 5: Run the Spring Boot application
echo ""
echo -e "${YELLOW}Step 5: Starting Spring Boot application...${NC}"
echo ""
echo -e "${BLUE}=============================================${NC}"
echo -e "${BLUE}Test Endpoints:${NC}"
echo -e "${BLUE}=============================================${NC}"
echo "  http://localhost:8080/api/log/test          - Basic logging test"
echo "  http://localhost:8080/api/log/levels        - Log level test"
echo "  http://localhost:8080/api/log/exception     - Exception logging"
echo "  http://localhost:8080/api/log/mdc           - MDC/ThreadContext test"
echo "  http://localhost:8080/api/log/markers       - Marker logging"
echo "  http://localhost:8080/api/log/lazy          - Lazy/Supplier logging"
echo "  http://localhost:8080/api/log/messages      - Message object logging"
echo "  http://localhost:8080/api/log/performance   - Performance test"
echo "  http://localhost:8080/api/log/comprehensive - Run all tests"
echo ""
echo "  http://localhost:8080/api/data/users        - List users (JPA logging)"
echo "  http://localhost:8080/api/data/users/generate?count=5 - Generate test data"
echo ""
echo "  http://localhost:8080/actuator/health       - Health check"
echo "  http://localhost:8080/actuator/loggers      - Logger configuration"
echo "  http://localhost:8080/h2-console            - H2 Database console"
echo ""
echo -e "${BLUE}=============================================${NC}"
echo ""
echo -e "${GREEN}Starting application...${NC}"
echo ""

mvn spring-boot:run

# Mark completion
touch runme.complete
