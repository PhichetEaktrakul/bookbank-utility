#!/bin/bash
set -e  # exit immediately on error

TAG="latest"
BUILD_ONLY=false
PUSH_ONLY=false

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --tag|-t)
            TAG="$2"
            shift 2
            ;;
        --build-only|-b)
            BUILD_ONLY=true
            shift
            ;;
        --push-only|-p)
            PUSH_ONLY=true
            shift
            ;;
        *)
            echo "Unknown option: $1"
            echo "Usage: $0 [--tag|-t TAG] [--build-only|-b] [--push-only|-p]"
            exit 1
            ;;
    esac
done

REGISTRY="registry.gcap.co.th"
CSG_FRONTEND_IMAGE="$REGISTRY/csg_frontend"
CSG_BACKEND_IMAGE="$REGISTRY/csg_backend"

echo "Registry: $REGISTRY"
echo "Tag: $TAG"
echo "Build Only: $BUILD_ONLY"
echo "Push Only: $PUSH_ONLY"

# =========================
# Load .env.production
# =========================
if [ -f ".env.production" ]; then
    echo "Loading .env.production..."
    set -a
    source .env.production
    set +a
else
    echo "ERROR: .env.production not found!"
    exit 1
fi

# =========================
# Build
# =========================
if [ "$PUSH_ONLY" = false ]; then
  echo "=== Building Frontend ==="
  docker build --no-cache \
    --build-arg VITE_API_URL="$VITE_API_URL" \
    --build-arg VITE_API_PRICE_URL="$VITE_API_PRICE_URL" \
    --build-arg VITE_SIGNALR_URL="$VITE_SIGNALR_URL" \
    -t "${CSG_FRONTEND_IMAGE}:${TAG}" \
    -f cgs_frontend/Dockerfile.prod \
    cgs_frontend

    echo "=== Building Backend ==="
    docker build --no-cache \
      -t "${CSG_BACKEND_IMAGE}:${TAG}" \
      -f csg_backend/Dockerfile.prod \
      csg_backend
fi

# =========================
# Build only stop
# =========================
if [ "$BUILD_ONLY" = true ]; then
    echo ""
    echo "Images built locally only:"
    echo "${CSG_FRONTEND_IMAGE}:${TAG}"
    echo "${CSG_BACKEND_IMAGE}:${TAG}"
    exit 0
fi

# =========================
# Push
# =========================
echo ""
echo "=== Pushing Images ==="
docker push "${CSG_FRONTEND_IMAGE}:${TAG}"
docker push "${CSG_BACKEND_IMAGE}:${TAG}"

echo ""
echo "Deploy done!"
