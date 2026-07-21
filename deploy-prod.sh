#!/bin/bash
set -e

# Defaults
TAG=""
ENV_FILE=".env.production"
DOWN_ONLY=false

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
  if [ -f "$ENV_FILE" ]; then
    set -a
    source "$ENV_FILE"
    set +a
  fi
}

# Down only
if [ "$DOWN_ONLY" = true ]; then
  echo "Stopping CSG services..."
  docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p csg down
  exit 0
fi

# Load env
load_env_file

# Resolve tag
ACTUAL_TAG=${TAG:-latest}

# Registry + images
REGISTRY="registry.gcap.co.th"
BACKEND_IMAGE="$REGISTRY/csg_backend:$ACTUAL_TAG"
FRONTEND_IMAGE="$REGISTRY/csg_frontend:$ACTUAL_TAG"

echo "Deploying CSG Stack"
echo "Backend:  $BACKEND_IMAGE"
echo "Frontend: $FRONTEND_IMAGE"
echo "Env file: $ENV_FILE"

read -p "Deploy to PRODUCTION? (yes/no): " confirm
if [[ "$confirm" != "yes" && "$confirm" != "y" ]]; then
  echo "Cancelled."
  exit 0
fi

# Export for docker-compose
export REGISTRY
export TAG="$ACTUAL_TAG"

# Pull
echo ""
echo "=== Pulling images ==="
docker login $REGISTRY
docker pull "$BACKEND_IMAGE"
docker pull "$FRONTEND_IMAGE"

# Restart
echo ""
echo "=== Restarting services ==="
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p csg down
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p csg up -d --force-recreate

# Status
echo ""
echo "=== Status ==="
docker compose -f docker-compose.prod.yaml --env-file "$ENV_FILE" -p csg ps

echo ""
echo "Deployment completed!"
echo "Version: $ACTUAL_TAG"
echo "Logs:"
echo "docker compose -f docker-compose.prod.yaml --env-file \"$ENV_FILE\" -p csg logs -f"
