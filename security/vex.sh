#!/usr/bin/env bash
# VEX pipeline using OSS tools in containers. Needs only Docker and python3.
# Usage: security/vex.sh {build|sbom|scan|gate|all|maven|attest-local} [module ...]
set -euo pipefail
cd "$(dirname "$0")/.."
source security/tools.env

OUT=build/security
IMAGE_REPO=emmettmoore/spring-kafka-otel-demo
# Newer build-image goal than the app's Boot version: 3.5.5 cannot talk to Docker Engine 29+.
BUILD_PLUGIN=org.springframework.boot:spring-boot-maven-plugin:3.5.8
AGENT_JAR=docker-compose/opentelemetry-javaagent.jar
MODULES=(spring-kafka-otel-producer spring-kafka-otel-consumer
         spring-kafka-otel-websocket spring-kafka-otel-websocket-frontend)

cmd=${1:-all}
[ $# -gt 0 ] && shift
if [ $# -gt 0 ]; then TARGETS=("$@"); else TARGETS=("${MODULES[@]}" otel-javaagent); fi
mkdir -p "$OUT"

trivy() {
  docker run --rm -v vex-trivy-cache:/root/.cache/trivy -v "$PWD":/src -w /src -e TRIVY_TIMEOUT=30m "$TRIVY_IMAGE" "$@"
}

build() {
  local list=() t
  for t in "${TARGETS[@]}"; do [ "$t" = otel-javaagent ] || list+=("$t"); done
  [ ${#list[@]} -gt 0 ] || return 0
  # image.publish=false: never push from this script.
  docker run --rm -v "$PWD":/src -w /src -v vex-m2:/root/.m2 \
    -v /var/run/docker.sock:/var/run/docker.sock "$MAVEN_IMAGE" \
    mvn -B -DskipTests -Dimage.publish=false -pl "$(IFS=,; echo "${list[*]}")" -am \
    package "$BUILD_PLUGIN:build-image-no-fork"
}

sbom() {
  local t
  for t in "${TARGETS[@]}"; do
    echo "== SBOM $t"
    if [ "$t" = otel-javaagent ]; then
      # Compose mounts the agent as a volume, so it is not inside any service image.
      mkdir -p "$OUT/agent" && cp "$AGENT_JAR" "$OUT/agent/"
      trivy rootfs --quiet --format cyclonedx --output "$OUT/$t.cdx.json" "$OUT/agent"
    else
      docker save -o "$OUT/$t.tar" "$IMAGE_REPO:$t"
      trivy image --quiet --input "$OUT/$t.tar" --format cyclonedx --output "$OUT/$t.cdx.json"
      rm "$OUT/$t.tar"
    fi
  done
}

scan() {
  local t
  for t in "${TARGETS[@]}"; do
    echo "== scan $t"
    local vex=()
    [ -f "vex/$t.openvex.json" ] && vex=(--vex "vex/$t.openvex.json" --show-suppressed)
    trivy sbom --quiet --scanners vuln --format json --output "$OUT/$t.trivy.json" \
      ${vex[@]+"${vex[@]}"} "$OUT/$t.cdx.json"
  done
}

gate() { python3 security/gate.py --reports "$OUT" --vex vex "${TARGETS[@]}"; }

# Scans the SBOM Maven wrote for one module (mvn verify -Psecurity). Dependencies only:
# no OS, JRE or agent, so it is a fast check and does not replace the image scan.
maven() {
  local t=${TARGETS[0]} out=$OUT/maven vex=()
  [[ " ${MODULES[*]} " == *" $t "* ]] || { echo "no service code in $t, skipping"; return 0; }
  mkdir -p "$out"
  cp "$t/target/bom.json" "$out/$t.cdx.json"
  [ -f "vex/$t.openvex.json" ] && vex=(--vex "vex/$t.openvex.json" --show-suppressed)
  trivy sbom --quiet --scanners vuln --format json --output "$out/$t.trivy.json" \
    ${vex[@]+"${vex[@]}"} "$out/$t.cdx.json"
  python3 security/gate.py --reports "$out" --vex vex "$t"
}

# Signs and attaches SBOM + VEX using a throwaway local registry and key.
# Nothing leaves this machine: no Docker Hub push, no public transparency log.
attest_local() {
  local t=${TARGETS[0]} reg=localhost:5001 name=vex-demo-registry
  [ -f "vex/$t.openvex.json" ] || { echo "no vex/$t.openvex.json"; return 1; }
  docker rm -f $name >/dev/null 2>&1 || true
  docker run -d --name $name -p 127.0.0.1:5001:5000 "$REGISTRY_IMAGE" >/dev/null
  trap "docker rm -f $name >/dev/null" EXIT
  sleep 2
  docker tag "$IMAGE_REPO:$t" "$reg/$t:demo"
  docker push -q "$reg/$t:demo" >/dev/null
  local ref
  ref=$(docker image inspect "$reg/$t:demo" --format '{{range .RepoDigests}}{{println .}}{{end}}' | grep "^$reg/")
  mkdir -p "$OUT/keys"
  cosign() {
    docker run --rm --network host --user "$(id -u):$(id -g)" -e COSIGN_PASSWORD= -e HOME=/tmp \
      -v "$PWD":/src -w /src "$COSIGN_IMAGE" "$@"
  }
  [ -f "$OUT/keys/cosign.key" ] || cosign generate-key-pair --output-key-prefix "$OUT/keys/cosign"
  local pair type file
  for pair in "cyclonedx $OUT/$t.cdx.json" "openvex vex/$t.openvex.json"; do
    read -r type file <<<"$pair"
    cosign attest --yes --key "$OUT/keys/cosign.key" --use-signing-config=false --tlog-upload=false \
      --allow-insecure-registry --type "$type" --predicate "$file" "$ref"
    cosign verify-attestation --key "$OUT/keys/cosign.pub" --insecure-ignore-tlog=true \
      --allow-insecure-registry --type "$type" "$ref" >/dev/null
    echo "attested and verified: $type on $ref"
  done
}

case $cmd in
  build) build ;;
  sbom) sbom ;;
  scan) scan ;;
  gate) gate ;;
  maven) maven ;;
  all) build; sbom; scan; gate ;;
  attest-local) attest_local ;;
  *) echo "unknown command: $cmd"; exit 2 ;;
esac
