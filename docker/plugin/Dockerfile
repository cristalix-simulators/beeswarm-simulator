ARG MODULE
ARG MOD
ARG REPO_ID=c7x-repo

FROM maven:3.9-eclipse-temurin-25-alpine AS dependencies-pull
ARG REPO_ID
WORKDIR /dependencies
COPY docker/plugin/runtime-dependencies.pom pom.xml
RUN --mount=type=secret,id=repo_user,env=C7X_USERNAME \
    --mount=type=secret,id=repo_password,env=C7X_PASSWORD \
    set -eu; \
    if [ -z "${C7X_USERNAME:-}" ] || [ -z "${C7X_PASSWORD:-}" ]; then \
        echo "FATAL: repository credentials missing." >&2; \
        echo "  C7X_USERNAME set: $([ -n "${C7X_USERNAME:-}" ] && echo yes || echo NO)" >&2; \
        echo "  C7X_PASSWORD set: $([ -n "${C7X_PASSWORD:-}" ] && echo yes || echo NO)" >&2; \
        echo "  These must exist as CI/CD variables; they are passed via --secret env=." >&2; \
        exit 1; \
    fi; \
    mkdir -p /root/.m2; \
    cat > /root/.m2/settings.xml <<EOF
<settings>
  <servers>
    <server>
      <id>${REPO_ID}</id>
      <username>${C7X_USERNAME}</username>
      <password>${C7X_PASSWORD}</password>
    </server>
  </servers>
</settings>
EOF
RUN --mount=type=secret,id=repo_user,env=C7X_USERNAME \
    --mount=type=secret,id=repo_password,env=C7X_PASSWORD \
    for attempt in 1 2 3; do \
        echo "==> mvn dependency:resolve attempt ${attempt}/3" >&2; \
        if mvn dependency:resolve --no-transfer-progress; then exit 0; fi; \
        echo "==> attempt ${attempt} failed; retrying in 10s" >&2; \
        sleep 10; \
    done; \
    echo "FATAL: mvn dependency:resolve failed after 3 attempts" >&2; \
    exit 1
RUN mvn dependency:copy-dependencies -DoutputDirectory=libs -DstripVersion=true --no-transfer-progress

# The plugin and mod jars are built by the `build` job and arrive via CI artifacts, so
# this image only assembles a runtime. Building Gradle in here instead would resolve the
# whole dependency graph from repo.c7x.dev a second (and third) time per pipeline, which
# trips that repo's rate limiter, and would also require shipping .git for the bundler's
# `git rev-parse`. See .gitlab-ci.yml for the artifact paths.
FROM eclipse-temurin:25-jre-alpine AS runtime

ARG MODULE
ARG MOD

RUN apk add --no-cache libgcc

WORKDIR /server
COPY docker/plugin/entrypoint.sh entrypoint.sh
COPY docker/plugin/jvm.options jvm.options
COPY ${MODULE}/server-config/ ./
COPY --from=dependencies-pull /dependencies/libs/diamondpaper-*.jar paper.jar
COPY --from=dependencies-pull /dependencies/libs/bukkit-api-*.jar ./plugins/CoreAPI.jar
COPY ${MODULE}/build/libs/ /plugin/dist/
# build/libs also holds *-thin.jar (the intermediate consumed by shadowJar) and
# *-sources.jar, neither of which is deployable. Copying build/libs/*.jar directly
# would match all of them, so select the single real jar and fail loudly otherwise.
RUN set -eux; \
    rm -f /plugin/dist/*-thin.jar /plugin/dist/*-sources.jar; \
    count=$(find /plugin/dist -maxdepth 1 -name '*.jar' | wc -l); \
    if [ "$count" -ne 1 ]; then \
        echo "expected exactly 1 plugin jar in /plugin/dist, found $count" >&2; \
        find /plugin/dist -maxdepth 1 -name '*.jar' >&2; \
        exit 1; \
    fi; \
    mv /plugin/dist/*.jar /server/plugins/app-plugin.jar; \
    rmdir /plugin/dist /plugin
COPY ${MOD}/build/libs/${MOD}-bundle-*.jar ./mods/Simulator-mod.jar

RUN chmod +x entrypoint.sh

ENTRYPOINT ["./entrypoint.sh"]
