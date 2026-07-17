(function configureApplication(windowObject) {
    const runtimeConfig = windowObject.RUNTIME_CONFIG || {};

    windowObject.APP_CONFIG = Object.freeze({
        apiBaseUrl: String(runtimeConfig.API_BASE_URL || "http://localhost:8080").replace(/\/$/, ""),
        requestTimeoutMs: Number(runtimeConfig.REQUEST_TIMEOUT_MS || 10000)
    });
})(window);
