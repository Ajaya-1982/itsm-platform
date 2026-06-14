#!/usr/bin/env bash
# ============================================================================
# ITSM Platform — One-Click Dev Environment Startup
# ============================================================================
# Usage:
#   ./dev-start.sh              # Start everything (builds JARs if needed)
#   ./dev-start.sh --no-build   # Skip Maven build (use existing JARs)
#   ./dev-start.sh --core-only  # Start only infrastructure + core services
#   ./dev-start.sh --infra-only # Start only infrastructure (DB, Kafka, etc.)
#   ./dev-start.sh --clean      # Full rebuild & fresh start
#   ./dev-start.sh --help       # Show this help
# ============================================================================

set -euo pipefail

# ── Colors ──────────────────────────────────────────────────────────────────
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m' # No Color

# ── Config ──────────────────────────────────────────────────────────────────
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

COMPOSE_FILE="docker-compose.yml"
COMPOSE_CMD="docker compose"
PROJECT_NAME="itsm-platform"

# Infrastructure services (start first)
INFRA_SERVICES=(
  postgres
  redis
  zookeeper
  kafka
  temporal
  elasticsearch
  loki
  prometheus
  grafana
  zipkin
  minio
)

# Core platform services (start second)
CORE_SERVICES=(
  metadata-service
  security-service
  rule-engine-service
  record-service
  workflow-service
  approval-service
  audit-service
  notification-service
  scheduler-service
  search-service
)

# Remaining services (start third)
REMAINING_SERVICES=(
  integration-service
  cmdb-service
  ai-service
  service-catalog-service
  knowledge-service
  risk-service
  release-service
  improvement-service
  continuity-service
  availability-service
  financial-service
  supplier-service
  portfolio-service
  governance-service
  file-repository-service
  mcp-server
)

# Health check settings
HEALTH_CHECK_TIMEOUT=300  # 5 min max wait per group
HEALTH_CHECK_INTERVAL=5   # seconds between checks

# ── Banner ──────────────────────────────────────────────────────────────────
banner() {
  echo -e "${BLUE}${BOLD}"
  echo "╔══════════════════════════════════════════════════════════════╗"
  echo "║          ITSM Platform — Dev Environment Startup            ║"
  echo "║          ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~              ║"
  echo "║  29 microservices | PostgreSQL | Kafka | Temporal | Redis   ║"
  echo "║  Elasticsearch | MinIO | Prometheus | Grafana | Zipkin     ║"
  echo "╚══════════════════════════════════════════════════════════════╝"
  echo -e "${NC}"
}

# ── Help ────────────────────────────────────────────────────────────────────
show_help() {
  echo "Usage: ./dev-start.sh [OPTIONS]"
  echo ""
  echo "Options:"
  echo "  --no-build     Skip Maven build (use existing JARs in target/)"
  echo "  --core-only    Start only infrastructure + core platform services"
  echo "  --infra-only   Start only infrastructure services (DB, Kafka, Redis, etc.)"
  echo "  --clean        Full rebuild (mvn clean install) and fresh Docker start"
  echo "  --full         Start ALL 29 services + infrastructure (default)"
  echo "  --help         Show this help message"
  echo ""
  echo "Examples:"
  echo "  ./dev-start.sh                  # Full stack (build if JARs missing)"
  echo "  ./dev-start.sh --no-build       # Skip Maven, use existing JARs"
  echo "  ./dev-start.sh --core-only      # Quick start for core development"
  echo "  ./dev-start.sh --infra-only     # Just databases and middleware"
  echo "  ./dev-start.sh --clean          # Clean rebuild from scratch"
}

# ── Prerequisite Check ──────────────────────────────────────────────────────
check_prerequisites() {
  echo -e "${CYAN}━━━ Checking prerequisites... ━━━${NC}"

  local missing=()

  if ! command -v docker &>/dev/null; then
    missing+=("docker")
  else
    echo -e "  ${GREEN}✓${NC} Docker $(docker --version | awk '{print $3}' | tr -d ',')"
  fi

  if ! $COMPOSE_CMD version &>/dev/null; then
    missing+=("docker-compose")
  else
    echo -e "  ${GREEN}✓${NC} Docker Compose v$($COMPOSE_CMD version --short 2>/dev/null || echo '?')"
  fi

  if ! command -v java &>/dev/null; then
    if [[ "${SKIP_BUILD:-false}" != "true" ]]; then
      missing+=("java (needed for Maven build — use --no-build to skip)")
    fi
  else
    echo -e "  ${GREEN}✓${NC} Java $(java -version 2>&1 | head -1 | awk -F'"' '{print $2}')"
  fi

  if [[ ${#missing[@]} -gt 0 ]]; then
    echo -e "\n${RED}${BOLD}Missing prerequisites:${NC}"
    for m in "${missing[@]}"; do
      echo -e "  ${RED}✗${NC} $m"
    done
    exit 1
  fi

  # Check Docker daemon
  if ! docker info &>/dev/null; then
    echo -e "\n${RED}${BOLD}Docker daemon is not running. Start it first.${NC}"
    exit 1
  fi

  # Check port conflicts
  local ports=(5432 6379 2181 9092 7233 9200 3100 9090 3000 9411 9000 9001)
  local conflicts=()
  for port in "${ports[@]}"; do
    if lsof -i ":$port" -sTCP:LISTEN &>/dev/null 2>&1; then
      conflicts+=("$port")
    fi
  done
  if [[ ${#conflicts[@]} -gt 0 ]]; then
    echo -e "\n${YELLOW}${BOLD}⚠ Ports in use: ${conflicts[*]}${NC}"
    echo -e "${YELLOW}  These ports are already bound. Stop conflicting services first.${NC}"
    echo -e "${YELLOW}  To find them: lsof -i :<port>${NC}"
    read -rp "Continue anyway? [y/N] " yn
    if [[ ! "$yn" =~ ^[Yy] ]]; then
      exit 1
    fi
  fi

  echo ""
}

# ── Build JARs ──────────────────────────────────────────────────────────────
build_jars() {
  echo -e "${CYAN}━━━ Building JARs with Maven... ━━━${NC}"

  # Check if this is first build (no JARs at all)
  local jar_count
  jar_count=$(find . -maxdepth 3 -name "*-1.0.0-SNAPSHOT.jar" ! -name "*.original" 2>/dev/null | wc -l)

  if [[ "$jar_count" -ge 28 ]] && [[ "${FORCE_BUILD:-false}" != "true" ]]; then
    echo -e "  ${GREEN}✓${NC} $jar_count JARs already present — skipping build"
    echo -e "  ${YELLOW}  Tip:${NC} use --clean to force a rebuild"
    return 0
  fi

  # Find Maven (mvnw or system mvn)
  local mvn_cmd=""
  if [[ -f mvnw ]]; then
    mvn_cmd="./mvnw"
  elif command -v mvn &>/dev/null; then
    mvn_cmd="mvn"
  else
    echo -e "  ${RED}✗${NC} Maven not found and mvnw wrapper not present."
    echo -e "  ${YELLOW}  Options:${NC}"
    echo -e "    1. Install Maven: sudo apt install maven"
    echo -e "    2. Use --no-build if JARs are already in target/ directories"
    echo -e "    3. Add Maven wrapper: mvn wrapper:wrapper"
    exit 1
  fi

  echo -e "  Using: ${BOLD}$mvn_cmd${NC}"
  echo -e "  This may take a few minutes on first run...\n"

  if [[ "${CLEAN_BUILD:-false}" == "true" ]]; then
    $mvn_cmd clean install -DskipTests -T 1C
  else
    $mvn_cmd install -DskipTests -T 1C -pl '!common-kernel' 2>/dev/null || \
    $mvn_cmd install -DskipTests -T 1C
  fi

  if [[ $? -ne 0 ]]; then
    echo -e "\n${RED}${BOLD}Maven build failed.${NC}"
    echo -e "${YELLOW}  Try: mvn clean install -DskipTests${NC}"
    exit 1
  fi

  echo -e "\n  ${GREEN}✓${NC} Build complete\n"
}

# ── Start Service Group ─────────────────────────────────────────────────────
start_group() {
  local label="$1"
  shift
  local services=("$@")

  echo -e "${BLUE}${BOLD}━━━ Starting $label... ━━━${NC}"

  # Filter out services that are already running/healthy
  local to_start=()
  for svc in "${services[@]}"; do
    local container_name="itsm-${svc#itsm-}"  # handle both "postgres" and "itsm-postgres" forms
    # Normalize: infrastructure uses short names, app services use full names
    case "$svc" in
      postgres|redis|zookeeper|kafka|temporal|elasticsearch|loki|prometheus|grafana|zipkin|minio)
        container_name="itsm-$svc"
        ;;
      *)
        container_name="itsm-${svc%-service}"
        container_name="${container_name//-/}"  # remove remaining dashes ...
        # Actually let's just use the docker-compose container naming
        ;;
    esac

    if docker ps --format '{{.Names}}' 2>/dev/null | grep -q "^itsm-.*$svc"; then
      echo -e "  ${YELLOW}○${NC} $svc already running"
    else
      to_start+=("$svc")
    fi
  done

  if [[ ${#to_start[@]} -eq 0 ]]; then
    echo -e "  ${GREEN}✓${NC} All $label already running\n"
    return 0
  fi

  $COMPOSE_CMD -f "$COMPOSE_FILE" up -d "${to_start[@]}"

  # Wait for health
  wait_for_healthy "${to_start[@]}"
}

# ── Wait for Healthy ────────────────────────────────────────────────────────
wait_for_healthy() {
  local services=("$@")
  local start_time
  start_time=$(date +%s)

  echo -e "  ${YELLOW}⏳${NC} Waiting for health checks..."

  for svc in "${services[@]}"; do
    local container_name
    container_name=$(docker ps --filter "name=$svc" --format '{{.Names}}' 2>/dev/null | head -1)
    if [[ -z "$container_name" ]]; then
      echo -e "  ${YELLOW}⚠${NC}  $svc — container not found, skipping check"
      continue
    fi

    local elapsed=0
    while true; do
      local status
      status=$(docker inspect --format='{{.State.Health.Status}}' "$container_name" 2>/dev/null || echo "unknown")

      case "$status" in
        healthy)
          echo -e "  ${GREEN}✓${NC} $svc — healthy"
          break
          ;;
        starting)
          if [[ $elapsed -ge $HEALTH_CHECK_TIMEOUT ]]; then
            echo -e "  ${RED}✗${NC} $svc — timed out after ${HEALTH_CHECK_TIMEOUT}s"
            echo -e "    ${YELLOW}Check logs:${NC} docker logs $container_name --tail 50"
            break
          fi
          sleep "$HEALTH_CHECK_INTERVAL"
          elapsed=$((elapsed + HEALTH_CHECK_INTERVAL))
          ;;
        *)
          # No health check defined, just wait for container to be running
          local running
          running=$(docker inspect --format='{{.State.Running}}' "$container_name" 2>/dev/null || echo "false")
          if [[ "$running" == "true" ]]; then
            echo -e "  ${GREEN}✓${NC} $svc — running (no health check)"
            break
          fi
          sleep "$HEALTH_CHECK_INTERVAL"
          elapsed=$((elapsed + HEALTH_CHECK_INTERVAL))
          ;;
      esac
    done
  done
  echo ""
}

# ── Print Summary ───────────────────────────────────────────────────────────
print_summary() {
  echo -e "${GREEN}${BOLD}"
  echo "╔══════════════════════════════════════════════════════════════╗"
  echo "║                 ✓  ITSM Platform is Running!                 ║"
  echo "╚══════════════════════════════════════════════════════════════╝"
  echo -e "${NC}"

  echo -e "${BOLD}━━━ Access Points ━━━${NC}\n"

  echo -e "${BOLD}Infrastructure:${NC}"
  echo -e "  Grafana:       ${BLUE}http://localhost:3000${NC}  (admin / admin)"
  echo -e "  Prometheus:    ${BLUE}http://localhost:9090${NC}"
  echo -e "  Zipkin:        ${BLUE}http://localhost:9411${NC}"
  echo -e "  MinIO Console: ${BLUE}http://localhost:9001${NC} (minioadmin / minioadmin)"
  echo -e "  Temporal Web:  ${BLUE}http://localhost:8085${NC}"
  echo ""

  echo -e "${BOLD}Core Services:${NC}"
  echo -e "  API Gateway:   ${BLUE}http://localhost:8080${NC}   (all APIs route through here)"
  echo -e "  Metadata:      http://localhost:8081    Security:     http://localhost:8090"
  echo -e "  Record:        http://localhost:8082    Rule Engine:  http://localhost:8084"
  echo -e "  Workflow:      http://localhost:8083    Approval:     http://localhost:8085"
  echo -e "  Audit:         http://localhost:8086    Notification: http://localhost:8087"
  echo -e "  Search:        http://localhost:8089    Scheduler:    http://localhost:8092"
  echo ""

  echo -e "${BOLD}Health Checks:${NC}"
  echo -e "  All services expose: ${BLUE}/actuator/health${NC}"
  echo -e "  Prometheus metrics:  ${BLUE}/actuator/prometheus${NC}"
  echo ""

  echo -e "${BOLD}Quick Start Commands:${NC}"
  echo -e "  ${CYAN}# View all running containers${NC}"
  echo -e "  docker ps --format 'table {{.Names}}\t{{.Status}}'"
  echo ""
  echo -e "  ${CYAN}# Tail logs of a specific service${NC}"
  echo -e "  docker logs -f itsm-gateway"
  echo ""
  echo -e "  ${CYAN}# Tail all logs${NC}"
  echo -e "  docker compose logs -f"
  echo ""
  echo -e "  ${CYAN}# Provision a tenant${NC}"
  echo -e "  curl -X POST http://localhost:8080/api/tenants \\"
  echo -e "    -H \"Content-Type: application/json\" \\"
  echo -e "    -d '{\"tenantId\":\"acme-corp\",\"displayName\":\"Acme Corp\",\"contactEmail\":\"admin@acme.com\"}'"
  echo ""
  echo -e "  ${CYAN}# Deploy base schema for tenant${NC}"
  echo -e "  curl -X POST http://localhost:8081/api/admin/tenants/acme-corp/schema/provision \\"
  echo -e "    -H \"X-Tenant-Id: admin\""
  echo ""

  echo -e "${BOLD}Stop Everything:${NC}"
  echo -e "  ${CYAN}./dev-stop.sh${NC}     or     ${CYAN}docker compose down${NC}"
  echo ""
}

# ── Docker Compose Build Check ──────────────────────────────────────────────
check_or_build_images() {
  echo -e "${CYAN}━━━ Checking Docker images... ━━━${NC}"

  # Check if any service image needs building (look for missing images)
  local need_build=false
  local services_to_check=("${CORE_SERVICES[@]}" "${REMAINING_SERVICES[@]}" "gateway-service")

  # Quick check: see if images exist for our services
  local built_count
  built_count=$(docker images --filter "reference=itsm-platform-*" --format '{{.Repository}}' 2>/dev/null | wc -l)

  if [[ "$built_count" -lt 5 ]] || [[ "${FORCE_BUILD:-false}" == "true" ]]; then
    need_build=true
  fi

  if [[ "$need_build" == "true" ]]; then
    echo -e "  ${YELLOW}⏳${NC} Building service images (this takes time on first run)...\n"
    if [[ "${CORE_ONLY:-false}" == "true" ]]; then
      $COMPOSE_CMD -f "$COMPOSE_FILE" build \
        gateway-service "${CORE_SERVICES[@]}" 2>&1 | \
        grep -E '(=>|Building|Successfully|ERROR|error)' | head -30
    else
      # Build in stages to show progress
      echo -e "  ${BLUE}Building core services...${NC}"
      $COMPOSE_CMD -f "$COMPOSE_FILE" build \
        gateway-service "${CORE_SERVICES[@]}" 2>&1 | tail -3
      echo -e "  ${BLUE}Building remaining services...${NC}"
      $COMPOSE_CMD -f "$COMPOSE_FILE" build \
        "${REMAINING_SERVICES[@]}" 2>&1 | tail -3
    fi
    echo -e "  ${GREEN}✓${NC} Images built\n"
  else
    echo -e "  ${GREEN}✓${NC} Docker images already built ($built_count found)\n"
  fi
}

# ── Main ────────────────────────────────────────────────────────────────────
main() {
  banner

  # ── Parse flags ──
  local SKIP_BUILD=false
  local CORE_ONLY=false
  local INFRA_ONLY=false
  local FULL_MODE=true
  local CLEAN_BUILD=false
  local FORCE_BUILD=false

  for arg in "$@"; do
    case "$arg" in
      --no-build)   SKIP_BUILD=true; FULL_MODE=true ;;
      --core-only)  CORE_ONLY=true; FULL_MODE=false ;;
      --infra-only) INFRA_ONLY=true; FULL_MODE=false ;;
      --clean)      CLEAN_BUILD=true; FORCE_BUILD=true; SKIP_BUILD=false ;;
      --full)       FULL_MODE=true ;;
      --help)       show_help; exit 0 ;;
      *)
        echo -e "${RED}Unknown option: $arg${NC}"
        show_help
        exit 1
        ;;
    esac
  done

  # ── Check prerequisites ──
  check_prerequisites

  # ── Build JARs if needed ──
  if [[ "$SKIP_BUILD" == "false" ]]; then
    build_jars
  else
    echo -e "${CYAN}━━━ Skipping Maven build (--no-build) ━━━${NC}\n"
  fi

  # ── Build Docker images ──
  if [[ "$INFRA_ONLY" != "true" ]]; then
    check_or_build_images
  fi

  # ── Pull infrastructure images ──
  echo -e "${CYAN}━━━ Pulling infrastructure images... ━━━${NC}"
  $COMPOSE_CMD -f "$COMPOSE_FILE" pull "${INFRA_SERVICES[@]}" 2>&1 | tail -3
  echo ""

  # ── Stage 1: Infrastructure ──
  start_group "Infrastructure Services" "${INFRA_SERVICES[@]}"

  if [[ "$INFRA_ONLY" == "true" ]]; then
    echo -e "${GREEN}${BOLD}✓ Infrastructure services started.${NC}\n"
    print_summary_infra_only
    exit 0
  fi

  # ── Stage 2: Core Services ──
  start_group "Core Platform Services" "${CORE_SERVICES[@]}"

  # Start gateway after core services
  echo -e "${BLUE}${BOLD}━━━ Starting Gateway... ━━━${NC}"
  if docker ps --format '{{.Names}}' 2>/dev/null | grep -q "itsm-gateway"; then
    echo -e "  ${YELLOW}○${NC} gateway-service already running"
  else
    $COMPOSE_CMD -f "$COMPOSE_FILE" up -d gateway-service
  fi
  wait_for_healthy "gateway-service"

  if [[ "$CORE_ONLY" == "true" ]]; then
    echo -e "${GREEN}${BOLD}✓ Core platform is running.${NC}\n"
    print_summary_core
    exit 0
  fi

  # ── Stage 3: Remaining Services ──
  start_group "Remaining ITIL Practice Services" "${REMAINING_SERVICES[@]}"

  # ── Final Status ──
  echo -e "${CYAN}━━━ Final Status ━━━${NC}\n"
  docker ps --format 'table {{.Names}}\t{{.Status}}' --filter "name=itsm-*" 2>/dev/null || true
  echo ""

  print_summary
}

# ── Infrastructure-only Summary ─────────────────────────────────────────────
print_summary_infra_only() {
  echo -e "${BOLD}━━━ Infrastructure Endpoints ━━━${NC}"
  echo -e "  PostgreSQL:      localhost:5432  (itsm / itsm-secret)"
  echo -e "  Redis:           localhost:6379"
  echo -e "  Kafka:           localhost:9092"
  echo -e "  Temporal:        localhost:7233"
  echo -e "  Elasticsearch:   localhost:9200"
  echo -e "  MinIO:           localhost:9000  (API)  localhost:9001 (Console)"
  echo -e "  Grafana:         http://localhost:3000  (admin / admin)"
  echo -e "  Prometheus:      http://localhost:9090"
  echo -e "  Zipkin:          http://localhost:9411"
  echo ""
  echo -e "Start application services with: ${CYAN}./dev-start.sh${NC}"
}

# ── Core-only Summary ───────────────────────────────────────────────────────
print_summary_core() {
  echo -e "${BOLD}━━━ Core Platform Running ━━━${NC}"
  echo -e "  API Gateway:  http://localhost:8080"
  echo -e "  Metadata:     http://localhost:8081"
  echo -e "  Record:       http://localhost:8082"
  echo -e "  Workflow:     http://localhost:8083"
  echo -e "  Rule Engine:  http://localhost:8084"
  echo -e "  Approval:     http://localhost:8085"
  echo -e "  Security:     http://localhost:8090"
  echo -e "  ... and more"
  echo ""
  echo -e "Start all services with: ${CYAN}./dev-start.sh --full${NC}"
}

# ── Run ─────────────────────────────────────────────────────────────────────
main "$@"
