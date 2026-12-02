#!/usr/bin/env bash
set -euo pipefail

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"

is_java21() {
    [[ -x "$1/bin/java" && -f "$1/release" ]] &&
        grep -Eq '^JAVA_VERSION="21([."]|$)' "$1/release"
}

if [[ -n "${JAVA_HOME:-}" ]] && is_java21 "$JAVA_HOME"; then
    :
else
    found=false
    for home in /usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-21-openjdk-amd64 /usr/lib/jvm/temurin-21-jdk-amd64; do
        if is_java21 "$home"; then
            export JAVA_HOME="$home"
            found=true
            break
        fi
    done
    if [[ "$found" == false ]]; then
        echo "Set JAVA_HOME to a JDK 21 installation, then run this script again." >&2
        exit 1
    fi
fi

authenticated=false
sdk=false
while [[ "${1:-}" == --auth || "${1:-}" == --sdk ]]; do
    case "$1" in
        --auth) authenticated=true ;;
        --sdk) sdk=true ;;
    esac
    shift
done

cd -- "$root"
if [[ "$sdk" == true ]]; then
    task=runModpackClient
    if [[ "$authenticated" == true ]]; then task=runModpackClientAuth; fi
    exec bash ./gradlew --no-daemon "$task" "$@"
fi

if ! command -v prismlauncher >/dev/null 2>&1; then
    echo "Install Prism Launcher for production-mode pack testing, or use --sdk for SDK debugging." >&2
    exit 1
fi
bash ./gradlew --no-daemon preparePrismInstance "$@"
instance="$(< run/prism-instance/.instance-id)"
args=(--launch "$instance")
if [[ "$authenticated" == false ]]; then args+=(--offline Dev); fi
exec prismlauncher "${args[@]}"
