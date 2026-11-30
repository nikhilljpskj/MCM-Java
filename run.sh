#!/usr/bin/env bash
# ==============================================================================
# Mail Campaign Manager (MCM) - Linux / macOS Runner Script
# ==============================================================================

set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

show_menu() {
    clear
    echo "=============================================================================="
    echo "      MAIL CAMPAIGN MANAGER (MCM) - ENTERPRISE RUNNER"
    echo "      Java 17/21 | Spring Boot 3 | Oracle | Redis 7 | Apache POI"
    echo "=============================================================================="
    echo ""
    echo "  [1] Start Application (Local Dev Mode - Embedded H2 & Local Queue)"
    echo "  [2] Start Full Production Stack via Docker (Redis + Oracle + MCM)"
    echo "  [3] Run Automated Test Suite (JUnit 5 + Mockito)"
    echo "  [4] Build Production Executable JAR (target/*.jar)"
    echo "  [5] Stop Docker Compose Containers"
    echo "  [6] Open Dashboard in Browser (http://localhost:8080/dashboard)"
    echo "  [7] Exit"
    echo ""
    echo "=============================================================================="
    read -p "Select an option [1-7]: " choice
}

run_dev() {
    echo ""
    echo "[INFO] Checking Java version..."
    java -version
    echo ""
    echo "[INFO] Starting Mail Campaign Manager on port 8080..."
    echo "[INFO] Dashboard: http://localhost:8080/dashboard (admin / admin123)"
    ./mvnw spring-boot:run
}

run_docker() {
    echo ""
    echo "[INFO] Starting Docker Compose stack..."
    docker-compose up -d
    docker-compose ps
    echo ""
    echo "[INFO] Stack available at: http://localhost:8080/dashboard"
}

run_tests() {
    echo ""
    echo "[INFO] Running automated test suite..."
    ./mvnw test
}

run_build() {
    echo ""
    echo "[INFO] Building standalone JAR..."
    ./mvnw clean package -DskipTests
    echo "[SUCCESS] Standalone JAR created at: target/mail-campaign-manager-1.0.0-SNAPSHOT.jar"
}

stop_docker() {
    echo ""
    echo "[INFO] Stopping Docker Compose stack..."
    docker-compose down
}

open_browser() {
    echo ""
    echo "[INFO] Opening http://localhost:8080/dashboard in browser..."
    if which xdg-open > /dev/null; then
        xdg-open "http://localhost:8080/dashboard"
    elif which open > /dev/null; then
        open "http://localhost:8080/dashboard"
    else
        echo "Please open http://localhost:8080/dashboard manually in your browser."
    fi
}

case "$1" in
    dev)     run_dev; exit 0 ;;
    docker)  run_docker; exit 0 ;;
    test)    run_tests; exit 0 ;;
    build)   run_build; exit 0 ;;
    stop)    stop_docker; exit 0 ;;
    browser) open_browser; exit 0 ;;
esac

while true; do
    show_menu
    case "$choice" in
        1) run_dev; read -p "Press Enter to continue..." ;;
        2) run_docker; read -p "Press Enter to continue..." ;;
        3) run_tests; read -p "Press Enter to continue..." ;;
        4) run_build; read -p "Press Enter to continue..." ;;
        5) stop_docker; read -p "Press Enter to continue..." ;;
        6) open_browser ;;
        7) echo "Exiting. Happy coding!"; exit 0 ;;
        *) echo "Invalid option. Please try again."; sleep 1 ;;
    esac
done
