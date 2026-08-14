#!/bin/bash
set -e  # exit immediately on error

TAG="latest"
BUILD_ONLY=false
PUSH_ONLY=false
NO_CACHE=false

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
        --no-cache)
            NO_CACHE=true
            shift
            ;;
        --help|-h)
            echo "Usage: $0 [--tag|-t TAG] [--build-only|-b] [--push-only|-p] [--no-cache]"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            echo "Usage: $0 [--tag|-t TAG] [--build-only|-b] [--push-only|-p] [--no-cache]"
            exit 1
            ;;
    esac
done

REGISTRY="asia-southeast1-docker.pkg.dev"
PROJECT_ID="gcap-backoffice"
REPO="app"
REGISTRY_PATH="$REGISTRY/$PROJECT_ID/$REPO"
BOOK_UPDATE_IMAGE="$REGISTRY_PATH/book-update-service"

echo "Registry: $REGISTRY"
echo "Tag: $TAG"
echo "Build Only: $BUILD_ONLY"
echo "Push Only: $PUSH_ONLY"
echo "No Cache: $NO_CACHE"

# =========================
# Build
# =========================
if [ "$PUSH_ONLY" = false ]; then

    echo ""
    echo "=== Building Book Update Service ==="

    CACHE_FLAG=""
    if [ "$NO_CACHE" = true ]; then
        CACHE_FLAG="--no-cache"
    fi

    docker build $CACHE_FLAG -t "${BOOK_UPDATE_IMAGE}:${TAG}" -f Dockerfile.prod .
    echo ""
fi

# =========================
# Build only stop
# =========================
if [ "$BUILD_ONLY" = true ]; then
    echo ""
    echo "Images built locally only:"
    echo "${BOOK_UPDATE_IMAGE}:${TAG}"
    exit 0
fi

# =========================
# Push
# =========================
echo ""
echo "=== Pushing Images ==="
# One-time setup on a new machine: gcloud auth configure-docker $REGISTRY
docker push "${BOOK_UPDATE_IMAGE}:${TAG}"

echo ""
echo "Pushed: ${BOOK_UPDATE_IMAGE}:${TAG}"
echo "Done!"
