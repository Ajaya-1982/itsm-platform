#!/usr/bin/env bash
# ============================================================================
# ITSM Platform — Dev Environment Shutdown
# ============================================================================
# Usage:
#   ./dev-stop.sh              # Stop all services, keep data volumes
#   ./dev-stop.sh --purge      # Stop everything AND delete all data volumes
#   ./dev-stop.sh --help       # Show this help
# ============================================================================

set -euo pipefail

# ── Colors ──────────────────────────────────────────────────────────────────
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
BOLD='\033[1m'
NC='\033[0m'

# ── Config ──────────────────────────────────────────────────────────────────
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

COMPOSE_CMD="docker compose"

# ── Help ────────────────────────────────────────────────────────────────────
show_help() {
  echo "Usage: ./dev-stop.sh [OPTIONS]"
  echo ""
  echo "Options:"
  echo "  --purge    Remove containers AND all data volumes (⚠ destructive)"
  echo "  --help     Show this help message"
}

# ── Main ────────────────────────────────────────────────────────────────────
main() {
  local PURGE=false

  for arg in "$@"; do
    case "$arg" in
      --purge) PURGE=true ;;
      --help)  show_help; exit 0 ;;
      *)
        echo -e "${RED}Unknown option: $arg${NC}"
        show_help
        exit 1
        ;;
    esac
  done

  if [[ "$PURGE" == "true" ]]; then
    echo -e "${RED}${BOLD}━━━ Stopping ITSM Platform AND purging all data... ━━━${NC}"
    echo ""
    echo -e "${YELLOW}⚠  This will delete:${NC}"
    echo "   • All containers"
    echo "   • All networks"
    echo "   • PostgreSQL data"
    echo "   • Redis data"
    echo "   • MinIO files"
    echo "   • Elasticsearch indices"
    echo ""
    read -rp "Are you sure? Type 'yes' to confirm: " confirm
    if [[ "$confirm" != "yes" ]]; then
      echo -e "${GREEN}Aborted. Nothing was deleted.${NC}"
      exit 0
    fi

    $COMPOSE_CMD down -v --remove-orphans

    # Clean up any dangling volumes
    docker volume ls -qf "name=itsm" 2>/dev/null | xargs -r docker volume rm

    echo ""
    echo -e "${GREEN}${BOLD}✓ All ITSM containers and data removed.${NC}"
  else
    echo -e "${BLUE}${BOLD}━━━ Stopping ITSM Platform... ━━━${NC}"

    $COMPOSE_CMD down --remove-orphans

    echo ""
    echo -e "${GREEN}${BOLD}✓ All ITSM containers stopped.${NC}"
    echo -e "  Data volumes preserved. Use ${CYAN}./dev-start.sh${NC} to restart."
    echo -e "  Use ${CYAN}./dev-stop.sh --purge${NC} to also delete all data."
  fi
}

main "$@"
