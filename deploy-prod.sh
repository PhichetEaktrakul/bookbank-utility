#!/bin/bash
set -e

# Defaults
TAG=""
ENV_FILE=".env.production"
DOWN_ONLY=false
PROJECT_NAME="book-update"

# Parse arguments
while [[ $# -gt 0 ]]; do
  case $1 in
    --tag|-t)
      TAG="$2"
      shift 2
      ;;
    --env-file|-e)
      ENV_FILE="$2"
      shift 2
      ;;
    --down|-d)
      DOWN_ONLY=true
      shift
      ;;
    --help|-h)
      echo "Usage: $0 [--tag|-t TAG] [--env-file|-e FILE] [--down|-d]"
      exit 0
      ;;
    *)
      echo "Unknown option: $1"
      exit 1
      ;;
  esac
done

# Load env file
load_env_file() {
  if [ ! -f "$ENV_FILE" ]; then
    echo "Env file not found: $ENV_FILE"
    exit 1
  fi
  set -a
  source "$ENV_FILE"
  set +a
}

# Down only
if [ "$DOWN_ONLY" = true ]; then
  load_env_file
  echo "Stopping Book Update services..."
  docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p "$PROJECT_NAME" down
  exit 0
fi

# Load env
load_env_file

# Resolve tag: --tag wins, then BOOK_UPDATE_TAG from the env file, then latest
ACTUAL_TAG=${TAG:-${BOOK_UPDATE_TAG:-latest}}

# Set environment variables for docker-compose
REGISTRY="asia-southeast1-docker.pkg.dev"
PROJECT_ID="gcap-backoffice"
REPO="app"
REGISTRY_PATH="$REGISTRY/$PROJECT_ID/$REPO"
BOOK_UPDATE_IMAGE="$REGISTRY_PATH/book-update-service"

echo "Deploying Book Update Service"
echo "Image:    ${BOOK_UPDATE_IMAGE}:${ACTUAL_TAG}"
echo "Port:     ${SERVER_PORT}"
echo "Env file: $ENV_FILE"

read -p "Deploy to PRODUCTION? (yes/no): " confirm
if [[ "$confirm" != "yes" && "$confirm" != "y" ]]; then
  echo "Cancelled."
  exit 0
fi

# Export for docker-compose
export BOOK_UPDATE_TAG="$ACTUAL_TAG"

# Pull
echo ""
echo "=== Pulling images ==="
docker pull "${BOOK_UPDATE_IMAGE}:${ACTUAL_TAG}"

# Restart
echo ""
echo "=== Restarting services ==="
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p "$PROJECT_NAME" down
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p "$PROJECT_NAME" up -d --force-recreate

# Status
echo ""
echo "=== Status ==="
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p "$PROJECT_NAME" ps

echo ""
echo "Deployment completed!"
echo "Version: $ACTUAL_TAG"
echo "Logs:"
echo "docker compose -f docker-compose.prod.yaml --env-file \"$ENV_FILE\" -p $PROJECT_NAME logs -f"
